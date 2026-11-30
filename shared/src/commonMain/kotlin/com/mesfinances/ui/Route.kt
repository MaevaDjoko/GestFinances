package com.mesfinances.ui

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable data object Accueil : Route
    @Serializable data object Transactions : Route
    @Serializable data object Budgets : Route
    @Serializable data object Stats : Route
    @Serializable data object Reglages : Route
    @Serializable data object Categories : Route
    @Serializable data object Recurrences : Route
    @Serializable data object VisionBoard : Route
    @Serializable data object MethodeEpargne : Route

    /**
     * [id] = -1 pour une nouvelle opération ; [type] = type proposé par défaut ;
     * [recurrente] = ouvre le formulaire avec la répétition mensuelle présélectionnée.
     */
    @Serializable data class Edition(val id: Long = -1, val type: Int = 0, val recurrente: Boolean = false) : Route

    @Serializable data class EditionRecurrence(val id: Long) : Route
}
