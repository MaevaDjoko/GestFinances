package com.mesfinances.ui.portemonnaie

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.domain.ICONES_CATEGORIES
import com.mesfinances.domain.libelleDateCourte
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.action_ok
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.action_supprimer
import com.mesfinances.resources.champ_categorie
import com.mesfinances.resources.champ_icone
import com.mesfinances.resources.pm_annuel
import com.mesfinances.resources.pm_annuel_aide
import com.mesfinances.resources.pm_categorie_aide
import com.mesfinances.resources.pm_date
import com.mesfinances.resources.pm_edition_modifier
import com.mesfinances.resources.pm_edition_nouveau
import com.mesfinances.resources.pm_montant_cible
import com.mesfinances.resources.pm_nom
import com.mesfinances.resources.pm_objectif_lie
import com.mesfinances.resources.pm_supprimer_detail
import com.mesfinances.resources.pm_supprimer_titre
import com.mesfinances.ui.components.TexteAvecIcone
import com.mesfinances.ui.vecteur
import com.mesfinances.ui.vecteurIcone
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val MS_PAR_JOUR = 86_400_000L

/** Création ou modification d'un porte-monnaie ([id] = -1 : nouveau ; [objectifId] ≥ 0 : pour un objectif du vision board). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EcranEditionPorteMonnaie(
    id: Long,
    objectifId: Long,
    onTermine: () -> Unit,
    vm: EditionPorteMonnaieViewModel = koinViewModel(),
) {
    LaunchedEffect(id, objectifId) { vm.charger(id, objectifId) }
    val e by vm.etat.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val devise by vm.devise.collectAsStateWithLifecycle()
    var choixDate by remember { mutableStateOf(false) }
    var confirmerSuppression by remember { mutableStateOf(false) }

    LaunchedEffect(e.termine) { if (e.termine) onTermine() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (e.nouveau) Res.string.pm_edition_nouveau else Res.string.pm_edition_modifier)) },
                navigationIcon = {
                    IconButton(onClick = onTermine) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour))
                    }
                },
                actions = {
                    if (!e.nouveau) {
                        IconButton(onClick = { confirmerSuppression = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(Res.string.action_supprimer))
                        }
                    }
                },
            )
        },
    ) { marges ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(marges)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            e.objectifTitre?.let { titre ->
                TexteAvecIcone(Icons.Filled.Flag, stringResource(Res.string.pm_objectif_lie, titre))
            }
            if (!e.lieAUnObjectif) {
                OutlinedTextField(
                    value = e.nom,
                    onValueChange = vm::nom,
                    label = { Text(stringResource(Res.string.pm_nom)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (e.objectifMontant == null) {
                OutlinedTextField(
                    value = e.cible,
                    onValueChange = vm::cible,
                    label = { Text(stringResource(Res.string.pm_montant_cible)) },
                    suffix = { Text(devise.symbole) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OutlinedButton(onClick = { choixDate = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.DateRange, contentDescription = null)
                Text(stringResource(Res.string.pm_date, libelleDateCourte(e.echeance)), Modifier.padding(start = 8.dp))
            }
            if (!e.lieAUnObjectif) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(Res.string.pm_annuel), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(Res.string.pm_annuel_aide),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = e.annuel, onCheckedChange = vm::annuel)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(Res.string.champ_categorie), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.forEach { c ->
                        FilterChip(
                            selected = e.categorieId == c.id,
                            onClick = { vm.categorie(c.id) },
                            label = { Text(c.nom) },
                            leadingIcon = { Icon(vecteurIcone(c.icone), contentDescription = null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                }
                Text(
                    stringResource(Res.string.pm_categorie_aide),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (!e.lieAUnObjectif) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(Res.string.champ_icone), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ICONES_CATEGORIES.forEach { i ->
                            val choisi = i == e.icone
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .background(
                                        if (choisi) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable { vm.icone(i) }
                                    .semantics { selected = choisi },
                                contentAlignment = Alignment.Center,
                            ) { Icon(i.vecteur, contentDescription = null) }
                        }
                    }
                }
            }

            e.erreur?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
            Button(onClick = vm::enregistrer, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.action_enregistrer))
            }
        }
    }

    if (choixDate) {
        val etatDate = rememberDatePickerState(initialSelectedDateMillis = e.echeance * MS_PAR_JOUR)
        DatePickerDialog(
            onDismissRequest = { choixDate = false },
            confirmButton = {
                TextButton(onClick = {
                    etatDate.selectedDateMillis?.let { vm.echeance(it / MS_PAR_JOUR) }
                    choixDate = false
                }) { Text(stringResource(Res.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { choixDate = false }) { Text(stringResource(Res.string.action_annuler)) } },
        ) { DatePicker(state = etatDate) }
    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text(stringResource(Res.string.pm_supprimer_titre)) },
            text = { Text(stringResource(Res.string.pm_supprimer_detail)) },
            confirmButton = {
                TextButton(onClick = { confirmerSuppression = false; vm.supprimer() }) {
                    Text(stringResource(Res.string.action_supprimer), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text(stringResource(Res.string.action_annuler)) } },
        )
    }
}
