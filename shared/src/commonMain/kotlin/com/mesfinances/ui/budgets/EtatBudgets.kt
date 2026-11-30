package com.mesfinances.ui.budgets

import com.mesfinances.data.CategorieEntity
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Mois

data class LigneBudget(val categorie: CategorieEntity, val plafond: Long?, val depense: Long) {
    val ratio: Float get() = if (plafond == null || plafond == 0L) 0f else depense.toFloat() / plafond
}

data class EtatBudgets(
    val mois: Mois = Mois.courant(),
    val devise: Devise = Devise.EUR,
    val lignes: List<LigneBudget> = emptyList(),
) {
    val totalPlafond get() = lignes.sumOf { it.plafond ?: 0 }
    val totalDepenseBudgete get() = lignes.filter { it.plafond != null }.sumOf { it.depense }
}
