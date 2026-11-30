package com.mesfinances.di

import com.mesfinances.data.AppDatabase
import com.mesfinances.data.FinancesRepository
import com.mesfinances.domain.MoisSelectionne
import com.mesfinances.ui.accueil.AccueilViewModel
import com.mesfinances.ui.budgets.BudgetsViewModel
import com.mesfinances.ui.categories.CategoriesViewModel
import com.mesfinances.ui.recurrences.EditionRecurrenceViewModel
import com.mesfinances.ui.recurrences.RecurrencesViewModel
import com.mesfinances.ui.edition.EditionViewModel
import com.mesfinances.ui.epargne.EpargneViewModel
import com.mesfinances.ui.portemonnaie.EditionPorteMonnaieViewModel
import com.mesfinances.ui.portemonnaie.PorteMonnaiesViewModel
import com.mesfinances.ui.reglages.ReglagesViewModel
import com.mesfinances.ui.stats.StatsViewModel
import com.mesfinances.ui.transactions.TransactionsViewModel
import com.mesfinances.ui.visionboard.VisionBoardViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/** Fournit la base de données propre à chaque plateforme. */
expect val modulePlateforme: Module

val moduleCommun = module {
    single { get<AppDatabase>().dao() }
    single { FinancesRepository(get()) }
    single { MoisSelectionne() }
    viewModelOf(::AccueilViewModel)
    viewModelOf(::TransactionsViewModel)
    viewModelOf(::BudgetsViewModel)
    viewModelOf(::StatsViewModel)
    viewModelOf(::ReglagesViewModel)
    viewModelOf(::EditionViewModel)
    viewModelOf(::CategoriesViewModel)
    viewModelOf(::RecurrencesViewModel)
    viewModelOf(::EditionRecurrenceViewModel)
    viewModelOf(::VisionBoardViewModel)
    viewModelOf(::EpargneViewModel)
    viewModelOf(::PorteMonnaiesViewModel)
    viewModelOf(::EditionPorteMonnaieViewModel)
}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(modulePlateforme, moduleCommun)
    }
}
