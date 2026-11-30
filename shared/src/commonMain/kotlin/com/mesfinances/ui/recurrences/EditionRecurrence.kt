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
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.Libelle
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
                title = { Text("Opération récurrente") },
                navigationIcon = {
                    IconButton(onClick = onTermine) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") }
                },
                actions = {
                    if (r != null) {
                        IconButton(onClick = { confirmerSuppression = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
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
                            Libelle(if (r.type == TypeFlux.REVENU) "Revenu" else "Dépense")
                            Text(f.libelle, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(if (r.active) "Active" else "En pause", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = r.active, onCheckedChange = vm::activer, modifier = Modifier.padding(start = 8.dp))
                    }
                    Text(
                        "Depuis le ${libelleDateCourte(r.depart)} · ${r.prochainRang} échéance(s) enregistrée(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (r.active) {
                        val prochaines = (0 until 3).map { f.echeance(r.depart, r.prochainRang + it) }
                        Text(
                            "Prochaines : " + prochaines.joinToString(", ") { libelleDateCourte(it) },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = e.montant,
                onValueChange = vm::montant,
                label = { Text("Montant") },
                suffix = { Text(devise.symbole) },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineSmall,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Catégorie", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                categories.filter { it.type == r.type }.forEach { c ->
                    FilterChip(
                        selected = e.categorieId == c.id,
                        onClick = { vm.categorie(c.id) },
                        label = { Text("${c.emoji} ${c.nom}") },
                    )
                }
            }

            OutlinedTextField(
                value = e.note,
                onValueChange = vm::note,
                label = { Text("Libellé (ex. Loyer, Netflix)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                "Les modifications s'appliquent aux prochaines échéances. Les opérations déjà enregistrées ne changent pas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            e.erreur?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(onClick = vm::enregistrer, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Enregistrer")
            }
        }
    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text("Supprimer cette récurrence ?") },
            text = { Text("Plus aucune échéance ne sera ajoutée. Les opérations déjà enregistrées sont conservées.") },
            confirmButton = {
                TextButton(onClick = { confirmerSuppression = false; vm.supprimer() }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text("Annuler") } },
        )
    }
}
