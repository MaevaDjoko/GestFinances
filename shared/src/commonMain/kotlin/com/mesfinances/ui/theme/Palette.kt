package com.mesfinances.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Palette catégorielle validée (daltonisme, contraste) — l'ordre des teintes est volontaire.
 * Une catégorie garde toujours la même couleur, quel que soit son rang.
 */
@Immutable
data class Palette(
    val series: List<Color>,
    val neutre: Color,
    val revenu: Color,
    val alerte: Color,
    val critique: Color,
) {
    fun couleur(index: Int): Color = series.getOrNull(index) ?: neutre
}
