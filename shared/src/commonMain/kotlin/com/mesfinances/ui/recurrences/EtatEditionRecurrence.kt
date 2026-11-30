package com.mesfinances.ui.recurrences

import com.mesfinances.data.RecurrenceEntity

data class EtatEditionRecurrence(
    val recurrence: RecurrenceEntity? = null,
    val montant: String = "",
    val categorieId: Long? = null,
    val note: String = "",
    val erreur: String? = null,
    val termine: Boolean = false,
)
