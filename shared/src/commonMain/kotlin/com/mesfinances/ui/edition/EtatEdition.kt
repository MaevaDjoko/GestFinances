package com.mesfinances.ui.edition

import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Frequence
import com.mesfinances.domain.aujourdhui
import org.jetbrains.compose.resources.StringResource

data class EtatEdition(
    val id: Long = -1,
    val type: Int = TypeFlux.DEPENSE,
    val montant: String = "",
    val categorieId: Long? = null,
    val jour: Long = aujourdhui().toEpochDays(),
    val note: String = "",
    /** null = opération ponctuelle. Uniquement proposé à la création. */
    val frequence: Frequence? = null,
    /** Récurrence d'origine, pour une opération générée automatiquement. */
    val recurrenceId: Long? = null,
    /** Porte-monnaie alimenté, pour un versement : conservé à la modification. */
    val porteMonnaieId: Long? = null,
    val erreur: StringResource? = null,
    val termine: Boolean = false,
) {
    val nouvelle get() = id < 0
}
