package dev.johnoreilly.common.di

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.johnoreilly.peopleinspace.db.PeopleInSpaceDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.dsl.module

// called from Swift; deliberately returns Unit so Koin stays out of the exported API
fun initKoin() { initKoinInternal(enableNetworkLogs = false) }

actual class ContextWrapper

internal actual val nativeModule = module {
    single { ContextWrapper() }
    single<HttpClientEngine> { Darwin.create() }
    single {
        val driver = NativeSqliteDriver(PeopleInSpaceDatabase.Schema.synchronous(), "peopleinspace.db")
        PeopleInSpaceDatabaseWrapper(driver, PeopleInSpaceDatabase(driver))
    }
}
