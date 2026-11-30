package com.mesfinances

import com.mesfinances.domain.Devise
import com.mesfinances.domain.Mois
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DeviseTest {
    private val e = " "

    @Test
    fun formateEuros() {
        assertEquals("1${e}234,56$e€", Devise.EUR.formater(123_456))
        assertEquals("0,05$e€", Devise.EUR.formater(5))
        assertEquals("−12,00$e€", Devise.EUR.formater(-1_200))
        assertEquals("+3,50$e€", Devise.EUR.formater(350, signe = true))
    }

    @Test
    fun formateFrancsCfaSansDecimales() {
        assertEquals("12${e}500${e}FCFA", Devise.XAF.formater(1_250_000))
        assertEquals("1${e}000${e}000${e}FCFA", Devise.XOF.formater(100_000_000))
    }

    @Test
    fun litLesSaisies() {
        assertEquals(1_250L, Devise.lireMontant("12,5"))
        assertEquals(100_000L, Devise.lireMontant("1 000"))
        assertEquals(999L, Devise.lireMontant("9.99"))
        assertNull(Devise.lireMontant("abc"))
        assertNull(Devise.lireMontant("0"))
        assertNull(Devise.lireMontant("-4"))
    }

    @Test
    fun allerRetourSaisie() {
        assertEquals("12,50", Devise.versSaisie(1_250, Devise.EUR))
        assertEquals("12", Devise.versSaisie(1_200, Devise.EUR))
        assertEquals("12500", Devise.versSaisie(1_250_000, Devise.XAF))
    }

    @Test
    fun bornesDuMois() {
        val fevrier = Mois(2028, 2) // année bissextile
        assertEquals(28, (fevrier.dernierJour - fevrier.premierJour).toInt())
        assertEquals(Mois(2027, 1), Mois(2026, 12).suivant())
        assertEquals(Mois(2025, 12), Mois(2026, 1).precedent())
        assertEquals("Novembre 2026", Mois(2026, 11).libelle)
    }
}
