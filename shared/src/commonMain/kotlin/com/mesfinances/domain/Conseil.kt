package com.mesfinances.domain

/** Méthode d'épargne conseillée d'après la part réelle des charges dans les revenus. */
enum class Conseil(val methode: MethodeEpargne?) {
    /** Pas de revenus sur la période : impossible de calculer une part. */
    DONNEES_INSUFFISANTES(null),

    /** Charges autour de 50 % ou moins : 50/30/20 est atteignable. */
    CINQUANTE_TRENTE_VINGT(MethodeEpargne.CINQUANTE_TRENTE_VINGT),

    /** Charges entre 50 et 75 % : 75/10/15 est la bonne base. */
    SOIXANTE_QUINZE_DIX_QUINZE(MethodeEpargne.SOIXANTE_QUINZE_DIX_QUINZE),

    /** Charges au-dessus de 75 % : aucune des deux ne tient, il faut d'abord réduire les charges variables. */
    CHARGES_TROP_ELEVEES(null);

    companion object {
        fun pour(r: Repartition): Conseil = when {
            r.revenus <= 0 -> DONNEES_INSUFFISANTES
            r.charges * 100 <= MethodeEpargne.CINQUANTE_TRENTE_VINGT.charges * r.revenus -> CINQUANTE_TRENTE_VINGT
            r.charges * 100 <= MethodeEpargne.SOIXANTE_QUINZE_DIX_QUINZE.charges * r.revenus -> SOIXANTE_QUINZE_DIX_QUINZE
            else -> CHARGES_TROP_ELEVEES
        }
    }
}
