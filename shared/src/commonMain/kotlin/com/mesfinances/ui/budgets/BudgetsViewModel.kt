package com.mesfinances.ui.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Devise
import com.mesfinances.domain.MoisSelectionne
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetsViewModel(private val repo: FinancesRepository, private val moisSelectionne: MoisSelectionne) : ViewModel() {

    val etat: StateFlow<EtatBudgets> = combine(
        moisSelectionne.mois,
        repo.categories,
        repo.budgets,
        moisSelectionne.mois.flatMapLatest { repo.totauxParCategorie(TypeFlux.DEPENSE, it) },
        repo.devise,
    ) { mois, categories, budgets, totaux, devise ->
        val plafonds = budgets.associate { it.categorieId to it.plafond }
        val depenses = totaux.associate { it.categorieId to it.total }
        val lignes = categories.filter { it.type == TypeFlux.DEPENSE }
            .map { LigneBudget(it, plafonds[it.id], depenses[it.id] ?: 0) }
            // Les catégories budgétées d'abord, les plus entamées en tête.
            .sortedWith(compareBy<LigneBudget> { it.plafond == null }.thenByDescending { it.ratio })
        EtatBudgets(mois, devise, lignes)
    }.combine(repo.methodeEpargne) { etat, methode ->
        etat.copy(methode = methode)
    }.combine(moisSelectionne.mois.flatMapLatest { repo.analyseEpargne(it, it) }) { etat, analyse ->
        etat.copy(repartition = analyse.repartition)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatBudgets())

    fun definir(categorieId: Long, saisie: String) {
        viewModelScope.launch { repo.definirBudget(categorieId, Devise.lireMontant(saisie)) }
    }

    fun moisPrecedent() = moisSelectionne.precedent()
    fun moisSuivant() = moisSelectionne.suivant()
}
