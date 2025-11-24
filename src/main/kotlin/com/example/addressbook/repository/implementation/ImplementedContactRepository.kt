package com.example.addressbook.repository.implementation

import com.example.addressbook.models.Address
import com.example.addressbook.models.Contact
import com.example.addressbook.models.PhoneNumber
import com.example.addressbook.repository.ContactRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

class ImplementedContactRepository : ContactRepository {

    override fun add(contact: Contact): Contact = transaction {
        Tables.Contacts.insert {
            it[id] = contact.id
            it[firstName] = contact.firstName
            it[lastName] = contact.lastName
            it[birthDate] = contact.birthDate
        }
        contact.addresses.forEach { a ->
            Tables.Addresses.insert {
                it[id] = a.id
                it[contactId] = contact.id
                it[street] = a.street
                it[houseNumber] = a.houseNumber
                it[postalCode] = a.postalCode
                it[city] = a.city
                it[type] = a.type.name
            }
        }
        contact.phones.forEach { p ->
            Tables.Phones.insert {
                it[id] = p.id
                it[contactId] = contact.id
                it[number] = p.number
                it[type] = p.type.name
                it[isBusiness] = p.isBusiness
            }
        }
        contact
    }

    override fun update(contact: Contact): Contact = transaction {
        Tables.Contacts.update({ Tables.Contacts.id eq contact.id }) {
            it[firstName] = contact.firstName
            it[lastName] = contact.lastName
            it[birthDate] = contact.birthDate
        }
        // Simple strategy: delete addresses/phones for contact and reinsert.
        Tables.Addresses.deleteWhere { SqlExpressionBuilder.run { Tables.Addresses.contactId eq contact.id } }
        Tables.Addresses.deleteWhere { SqlExpressionBuilder.run { Tables.Phones.contactId eq contact.id } }

        contact.addresses.forEach { a ->
            Tables.Addresses.insert {
                it[id] = a.id
                it[contactId] = contact.id
                it[street] = a.street
                it[houseNumber] = a.houseNumber
                it[postalCode] = a.postalCode
                it[city] = a.city
                it[type] = a.type.name
            }
        }
        contact.phones.forEach { p ->
            Tables.Phones.insert {
                it[id] = p.id
                it[contactId] = contact.id
                it[number] = p.number
                it[type] = p.type.name
                it[isBusiness] = p.isBusiness
            }
        }
        contact
    }

    override fun findById(id: UUID): Contact? = transaction {
        val row = Tables.Contacts.select { Tables.Contacts.id eq id }.singleOrNull() ?: return@transaction null
        val addresses = Tables.Addresses.select { Tables.Addresses.contactId eq id }.map { ar ->
            Address(
                id = ar[Tables.Addresses.id],
                street = ar[Tables.Addresses.street],
                houseNumber = ar[Tables.Addresses.houseNumber],
                postalCode = ar[Tables.Addresses.postalCode],
                city = ar[Tables.Addresses.city],
                type = enumValueOf(ar[Tables.Addresses.type])
            )
        }
        val phones = Tables.Phones.select { Tables.Phones.contactId eq id }.map { pr ->
            PhoneNumber(
                id = pr[Tables.Phones.id],
                number = pr[Tables.Phones.number],
                type = enumValueOf(pr[Tables.Phones.type]),
                isBusiness = pr[Tables.Phones.isBusiness]
            )
        }
        Contact(
            id = row[Tables.Contacts.id],
            firstName = row[Tables.Contacts.firstName],
            lastName = row[Tables.Contacts.lastName],
            birthDate = row[Tables.Contacts.birthDate],
            addresses = addresses,
            phones = phones
        )
    }

    override fun delete(id: UUID): Boolean = transaction {
        val deleted = Tables.Addresses.deleteWhere { SqlExpressionBuilder.run { Tables.Addresses.contactId eq id } }
        deleted > 0
    }

    override fun listAll(): List<Contact> = transaction {
        Tables.Contacts.selectAll().map { row ->
            val id = row[Tables.Contacts.id]
            val addresses = Tables.Addresses.select { Tables.Addresses.contactId eq id }.map { ar ->
                Address(
                    id = ar[Tables.Addresses.id],
                    street = ar[Tables.Addresses.street],
                    houseNumber = ar[Tables.Addresses.houseNumber],
                    postalCode = ar[Tables.Addresses.postalCode],
                    city = ar[Tables.Addresses.city],
                    type = enumValueOf(ar[Tables.Addresses.type])
                )
            }
            val phones = Tables.Phones.select { Tables.Phones.contactId eq id }.map { pr ->
                PhoneNumber(
                    id = pr[Tables.Phones.id],
                    number = pr[Tables.Phones.number],
                    type = enumValueOf(pr[Tables.Phones.type]),
                    isBusiness = pr[Tables.Phones.isBusiness]
                )
            }
            Contact(
                id = id,
                firstName = row[Tables.Contacts.firstName],
                lastName = row[Tables.Contacts.lastName],
                birthDate = row[Tables.Contacts.birthDate],
                addresses = addresses,
                phones = phones
            )
        }
    }

    override fun searchByLastName(prefixOrExact: String): List<Contact> = transaction {
        val query = if (prefixOrExact.endsWith("%")) {
            Tables.Contacts.select { Tables.Contacts.lastName like prefixOrExact }
        } else {
            Tables.Contacts.select { Tables.Contacts.lastName eq prefixOrExact }
        }
        query.map { row ->
            val id = row[Tables.Contacts.id]
            val addresses = Tables.Addresses.select { Tables.Addresses.contactId eq id }.map { ar ->
                Address(
                    id = ar[Tables.Addresses.id],
                    street = ar[Tables.Addresses.street],
                    houseNumber = ar[Tables.Addresses.houseNumber],
                    postalCode = ar[Tables.Addresses.postalCode],
                    city = ar[Tables.Addresses.city],
                    type = enumValueOf(ar[Tables.Addresses.type])
                )
            }
            val phones = Tables.Phones.select { Tables.Phones.contactId eq id }.map { pr ->
                PhoneNumber(
                    id = pr[Tables.Phones.id],
                    number = pr[Tables.Phones.number],
                    type = enumValueOf(pr[Tables.Phones.type]),
                    isBusiness = pr[Tables.Phones.isBusiness]
                )
            }
            Contact(
                id = id,
                firstName = row[Tables.Contacts.firstName],
                lastName = row[Tables.Contacts.lastName],
                birthDate = row[Tables.Contacts.birthDate],
                addresses = addresses,
                phones = phones
            )
        }
    }
}
