package com.mesfinances.domain

/**
 * Échéance d'un objectif du vision board. Le [code] est stocké en base : ne pas le modifier.
 * Les libellés et emojis affichés sont fournis par l'UI (voir ui/Libelles.kt).
 */
enum class Horizon(val code: Int) {
    COURT(0),
    MOYEN(1),
    LONG(2);

    companion object {
        fun depuisCode(code: Int): Horizon = entries.firstOrNull { it.code == code } ?: COURT
    }
}

