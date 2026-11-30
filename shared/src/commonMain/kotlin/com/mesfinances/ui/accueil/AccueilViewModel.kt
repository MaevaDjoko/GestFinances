package com.mesfinances.ui.accueil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.MoisSelectionne
import com.mesfinances.ui.recurrences.prochaineEcheance
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class AccueilViewModel(repo: FinancesRepository, private val moisSelectionne: MoisSelectionne) : ViewModel() {

    val etat: StateFlow<EtatAccueil> = combine(
        moisSelectionne.mois,
        moisSelectionne.mois.flatMapLatest { repo.transactions(it) },
        repo.devise,
        repo.soldeTotal,
        repo.categories, // déclenche la création des catégories par défaut
    ) { mois, liste, devise, solde, _ ->
        EtatAccueil(
            mois = mois,
            devise = devise,
            revenus = liste.filter { it.type == TypeFlux.REVENU }.sumOf { it.montant },
            depenses = liste.filter { it.type == TypeFlux.DEPENSE }.sumOf { it.montant },
            soldeTotal = solde,
            recentes = liste.take(6),
        )
    }.combine(repo.recurrences) { etat, recurrences ->
        etat.copy(aVenir = recurrences.filter { it.active }.sortedBy { it.prochaineEcheance }.take(3))
    }.combine(repo.objectifs) { etat, objectifs ->
        etat.copy(objectifs = objectifs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatAccueil())

    fun moisPrecedent() = moisSelectionne.precedent()
    fun moisSuivant() = moisSelectionne.suivant()
}
