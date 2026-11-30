package com.mesfinances.domain

import kotlin.math.roundToInt

/**
 * Revenus et dépenses d'une période, ventilés par enveloppe (montants en centimes).
 * L'épargne est ce qui reste : revenus − charges − loisirs (les virements vers une catégorie
 * « Épargne » n'étant ni des charges ni des loisirs, ils y sont donc inclus).
 */
data class Repartition(
    val revenus: Long = 0,
    val chargesFixes: Long = 0,
    val chargesVariables: Long = 0,
    val loisirs: Long = 0,
    /** Nombre de mois réellement couverts par des données, pour calculer des moyennes mensuelles. */
    val mois: Int = 0,
) {
    val charges: Long get() = chargesFixes + chargesVariables
    val epargne: Long get() = revenus - charges - loisirs

    fun montant(enveloppe: Enveloppe): Long = when (enveloppe) {
        Enveloppe.CHARGES -> charges
        Enveloppe.LOISIRS -> loisirs
        Enveloppe.EPARGNE -> epargne
    }

    /** Part des revenus, en % arrondi (0 sans revenus). */
    fun part(montant: Long): Int = if (revenus <= 0) 0 else (montant * 100.0 / revenus).roundToInt()

    /** Moyenne mensuelle d'un montant de la période. */
    fun parMois(montant: Long): Long = if (mois <= 0) 0 else montant / mois
}
