package com.mesfinances.domain

import kotlin.math.abs
import kotlin.math.roundToLong

enum class Devise(val code: String, val symbole: String, val decimales: Int, val libelle: String) {
    EUR("EUR", "€", 2, "Euro"),
    XAF("XAF", "FCFA", 0, "Franc CFA (CEMAC)"),
    XOF("XOF", "FCFA", 0, "Franc CFA (UEMOA)"),
    USD("USD", "$", 2, "Dollar américain"),
    CAD("CAD", "\$ CA", 2, "Dollar canadien"),
    CHF("CHF", "CHF", 2, "Franc suisse");

    /** Formate un montant en centimes à la française : « 1 234,56 € », « 12 500 FCFA ». */
    fun formater(centimes: Long, signe: Boolean = false): String {
        val valeur = abs(centimes)
        val corps = if (decimales == 0) {
            grouper((valeur + 50) / 100) // arrondi à l'unité
        } else {
            grouper(valeur / 100) + "," + (valeur % 100).toString().padStart(2, '0')
        }
        val prefixe = when {
            centimes < 0 -> "−"
            signe && centimes > 0 -> "+"
            else -> ""
        }
        return "$prefixe$corps$ESPACE$symbole"
    }

    companion object {
        private const val ESPACE = " " // espace fine insécable

        private fun grouper(n: Long): String =
            n.toString().reversed().chunked(3).joinToString(ESPACE).reversed()

        fun depuisCode(code: String?): Devise = entries.firstOrNull { it.code == code } ?: EUR

        /** Convertit une saisie (« 12,5 », « 1 000 ») en centimes, ou null si invalide. */
        fun lireMontant(saisie: String): Long? {
            val nettoye = saisie.filterNot { it == ' ' || it == ' ' || it == ' ' }.replace(',', '.')
            val nombre = nettoye.toDoubleOrNull() ?: return null
            if (nombre <= 0.0 || nombre > 1e12) return null
            return (nombre * 100).roundToLong()
        }

        /** Inverse de [lireMontant], pour pré-remplir un champ de saisie. */
        fun versSaisie(centimes: Long, devise: Devise): String {
            val entier = centimes / 100
            val reste = centimes % 100
            return if (devise.decimales == 0 || reste == 0L) entier.toString()
            else "$entier," + reste.toString().padStart(2, '0')
        }
    }
}
