package com.mesfinances.ui.reglages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import com.mesfinances.domain.Devise
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReglagesViewModel(private val repo: FinancesRepository) : ViewModel() {
    val devise: StateFlow<Devise> = repo.devise.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Devise.EUR)
    fun choisir(d: Devise) { viewModelScope.launch { repo.definirDevise(d) } }
}
