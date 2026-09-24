package dev.johnoreilly.common.di

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.johnoreilly.peopleinspace.db.PeopleInSpaceDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.java.*
import org.koin.dsl.module
import org.koin.dsl.KoinAppDeclaration


fun initKoin(enableNetworkLogs: Boolean = false, appDeclaration: KoinAppDeclaration? = null) =
    initKoinInternal(enableNetworkLogs, appDeclaration)

actual class ContextWrapper

internal actual val nativeModule = module {
    single { ContextWrapper() }
    single<HttpClientEngine> { Java.create() }
    single {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
            .also { PeopleInSpaceDatabase.Schema.create(it) }
        PeopleInSpaceDatabaseWrapper(driver, PeopleInSpaceDatabase(driver))
    }
}
