package dev.johnoreilly.common.di

import dev.johnoreilly.common.remote.AstroviewerApi
import dev.johnoreilly.common.remote.PeopleInSpaceApi
import dev.johnoreilly.common.repository.PeopleInSpaceRepository
import dev.johnoreilly.common.repository.PeopleInSpaceRepositoryInterface
import dev.johnoreilly.common.viewmodel.ISSPositionViewModel
import dev.johnoreilly.common.viewmodel.PersonListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

// Internal: returns Koin's KoinApplication, which must not reach the Swift-exported API.
// Public Koin-typed wrappers live in the non-iOS source sets; iOS gets a Unit-returning initKoin().
internal fun initKoinInternal(enableNetworkLogs: Boolean = false, appDeclaration: KoinAppDeclaration? = null) =
    startKoin {
        appDeclaration?.invoke(this)
        modules(commonModule, nativeModule)
    }

// helpers for iOS/Swift clients to resolve view models from Koin
// (composition-root service location so view models can use constructor injection)
fun personListViewModel(): PersonListViewModel = KoinPlatform.getKoin().get()
fun issPositionViewModel(): ISSPositionViewModel = KoinPlatform.getKoin().get()

// Plain Koin DSL modules rather than the Koin compiler plugin: the plugin generates a public
// `module()` extension per @Module class, and Swift Export renders each of those as an identical
// unavailable stub, so the generated Swift fails with "invalid redeclaration of 'module'".
// The modules are `internal` so that Koin's Module type stays out of the Swift-exported API.
internal val commonModule = module {
    single { Json { isLenient = true; ignoreUnknownKeys = true } }
    single { createHttpClient(get(), get(), true) }
    single { CoroutineScope(Dispatchers.Default + SupervisorJob()) }

    singleOf(::PeopleInSpaceApi)
    singleOf(::AstroviewerApi)
    singleOf(::PeopleInSpaceRepository) bind PeopleInSpaceRepositoryInterface::class

    viewModelOf(::PersonListViewModel)
    viewModelOf(::ISSPositionViewModel)
}

expect class ContextWrapper

internal expect val nativeModule: Module
