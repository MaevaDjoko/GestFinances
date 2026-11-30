package com.mesfinances.ui.epargne

import com.mesfinances.data.AnalyseEpargne
import com.mesfinances.domain.Conseil
import com.mesfinances.domain.Devise
import com.mesfinances.domain.MethodeEpargne

data class EtatEpargne(
    val devise: Devise = Devise.EUR,
    /** Méthode choisie, null tant que l'utilisateur n'a pas choisi. */
    val methode: MethodeEpargne? = null,
    /** Analyse des 3 derniers mois complets. */
    val analyse: AnalyseEpargne? = null,
) {
    val conseil: Conseil get() = analyse?.let { Conseil.pour(it.repartition) } ?: Conseil.DONNEES_INSUFFISANTES
}
