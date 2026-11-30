package com.mesfinances.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * Rythme d'une opération récurrente. Le [code] est stocké en base : ne pas le modifier.
 * Le libellé affiché est fourni par l'UI (voir ui/Libelles.kt).
 */
enum class Frequence(val code: Int) {
    HEBDOMADAIRE(0),
    MENSUELLE(1),
    TRIMESTRIELLE(2),
    ANNUELLE(3);

    /**
     * Date de la n-ième échéance (n = 0 pour la première), calculée depuis la date de départ
     * pour éviter toute dérive : une opération du 31 tombe le 28/29 février puis revient au 31 mars.
     */
    fun echeance(depart: Long, n: Int): Long {
        val d = LocalDate.fromEpochDays(depart)
        return when (this) {
            HEBDOMADAIRE -> depart + 7L * n
            MENSUELLE -> d.plus(n, DateTimeUnit.MONTH).toEpochDays()
            TRIMESTRIELLE -> d.plus(3 * n, DateTimeUnit.MONTH).toEpochDays()
            ANNUELLE -> d.plus(n, DateTimeUnit.YEAR).toEpochDays()
        }
    }

    /** Plus petit rang n dont l'échéance tombe au plus tôt le jour [jour]. */
    fun premierRangAPartirDe(depart: Long, jour: Long): Int {
        var n = 0
        while (echeance(depart, n) < jour) n++
        return n
    }

    companion object {
        fun depuisCode(code: Int): Frequence = entries.firstOrNull { it.code == code } ?: MENSUELLE
    }
}

