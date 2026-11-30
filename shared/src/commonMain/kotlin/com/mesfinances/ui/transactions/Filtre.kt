package com.mesfinances.ui.transactions

import com.mesfinances.resources.Res
import com.mesfinances.resources.filtre_tout
import com.mesfinances.resources.type_depenses
import com.mesfinances.resources.type_revenus
import org.jetbrains.compose.resources.StringResource

enum class Filtre(val libelle: StringResource) {
    TOUT(Res.string.filtre_tout),
    DEPENSES(Res.string.type_depenses),
    REVENUS(Res.string.type_revenus),
}
