package com.mesfinances.ui.portemonnaie

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.FinancesRepository
import com.mesfinances.data.PorteMonnaieDetaille
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Mois
import com.mesfinances.domain.aujourdhui
import com.mesfinances.domain.moisDeVersement
import com.mesfinances.domain.versementConseille
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PorteMonnaiesViewModel(private val repo: FinancesRepository) : ViewModel() {

    val etat: StateFlow<EtatPorteMonnaies> = combine(repo.devise, repo.porteMonnaies) { devise, liste ->
        EtatPorteMonnaies(devise, liste.map(::ligne))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EtatPorteMonnaies())

    /** Verse [saisie] dans le porte-monnaie, à la date du jour. Renvoie false si le montant est invalide. */
    fun remplir(porteMonnaie: PorteMonnaieDetaille, saisie: String): Boolean {
        val montant = Devise.lireMontant(saisie) ?: return false
        viewModelScope.launch { repo.remplir(porteMonnaie, montant, aujourdhui().toEpochDays()) }
        return true
    }

    /** Règle une dépense depuis le porte-monnaie, dans la limite de son solde. Renvoie false si le montant est invalide. */
    fun regler(porteMonnaie: PorteMonnaieDetaille, saisie: String): Boolean {
        val montant = Devise.lireMontant(saisie) ?: return false
        if (montant > porteMonnaie.solde) return false
        viewModelScope.launch { repo.regler(porteMonnaie.id, montant, aujourdhui().toEpochDays()) }
        return true
    }

    private fun ligne(p: PorteMonnaieDetaille): LignePorteMonnaie {
        val ajd = aujourdhui()
        val rempli = (p.dernierVersement ?: Long.MIN_VALUE) >= Mois.courant().premierJour
        return LignePorteMonnaie(
            porteMonnaie = p,
            rempliCeMois = rempli,
            versementConseille = versementConseille(p.cible, p.solde, moisDeVersement(ajd, p.echeance, rempli)),
            echeanceDepassee = p.echeance < ajd.toEpochDays(),
        )
    }
}
