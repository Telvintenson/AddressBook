package com.example.addressbook.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class PhoneNumber(
    @Contextual
    val id: UUID = UUID.randomUUID(),
    val number: String,
    val type: PhoneType = PhoneType.MOBILE,
    val isBusiness: Boolean = false
)

enum class PhoneType { MOBILE, LANDLINE }
