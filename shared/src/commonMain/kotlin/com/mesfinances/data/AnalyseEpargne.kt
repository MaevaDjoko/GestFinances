package com.mesfinances.data

import com.mesfinances.domain.Mois
import com.mesfinances.domain.Repartition

/** Répartition charges / loisirs / épargne d'une période, avec le détail des charges variables. */
data class AnalyseEpargne(
    val premierMois: Mois,
    val dernierMois: Mois,
    val repartition: Repartition = Repartition(),
    /** Charges variables (hors récurrences) par catégorie, les plus lourdes d'abord. */
    val chargesVariables: List<DepenseCategorie> = emptyList(),
)
