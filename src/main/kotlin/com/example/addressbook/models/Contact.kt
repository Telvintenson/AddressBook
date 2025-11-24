package com.example.addressbook.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.util.UUID

@Serializable
data class Contact(
    @Contextual
    val id: UUID = UUID.randomUUID(),
    val firstName: String,
    val lastName: String,
    @Contextual
    val birthDate: LocalDate? = null,
    val addresses: List<Address> = emptyList(),
    val phones: List<PhoneNumber> = emptyList()
)
