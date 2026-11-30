package com.mesfinances.domain

/**
 * Répartit le montant d'une enveloppe ([total], en centimes) entre ses catégories, au prorata de leurs
 * dépenses passées ([historique] : catégorie → dépense mensuelle moyenne). Sans historique, parts égales.
 * Les montants sont des unités entières (multiples de 100 centimes) dont la somme vaut le total arrondi
 * à l'unité inférieure : les unités restantes vont aux catégories dont la part arrondie a le plus perdu.
 */
fun repartirEnveloppe(total: Long, historique: Map<Long, Long>): Map<Long, Long> {
    if (historique.isEmpty() || total <= 0) return historique.mapValues { 0L }
    val unites = total / 100
    val avecHistorique = historique.values.sum() > 0
    val poids = historique.mapValues { (_, depense) -> if (avecHistorique) maxOf(0, depense) else 1L }
    val sommePoids = poids.values.sum()

    val base = poids.mapValues { (_, p) -> unites * p / sommePoids }.toMutableMap()
    var reste = unites - base.values.sum()
    // Plus grand reste : la partie perdue à l'arrondi décide qui reçoit les unités restantes.
    val ordre = poids.keys.sortedByDescending { id -> (unites * poids.getValue(id)) % sommePoids }
    for (id in ordre) {
        if (reste <= 0) break
        base[id] = base.getValue(id) + 1
        reste--
    }
    return base.mapValues { (_, u) -> u * 100 }
}
