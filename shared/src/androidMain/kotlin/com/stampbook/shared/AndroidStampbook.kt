package com.stampbook.shared

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.stampbook.shared.db.StampbookDatabase

/** Opens the on-device SQLite file and returns the shared SDK. */
fun createStampbookSdk(context: Context): StampbookSdk {
    val driver = AndroidSqliteDriver(
        schema = StampbookDatabase.Schema,
        context = context.applicationContext,
        name = "stampbook.db",
    )
    return StampbookSdk.create(driver)
}
