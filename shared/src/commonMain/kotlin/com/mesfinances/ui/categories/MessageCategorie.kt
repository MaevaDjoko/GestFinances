package com.mesfinances.ui.categories

import org.jetbrains.compose.resources.StringResource

/** Message à afficher en snackbar : [texte] attend le [nom] de la catégorie en paramètre. */
data class MessageCategorie(val texte: StringResource, val nom: String)
