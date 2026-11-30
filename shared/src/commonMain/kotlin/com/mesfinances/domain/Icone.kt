package com.mesfinances.domain

/**
 * Icône d'une catégorie ou d'un objectif. Son [name] est enregistré en base : ne pas renommer une valeur.
 * Le dessin (Material Icons) est fourni par l'UI (voir ui/Icones.kt).
 */
enum class Icone {
    COURSES, MAISON, BUS, VOITURE, CARBURANT, ENERGIE, TELEPHONE, INTERNET,
    FETE, RESTAURANT, CAFE, BAR, SANTE, HOPITAL, SHOPPING, VETEMENTS,
    BEAUTE, ETUDES, LIVRES, ENFANTS, ANIMAUX, VOYAGE, VACANCES, JEUX,
    CINEMA, SPORT, CADEAU, CULTE, DON, BANQUE, CARTE, DIVERS,
    TRAVAIL, ORDINATEUR, EPARGNE, INVESTISSEMENT,
    MAISON_JARDIN, MONDE, TRAVAUX, MEUBLES, MARIAGE, MUSIQUE, ETOILE;

    companion object {
        /** Icône enregistrée en base, ou [DIVERS] si la valeur est inconnue. */
        fun depuis(nom: String?): Icone = entries.firstOrNull { it.name == nom } ?: DIVERS
    }
}

/** Icônes proposées pour une catégorie (la première est celle par défaut). */
val ICONES_CATEGORIES = listOf(
    Icone.COURSES, Icone.MAISON, Icone.BUS, Icone.VOITURE, Icone.CARBURANT, Icone.ENERGIE,
    Icone.TELEPHONE, Icone.INTERNET, Icone.FETE, Icone.RESTAURANT, Icone.CAFE, Icone.BAR,
    Icone.SANTE, Icone.HOPITAL, Icone.SHOPPING, Icone.VETEMENTS, Icone.BEAUTE, Icone.ETUDES,
    Icone.LIVRES, Icone.ENFANTS, Icone.ANIMAUX, Icone.VOYAGE, Icone.VACANCES, Icone.JEUX,
    Icone.CINEMA, Icone.SPORT, Icone.CADEAU, Icone.CULTE, Icone.DON, Icone.BANQUE,
    Icone.CARTE, Icone.DIVERS, Icone.TRAVAIL, Icone.ORDINATEUR, Icone.EPARGNE, Icone.INVESTISSEMENT,
)

/** Icônes proposées pour un objectif du vision board. */
val ICONES_OBJECTIFS = listOf(
    Icone.VOITURE, Icone.MAISON, Icone.MAISON_JARDIN, Icone.VOYAGE, Icone.VACANCES, Icone.MONDE,
    Icone.TRAVAUX, Icone.MEUBLES, Icone.ETUDES, Icone.MARIAGE, Icone.ENFANTS, Icone.ANIMAUX,
    Icone.ORDINATEUR, Icone.TELEPHONE, Icone.MUSIQUE, Icone.SANTE, Icone.BANQUE, Icone.INVESTISSEMENT,
    Icone.CADEAU, Icone.ETOILE,
)
