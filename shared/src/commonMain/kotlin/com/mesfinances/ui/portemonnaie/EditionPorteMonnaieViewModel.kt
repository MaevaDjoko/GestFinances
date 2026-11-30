package com.mesfinances.ui.portemonnaie

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.CategorieEntity
import com.mesfinances.data.FinancesRepository
import com.mesfinances.data.ObjectifEntity
import com.mesfinances.data.PorteMonnaieEntity
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.Horizon
import com.mesfinances.domain.Icone
import com.mesfinances.domain.aujourdhui
import com.mesfinances.resources.Res
import com.mesfinances.resources.erreur_categorie
import com.mesfinances.resources.erreur_montant
import com.mesfinances.resources.erreur_nom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

class EditionPorteMonnaieViewModel(private val repo: FinancesRepository) : ViewModel() {
    private val _etat = MutableStateFlow(EtatEditionPorteMonnaie())
    val etat: StateFlow<EtatEditionPorteMonnaie> = _etat.asStateFlow()

    /** Catégories de dépense, pour classer les versements. */
    val categories: StateFlow<List<CategorieEntity>> = repo.categories
        .map { liste -> liste.filter { it.type == TypeFlux.DEPENSE } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val devise: StateFlow<Devise> =
        repo.devise.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Devise.EUR)

    private var charge = false

    /** [id] = porte-monnaie à modifier (-1 = nouveau) ; [objectifId] = objectif du vision board à financer (-1 = aucun). */
    fun charger(id: Long, objectifId: Long) {
        if (charge) return
        charge = true
        viewModelScope.launch {
            val d = repo.devise.first()
            val existant = when {
                id >= 0 -> repo.porteMonnaie(id)
                objectifId >= 0 -> repo.porteMonnaieDeLObjectif(objectifId)
                else -> null
            }
            val objectif = (existant?.objectifId ?: objectifId.takeIf { it >= 0 })?.let { repo.objectif(it) }
            _etat.value = when {
                existant != null -> EtatEditionPorteMonnaie(
                    id = existant.id,
                    nom = existant.nom,
                    icone = Icone.depuis(existant.icone),
                    cible = Devise.versSaisie(existant.cible, d),
                    echeance = existant.echeance,
                    annuel = existant.annuel,
                    categorieId = existant.categorieId,
                ).avecObjectif(objectif)
                objectif != null -> EtatEditionPorteMonnaie(
                    nom = objectif.titre,
                    cible = objectif.montantCible?.let { Devise.versSaisie(it, d) } ?: "",
                    echeance = echeanceParDefaut(Horizon.depuisCode(objectif.horizon)),
                    annuel = false,
                    categorieId = repo.categories.first()
                        .firstOrNull { it.type == TypeFlux.DEPENSE && it.enveloppe == Enveloppe.EPARGNE.code }?.id,
                ).avecObjectif(objectif)
                else -> EtatEditionPorteMonnaie()
            }
        }
    }

    private fun EtatEditionPorteMonnaie.avecObjectif(o: ObjectifEntity?) =
        if (o == null) this else copy(
            icone = Icone.depuis(o.icone),
            objectifId = o.id,
            objectifTitre = o.titre,
            objectifMontant = o.montantCible,
        )

    fun nom(v: String) = _etat.update { it.copy(nom = v.take(40), erreur = null) }
    fun icone(i: Icone) = _etat.update { it.copy(icone = i) }
    fun cible(v: String) = _etat.update { it.copy(cible = v.filter { c -> c.isDigit() || c == ',' || c == '.' || c == ' ' }, erreur = null) }
    fun echeance(jour: Long) = _etat.update { it.copy(echeance = jour) }
    fun annuel(a: Boolean) = _etat.update { it.copy(annuel = a) }
    fun categorie(id: Long) = _etat.update { it.copy(categorieId = id, erreur = null) }

    fun enregistrer() {
        val e = _etat.value
        val cible = e.objectifMontant ?: Devise.lireMontant(e.cible)
        val erreur = when {
            !e.lieAUnObjectif && e.nom.isBlank() -> Res.string.erreur_nom
            cible == null -> Res.string.erreur_montant
            e.categorieId == null -> Res.string.erreur_categorie
            else -> null
        }
        if (erreur != null) {
            _etat.update { it.copy(erreur = erreur) }
            return
        }
        viewModelScope.launch {
            repo.enregistrerPorteMonnaie(
                PorteMonnaieEntity(
                    id = if (e.nouveau) 0 else e.id,
                    nom = e.objectifTitre ?: e.nom,
                    icone = e.icone.name,
                    cible = cible!!,
                    echeance = e.echeance,
                    annuel = e.annuel && !e.lieAUnObjectif,
                    categorieId = e.categorieId!!,
                    objectifId = e.objectifId,
                )
            )
            _etat.update { it.copy(termine = true) }
        }
    }

    fun supprimer() {
        val id = _etat.value.id
        if (id < 0) return
        viewModelScope.launch {
            repo.supprimerPorteMonnaie(id)
            _etat.update { it.copy(termine = true) }
        }
    }

    /** Date visée proposée pour un objectif, d'après son horizon (milieu de la fourchette). */
    private fun echeanceParDefaut(h: Horizon): Long {
        val mois = when (h) {
            Horizon.COURT -> 12
            Horizon.MOYEN -> 36
            Horizon.LONG -> 72
        }
        return aujourdhui().plus(mois, DateTimeUnit.MONTH).toEpochDays()
    }
}
