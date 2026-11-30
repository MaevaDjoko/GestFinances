package com.mesfinances.ui.edition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Frequence
import com.mesfinances.domain.aujourdhui
import com.mesfinances.domain.libelleDateCourte
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_definitive
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.action_nouvelle
import com.mesfinances.resources.action_ok
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.action_supprimer
import com.mesfinances.resources.champ_categorie
import com.mesfinances.resources.champ_montant
import com.mesfinances.resources.edition_aide_future
import com.mesfinances.resources.edition_aide_rattrapage
import com.mesfinances.resources.edition_creer_recurrence
import com.mesfinances.resources.edition_generee_detail
import com.mesfinances.resources.edition_generee_titre
import com.mesfinances.resources.edition_gerer_recurrence
import com.mesfinances.resources.edition_libelle_recurrence
import com.mesfinances.resources.edition_modifier
import com.mesfinances.resources.edition_note
import com.mesfinances.resources.edition_nouvelle_operation
import com.mesfinances.resources.edition_nouvelle_recurrence
import com.mesfinances.resources.edition_premiere_echeance
import com.mesfinances.resources.edition_repeter
import com.mesfinances.resources.edition_supprimer_echeance
import com.mesfinances.resources.edition_supprimer_titre
import com.mesfinances.resources.edition_une_seule_fois
import com.mesfinances.resources.type_depense
import com.mesfinances.resources.type_revenu
import com.mesfinances.ui.categories.DialogueCategorie
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.libelle
import com.mesfinances.ui.vecteurIcone
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val MS_PAR_JOUR = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EcranEdition(
    id: Long,
    typeInitial: Int,
    recurrente: Boolean,
    onTermine: () -> Unit,
    onOuvrirRecurrence: (Long) -> Unit,
    vm: EditionViewModel = koinViewModel(),
) {
    LaunchedEffect(id) { vm.charger(id, typeInitial, recurrente) }
    val e by vm.etat.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val devise by vm.devise.collectAsStateWithLifecycle()
    var choixDate by remember { mutableStateOf(false) }
    var confirmerSuppression by remember { mutableStateOf(false) }
    var nouvelleCategorie by remember { mutableStateOf(false) }

    LaunchedEffect(e.termine) { if (e.termine) onTermine() }

    val ajd = aujourdhui().toEpochDays()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            !e.nouvelle -> stringResource(Res.string.edition_modifier)
                            e.frequence != null -> stringResource(Res.string.edition_nouvelle_recurrence)
                            else -> stringResource(Res.string.edition_nouvelle_operation)
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onTermine) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour)) }
                },
                actions = {
                    if (!e.nouvelle) {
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
            e.recurrenceId?.let { rid ->
                Carte {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                stringResource(Res.string.edition_generee_titre),
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                        Text(
                            stringResource(Res.string.edition_generee_detail),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { onOuvrirRecurrence(rid) }) { Text(stringResource(Res.string.edition_gerer_recurrence)) }
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(TypeFlux.DEPENSE to Res.string.type_depense, TypeFlux.REVENU to Res.string.type_revenu).forEachIndexed { i, (t, libelle) ->
                    SegmentedButton(
                        selected = e.type == t,
                        onClick = { vm.type(t) },
                        shape = SegmentedButtonDefaults.itemShape(i, 2),
                    ) { Text(stringResource(libelle)) }
                }
            }

            OutlinedTextField(
                value = e.montant,
                onValueChange = vm::montant,
                label = { Text(stringResource(Res.string.champ_montant)) },
                suffix = { Text(devise.symbole) },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineSmall,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(stringResource(Res.string.champ_categorie), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                categories.filter { it.type == e.type }.forEach { c ->
                    FilterChip(
                        selected = e.categorieId == c.id,
                        onClick = { vm.categorie(c.id) },
                        label = { Text(c.nom) },
                        leadingIcon = { Icon(vecteurIcone(c.icone), contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                }
                AssistChip(
                    onClick = { nouvelleCategorie = true },
                    label = { Text(stringResource(Res.string.action_nouvelle)) },
                    leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                )
            }

            OutlinedButton(onClick = { choixDate = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.DateRange, contentDescription = null)
                Text(
                    if (e.frequence != null) stringResource(Res.string.edition_premiere_echeance, libelleDateCourte(e.jour))
                    else libelleDateCourte(e.jour),
                    Modifier.padding(start = 8.dp),
                )
            }

            if (e.nouvelle) {
                Text(stringResource(Res.string.edition_repeter), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(selected = e.frequence == null, onClick = { vm.frequence(null) }, label = { Text(stringResource(Res.string.edition_une_seule_fois)) })
                    Frequence.entries.forEach { f ->
                        FilterChip(selected = e.frequence == f, onClick = { vm.frequence(f) }, label = { Text(stringResource(f.libelle)) })
                    }
                }
                e.frequence?.let { f ->
                    Text(
                        if (e.jour <= ajd)
                            stringResource(Res.string.edition_aide_rattrapage, stringResource(f.libelle).lowercase())
                        else
                            stringResource(Res.string.edition_aide_future, libelleDateCourte(e.jour), stringResource(f.libelle).lowercase()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = e.note,
                onValueChange = vm::note,
                label = { Text(stringResource(if (e.frequence != null) Res.string.edition_libelle_recurrence else Res.string.edition_note)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            e.erreur?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.height(4.dp))
            Button(onClick = vm::enregistrer, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(stringResource(if (e.nouvelle && e.frequence != null) Res.string.edition_creer_recurrence else Res.string.action_enregistrer))
            }
        }
    }

    if (choixDate) {
        val etatDate = rememberDatePickerState(initialSelectedDateMillis = e.jour * MS_PAR_JOUR)
        DatePickerDialog(
            onDismissRequest = { choixDate = false },
            confirmButton = {
                TextButton(onClick = {
                    etatDate.selectedDateMillis?.let { vm.jour(it / MS_PAR_JOUR) }
                    choixDate = false
                }) { Text(stringResource(Res.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { choixDate = false }) { Text(stringResource(Res.string.action_annuler)) } },
        ) { DatePicker(state = etatDate) }
    }

    if (nouvelleCategorie) {
        DialogueCategorie(
            categorie = null,
            type = e.type,
            nomsExistants = categories.filter { it.type == e.type }.map { it.nom }.toSet(),
            onValider = { vm.creerCategorie(it); nouvelleCategorie = false },
            onAnnuler = { nouvelleCategorie = false },
        )
    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text(stringResource(Res.string.edition_supprimer_titre)) },
            text = {
                Text(
                    if (e.recurrenceId != null) stringResource(Res.string.edition_supprimer_echeance)
                    else stringResource(Res.string.action_definitive)
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmerSuppression = false; vm.supprimer() }) {
                    Text(stringResource(Res.string.action_supprimer), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text(stringResource(Res.string.action_annuler)) } },
        )
    }
}
