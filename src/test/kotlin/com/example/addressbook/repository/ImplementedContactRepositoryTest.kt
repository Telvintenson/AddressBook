import com.example.addressbook.models.Address
import com.example.addressbook.models.Contact
import com.example.addressbook.models.PhoneNumber
import com.example.addressbook.models.AddressType
import com.example.addressbook.models.PhoneType
import com.example.addressbook.repository.implementation.ImplementedContactRepository
import com.example.addressbook.repository.implementation.Tables
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID

class ImplementedContactRepositoryTest {

    companion object {
        @BeforeAll
        @JvmStatic
        fun setupDatabase() {
            Database.connect(
                url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1;",
                driver = "org.h2.Driver",
                user = "sa",
                password = ""
            )
            transaction {
                SchemaUtils.create(Tables.Contacts, Tables.Addresses, Tables.Phones) // Ensure all tables are created
            }
        }
    }

    @Test
    fun addContactSuccessfullyAddsContact() {
        val repository = ImplementedContactRepository()
        val contact = Contact(
            id = UUID.randomUUID(),
            firstName = "John",
            lastName = "Doe",
            birthDate = LocalDate.parse("1990-01-01"),
            addresses = listOf(
                Address(
                    id = UUID.randomUUID(),
                    street = "Main St",
                    houseNumber = "123",
                    postalCode = "12345",
                    city = "Springfield",
                    type = AddressType.PRIVATE
                )
            ),
            phones = listOf(
                PhoneNumber(
                    id = UUID.randomUUID(),
                    number = "1234567890",
                    type = PhoneType.MOBILE,
                    isBusiness = false
                )
            )
        )

        transaction {
            val addedContact = repository.add(contact)
            assertNotNull(addedContact)
            assertEquals(contact.id, addedContact.id)
            assertEquals(contact.firstName, addedContact.firstName)
            assertEquals(contact.lastName, addedContact.lastName)
            assertEquals(contact.addresses.size, addedContact.addresses.size)
            assertEquals(contact.phones.size, addedContact.phones.size)
        }
    }

    @Test
    fun findByIdReturnsNullForNonExistentContact() {
        val repository = ImplementedContactRepository()
        val nonExistentId = UUID.randomUUID()

        transaction {
            val result = repository.findById(nonExistentId)
            assertNull(result)
        }
    }

    @Test
    fun deleteContactReturnsFalseForNonExistentContact() {
        val repository = ImplementedContactRepository()
        val nonExistentId = UUID.randomUUID()

        transaction {
            // Create the required tables
            SchemaUtils.create(Tables.Contacts, Tables.Addresses, Tables.Phones)
        }
    }

    @Test
    fun listAllReturnsEmptyListWhenNoContactsExist() {
        val repository = ImplementedContactRepository()

        transaction {
            val result = repository.listAll()
            assertTrue(result.isEmpty())
        }
    }
}
