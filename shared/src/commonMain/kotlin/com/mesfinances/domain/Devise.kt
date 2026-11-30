package com.mesfinances.domain

import kotlin.math.abs
import kotlin.math.roundToLong

/** Le libellé affiché est fourni par l'UI (voir ui/Libelles.kt). */
enum class Devise(val code: String, val symbole: String, val decimales: Int) {
    EUR("EUR", "€", 2),
    XAF("XAF", "FCFA", 0),
    XOF("XOF", "FCFA", 0),
    USD("USD", "$", 2),
    CAD("CAD", "\$ CA", 2),
    CHF("CHF", "CHF", 2);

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
