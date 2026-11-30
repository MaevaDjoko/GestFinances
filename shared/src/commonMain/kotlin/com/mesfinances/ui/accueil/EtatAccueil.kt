package com.mesfinances.ui.accueil

import com.mesfinances.data.ObjectifEntity
import com.mesfinances.data.RecurrenceDetaillee
import com.mesfinances.data.TransactionDetaillee
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Mois

data class EtatAccueil(
    val mois: Mois = Mois.courant(),
    val devise: Devise = Devise.EUR,
    val revenus: Long = 0,
    val depenses: Long = 0,
    val soldeTotal: Long = 0,
    val recentes: List<TransactionDetaillee> = emptyList(),
    /** Prochaines échéances récurrentes (3 au plus), triées par date. */
    val aVenir: List<RecurrenceDetaillee> = emptyList(),
    /** Objectifs du vision board. */
    val objectifs: List<ObjectifEntity> = emptyList(),
)
