package com.mesfinances.data

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.Icone
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MigrationTest {
    private val connexion: SQLiteConnection = BundledSQLiteDriver().open(":memory:")

    @AfterTest
    fun fermer() = connexion.close()

    private fun icones(table: String): List<String> = connexion.prepare("SELECT icone FROM $table ORDER BY id").use { r ->
        buildList { while (r.step()) add(r.getText(0)) }
    }

    @Test
    fun emojisConvertisEnIcones() {
        // Schéma v3 réduit aux colonnes utiles : la colonne s'appelle encore « emoji ».
        connexion.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY, nom TEXT NOT NULL, emoji TEXT NOT NULL)")
        connexion.execSQL("CREATE TABLE objectifs (id INTEGER PRIMARY KEY, titre TEXT NOT NULL, emoji TEXT NOT NULL)")
        connexion.execSQL("INSERT INTO categories VALUES (1, 'a', '🛒'), (2, 'b', '🛍️'), (3, 'c', 'inconnu')")
        connexion.execSQL("INSERT INTO objectifs VALUES (1, 'x', '🏡'), (2, 'y', '⭐')")

        MIGRATION_3_4.migrate(connexion)

        assertEquals(listOf(Icone.COURSES.name, Icone.SHOPPING.name, Icone.DIVERS.name), icones("categories"))
        assertEquals(listOf(Icone.MAISON_JARDIN.name, Icone.ETOILE.name), icones("objectifs"))
    }

    @Test
    fun enveloppeDeduiteDeLIcone() {
        connexion.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY, nom TEXT NOT NULL, icone TEXT NOT NULL, type INTEGER NOT NULL)")
        connexion.execSQL(
            "INSERT INTO categories VALUES (1, 'a', '${Icone.MAISON.name}', 0), (2, 'b', '${Icone.CINEMA.name}', 0), " +
                "(3, 'c', '${Icone.EPARGNE.name}', 0), (4, 'd', '${Icone.EPARGNE.name}', 1)"
        )

        MIGRATION_4_5.migrate(connexion)

        val enveloppes = connexion.prepare("SELECT enveloppe FROM categories ORDER BY id").use { r ->
            buildList { while (r.step()) add(r.getLong(0).toInt()) }
        }
        // Les catégories de revenu gardent la valeur par défaut : l'enveloppe ne les concerne pas.
        assertEquals(
            listOf(Enveloppe.CHARGES.code, Enveloppe.LOISIRS.code, Enveloppe.EPARGNE.code, Enveloppe.CHARGES.code),
            enveloppes,
        )
    }
}
