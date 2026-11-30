package com.mesfinances.ui.epargne

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import com.mesfinances.domain.MethodeEpargne
import com.mesfinances.domain.Mois
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EpargneViewModel(private val repo: FinancesRepository) : ViewModel() {
    // Les 3 derniers mois complets : le mois en cours, incomplet, fausserait les parts.
    private val dernierMois = Mois.courant().precedent()
    private val premierMois = dernierMois.precedent().precedent()

    val etat: StateFlow<EtatEpargne> = combine(
        repo.devise,
        repo.methodeEpargne,
        repo.analyseEpargne(premierMois, dernierMois),
    ) { devise, methode, analyse -> EtatEpargne(devise, methode, analyse) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatEpargne())

    fun choisir(methode: MethodeEpargne) {
        viewModelScope.launch { repo.choisirMethodeEpargne(methode) }
    }

    fun retirer() {
        viewModelScope.launch { repo.retirerMethodeEpargne() }
    }
}
