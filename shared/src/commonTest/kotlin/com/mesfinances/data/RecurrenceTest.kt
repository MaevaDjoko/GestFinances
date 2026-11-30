package com.mesfinances.data

import com.mesfinances.domain.Frequence
import com.mesfinances.ui.recurrences.equivalentMensuel
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RecurrenceTest {
    private fun j(a: Int, m: Int, d: Int) = LocalDate(a, m, d).toEpochDays()

    private fun recurrence(depart: Long, f: Frequence, rang: Int = 0) = RecurrenceEntity(
        id = 1, montant = 65_000, type = TypeFlux.DEPENSE, categorieId = 2,
        note = "Loyer", frequence = f.code, depart = depart, prochainRang = rang,
    )

    @Test
    fun mensuelleSansDeriveEnFinDeMois() {
        val f = Frequence.MENSUELLE
        val d = j(2026, 1, 31)
        assertEquals(j(2026, 2, 28), f.echeance(d, 1))
        assertEquals(j(2026, 3, 31), f.echeance(d, 2)) // revient au 31, pas au 28
        assertEquals(j(2026, 4, 30), f.echeance(d, 3))
    }

    @Test
    fun autresFrequences() {
        val d = j(2026, 11, 23)
        assertEquals(j(2026, 11, 30), Frequence.HEBDOMADAIRE.echeance(d, 1))
        assertEquals(j(2027, 2, 23), Frequence.TRIMESTRIELLE.echeance(d, 1))
        assertEquals(j(2028, 2, 28), Frequence.ANNUELLE.echeance(j(2027, 2, 28), 1))
        // Un 29 février tombe le 28 les années non bissextiles, puis revient au 29.
        assertEquals(j(2025, 2, 28), Frequence.ANNUELLE.echeance(j(2024, 2, 29), 1))
        assertEquals(j(2028, 2, 29), Frequence.ANNUELLE.echeance(j(2024, 2, 29), 4))
    }

    @Test
    fun rattrapageDesEcheancesPassees() {
        // Loyer le 1er depuis septembre, appli ouverte le 23 novembre : 3 échéances (sept, oct, nov).
        val r = recurrence(j(2026, 9, 1), Frequence.MENSUELLE)
        assertEquals(listOf(j(2026, 9, 1), j(2026, 10, 1), j(2026, 11, 1)), echeancesDues(r, j(2026, 11, 23)))
    }

    @Test
    fun rienDeNouveauSiDejaGenere() {
        val r = recurrence(j(2026, 9, 1), Frequence.MENSUELLE, rang = 3)
        assertTrue(echeancesDues(r, j(2026, 11, 23)).isEmpty())
        assertEquals(listOf(j(2026, 12, 1)), echeancesDues(r, j(2026, 12, 1)))
    }

    @Test
    fun departDansLeFutur() {
        val r = recurrence(j(2026, 12, 5), Frequence.MENSUELLE)
        assertTrue(echeancesDues(r, j(2026, 11, 23)).isEmpty())
    }

    @Test
    fun repriseApresPauseSauteLesEcheancesManquees() {
        val depart = j(2026, 1, 15)
        assertEquals(10, Frequence.MENSUELLE.premierRangAPartirDe(depart, j(2026, 11, 10))) // 15 nov
        assertEquals(10, Frequence.MENSUELLE.premierRangAPartirDe(depart, j(2026, 11, 15))) // le jour même
    }

    @Test
    fun equivalentsMensuels() {
        assertEquals(1_200L, equivalentMensuel(1_200, Frequence.MENSUELLE))
        assertEquals(1_000L, equivalentMensuel(12_000, Frequence.ANNUELLE))
        assertEquals(4_333L, equivalentMensuel(1_000, Frequence.HEBDOMADAIRE))
    }
}
