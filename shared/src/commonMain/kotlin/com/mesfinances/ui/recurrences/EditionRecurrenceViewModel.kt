package com.mesfinances.ui.recurrences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.CategorieEntity
import com.mesfinances.data.FinancesRepository
import com.mesfinances.domain.Devise
import com.mesfinances.resources.Res
import com.mesfinances.resources.erreur_montant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditionRecurrenceViewModel(private val repo: FinancesRepository) : ViewModel() {
    private val _etat = MutableStateFlow(EtatEditionRecurrence())
    val etat: StateFlow<EtatEditionRecurrence> = _etat.asStateFlow()

    val categories: StateFlow<List<CategorieEntity>> =
        repo.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val devise: StateFlow<Devise> =
        repo.devise.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Devise.EUR)

    private var charge = false

    fun charger(id: Long) {
        if (charge) return
        charge = true
        viewModelScope.launch {
            val r = repo.recurrence(id) ?: run { _etat.update { it.copy(termine = true) }; return@launch }
            val d = repo.devise.first()
            _etat.value = EtatEditionRecurrence(r, Devise.versSaisie(r.montant, d), r.categorieId, r.note)
        }
    }

    fun montant(v: String) = _etat.update { it.copy(montant = v.filter { c -> c.isDigit() || c == ',' || c == '.' || c == ' ' }, erreur = null) }
    fun categorie(id: Long) = _etat.update { it.copy(categorieId = id) }
    fun note(v: String) = _etat.update { it.copy(note = v.take(120)) }

    fun activer(active: Boolean) {
        val r = _etat.value.recurrence ?: return
        viewModelScope.launch {
            repo.definirActive(r.id, active)
            val maj = repo.recurrence(r.id)
            _etat.update { it.copy(recurrence = maj) }
        }
    }

    fun enregistrer() {
        val e = _etat.value
        val r = e.recurrence ?: return
        val centimes = Devise.lireMontant(e.montant)
        if (centimes == null) {
            _etat.update { it.copy(erreur = Res.string.erreur_montant) }
            return
        }
        viewModelScope.launch {
            repo.modifierRecurrence(r.id, centimes, e.categorieId ?: r.categorieId, e.note)
            _etat.update { it.copy(termine = true) }
        }
    }

    fun supprimer() {
        val r = _etat.value.recurrence ?: return
        viewModelScope.launch {
            repo.supprimerRecurrence(r.id)
            _etat.update { it.copy(termine = true) }
        }
    }
}
