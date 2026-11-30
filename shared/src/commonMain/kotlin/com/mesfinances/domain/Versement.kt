package com.mesfinances.domain

import kotlinx.datetime.LocalDate

/**
 * Nombre de versements mensuels restant avant l'échéance : du mois en cours (ou du suivant s'il a déjà
 * été rempli) jusqu'au mois qui précède celui de l'échéance. Au moins 1, même si l'échéance est passée.
 */
fun moisDeVersement(aujourdhui: LocalDate, echeance: Long, dejaRempliCeMois: Boolean): Int {
    val e = LocalDate.fromEpochDays(echeance)
    val debut = aujourdhui.year * 12 + aujourdhui.month.ordinal + if (dejaRempliCeMois) 1 else 0
    val fin = e.year * 12 + e.month.ordinal
    return maxOf(1, fin - debut)
}

/**
 * Versement mensuel conseillé pour atteindre la [cible] à temps (centimes),
 * arrondi à l'unité supérieure pour rester un montant simple à verser.
 */
fun versementConseille(cible: Long, solde: Long, mois: Int): Long {
    val reste = cible - solde
    if (reste <= 0) return 0
    val parMois = (reste + mois - 1) / mois
    return (parMois + 99) / 100 * 100
}

/** Même jour, un an plus tard : prochaine échéance d'une dépense annuelle. */
fun anneeSuivante(jour: Long): Long {
    val d = LocalDate.fromEpochDays(jour)
    val jourMax = if (d.month.ordinal == 1 && d.day == 29) 28 else d.day
    return LocalDate(d.year + 1, d.month, jourMax).toEpochDays()
}
