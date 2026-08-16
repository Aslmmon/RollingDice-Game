package com.aerobounce.di

import com.aerobounce.data.local.GameStateDataSource
import com.aerobounce.data.purchases.RevenueCatPurchasesRepositoryImpl
import com.aerobounce.data.repository.GameStateRepositoryImpl
import com.aerobounce.domain.engine.PhysicsEngine
import com.aerobounce.domain.repository.GameStateRepository
import com.aerobounce.domain.repository.PurchasesRepository
import com.aerobounce.presentation.game.GameViewModel
import com.russhwolf.settings.Settings
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val dataModule = module {
    single<Settings> { createSettings() }
    single { GameStateDataSource(get()) }
    single<GameStateRepository> { GameStateRepositoryImpl(get(), get()) }
}

val purchasesModule = module {
    single<PurchasesRepository> { RevenueCatPurchasesRepositoryImpl() }
}

val gameModule = module {
    single { PhysicsEngine }
    viewModel { GameViewModel(get(), get()) }
}

val appModule = listOf(dataModule, purchasesModule, gameModule)

fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(appModule)
}

// Shortcut for iOS entry point
fun initKoin() = initKoin {}
