package com.example.addressbook.cli

import com.example.addressbook.models.Address
import com.example.addressbook.models.AddressType
import com.example.addressbook.models.Contact
import com.example.addressbook.models.PhoneNumber
import com.example.addressbook.models.PhoneType
import com.example.addressbook.repository.ContactRepository
import java.time.LocalDate
import java.util.UUID
import kotlin.system.exitProcess

class Cli(private val repo: ContactRepository) {
    fun run() {
        println("Welcome to AddressBook CLI")
        while (true) {
            printMenu()

            val choice = readLine() ?: run {
                println("No input received. Exiting...")
                return
            }

            when (choice.trim()) {
                "1" -> addContact()
                "2" -> editContact()
                "3" -> deleteContact()
                "4" -> listContacts()
                "5" -> showContact()
                "q", "Q" -> return
                else -> println("Unknown option")
            }
        }
    }

    private fun printMenu() {
        println()
        println("Choose an action:")
        println("1) Add contact")
        println("2) Edit contact")
        println("3) Delete contact")
        println("4) List contacts")
        println("5) Show contact")
        println("6) Search by last name")
        println("q) Quit")
        print("> ")
    }

    private fun addContact() {
        println("Add contact - required: firstName, lastName")
        val first = promptNonEmpty("First name")
        val last = promptNonEmpty("Last name")
        val bdText = prompt("Birth date (YYYY-MM-DD, optional)")
        val birth = bdText?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }

        val addresses = mutableListOf<Address>()
        val phones = mutableListOf<PhoneNumber>()

        if (confirm("Add address?")) {
            addresses += readAddress()
        }
        if (confirm("Add phone?")) {
            phones += readPhone()
        }
        if (addresses.isEmpty() && phones.isEmpty()) {
            println("Must add at least one address or one phone. Aborting.")
            return
        }

        val contact = Contact(firstName = first, lastName = last, birthDate = birth, addresses = addresses, phones = phones)
        repo.add(contact)
        println("Contact added with id: ${contact.id}")
    }

    private fun editContact() {
        val id = promptNonEmpty("Contact id to edit")
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { println("Invalid UUID"); return }
        val existing = repo.findById(uuid) ?: run { println("Contact not found"); return }
        println("Editing ${existing.firstName} ${existing.lastName}")
        val first = prompt("First name [${existing.firstName}]")?.takeIf { it.isNotBlank() } ?: existing.firstName
        val last = prompt("Last name [${existing.lastName}]")?.takeIf { it.isNotBlank() } ?: existing.lastName
        val bd = prompt("Birth date (YYYY-MM-DD) [${existing.birthDate}]")
        val birth = bd?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) } ?: existing.birthDate

        val addresses = mutableListOf<Address>()
        val phones = mutableListOf<PhoneNumber>()
        if (confirm("Re-enter addresses? (existing will be replaced)")) {
            if (confirm("Add address?")) addresses += readAddress()
        } else {
            addresses.addAll(existing.addresses)
        }
        if (confirm("Re-enter phones? (existing will be replaced)")) {
            if (confirm("Add phone?")) phones += readPhone()
        } else {
            phones.addAll(existing.phones)
        }

        val updated = existing.copy(firstName = first, lastName = last, birthDate = birth, addresses = addresses, phones = phones)
        repo.update(updated)
        println("Contact updated.")
    }

    private fun deleteContact() {
        val id = promptNonEmpty("Contact id to delete")
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { println("Invalid UUID"); return }
        val success = repo.delete(uuid)
        println(if (success) "Deleted" else "Not found")
    }

    private fun listContacts() {
        val rows = repo.listAll()
        println("Contacts (${rows.size}):")
        rows.forEach { c ->
            println("${c.id} - ${c.firstName} ${c.lastName} (${c.phones.size} phones, ${c.addresses.size} addresses)")
        }
    }

    private fun showContact() {
        val id = promptNonEmpty("Contact id to show")
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { println("Invalid UUID"); return }
        val c = repo.findById(uuid) ?: run { println("Not found"); return }
        println("Contact: ${c.firstName} ${c.lastName} (id=${c.id})")
        println("Birth: ${c.birthDate}")
        println("Addresses:")
        c.addresses.forEach { a -> println("- ${a.street} ${a.houseNumber}, ${a.city ?: ""} ${a.postalCode ?: ""} [${a.type}]") }
        println("Phones:")
        c.phones.forEach { p -> println("- ${p.number} [${p.type}] business=${p.isBusiness}") }
    }

    private fun searchContacts() {
        val q = promptNonEmpty("Last name (prefix or exact; add % for prefix)")
        val results = repo.searchByLastName(if (q.endsWith("%")) q else q)
        results.forEach { c -> println("${c.id} - ${c.firstName} ${c.lastName}") }
    }

    // helpers
    private fun prompt(field: String): String? {
        print("$field: ")
        return readLine()
    }

    private fun promptNonEmpty(field: String): String {
        while (true) {
            val v = prompt(field)
            if (!v.isNullOrBlank()) return v.trim()
            println("Required")
        }
    }

    private fun confirm(msg: String): Boolean {
        print("$msg (y/n) ")
        return readLine()?.trim()?.lowercase() == "y"
    }

    private fun readAddress(): Address {
        val street = promptNonEmpty("Street")
        val house = promptNonEmpty("House number")
        val postal = prompt("Postal code")
        val city = prompt("City")
        val typeInput = prompt("Type (PRIVATE/BUSINESS) [PRIVATE]") ?: "PRIVATE"
        val type = try { AddressType.valueOf(typeInput.uppercase()) } catch (e: Exception) { AddressType.PRIVATE }
        return Address(street = street, houseNumber = house, postalCode = postal, city = city, type = type)
    }

    private fun readPhone(): PhoneNumber {
        val number = promptNonEmpty("Phone number")
        val typeInput = prompt("Type (MOBILE/LANDLINE) [MOBILE]") ?: "MOBILE"
        val type = try { PhoneType.valueOf(typeInput.uppercase()) } catch (e: Exception) { PhoneType.MOBILE }
        val biz = confirm("Is business phone?")
        return PhoneNumber(number = number, type = type, isBusiness = biz)
    }
}

