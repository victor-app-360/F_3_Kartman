package app.bonuswallet.bonus_wallet

import app.bonuswallet.bonus_wallet.Model.*
import com.google.zxing.oned.Code39Reader
import com.google.zxing.oned.ITFReader
import com.google.zxing.oned.UPCEReader
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

/** Checks barcode compatibility, backup validation, and repository persistence. */
class WalletTest {
    /** Creates a sample card with predictable values for repository and codec tests. */
    private fun card(id: String = "one", number: String = "001234567890") =
        LoyaltyCard(id, "Test store", number, note = "My note")

    /** Checks that each supported barcode format accepts a representative value. */
    @Test fun allTwelveFormatsRender() {
        val samples = mapOf(CodeType.EAN13 to "4006381333931", CodeType.EAN8 to "96385074",
            CodeType.UPCA to "036000291452", CodeType.UPCE to "01234565", CodeType.CODABAR to "A1234A")
        CodeType.entries.forEach { type -> assertNull(type.name, type.validate(samples[type] ?: "123456")) }
    }
    /** Checks that invalid EAN and UPC-A check digits are rejected. */
    @Test fun invalidCheckDigitsAreRejected() {
        assertEquals("checksum", CodeType.EAN13.validate("4006381333932"))
        assertEquals("checksum", CodeType.EAN8.validate("96385075"))
        assertEquals("checksum", CodeType.UPCA.validate("036000291453"))
    }
    /** Checks barcode length limits and supported characters. */
    @Test fun codeValidationPreservesLimits() {
        assertEquals("requiredCode", CodeType.QR.validate(""))
        assertEquals("longCode", CodeType.QR.validate("a".repeat(2001)))
        assertEquals("asciiCode", CodeType.CODE128.validate("Привет"))
        assertNull(CodeType.QR.validate("Привет"))
        assertEquals("codeLength", CodeType.EAN13.validate("123"))
    }
    /** Checks that encoding and decoding preserve all card fields. */
    @Test fun jsonRoundTripPreservesEveryField() {
        assertEquals(listOf(card()), BackupCodec.decode(BackupCodec.encode(listOf(card()))))
    }
    /** Checks that JSON exported from Flutter can be imported. */
    @Test fun readsFlutterVersionOneBackup() {
        val card = BackupCodec.decode(flutterBackup).single()
        assertEquals("001234567890", card.number)
        assertEquals("Продукты", card.category)
        assertEquals("5ka", card.brandId)
        assertEquals(CodeType.CODE128, card.codeType)
    }
    /** Checks that equivalent historical UPC representations produce the same barcode. */
    @Test fun legacyShortAndExpandedUpceRepresentTheSameCode() {
        val compactNumber = "01234565"
        val expandedNumber = UPCEReader.convertUPCEtoUPCA(compactNumber)
        val expected = CodeType.UPCE.encode(compactNumber)
        val storedNumbers = listOf("123456", "0123456", compactNumber,
            expandedNumber.dropLast(1), expandedNumber)
        storedNumbers.forEach { stored ->
            assertNull(stored, CodeType.UPCE.validate(stored))
            assertEquals(stored, expected, CodeType.UPCE.encode(stored))
        }
        assertNotNull(CodeType.UPCE.validate("01234566"))
        assertNotNull(CodeType.UPCE.validate(expandedNumber.dropLast(1) + "6"))
    }
    /** Decodes long legacy barcodes to verify their contents and segment boundaries. */
    @Test fun legacyLongCodesRenderWithOneStartAndStop() {
        val itf = "0123456789".repeat(8) + "12"
        val code39 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. \$/+%".repeat(2)
        val itfRow = CodeType.ITF.encode(itf, width = 0, height = 1).getRow(0, null)
        val code39Row = CodeType.CODE39.encode(code39, width = 0, height = 1).getRow(0, null)
        assertEquals(itf, ITFReader().decodeRow(0, itfRow, null).text)
        assertEquals(code39, Code39Reader().decodeRow(0, code39Row, null).text)
        assertNotNull(CodeType.ITF.validate(itf + "1"))
    }
    /** Checks that legacy formats remain accessible on both load and restore. */
    @Test fun legacyMixedWalletKeepsEveryOriginalCardOnLoadAndRestore() = runTest {
        val expected = listOf(card(), card("upce", "123456").copy(codeType = CodeType.UPCE),
            card("itf", "12".repeat(41)).copy(codeType = CodeType.ITF),
            card("code39", "A".repeat(82)).copy(codeType = CodeType.CODE39))
        val raw = BackupCodec.encode(expected)
        val storage = MemoryStorage(mutableMapOf("wallet.v1" to raw))
        val existing = LocalWalletRepository(storage)
        existing.load()
        assertNull(existing.state.value.error)
        assertEquals(expected, existing.state.value.cards)
        assertEquals(raw, storage.values["wallet.v1"])

        val empty = LocalWalletRepository(MemoryStorage())
        empty.restore(raw)
        assertEquals(expected, empty.state.value.cards)
    }
    /** Checks that backups with unknown versions or duplicate IDs are rejected. */
    @Test fun rejectsUnknownVersionAndDuplicateIds() {
        assertFailure("backupVersion") { BackupCodec.decode("{\"version\":2,\"cards\":[]}") }
        assertFailure("duplicateIds") { BackupCodec.decode(BackupCodec.encode(listOf(card(), card()))) }
    }
    /** Checks that malformed JSON and invalid card fields fail validation. */
    @Test fun rejectsMalformedOrInvalidCards() {
        assertFailure("invalidBackup") { BackupCodec.decode("bad json") }
        assertFailure("invalidCard") { BackupCodec.decode(BackupCodec.encode(listOf(card().copy(name = "")))) }
        assertFailure("invalidCard") { BackupCodec.decode(BackupCodec.encode(listOf(card().copy(color = 1)))) }
    }
    /** Checks brand aliases and the default theme and language. */
    @Test fun brandAliasesAndDefaultsRemainCompatible() {
        assertEquals("5ka", findBrand("пятерочка")?.id)
        assertEquals("rendezvous", findBrand("рандеву")?.id)
        assertEquals("en", AppSettings().language)
        assertTrue(AppSettings().dark)
    }
    /** Checks that JSON fields cannot be accepted through type coercion. */
    @Test fun backupRejectsCoercedFieldTypes() {
        assertFailure("invalidCard") {
            BackupCodec.decode(flutterBackup.replace("\"001234567890\"", "1234567890"))
        }
        assertFailure("invalidCard") {
            BackupCodec.decode(flutterBackup.replace("4292473778", "4292473778.5"))
        }
        assertFailure("backupVersion") {
            BackupCodec.decode(flutterBackup.replace("\"version\":1", "\"version\":\"1\""))
        }
    }
    /** Checks that the writer refuses a document too large for the reader. */
    @Test fun encoderCannotPersistAnUnreadablyLargeWallet() {
        val cards = (0 until 2000).map { index ->
            card(index.toString(), "1".repeat(2000)).copy(note = "n".repeat(1000))
        }
        assertFailure("largeBackup") { BackupCodec.encode(cards) }
    }
    /** Checks that create, update, and delete operations are stored before being published. */
    @Test fun crudPersistsBeforePublishing() = runTest {
        val storage = MemoryStorage()
        val repo = LocalWalletRepository(storage)
        repo.save(card())
        assertEquals(listOf(card()), repo.state.value.cards)
        assertEquals(repo.state.value.cards, BackupCodec.decode(storage.values.getValue("wallet.v1")))
        repo.save(card().copy(name = "Updated"))
        assertEquals("Updated", repo.state.value.cards.single().name)
        repo.remove("one")
        assertTrue(repo.state.value.cards.isEmpty())
    }
    /** Checks that a failed storage write leaves the previous card state available. */
    @Test fun failedWriteKeepsPublishedCollection() = runTest {
        val storage = MemoryStorage()
        val repo = LocalWalletRepository(storage)
        repo.save(card())
        storage.fail = true
        try { repo.remove("one"); fail("Expected write failure") } catch (_: java.io.IOException) { }
        assertEquals(listOf(card()), repo.state.value.cards)
    }
    /** Checks that corrupt storage blocks normal writes until a valid backup is restored. */
    @Test fun corruptStorageRequiresValidatedRecovery() = runTest {
        val storage = MemoryStorage(mutableMapOf("wallet.v1" to "broken"))
        val repo = LocalWalletRepository(storage)
        repo.load()
        assertEquals("loadError", repo.state.value.error)
        try { repo.save(card()); fail("Expected recovery guard") }
        catch (error: WalletException) { assertEquals("storageBlocked", error.key) }
        assertEquals("broken", storage.values["wallet.v1"])
        repo.restore(flutterBackup)
        assertNull(repo.state.value.error)
        assertEquals(1, repo.state.value.cards.size)
    }
    /** Checks that concurrent writes preserve both saved cards. */
    @Test fun concurrentSavesDoNotLoseCards() = runTest {
        val repo = LocalWalletRepository(MemoryStorage())
        val first = async { repo.save(card("a", "001")) }
        val second = async { repo.save(card("b", "002")) }
        first.await(); second.await()
        assertEquals(setOf("a", "b"), repo.state.value.cards.map { it.id }.toSet())
    }
    /** Checks that repeated store and number pairs are rejected. */
    @Test fun rejectsDuplicateStoreAndNumber() = runTest {
        val repo = LocalWalletRepository(MemoryStorage())
        repo.save(card())
        try { repo.save(card("two")); fail("Expected duplicate guard") }
        catch (error: WalletException) { assertEquals("duplicateCard", error.key) }
    }
    /** Checks that settings persist under a key separate from the wallet. */
    @Test fun settingsReloadAndUseIndependentKeys() = runTest {
        val storage = MemoryStorage()
        val repo = LocalSettingsRepository(storage)
        repo.update(dark = false, language = "ru")
        val reloaded = LocalSettingsRepository(storage)
        reloaded.loadSettings()
        assertEquals(AppSettings(false, "ru"), reloaded.settings.value)
        assertFalse(storage.values.containsKey("wallet.v1"))
    }
    /** Checks that a failed settings write retains the previously published preferences. */
    @Test fun settingsWriteFailureKeepsPreviousValue() = runTest {
        val storage = MemoryStorage()
        val repo = LocalSettingsRepository(storage)
        repo.loadSettings()
        storage.fail = true
        try { repo.update(dark = true); fail("Expected write failure") } catch (_: java.io.IOException) { }
        assertEquals(AppSettings(), repo.settings.value)
    }
    /** Asserts that the operation fails with the expected application error key. */
    private fun assertFailure(key: String, block: () -> Unit) {
        try { block(); fail("Expected " + key) }
        catch (error: WalletException) { assertEquals(key, error.key) }
    }
}

/** Provides in-memory document storage with an optional failure mode for tests. */
class MemoryStorage(val values: MutableMap<String, String> = mutableMapOf()) : DocumentStorage {
    var fail = false
    /** Reads the value associated with a key in the test map. */
    override suspend fun read(key: String) = values[key]
    /** Saves a value in the test map or simulates a failed write. */
    override suspend fun write(key: String, value: String) {
        if (fail) throw java.io.IOException("Disk full")
        values[key] = value
    }
}

// A literal fixture verifies the wire format independently of the Kotlin encoder.
val flutterBackup = """{"version":1,"cards":[{"id":"flutter-card","name":"Пятёрочка","number":"001234567890","category":"Продукты","color":4292473778,"codeType":"code128","note":"From Flutter","brandId":"5ka","favorite":true}]}"""
