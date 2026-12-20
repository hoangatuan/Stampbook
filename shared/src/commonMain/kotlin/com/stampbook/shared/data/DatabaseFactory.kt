package com.stampbook.shared.data

import app.cash.sqldelight.db.SqlDriver
import com.stampbook.shared.db.StampbookDatabase

fun createStampbookDatabase(driver: SqlDriver): StampbookDatabase {
    // Foreign keys are off by default in SQLite. Turn them on so trip links stay honest.
    driver.execute(null, "PRAGMA foreign_keys=ON;", 0)
    return StampbookDatabase(driver)
}
