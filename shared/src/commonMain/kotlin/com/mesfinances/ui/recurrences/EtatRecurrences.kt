package com.mesfinances.ui.recurrences

import com.mesfinances.data.RecurrenceDetaillee
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Frequence
import kotlin.math.roundToLong

/** Date de la prochaine échéance à générer. */
val RecurrenceDetaillee.prochaineEcheance: Long
    get() = Frequence.depuisCode(frequence).echeance(depart, prochainRang)

/** Équivalent mensuel d'un montant récurrent, pour estimer les charges fixes. */
fun equivalentMensuel(montant: Long, frequence: Frequence): Long = when (frequence) {
    Frequence.HEBDOMADAIRE -> (montant * 52.0 / 12.0).roundToLong()
    Frequence.MENSUELLE -> montant
    Frequence.TRIMESTRIELLE -> (montant / 3.0).roundToLong()
    Frequence.ANNUELLE -> (montant / 12.0).roundToLong()
}

data class EtatRecurrences(
    val devise: Devise = Devise.EUR,
    val liste: List<RecurrenceDetaillee> = emptyList(),
) {
    private fun totalMensuel(type: Int) = liste.filter { it.active && it.type == type }
        .sumOf { equivalentMensuel(it.montant, Frequence.depuisCode(it.frequence)) }

    val revenusFixes get() = totalMensuel(TypeFlux.REVENU)
    val chargesFixes get() = totalMensuel(TypeFlux.DEPENSE)
}
