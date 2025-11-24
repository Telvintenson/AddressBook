package com.example.addressbook.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Address(
    @Contextual
    val id: UUID = UUID.randomUUID(),
    val street: String,
    val houseNumber: String,
    val postalCode: String? = null,
    val city: String? = null,
    val type: AddressType = AddressType.PRIVATE
)

enum class AddressType { PRIVATE, BUSINESS }
