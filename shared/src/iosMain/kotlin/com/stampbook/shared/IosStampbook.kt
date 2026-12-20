package com.stampbook.shared

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.stampbook.shared.db.StampbookDatabase

/**
 * iOS entry point. Swift calls `StampbookSdkKt.createStampbookSdk()`
 * (SKIE may shorten this to `createStampbookSdk()`).
 */
fun createStampbookSdk(): StampbookSdk {
    val driver = NativeSqliteDriver(
        schema = StampbookDatabase.Schema,
        name = "stampbook.db",
    )
    return StampbookSdk.create(driver)
}
