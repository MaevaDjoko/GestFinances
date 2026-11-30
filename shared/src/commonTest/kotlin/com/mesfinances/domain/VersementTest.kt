package com.mesfinances.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class VersementTest {
    private val novembre = LocalDate(2026, 11, 30)
    private val mi_mars = LocalDate(2027, 3, 15).toEpochDays()

    @Test
    fun moisRestantsJusquAuMoisDeLEcheance() {
        // Novembre, décembre, janvier, février : 4 versements avant mars.
        assertEquals(4, moisDeVersement(novembre, mi_mars, dejaRempliCeMois = false))
        // Novembre déjà rempli : il reste décembre, janvier, février.
        assertEquals(3, moisDeVersement(novembre, mi_mars, dejaRempliCeMois = true))
    }

    @Test
    fun echeanceProcheOuPasseeDonneAuMoinsUnMois() {
        assertEquals(1, moisDeVersement(novembre, LocalDate(2026, 11, 20).toEpochDays(), dejaRempliCeMois = false))
        assertEquals(1, moisDeVersement(novembre, LocalDate(2026, 6, 1).toEpochDays(), dejaRempliCeMois = true))
    }

    @Test
    fun versementArrondiALUniteSuperieure() {
        // 600 € sur 4 mois = 150 € pile.
        assertEquals(15_000, versementConseille(cible = 60_000, solde = 0, mois = 4))
        // 1 000 € sur 3 mois = 333,33 € → 334 €.
        assertEquals(33_400, versementConseille(cible = 100_000, solde = 0, mois = 3))
        // Le solde déjà mis de côté réduit le versement.
        assertEquals(10_000, versementConseille(cible = 60_000, solde = 20_000, mois = 4))
    }

    @Test
    fun cibleAtteinteRienAVerser() {
        assertEquals(0, versementConseille(cible = 60_000, solde = 60_000, mois = 4))
        assertEquals(0, versementConseille(cible = 60_000, solde = 70_000, mois = 4))
    }

    @Test
    fun anneeSuivanteGardeLeJour() {
        assertEquals(LocalDate(2028, 3, 15).toEpochDays(), anneeSuivante(mi_mars))
        // Un 29 février devient un 28 février.
        assertEquals(LocalDate(2029, 2, 28).toEpochDays(), anneeSuivante(LocalDate(2028, 2, 29).toEpochDays()))
    }
}
