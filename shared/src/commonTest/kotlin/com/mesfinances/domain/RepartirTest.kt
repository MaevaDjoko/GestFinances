package com.mesfinances.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class RepartirTest {

    @Test
    fun auProrataDesDepensesPassees() {
        // 1 500 € à répartir ; dépenses passées 600 / 300 / 100 € → 60 % / 30 % / 10 %.
        val plan = repartirEnveloppe(150_000, mapOf(1L to 60_000L, 2L to 30_000L, 3L to 10_000L))
        assertEquals(mapOf(1L to 90_000L, 2L to 45_000L, 3L to 15_000L), plan)
    }

    @Test
    fun partsEgalesSansHistorique() {
        assertEquals(mapOf(1L to 30_000L, 2L to 30_000L), repartirEnveloppe(60_000, mapOf(1L to 0L, 2L to 0L)))
    }

    @Test
    fun montantsEntiersEtTotalExact() {
        // 1 000 € en trois parts égales : 334 + 333 + 333, sans centimes et sans rien perdre.
        val plan = repartirEnveloppe(100_000, mapOf(1L to 0L, 2L to 0L, 3L to 0L))
        assertEquals(100_000, plan.values.sum())
        plan.values.forEach { assertEquals(0, it % 100) }
        assertEquals(listOf(33_300L, 33_300L, 33_400L), plan.values.sorted())
    }

    @Test
    fun categorieSansDepenseRecoitZeroSiLesAutresOntUnHistorique() {
        val plan = repartirEnveloppe(50_000, mapOf(1L to 20_000L, 2L to 0L))
        assertEquals(mapOf(1L to 50_000L, 2L to 0L), plan)
    }

    @Test
    fun rienARepartir() {
        assertEquals(emptyMap(), repartirEnveloppe(50_000, emptyMap()))
        assertEquals(mapOf(1L to 0L), repartirEnveloppe(0, mapOf(1L to 10_000L)))
    }
}
