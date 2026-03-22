package com.omniassist.shared.data.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.omniassist.shared.db.OmniAssistDb

actual class DatabaseDriverFactory actual constructor(private val context: Any?) {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(OmniAssistDb.Schema, "omniassist.db")
    }
}
