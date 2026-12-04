package com.itera.pam.p7.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        // Menggunakan berkas lokal agar data bertahan lintas restart aplikasi Desktop.
        val dbFile = File("catatan.db")
        val isNewDb = !dbFile.exists()
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        if (isNewDb) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }
}
