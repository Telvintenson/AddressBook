package com.example.addressbook.repository.implementation

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.javatime.date

object Tables {
    object Contacts : Table("contacts") {
        val id = uuid("id")
        val firstName = varchar("first_name", 100)
        val lastName = varchar("last_name", 100).index()
        val birthDate = date("birth_date").nullable()
        override val primaryKey = PrimaryKey(id)
    }

    object Addresses : Table("addresses") {
        val id = uuid("id")
        val contactId = uuid("contact_id").references(Contacts.id, onDelete = ReferenceOption.CASCADE)
        val street = varchar("street", 200)
        val houseNumber = varchar("house_number", 50)
        val postalCode = varchar("postal_code", 20).nullable()
        val city = varchar("city", 100).nullable()
        val type = varchar("type", 20)
        override val primaryKey = PrimaryKey(id)
    }

    object Phones : Table("phones") {
        val id = uuid("id")
        val contactId = uuid("contact_id").references(Contacts.id, onDelete = ReferenceOption.CASCADE)
        val number = varchar("number", 50)
        val type = varchar("type", 20)
        val isBusiness = bool("is_business")
        override val primaryKey = PrimaryKey(id)
    }
}
