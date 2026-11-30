package com.mesfinances.domain

/**
 * Répartition cible des revenus : charges (fixes + variables) / loisirs / épargne, en pourcentages.
 * Son [name] est enregistré dans les réglages : ne pas renommer une valeur.
 */
enum class MethodeEpargne(val charges: Int, val loisirs: Int, val epargne: Int) {
    CINQUANTE_TRENTE_VINGT(50, 30, 20),
    SOIXANTE_QUINZE_DIX_QUINZE(75, 10, 15);

    /** Part cible de l'enveloppe donnée, en %. */
    fun cible(enveloppe: Enveloppe): Int = when (enveloppe) {
        Enveloppe.CHARGES -> charges
        Enveloppe.LOISIRS -> loisirs
        Enveloppe.EPARGNE -> epargne
    }

    companion object {
        fun depuis(nom: String?): MethodeEpargne? = entries.firstOrNull { it.name == nom }
    }
}
