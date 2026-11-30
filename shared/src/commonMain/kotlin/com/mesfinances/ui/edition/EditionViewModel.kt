package com.mesfinances.ui.edition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.CategorieEntity
import com.mesfinances.data.FinancesRepository
import com.mesfinances.data.RecurrenceEntity
import com.mesfinances.data.TransactionEntity
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Frequence
import com.mesfinances.resources.Res
import com.mesfinances.resources.erreur_categorie
import com.mesfinances.resources.erreur_montant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditionViewModel(private val repo: FinancesRepository) : ViewModel() {
    private val _etat = MutableStateFlow(EtatEdition())
    val etat: StateFlow<EtatEdition> = _etat.asStateFlow()

    val categories: StateFlow<List<CategorieEntity>> =
        repo.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val devise: StateFlow<Devise> =
        repo.devise.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Devise.EUR)

    private var charge = false

    fun charger(id: Long, typeInitial: Int, recurrente: Boolean) {
        if (charge) return
        charge = true
        if (id < 0) {
            _etat.value = EtatEdition(type = typeInitial, frequence = if (recurrente) Frequence.MENSUELLE else null)
            return
        }
        viewModelScope.launch {
            val t = repo.transaction(id) ?: return@launch
            val d = repo.devise.first()
            _etat.value = EtatEdition(
                id = t.id,
                type = t.type,
                montant = Devise.versSaisie(t.montant, d),
                categorieId = t.categorieId,
                jour = t.jour,
                note = t.note,
                recurrenceId = t.recurrenceId,
                porteMonnaieId = t.porteMonnaieId,
            )
        }
    }

    fun type(type: Int) = _etat.update { if (it.type == type) it else it.copy(type = type, categorieId = null, erreur = null) }
    fun montant(v: String) = _etat.update { it.copy(montant = v.filter { c -> c.isDigit() || c == ',' || c == '.' || c == ' ' }, erreur = null) }
    fun categorie(id: Long) = _etat.update { it.copy(categorieId = id, erreur = null) }
    fun jour(j: Long) = _etat.update { it.copy(jour = j) }
    fun note(v: String) = _etat.update { it.copy(note = v.take(120)) }
    fun frequence(f: Frequence?) = _etat.update { it.copy(frequence = f) }

    /** Crée une catégorie depuis le formulaire et la sélectionne aussitôt. */
    fun creerCategorie(c: CategorieEntity) {
        viewModelScope.launch {
            val id = repo.enregistrerCategorie(c)
            _etat.update { it.copy(categorieId = id, erreur = null) }
        }
    }

    fun enregistrer() {
        val e = _etat.value
        val centimes = Devise.lireMontant(e.montant)
        val erreur = when {
            centimes == null -> Res.string.erreur_montant
            e.categorieId == null -> Res.string.erreur_categorie
            else -> null
        }
        if (erreur != null) {
            _etat.update { it.copy(erreur = erreur) }
            return
        }
        viewModelScope.launch {
            if (e.nouvelle && e.frequence != null) {
                // La date choisie devient la première échéance : elle est créée tout de suite si elle est passée.
                repo.creerRecurrence(
                    RecurrenceEntity(
                        montant = centimes!!,
                        type = e.type,
                        categorieId = e.categorieId!!,
                        note = e.note.trim(),
                        frequence = e.frequence.code,
                        depart = e.jour,
                    )
                )
            } else {
                repo.enregistrer(
                    TransactionEntity(
                        id = if (e.nouvelle) 0 else e.id,
                        montant = centimes!!,
                        type = e.type,
                        categorieId = e.categorieId!!,
                        note = e.note.trim(),
                        jour = e.jour,
                        recurrenceId = e.recurrenceId,
                        porteMonnaieId = e.porteMonnaieId,
                    )
                )
            }
            _etat.update { it.copy(termine = true) }
        }
    }

    fun supprimer() {
        val id = _etat.value.id
        if (id < 0) return
        viewModelScope.launch {
            repo.supprimer(id)
            _etat.update { it.copy(termine = true) }
        }
    }
}
