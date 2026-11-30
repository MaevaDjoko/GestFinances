package com.mesfinances.domain

/**
 * Enveloppe d'une catégorie de dépense pour les méthodes d'épargne (50/30/20, 75/10/15).
 * Le [code] est stocké en base : ne pas le modifier. Le libellé est fourni par l'UI (voir ui/Libelles.kt).
 */
enum class Enveloppe(val code: Int) {
    CHARGES(0),
    LOISIRS(1),
    EPARGNE(2);

    companion object {
        fun depuisCode(code: Int): Enveloppe = entries.firstOrNull { it.code == code } ?: CHARGES

        /** Enveloppe proposée par défaut d'après l'icône de la catégorie. */
        fun parDefaut(icone: Icone): Enveloppe = when (icone) {
            Icone.FETE, Icone.RESTAURANT, Icone.CAFE, Icone.BAR, Icone.SHOPPING, Icone.BEAUTE,
            Icone.VOYAGE, Icone.VACANCES, Icone.JEUX, Icone.CINEMA, Icone.SPORT, Icone.CADEAU,
            Icone.MUSIQUE, Icone.ETOILE -> LOISIRS
            Icone.EPARGNE, Icone.INVESTISSEMENT -> EPARGNE
            else -> CHARGES
        }
    }
}
