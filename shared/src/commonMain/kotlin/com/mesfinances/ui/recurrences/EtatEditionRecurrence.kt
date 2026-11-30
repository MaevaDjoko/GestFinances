package com.mesfinances.ui.recurrences

import com.mesfinances.data.RecurrenceEntity
import org.jetbrains.compose.resources.StringResource

data class EtatEditionRecurrence(
    val recurrence: RecurrenceEntity? = null,
    val montant: String = "",
    val categorieId: Long? = null,
    val note: String = "",
    val erreur: StringResource? = null,
    val termine: Boolean = false,
)
