package app.bonuswallet.bonus_wallet.Model

import org.json.JSONArray
import org.json.JSONObject
import java.util.Collections

/** Holds an immutable snapshot of the cards that passed backup validation. */
class PreparedBackup private constructor(internal val cards: List<LoyaltyCard>) {
    val count get() = cards.size

    companion object {
        /** Creates a prepared snapshot by validating and decoding the supplied JSON. */
        fun parse(raw: String) = PreparedBackup(Collections.unmodifiableList(BackupCodec.decode(raw)))
    }
}

// The version-one envelope is identical to the Flutter backup format.
/** Reads and writes the versioned wallet backup format. */
object BackupCodec {
    const val MAX_CHARS = 5_000_000

    /** Serializes cards to JSON while retaining original values and enforcing the backup size limit. */
    fun encode(cards: List<LoyaltyCard>): String {
        val raw = JSONObject().put("version", 1)
        .put("cards", JSONArray().apply {
            cards.forEach { card -> put(JSONObject().apply {
                put("id", card.id); put("name", card.name); put("number", card.number)
                put("category", card.category); put("color", card.color)
                put("codeType", card.codeType.wireName); put("note", card.note)
                card.brandId?.let { put("brandId", it) }
            }) }
        }).toString()
        // Never persist a document that the bounded reader would reject on restart.
        if (raw.length > MAX_CHARS) throw WalletException("largeBackup")
        return raw
    }

    /** Validates the backup structure and card fields before returning any cards. */
    fun decode(raw: String): List<LoyaltyCard> {
        if (raw.length > MAX_CHARS) throw WalletException("largeBackup")
        try {
            val json = JSONObject(raw)
            val version = json.get("version")
            if (version !is Number || version.toDouble() != 1.0) throw WalletException("backupVersion")
            val entries = json.getJSONArray("cards")
            if (entries.length() > 2000) throw WalletException("manyCards")
            val cards = (0 until entries.length()).map { index ->
                val item = entries.getJSONObject(index)
                // JSON must preserve field types rather than coercing numbers to strings.
                val rawColor = item.get("color")
                if (rawColor !is Number || rawColor.toDouble() != rawColor.toLong().toDouble()) {
                    throw WalletException("invalidCard")
                }
                val card = LoyaltyCard(
                    item.string("id"), item.string("name"), item.string("number"),
                    item.string("category"), rawColor.toLong(),
                    CodeType.entries.first { it.wireName == item.string("codeType") },
                    item.string("note"),
                    if (item.isNull("brandId")) null else item.string("brandId")
                )
                if (card.validate() != null) throw WalletException("invalidCard")
                card
            }
            if (cards.map { it.id }.distinct().size != cards.size) throw WalletException("duplicateIds")
            return cards
        } catch (failure: WalletException) {
            throw failure
        } catch (_: Exception) {
            throw WalletException("invalidBackup")
        }
    }

    /** Reads a JSON field as a string without coercing values of other types. */
    private fun JSONObject.string(key: String): String =
        get(key) as? String ?: throw WalletException("invalidCard")
}
