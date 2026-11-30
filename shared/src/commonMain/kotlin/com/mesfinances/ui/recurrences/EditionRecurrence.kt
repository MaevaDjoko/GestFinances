package com.mesfinances.ui.recurrences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.mesfinances.domain.libelleDateCourte
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.action_supprimer
import com.mesfinances.resources.champ_categorie
import com.mesfinances.resources.champ_montant
import com.mesfinances.resources.recurrence_active
import com.mesfinances.resources.recurrence_aide_modification
import com.mesfinances.resources.recurrence_depuis
import com.mesfinances.resources.recurrence_en_pause
import com.mesfinances.resources.recurrence_libelle
import com.mesfinances.resources.recurrence_prochaines
import com.mesfinances.resources.recurrence_supprimer_detail
import com.mesfinances.resources.recurrence_supprimer_titre
import com.mesfinances.resources.recurrence_titre
import com.mesfinances.resources.type_depense
import com.mesfinances.resources.type_revenu
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.libelle
import com.mesfinances.ui.vecteurIcone
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EcranEditionRecurrence(id: Long, onTermine: () -> Unit, vm: EditionRecurrenceViewModel = koinViewModel()) {
    LaunchedEffect(id) { vm.charger(id) }
    val e by vm.etat.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val devise by vm.devise.collectAsStateWithLifecycle()
    var confirmerSuppression by remember { mutableStateOf(false) }

    LaunchedEffect(e.termine) { if (e.termine) onTermine() }

    val r = e.recurrence
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.recurrence_titre)) },
                navigationIcon = {
                    IconButton(onClick = onTermine) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour)) }
                },
                actions = {
                    if (r != null) {
                        IconButton(onClick = { confirmerSuppression = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(Res.string.action_supprimer))
                        }
                    }
                },
            )
        },
    ) { marges ->
        if (r == null) return@Scaffold
        val f = Frequence.depuisCode(r.frequence)
        Column(
            Modifier
                .fillMaxSize()
                .padding(marges)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Carte {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Libelle(stringResource(if (r.type == TypeFlux.REVENU) Res.string.type_revenu else Res.string.type_depense))
                            Text(stringResource(f.libelle), style = MaterialTheme.typography.titleMedium)
                        }
                        Text(stringResource(if (r.active) Res.string.recurrence_active else Res.string.recurrence_en_pause), style = MaterialTheme.typography.labelLarge)
                        Switch(checked = r.active, onCheckedChange = vm::activer, modifier = Modifier.padding(start = 8.dp))
                    }
                    Text(
                        pluralStringResource(Res.plurals.recurrence_depuis, r.prochainRang, libelleDateCourte(r.depart), r.prochainRang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (r.active) {
                        val prochaines = (0 until 3).map { f.echeance(r.depart, r.prochainRang + it) }
                        Text(
                            stringResource(Res.string.recurrence_prochaines, prochaines.joinToString(", ") { libelleDateCourte(it) }),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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
                categories.filter { it.type == r.type }.forEach { c ->
                    FilterChip(
                        selected = e.categorieId == c.id,
                        onClick = { vm.categorie(c.id) },
                        label = { Text(c.nom) },
                        leadingIcon = { Icon(vecteurIcone(c.icone), contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                }
            }

            OutlinedTextField(
                value = e.note,
                onValueChange = vm::note,
                label = { Text(stringResource(Res.string.recurrence_libelle)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                stringResource(Res.string.recurrence_aide_modification),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            e.erreur?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }

            Button(onClick = vm::enregistrer, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(stringResource(Res.string.action_enregistrer))
            }
        }
    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text(stringResource(Res.string.recurrence_supprimer_titre)) },
            text = { Text(stringResource(Res.string.recurrence_supprimer_detail)) },
            confirmButton = {
                TextButton(onClick = { confirmerSuppression = false; vm.supprimer() }) {
                    Text(stringResource(Res.string.action_supprimer), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text(stringResource(Res.string.action_annuler)) } },
        )
    }
}
