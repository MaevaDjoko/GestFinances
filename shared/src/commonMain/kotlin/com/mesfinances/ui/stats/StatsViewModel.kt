package com.mesfinances.ui.stats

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
class StatsViewModel(repo: FinancesRepository, private val moisSelectionne: MoisSelectionne) : ViewModel() {
    private val type = MutableStateFlow(TypeFlux.DEPENSE)

    val etat: StateFlow<EtatStats> = combine(moisSelectionne.mois, type) { m, t -> m to t }
        .flatMapLatest { (m, t) ->
            combine(repo.totauxParCategorie(t, m), repo.devise) { totaux, devise -> EtatStats(m, t, devise, totaux) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatStats())

    fun type(t: Int) { type.value = t }
    fun moisPrecedent() = moisSelectionne.precedent()
    fun moisSuivant() = moisSelectionne.suivant()
}
