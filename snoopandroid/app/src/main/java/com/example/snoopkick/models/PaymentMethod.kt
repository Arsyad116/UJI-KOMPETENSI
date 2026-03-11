package com.example.snoopkick.models

enum class PaymentType {
    CREDIT_CARD,
    DEBIT_CARD,
    BANK_TRANSFER,
    E_WALLET,
    COD
}

data class PaymentMethod(
    val id: Int,
    val type: PaymentType,
    val name: String,
    val icon: Int, // drawable resource
    val accountNumber: String? = null,
    val isDefault: Boolean = false,
    val isAvailable: Boolean = true
)
