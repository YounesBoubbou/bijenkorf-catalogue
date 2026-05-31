package com.bijenkorf.catalogue.kotlin

import com.bijenkorf.catalogue.domain.Category
import com.bijenkorf.catalogue.domain.Product
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Realistic seed catalogue, defined in Kotlin to demonstrate JVM interop.
 * Called from [com.bijenkorf.catalogue.config.DataLoader] on first boot.
 */
object Seeds {

    @JvmStatic
    fun defaults(now: LocalDateTime): List<Product> = listOf(
        product("Cashmere Crew-Neck Sweater", "Soft 100% cashmere, made in Italy.",
            "189.00", Category.CLOTHING, 25, now),
        product("Silk Scarf — Tulip Print", "Hand-rolled edges, 90x90 cm.",
            "75.00", Category.ACCESSORIES, 40, now),
        product("Leather Loafer", "Full-grain Italian leather, hand-stitched.",
            "245.00", Category.CLOTHING, 12, now),
        product("Eau de Parfum 'Amsterdam Nº1'", "Tulip, amber, oud. 50ml.",
            "112.50", Category.BEAUTY, 60, now),
        product("Linen Throw Blanket", "Stonewashed Belgian linen, 130x180 cm.",
            "95.00", Category.HOMEWARE, 30, now),
        product("Porcelain Tea Set (4-piece)", "Hand-painted Delft blue motif.",
            "159.00", Category.HOMEWARE, 18, now),
        product("Stroopwafel Gift Tin", "Traditional Gouda recipe, 24 pieces.",
            "18.95", Category.FOOD, 200, now),
        product("Leather Card Holder", "Slim bifold, six card slots.",
            "65.00", Category.ACCESSORIES, 80, now),
    )

    private fun product(
        name: String,
        description: String,
        price: String,
        category: Category,
        stock: Int,
        now: LocalDateTime,
    ): Product = Product.builder()
        .name(name)
        .description(description)
        .price(BigDecimal(price))
        .category(category)
        .stockQuantity(stock)
        .createdAt(now)
        .build()
}
