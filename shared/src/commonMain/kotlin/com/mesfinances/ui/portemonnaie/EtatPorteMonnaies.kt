package com.mesfinances.ui.portemonnaie

import com.mesfinances.data.PorteMonnaieDetaille
import com.mesfinances.domain.Devise

/** Un porte-monnaie et où il en est ce mois-ci. */
data class LignePorteMonnaie(
    val porteMonnaie: PorteMonnaieDetaille,
    /** Un versement a déjà été fait ce mois-ci. */
    val rempliCeMois: Boolean,
    /** Versement mensuel conseillé pour être prêt à l'échéance (centimes, 0 si la cible est atteinte). */
    val versementConseille: Long,
    /** La date prévue est passée sans que la dépense ait été réglée. */
    val echeanceDepassee: Boolean,
) {
    val cibleAtteinte: Boolean get() = porteMonnaie.solde >= porteMonnaie.cible
    val progression: Float
        get() = if (porteMonnaie.cible <= 0) 1f else (porteMonnaie.solde.toFloat() / porteMonnaie.cible).coerceIn(0f, 1f)
}

data class EtatPorteMonnaies(
    val devise: Devise = Devise.EUR,
    val lignes: List<LignePorteMonnaie> = emptyList(),
) {
    val annuelles: List<LignePorteMonnaie> get() = lignes.filter { it.porteMonnaie.objectifId == null }
    val objectifs: List<LignePorteMonnaie> get() = lignes.filter { it.porteMonnaie.objectifId != null }
    val misDeCote: Long get() = lignes.sumOf { maxOf(0, it.porteMonnaie.solde) }
    val aVerserCeMois: Long get() = lignes.filter { !it.rempliCeMois }.sumOf { it.versementConseille }
}
