package com.mesfinances.ui.portemonnaie

import com.mesfinances.domain.Icone
import com.mesfinances.domain.aujourdhui
import com.mesfinances.domain.anneeSuivante
import org.jetbrains.compose.resources.StringResource

data class EtatEditionPorteMonnaie(
    /** -1 = nouveau porte-monnaie. */
    val id: Long = -1,
    val nom: String = "",
    val icone: Icone = Icone.DIVERS,
    val cible: String = "",
    val echeance: Long = anneeSuivante(aujourdhui().toEpochDays()),
    val annuel: Boolean = true,
    val categorieId: Long? = null,
    /** Objectif du vision board financé : nom, icône (et montant s'il est chiffré) viennent de lui. */
    val objectifId: Long? = null,
    val objectifTitre: String? = null,
    val objectifMontant: Long? = null,
    val erreur: StringResource? = null,
    val termine: Boolean = false,
) {
    val nouveau: Boolean get() = id < 0
    val lieAUnObjectif: Boolean get() = objectifId != null
}
