package com.mesfinances.data

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.mesfinances.domain.Icone

/**
 * v4 : les catégories et objectifs enregistrent une [Icone] (Material Icons) au lieu d'un emoji.
 * La colonne `emoji` devient `icone` et chaque ancien emoji est converti en clé d'icône.
 *
 * Exception assumée à la règle « pas d'emoji dans le code » : cette table sert uniquement
 * à reconnaître les données enregistrées par les versions précédentes de l'appli.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(connection: SQLiteConnection) {
        for (table in listOf("categories", "objectifs")) {
            connection.execSQL("ALTER TABLE $table RENAME COLUMN emoji TO icone")
            connection.prepare("UPDATE $table SET icone = ? WHERE icone = ?").use { requete ->
                for ((emoji, icone) in ANCIENS_EMOJIS) {
                    requete.bindText(1, icone.name)
                    requete.bindText(2, emoji)
                    requete.step()
                    requete.reset()
                }
            }
            val connues = Icone.entries.joinToString(",") { "'${it.name}'" }
            connection.execSQL("UPDATE $table SET icone = '${Icone.DIVERS.name}' WHERE icone NOT IN ($connues)")
        }
    }
}

/** Emojis proposés par les versions 1 à 3 de l'appli → icône équivalente. */
private val ANCIENS_EMOJIS = mapOf(
    "🛒" to Icone.COURSES, "🏠" to Icone.MAISON, "🚌" to Icone.BUS, "🚗" to Icone.VOITURE,
    "⛽" to Icone.CARBURANT, "💡" to Icone.ENERGIE, "📱" to Icone.TELEPHONE, "🌐" to Icone.INTERNET,
    "🎉" to Icone.FETE, "🍽️" to Icone.RESTAURANT, "☕" to Icone.CAFE, "🍺" to Icone.BAR,
    "💊" to Icone.SANTE, "🏥" to Icone.HOPITAL, "🛍️" to Icone.SHOPPING, "👕" to Icone.VETEMENTS,
    "💇" to Icone.BEAUTE, "🎓" to Icone.ETUDES, "📚" to Icone.LIVRES, "👶" to Icone.ENFANTS,
    "🐶" to Icone.ANIMAUX, "✈️" to Icone.VOYAGE, "🏖️" to Icone.VACANCES, "🎮" to Icone.JEUX,
    "🎬" to Icone.CINEMA, "🏋️" to Icone.SPORT, "🎁" to Icone.CADEAU, "⛪" to Icone.CULTE,
    "🤝" to Icone.DON, "🏦" to Icone.BANQUE, "💳" to Icone.CARTE, "📦" to Icone.DIVERS,
    "💼" to Icone.TRAVAIL, "💻" to Icone.ORDINATEUR, "💰" to Icone.EPARGNE, "📈" to Icone.INVESTISSEMENT,
    "🏡" to Icone.MAISON_JARDIN, "🌍" to Icone.MONDE, "🛠️" to Icone.TRAVAUX, "🛋️" to Icone.MEUBLES,
    "💍" to Icone.MARIAGE, "🎸" to Icone.MUSIQUE, "⭐" to Icone.ETOILE,
)
