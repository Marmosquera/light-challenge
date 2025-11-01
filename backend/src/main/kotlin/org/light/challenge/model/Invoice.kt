package org.light.challenge.model


data class Invoice(
    val amount: Double,
    val department: String,
    val requiresManagerApproval: Boolean
)