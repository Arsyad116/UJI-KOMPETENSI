package com.example.snoopkick.utils

enum class PurchaseUnit(val label: String, val piecesPerUnit: Int) {
    PCS("Pcs", 1),
    DOZEN("Lusin (12 Pcs)", 12)
}

data class PriceBreakdown(
    val unit: PurchaseUnit,
    val quantity: Int,
    val totalPieces: Int,
    val unitPrice: Double,
    val subtotalBeforeDiscount: Double,
    val discountPercent: Int,
    val discountAmount: Double,
    val subtotal: Double
)

object PricingCalculator {
    const val BULK_DISCOUNT_PERCENT = 10
    const val BULK_MINIMUM_PIECES = 12

    fun calculate(
        pricePerPiece: Double,
        quantity: Int,
        unit: PurchaseUnit
    ): PriceBreakdown {
        require(pricePerPiece >= 0) { "Price cannot be negative" }
        require(quantity > 0) { "Quantity must be greater than zero" }

        val totalPieces = quantity * unit.piecesPerUnit
        val beforeDiscount = pricePerPiece * totalPieces
        val discountPercent = if (totalPieces >= BULK_MINIMUM_PIECES) {
            BULK_DISCOUNT_PERCENT
        } else {
            0
        }
        val discountAmount = beforeDiscount * discountPercent / 100.0

        return PriceBreakdown(
            unit = unit,
            quantity = quantity,
            totalPieces = totalPieces,
            unitPrice = pricePerPiece,
            subtotalBeforeDiscount = beforeDiscount,
            discountPercent = discountPercent,
            discountAmount = discountAmount,
            subtotal = beforeDiscount - discountAmount
        )
    }
}
