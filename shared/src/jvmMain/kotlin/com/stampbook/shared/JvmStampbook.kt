package com.stampbook.shared

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.stampbook.shared.db.StampbookDatabase

/** In-memory SDK used by JVM unit tests and local experiments. */
fun createInMemoryStampbookSdk(): StampbookSdk {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    StampbookDatabase.Schema.create(driver)
    return StampbookSdk.create(driver)
}
