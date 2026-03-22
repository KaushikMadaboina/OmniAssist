package com.omniassist.shared.data.db

import app.cash.sqldelight.db.SqlDriver

expect class DatabaseDriverFactory {
    constructor(context: Any?)
    fun createDriver(): SqlDriver
}
