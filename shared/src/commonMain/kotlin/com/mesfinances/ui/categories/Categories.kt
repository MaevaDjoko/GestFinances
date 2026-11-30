package com.mesfinances.ui.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.data.CategorieEntity
import com.mesfinances.data.CategorieUtilisation
import com.mesfinances.data.TypeFlux
import com.mesfinances.ui.components.PastilleCategorie
import org.koin.compose.viewmodel.koinViewModel

private fun CategorieUtilisation.versEntite() = CategorieEntity(id, nom, emoji, couleur, type)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranCategories(onRetour: () -> Unit, vm: CategoriesViewModel = koinViewModel()) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    var type by rememberSaveable { mutableStateOf(TypeFlux.DEPENSE) }
    var edition by remember { mutableStateOf<CategorieUtilisation?>(null) }
    var creation by remember { mutableStateOf(false) }
    var aSupprimer by remember { mutableStateOf<CategorieUtilisation?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(it) } }

    val visibles = categories.filter { it.type == type }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catégories") },
                navigationIcon = {
                    IconButton(onClick = onRetour) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creation = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nouvelle catégorie") },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { marges ->
        LazyColumn(Modifier.fillMaxSize().padding(marges), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(16.dp)) {
                    listOf(TypeFlux.DEPENSE to "Dépenses", TypeFlux.REVENU to "Revenus").forEachIndexed { i, (t, libelle) ->
                        SegmentedButton(
                            selected = type == t,
                            onClick = { type = t },
                            shape = SegmentedButtonDefaults.itemShape(i, 2),
                        ) { Text(libelle) }
                    }
                }
            }
            items(visibles, key = { it.id }) { c ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { edition = c }
                        .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PastilleCategorie(c.emoji, c.couleur)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.nom, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            when (c.utilisations) {
                                0 -> "Non utilisée"
                                1 -> "1 utilisation"
                                else -> "${c.utilisations} utilisations"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { aSupprimer = c }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Supprimer ${c.nom}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    val noms = categories.filter { it.type == type }.map { it.nom }.toSet()
    if (creation) {
        DialogueCategorie(
            categorie = null,
            type = type,
            nomsExistants = noms,
            onValider = { vm.enregistrer(it); creation = false },
            onAnnuler = { creation = false },
        )
    }
    edition?.let { c ->
        DialogueCategorie(
            categorie = c.versEntite(),
            type = c.type,
            nomsExistants = noms,
            onValider = { vm.enregistrer(it); edition = null },
            onAnnuler = { edition = null },
        )
    }
    aSupprimer?.let { c ->
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer « ${c.nom} » ?") },
            text = {
                Text(
                    if (c.utilisations > 0)
                        "Cette catégorie est utilisée ${c.utilisations} fois (opérations ou récurrences). Réaffectez-les à une autre catégorie avant de la supprimer."
                    else "Son éventuel budget sera aussi supprimé."
                )
            },
            confirmButton = {
                if (c.utilisations == 0) {
                    TextButton(onClick = { vm.supprimer(c); aSupprimer = null }) {
                        Text("Supprimer", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    TextButton(onClick = { aSupprimer = null }) { Text("Compris") }
                }
            },
            dismissButton = {
                if (c.utilisations == 0) TextButton(onClick = { aSupprimer = null }) { Text("Annuler") }
            },
        )
    }
}
