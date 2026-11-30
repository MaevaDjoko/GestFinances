package com.mesfinances.domain

import com.mesfinances.data.moisCouverts
import kotlin.test.Test
import kotlin.test.assertEquals

class ConseilTest {
    private fun repartition(revenus: Long, fixes: Long, variables: Long = 0, loisirs: Long = 0) =
        Repartition(revenus = revenus, chargesFixes = fixes, chargesVariables = variables, loisirs = loisirs, mois = 3)

    @Test
    fun sansRevenusPasDeConseil() {
        assertEquals(Conseil.DONNEES_INSUFFISANTES, Conseil.pour(repartition(0, 50_000)))
    }

    @Test
    fun chargesJusqua50PourCentDonnent50_30_20() {
        assertEquals(Conseil.CINQUANTE_TRENTE_VINGT, Conseil.pour(repartition(300_000, 90_000, 30_000)))
        // Pile 50 % : encore atteignable.
        assertEquals(Conseil.CINQUANTE_TRENTE_VINGT, Conseil.pour(repartition(300_000, 100_000, 50_000)))
    }

    @Test
    fun chargesEntre50Et75PourCentDonnent75_10_15() {
        assertEquals(Conseil.SOIXANTE_QUINZE_DIX_QUINZE, Conseil.pour(repartition(300_000, 100_000, 50_001)))
        // Pile 75 % : encore tenable.
        assertEquals(Conseil.SOIXANTE_QUINZE_DIX_QUINZE, Conseil.pour(repartition(300_000, 150_000, 75_000)))
    }

    @Test
    fun chargesAuDessusDe75PourCentAucuneMethode() {
        val r = repartition(300_000, 150_000, 75_001)
        assertEquals(Conseil.CHARGES_TROP_ELEVEES, Conseil.pour(r))
        assertEquals(null, Conseil.pour(r).methode)
    }

    @Test
    fun lesLoisirsNeComptentPasDansLesCharges() {
        assertEquals(Conseil.CINQUANTE_TRENTE_VINGT, Conseil.pour(repartition(300_000, 150_000, loisirs = 120_000)))
    }

    @Test
    fun epargneEstCeQuiReste() {
        val r = repartition(300_000, 100_000, 50_000, loisirs = 60_000)
        assertEquals(90_000, r.epargne)
        assertEquals(30, r.part(r.epargne))
        assertEquals(30_000, r.parMois(r.epargne))
        // Dépenser plus que ses revenus donne une épargne négative.
        assertEquals(-10_000, repartition(100_000, 80_000, loisirs = 30_000).epargne)
    }

    @Test
    fun moisCouvertsCommenceALaPremiereOperation() {
        val aout = Mois(2026, 8)
        val octobre = Mois(2026, 10)
        assertEquals(0, moisCouverts(aout, octobre, null))
        assertEquals(3, moisCouverts(aout, octobre, Mois(2025, 1).premierJour))
        // Première opération mi-septembre : septembre et octobre seulement.
        assertEquals(2, moisCouverts(aout, octobre, Mois(2026, 9).premierJour + 14))
    }

    @Test
    fun enveloppeParDefautSelonIcone() {
        assertEquals(Enveloppe.CHARGES, Enveloppe.parDefaut(Icone.MAISON))
        assertEquals(Enveloppe.LOISIRS, Enveloppe.parDefaut(Icone.CINEMA))
        assertEquals(Enveloppe.EPARGNE, Enveloppe.parDefaut(Icone.EPARGNE))
    }
}
