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
import androidx.compose.material3.FilterChip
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
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.ICONES_CATEGORIES
import com.mesfinances.domain.Icone
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.categorie_couleur
import com.mesfinances.resources.categorie_enveloppe
import com.mesfinances.resources.categorie_enveloppe_aide
import com.mesfinances.resources.categorie_modifier
import com.mesfinances.resources.categorie_nom
import com.mesfinances.resources.categorie_nom_existe
import com.mesfinances.resources.categorie_nouvelle_depense
import com.mesfinances.resources.categorie_nouvelle_revenu
import com.mesfinances.resources.champ_icone
import com.mesfinances.resources.couleur_gris
import com.mesfinances.resources.noms_couleurs
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.libelle
import com.mesfinances.ui.theme.LocalPalette
import com.mesfinances.ui.vecteur
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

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
    val nomsCouleurs = stringArrayResource(Res.array.noms_couleurs)
    val gris = stringResource(Res.string.couleur_gris)
    var nom by remember { mutableStateOf(categorie?.nom ?: "") }
    var icone by remember { mutableStateOf(categorie?.let { Icone.depuis(it.icone) } ?: ICONES_CATEGORIES.first()) }
    var couleur by remember { mutableStateOf(categorie?.couleur ?: 0) }
    // À la création, l'enveloppe suit l'icône tant que l'utilisateur ne l'a pas choisie lui-même.
    var enveloppeChoisie by remember { mutableStateOf(categorie?.let { Enveloppe.depuisCode(it.enveloppe) }) }
    val enveloppe = enveloppeChoisie ?: Enveloppe.parDefaut(icone)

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
                    categorie != null -> stringResource(Res.string.categorie_modifier)
                    type == TypeFlux.REVENU -> stringResource(Res.string.categorie_nouvelle_revenu)
                    else -> stringResource(Res.string.categorie_nouvelle_depense)
                }
            )
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PastilleCategorie(icone.name, couleur, 48.dp)
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = nom,
                        onValueChange = { nom = it.take(30) },
                        label = { Text(stringResource(Res.string.categorie_nom)) },
                        singleLine = true,
                        isError = doublon,
                        supportingText = if (doublon) {
                            { Text(stringResource(Res.string.categorie_nom_existe)) }
                        } else null,
                    )
                }

                Text(stringResource(Res.string.champ_icone), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ICONES_CATEGORIES.forEach { e ->
                        val choisi = e == icone
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(
                                    if (choisi) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { icone = e }
                                .semantics { selected = choisi },
                            contentAlignment = Alignment.Center,
                        ) { Icon(e.vecteur, contentDescription = null) }
                    }
                }

                if ((categorie?.type ?: type) == TypeFlux.DEPENSE) {
                    Text(stringResource(Res.string.categorie_enveloppe), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Enveloppe.entries.forEach { env ->
                            FilterChip(
                                selected = env == enveloppe,
                                onClick = { enveloppeChoisie = env },
                                label = { Text(stringResource(env.libelle)) },
                                leadingIcon = { Icon(env.vecteur, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            )
                        }
                    }
                    Text(
                        stringResource(Res.string.categorie_enveloppe_aide),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(stringResource(Res.string.categorie_couleur), style = MaterialTheme.typography.titleSmall)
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
                                    contentDescription = nomsCouleurs.getOrElse(i) { gris }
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
                            icone = icone.name,
                            couleur = couleur,
                            enveloppe = enveloppe.code,
                            type = categorie?.type ?: type,
                        )
                    )
                },
            ) { Text(stringResource(Res.string.action_enregistrer)) }
        },
        dismissButton = { TextButton(onClick = onAnnuler) { Text(stringResource(Res.string.action_annuler)) } },
        modifier = Modifier.fillMaxWidth(),
    )
}
