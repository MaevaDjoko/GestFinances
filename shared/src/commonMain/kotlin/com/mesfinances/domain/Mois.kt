package com.mesfinances.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class Mois(val annee: Int, val numero: Int) {

    private val debut: LocalDate get() = LocalDate(annee, numero, 1)

    val premierJour: Long get() = debut.toEpochDays()
    val dernierJour: Long get() = debut.plus(1, DateTimeUnit.MONTH).toEpochDays() - 1

    fun suivant(): Mois = depuis(debut.plus(1, DateTimeUnit.MONTH))
    fun precedent(): Mois = depuis(debut.minus(1, DateTimeUnit.MONTH))

    companion object {
        fun depuis(date: LocalDate) = Mois(date.year, date.month.ordinal + 1)
        fun courant() = depuis(aujourdhui())
    }
}

/** Mois affiché, partagé entre les onglets. */
class MoisSelectionne {
    private val _mois = MutableStateFlow(Mois.courant())
    val mois: StateFlow<Mois> = _mois.asStateFlow()

    fun suivant() = _mois.update { it.suivant() }
    fun precedent() = _mois.update { it.precedent() }
}

@OptIn(ExperimentalTime::class)
fun aujourdhui(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

/** Date au format numérique jj/mm/aaaa (sans texte à traduire). */
fun libelleDateCourte(jour: Long): String {
    val date = LocalDate.fromEpochDays(jour)
    val j = date.day.toString().padStart(2, '0')
    val m = (date.month.ordinal + 1).toString().padStart(2, '0')
    return "$j/$m/${date.year}"
}
