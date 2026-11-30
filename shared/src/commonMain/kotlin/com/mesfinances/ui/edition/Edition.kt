package com.mesfinances.ui.edition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Frequence
import com.mesfinances.domain.aujourdhui
import com.mesfinances.domain.libelleDateCourte
import com.mesfinances.ui.categories.DialogueCategorie
import com.mesfinances.ui.components.Carte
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
                            !e.nouvelle -> "Modifier l'opération"
                            e.frequence != null -> "Nouvelle récurrence"
                            else -> "Nouvelle opération"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onTermine) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") }
                },
                actions = {
                    if (!e.nouvelle) {
                        IconButton(onClick = { confirmerSuppression = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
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
                        Text("🔁 Générée par une opération récurrente", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Les changements faits ici ne concernent que cette échéance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { onOuvrirRecurrence(rid) }) { Text("Gérer la récurrence") }
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(TypeFlux.DEPENSE to "Dépense", TypeFlux.REVENU to "Revenu").forEachIndexed { i, (t, libelle) ->
                    SegmentedButton(
                        selected = e.type == t,
                        onClick = { vm.type(t) },
                        shape = SegmentedButtonDefaults.itemShape(i, 2),
                    ) { Text(libelle) }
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
                categories.filter { it.type == e.type }.forEach { c ->
                    FilterChip(
                        selected = e.categorieId == c.id,
                        onClick = { vm.categorie(c.id) },
                        label = { Text("${c.emoji} ${c.nom}") },
                    )
                }
                AssistChip(
                    onClick = { nouvelleCategorie = true },
                    label = { Text("Nouvelle") },
                    leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                )
            }

            OutlinedButton(onClick = { choixDate = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.DateRange, contentDescription = null)
                Text(
                    if (e.frequence != null) "  Première échéance : ${libelleDateCourte(e.jour)}"
                    else "  ${libelleDateCourte(e.jour)}"
                )
            }

            if (e.nouvelle) {
                Text("Répéter", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(selected = e.frequence == null, onClick = { vm.frequence(null) }, label = { Text("Une seule fois") })
                    Frequence.entries.forEach { f ->
                        FilterChip(selected = e.frequence == f, onClick = { vm.frequence(f) }, label = { Text(f.libelle) })
                    }
                }
                e.frequence?.let { f ->
                    Text(
                        if (e.jour <= ajd)
                            "Les échéances jusqu'à aujourd'hui seront ajoutées tout de suite, puis automatiquement ${f.libelle.lowercase()}."
                        else
                            "Rien n'est ajouté avant le ${libelleDateCourte(e.jour)}, puis l'opération reviendra ${f.libelle.lowercase()}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = e.note,
                onValueChange = vm::note,
                label = { Text(if (e.frequence != null) "Libellé (ex. Loyer, Salaire)" else "Note (facultatif)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            e.erreur?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.height(4.dp))
            Button(onClick = vm::enregistrer, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(if (e.nouvelle && e.frequence != null) "Créer la récurrence" else "Enregistrer")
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
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { choixDate = false }) { Text("Annuler") } },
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
            title = { Text("Supprimer cette opération ?") },
            text = {
                Text(
                    if (e.recurrenceId != null) "Seule cette échéance sera supprimée ; la récurrence continue."
                    else "Cette action est définitive."
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmerSuppression = false; vm.supprimer() }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text("Annuler") } },
        )
    }
}
