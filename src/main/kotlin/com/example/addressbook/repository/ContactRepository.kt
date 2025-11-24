package com.example.addressbook.repository

import com.example.addressbook.models.Contact
import java.util.UUID

interface ContactRepository {
    fun add(contact: Contact): Contact
    fun update(contact: Contact): Contact
    fun findById(id: UUID): Contact?
    fun delete(id: UUID): Boolean
    fun listAll(): List<Contact>
    fun searchByLastName(prefixOrExact: String): List<Contact>
}
