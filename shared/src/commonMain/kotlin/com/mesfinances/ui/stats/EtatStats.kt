package com.mesfinances.ui.stats

import com.mesfinances.data.TotalCategorie
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Mois

data class EtatStats(
    val mois: Mois = Mois.courant(),
    val type: Int = TypeFlux.DEPENSE,
    val devise: Devise = Devise.EUR,
    val totaux: List<TotalCategorie> = emptyList(),
)
