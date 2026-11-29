package app.bonuswallet.bonus_wallet.Model

/** Describes a brand's display name, category, color, and search aliases. */
data class StoreBrand(val id: String, val name: String, val color: Long,
    val category: String = "Другое", val aliases: List<String> = emptyList())

val storeBrands = listOf(
    StoreBrand("5ka", "Пятёрочка", 0xffed252b, "Продукты", listOf("пятерочка", "5ka")),
    StoreBrand("magnit", "Магнит", 0xffe8222b, "Продукты"),
    StoreBrand("rendezvous", "RENDEZ-VOUS", 0xff222326, aliases = listOf("рандеву", "rendez vous")),
    StoreBrand("lenta", "Лента", 0xff073ba5, "Продукты"),
    StoreBrand("perekrestok", "Перекрёсток", 0xff147749, "Продукты", listOf("перекресток")),
    StoreBrand("dixy", "Дикси", 0xfff47b19, "Продукты"),
    StoreBrand("sportmaster", "Спортмастер", 0xff0961c8, "Спорт"),
    StoreBrand("letual", "ЛЭТУАЛЬ", 0xff1855f5, aliases = listOf("летуаль", "летуал", "letual")),
    StoreBrand("voyz", "ВОЙЗ", 0xffedf0f5),
    StoreBrand("ostin", "O’STIN", 0xff8e173d, aliases = listOf("ostin", "o'stin", "остин")),
    StoreBrand("detmir", "Детский мир", 0xfff4f8ff),
    StoreBrand("hoff", "Hoff", 0xffe51e29, "Дом")
)

/** Normalizes casing and spelling differences for brand lookup and filtering. */
fun normalizedBrandName(value: String) = value.lowercase(java.util.Locale.ROOT)
    .replace('ё', 'е').replace(Regex("[^а-яa-z0-9]"), "")

// Prefer the saved catalog ID, with a name fallback for custom and older cards.
/** Finds a brand by saved ID or by a normalized name or alias. */
fun findBrand(name: String, id: String? = null): StoreBrand? =
    storeBrands.firstOrNull { it.id == id } ?: storeBrands.firstOrNull { brand ->
        (brand.aliases + brand.name).any { normalizedBrandName(it) == normalizedBrandName(name) }
    }
