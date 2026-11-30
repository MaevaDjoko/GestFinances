package com.mesfinances.ui.visionboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mesfinances.data.ObjectifEntity
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Horizon
import com.mesfinances.domain.ICONES_OBJECTIFS
import com.mesfinances.domain.Icone
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.champ_icone
import com.mesfinances.resources.objectif_echeance
import com.mesfinances.resources.objectif_modifier
import com.mesfinances.resources.objectif_montant
import com.mesfinances.resources.objectif_montant_invalide
import com.mesfinances.resources.objectif_nouveau
import com.mesfinances.resources.objectif_titre
import com.mesfinances.ui.duree
import com.mesfinances.ui.exemple
import com.mesfinances.ui.icone
import com.mesfinances.ui.libelle
import com.mesfinances.ui.vecteur
import org.jetbrains.compose.resources.stringResource

/**
 * Création ou modification d'un objectif.
 * [objectif] null = création, rangée par défaut dans [horizonInitial].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogueObjectif(
    objectif: ObjectifEntity?,
    horizonInitial: Horizon,
    devise: Devise,
    onValider: (ObjectifEntity) -> Unit,
    onAnnuler: () -> Unit,
) {
    var titre by remember { mutableStateOf(objectif?.titre ?: "") }
    var icone by remember { mutableStateOf(objectif?.let { Icone.depuis(it.icone) } ?: horizonInitial.icone) }
    var horizon by remember { mutableStateOf(horizonInitial) }
    var montant by remember { mutableStateOf(objectif?.montantCible?.let { Devise.versSaisie(it, devise) } ?: "") }

    val centimes = Devise.lireMontant(montant)
    val montantInvalide = montant.isNotBlank() && centimes == null
    val valide = titre.isNotBlank() && !montantInvalide

    AlertDialog(
        onDismissRequest = onAnnuler,
        title = { Text(stringResource(if (objectif == null) Res.string.objectif_nouveau else Res.string.objectif_modifier)) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = titre,
                    onValueChange = { titre = it.take(60) },
                    label = { Text(stringResource(Res.string.objectif_titre)) },
                    placeholder = { Text(stringResource(horizon.exemple)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(stringResource(Res.string.objectif_echeance), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Horizon.entries.forEach { h ->
                        FilterChip(
                            selected = h == horizon,
                            onClick = { horizon = h },
                            label = {
                                Column(Modifier.semantics { selected = h == horizon }) {
                                    Text(stringResource(h.libelle))
                                    Text(stringResource(h.duree), style = MaterialTheme.typography.labelSmall)
                                }
                            },
                        )
                    }
                }

                OutlinedTextField(
                    value = montant,
                    onValueChange = { v -> montant = v.filter { c -> c.isDigit() || c == ',' || c == '.' || c == ' ' } },
                    label = { Text(stringResource(Res.string.objectif_montant)) },
                    suffix = { Text(devise.symbole) },
                    singleLine = true,
                    isError = montantInvalide,
                    supportingText = if (montantInvalide) {
                        { Text(stringResource(Res.string.objectif_montant_invalide)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(stringResource(Res.string.champ_icone), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ICONES_OBJECTIFS.forEach { e ->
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
            }
        },
        confirmButton = {
            TextButton(
                enabled = valide,
                onClick = {
                    onValider(
                        ObjectifEntity(
                            id = objectif?.id ?: 0,
                            titre = titre.trim(),
                            icone = icone.name,
                            horizon = horizon.code,
                            montantCible = centimes,
                        )
                    )
                },
            ) { Text(stringResource(Res.string.action_enregistrer)) }
        },
        dismissButton = { TextButton(onClick = onAnnuler) { Text(stringResource(Res.string.action_annuler)) } },
        modifier = Modifier.fillMaxWidth(),
    )
}
