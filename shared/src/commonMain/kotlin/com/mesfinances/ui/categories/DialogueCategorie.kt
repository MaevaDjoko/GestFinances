package com.mesfinances.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mesfinances.data.CategorieEntity
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.EMOJIS_SUGGERES
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.theme.LocalPalette

private val NOMS_COULEURS = listOf("Bleu", "Orange", "Turquoise", "Jaune", "Rose", "Vert", "Violet", "Rouge")

/**
 * Création ou modification d'une catégorie.
 * [categorie] null = création d'une catégorie du [type] donné.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogueCategorie(
    categorie: CategorieEntity?,
    type: Int,
    nomsExistants: Set<String>,
    onValider: (CategorieEntity) -> Unit,
    onAnnuler: () -> Unit,
) {
    val palette = LocalPalette.current
    var nom by remember { mutableStateOf(categorie?.nom ?: "") }
    var emoji by remember { mutableStateOf(categorie?.emoji ?: EMOJIS_SUGGERES.first()) }
    var couleur by remember { mutableStateOf(categorie?.couleur ?: 0) }

    val nomPropre = nom.trim()
    val doublon = nomPropre.isNotEmpty() &&
        nomsExistants.any { it.equals(nomPropre, ignoreCase = true) } &&
        !nomPropre.equals(categorie?.nom, ignoreCase = true)
    val valide = nomPropre.isNotEmpty() && !doublon

    AlertDialog(
        onDismissRequest = onAnnuler,
        title = {
            Text(
                when {
                    categorie != null -> "Modifier la catégorie"
                    type == TypeFlux.REVENU -> "Nouvelle catégorie de revenu"
                    else -> "Nouvelle catégorie de dépense"
                }
            )
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PastilleCategorie(emoji, couleur, 48.dp)
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = nom,
                        onValueChange = { nom = it.take(30) },
                        label = { Text("Nom") },
                        singleLine = true,
                        isError = doublon,
                        supportingText = if (doublon) {
                            { Text("Ce nom existe déjà") }
                        } else null,
                    )
                }

                Text("Icône", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    EMOJIS_SUGGERES.forEach { e ->
                        val choisi = e == emoji
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(
                                    if (choisi) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { emoji = e }
                                .semantics { selected = choisi },
                            contentAlignment = Alignment.Center,
                        ) { Text(e, style = MaterialTheme.typography.titleMedium) }
                    }
                }

                Text("Couleur", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    (palette.series.indices.toList() + -1).forEach { i ->
                        val choisi = i == couleur
                        Box(
                            Modifier
                                .size(36.dp)
                                .background(palette.couleur(i), CircleShape)
                                .then(
                                    if (choisi) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { couleur = i }
                                .semantics {
                                    contentDescription = NOMS_COULEURS.getOrElse(i) { "Gris" }
                                    selected = choisi
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (choisi) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valide,
                onClick = {
                    onValider(
                        CategorieEntity(
                            id = categorie?.id ?: 0,
                            nom = nomPropre,
                            emoji = emoji,
                            couleur = couleur,
                            type = categorie?.type ?: type,
                        )
                    )
                },
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onAnnuler) { Text("Annuler") } },
        modifier = Modifier.fillMaxWidth(),
    )
}
