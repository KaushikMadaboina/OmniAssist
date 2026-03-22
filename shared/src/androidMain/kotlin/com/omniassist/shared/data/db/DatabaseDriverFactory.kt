package com.omniassist.shared.data.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.omniassist.shared.db.OmniAssistDb

actual class DatabaseDriverFactory actual constructor(private val context: Any?) {
    actual fun createDriver(): SqlDriver {
        val appContext = context as? Context
            ?: error("Android context required")
        return AndroidSqliteDriver(OmniAssistDb.Schema, appContext, "omniassist.db")
    }
}
