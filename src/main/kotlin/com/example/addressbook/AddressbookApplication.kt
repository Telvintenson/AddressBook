package com.example.addressbook

import com.example.addressbook.cli.Cli
import com.example.addressbook.db.DatabaseFactory
import com.example.addressbook.repository.implementation.ImplementedContactRepository

class AddressbookApplication

fun main() {
    DatabaseFactory.init()
    val repo = ImplementedContactRepository()
    Cli(repo).run()
}
