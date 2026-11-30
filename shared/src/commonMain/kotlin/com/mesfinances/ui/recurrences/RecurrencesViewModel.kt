package com.mesfinances.ui.recurrences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecurrencesViewModel(private val repo: FinancesRepository) : ViewModel() {
    val etat: StateFlow<EtatRecurrences> = combine(repo.devise, repo.recurrences) { d, l -> EtatRecurrences(d, l) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatRecurrences())

    fun activer(id: Long, active: Boolean) {
        viewModelScope.launch { repo.definirActive(id, active) }
    }
}
