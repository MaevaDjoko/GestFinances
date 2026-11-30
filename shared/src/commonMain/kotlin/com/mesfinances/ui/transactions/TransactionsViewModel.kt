package com.mesfinances.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.MoisSelectionne
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModel(repo: FinancesRepository, private val moisSelectionne: MoisSelectionne) : ViewModel() {
    private val filtre = MutableStateFlow(Filtre.TOUT)

    val etat: StateFlow<EtatTransactions> = combine(
        moisSelectionne.mois,
        moisSelectionne.mois.flatMapLatest { repo.transactions(it) },
        repo.devise,
        filtre,
    ) { mois, liste, devise, f ->
        val filtrees = when (f) {
            Filtre.TOUT -> liste
            Filtre.DEPENSES -> liste.filter { it.type == TypeFlux.DEPENSE }
            Filtre.REVENUS -> liste.filter { it.type == TypeFlux.REVENU }
        }
        val groupes = filtrees.groupBy { it.jour }.map { (jour, ops) ->
            GroupeJour(jour, ops.sumOf { if (it.type == TypeFlux.REVENU) it.montant else -it.montant }, ops)
        }
        EtatTransactions(mois, devise, f, groupes)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatTransactions())

    fun filtrer(f: Filtre) { filtre.value = f }
    fun moisPrecedent() = moisSelectionne.precedent()
    fun moisSuivant() = moisSelectionne.suivant()
}
