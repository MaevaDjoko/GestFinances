package com.mesfinances.ui.visionboard

import com.mesfinances.data.ObjectifEntity
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Horizon

data class EtatVisionBoard(
    val devise: Devise = Devise.EUR,
    val objectifs: List<ObjectifEntity> = emptyList(),
) {
    fun parHorizon(horizon: Horizon) = objectifs.filter { it.horizon == horizon.code }
}
