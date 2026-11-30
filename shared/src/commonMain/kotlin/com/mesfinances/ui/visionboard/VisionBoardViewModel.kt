package com.mesfinances.ui.visionboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import com.mesfinances.data.ObjectifEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VisionBoardViewModel(private val repo: FinancesRepository) : ViewModel() {
    val etat: StateFlow<EtatVisionBoard> = combine(repo.devise, repo.objectifs, repo.porteMonnaies) { d, o, pm ->
        EtatVisionBoard(d, o, pm.filter { it.objectifId != null }.associateBy { it.objectifId!! })
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatVisionBoard())

    fun enregistrer(objectif: ObjectifEntity) {
        viewModelScope.launch { repo.enregistrerObjectif(objectif) }
    }

    fun supprimer(id: Long) {
        viewModelScope.launch { repo.supprimerObjectif(id) }
    }

    /** Clôt l'étape du premier lancement : l'appli s'ouvrira ensuite sur l'accueil. */
    fun terminer() {
        viewModelScope.launch { repo.terminerVisionBoard() }
    }
}
