package com.mesfinances.ui.budgets

import com.mesfinances.data.CategorieEntity
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.MethodeEpargne
import com.mesfinances.domain.Repartition
import com.mesfinances.domain.Mois

data class LigneBudget(val categorie: CategorieEntity, val plafond: Long?, val depense: Long) {
    val ratio: Float get() = if (plafond == null || plafond == 0L) 0f else depense.toFloat() / plafond
}

data class EtatBudgets(
    val mois: Mois = Mois.courant(),
    val devise: Devise = Devise.EUR,
    val lignes: List<LigneBudget> = emptyList(),
    /** Méthode d'épargne choisie, null tant que l'utilisateur n'a pas choisi. */
    val methode: MethodeEpargne? = null,
    /** Répartition charges / loisirs / épargne du mois affiché. */
    val repartition: Repartition = Repartition(),
    /** Revenus mensuels moyens des 3 derniers mois complets : base du montant de chaque enveloppe. */
    val revenusReference: Long = 0,
    /** Dépense mensuelle moyenne par catégorie sur les 3 derniers mois complets. */
    val historique: Map<Long, Long> = emptyMap(),
) {
    val totalPlafond get() = lignes.sumOf { it.plafond ?: 0 }
    val totalDepenseBudgete get() = lignes.filter { it.plafond != null }.sumOf { it.depense }

    fun lignesDe(enveloppe: Enveloppe): List<LigneBudget> = lignes.filter { it.categorie.enveloppe == enveloppe.code }

    /** Montant mensuel de l'enveloppe selon la méthode choisie, null sans méthode ou sans revenus connus. */
    fun montantEnveloppe(enveloppe: Enveloppe): Long? =
        methode?.takeIf { revenusReference > 0 }?.let { revenusReference * it.cible(enveloppe) / 100 }

    /** Somme des montants déjà attribués aux catégories de l'enveloppe. */
    fun reparti(enveloppe: Enveloppe): Long = lignesDe(enveloppe).sumOf { it.plafond ?: 0 }
}
