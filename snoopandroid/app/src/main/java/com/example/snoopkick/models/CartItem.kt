package com.example.snoopkick.models

import com.example.snoopkick.utils.PricingCalculator
import com.example.snoopkick.utils.PurchaseUnit

data class CartItem(
    val product: Product,
    var quantity: Int = 1,
    var unit: PurchaseUnit = PurchaseUnit.PCS
) {
    val pricing: com.example.snoopkick.utils.PriceBreakdown
        get() = PricingCalculator.calculate(product.price, quantity, unit)

    val totalPrice: Double
        get() = pricing.subtotal
}
