package app.bonuswallet.bonus_wallet.Model

import com.google.zxing.oned.Code39Writer
import com.google.zxing.oned.ITFWriter
import com.google.zxing.oned.OneDimensionalCodeWriter
import com.google.zxing.oned.UPCEReader

internal val upceLengths = setOf(6, 7, 8, 11, 12)
private const val LINEAR_WRITER_LIMIT = 80

/** Computes the alternating-weight modulo-ten digit used by UPC and EAN codes. */
internal fun mod10CheckDigit(digits: String): Char {
    val sum = digits.reversed().mapIndexed { index, digit ->
        digit.digitToInt() * if (index % 2 == 0) 3 else 1
    }.sum()
    return ('0'.code + (10 - sum % 10) % 10).toChar()
}

// Convert only at render time. Backup JSON continues to carry the original number.
/** Converts supported legacy UPC representations to the UPC-E value needed by the encoder. */
internal fun upceForEncoding(value: String): String {
    require(value.length in upceLengths && value.all { it in '0'..'9' })
    if (value.length == 8) return value

    val upca = when (value.length) {
        6 -> UPCEReader.convertUPCEtoUPCA("0" + value)
        7 -> {
            require(value.first() in '0'..'1')
            UPCEReader.convertUPCEtoUPCA(value)
        }
        else -> value
    }
    val digits = upca.take(11)
    val checkDigit = mod10CheckDigit(digits)
    require(upca.first() in '0'..'1')
    require(upca.length == 11 || upca.last() == checkDigit)

    // UPC-E omits manufacturer trailing zeroes and product leading zeroes.
    val manufacturer = digits.substring(1, 6)
    val product = digits.substring(6)
    val compressed = when {
        manufacturer.endsWith("00") && manufacturer[2] in '0'..'2' && product.startsWith("00") ->
            manufacturer.take(2) + product.takeLast(3) + manufacturer[2]
        manufacturer.endsWith("00") && product.startsWith("000") ->
            manufacturer.take(3) + product.takeLast(2) + "3"
        manufacturer.endsWith('0') && product.startsWith("0000") ->
            manufacturer.take(4) + product.last() + "4"
        !manufacturer.endsWith('0') && product.startsWith("0000") && product.last() in '5'..'9' ->
            manufacturer + product.last()
        else -> throw IllegalArgumentException("UPC-A number cannot be represented in UPC-E")
    }
    return "${upca.first()}${compressed}${checkDigit}"
}

/** Selects the extended-length writer for eligible ITF and Code 39 values. */
internal fun longCodeWriter(type: CodeType, value: String): OneDimensionalCodeWriter? {
    if (value.length <= LINEAR_WRITER_LIMIT) return null
    return when (type) {
        CodeType.ITF -> LongLinearWriter(ITFWriter(), startWidth = 4, stopWidth = 5)
        CodeType.CODE39 -> {
            // Legacy cards used basic Code 39. Extended mode remains handled by ZXing.
            if (value.all { it in "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. \$/+%" }) {
                LongLinearWriter(Code39Writer(), startWidth = 13, stopWidth = 12)
            } else null
        }
        else -> null
    }
}

// ZXing's raw writers cap input at 80 characters. Both formats have independent
// symbols (ITF groups pairs), so one barcode can reuse their module patterns.
/** Joins barcode segments to support long legacy values with a single start and stop pattern. */
private class LongLinearWriter(
    private val writer: OneDimensionalCodeWriter,
    private val startWidth: Int,
    private val stopWidth: Int
) : OneDimensionalCodeWriter() {
    /** Encodes chunks and discards the internal start and stop patterns before joining their modules. */
    override fun encode(contents: String): BooleanArray {
        val segments = contents.chunked(LINEAR_WRITER_LIMIT).map(writer::encode)
        val outputWidth = segments.sumOf { it.size - startWidth - stopWidth } + startWidth + stopWidth
        val modules = BooleanArray(outputWidth)
        var outputOffset = 0
        segments.forEachIndexed { index, segment ->
            val start = if (index == 0) 0 else startWidth
            val end = if (index == segments.lastIndex) segment.size else segment.size - stopWidth
            segment.copyInto(modules, outputOffset, start, end)
            outputOffset += end - start
        }
        return modules
    }
}
