package com.example.addressbook.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import com.example.addressbook.repository.implementation.Tables

object DatabaseFactory {
    fun init() {
        Database.connect(
            url = "jdbc:h2:file:./data/addressbook;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
            driver = "org.h2.Driver",
            user = "sa",
            password = ""
        )

        transaction {
            SchemaUtils.createMissingTablesAndColumns(
                Tables.Contacts,
                Tables.Addresses,
                Tables.Phones
            )
        }
    }
}
