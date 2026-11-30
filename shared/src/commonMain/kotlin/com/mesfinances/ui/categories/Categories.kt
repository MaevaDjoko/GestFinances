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
import com.mesfinances.domain.Enveloppe
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_compris
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.action_supprimer
import com.mesfinances.resources.categories_budget_supprime
import com.mesfinances.resources.categories_non_utilisee
import com.mesfinances.resources.categories_nouvelle
import com.mesfinances.resources.categories_titre
import com.mesfinances.resources.categories_utilisations
import com.mesfinances.resources.categories_utilisee_detail
import com.mesfinances.resources.confirmer_suppression
import com.mesfinances.resources.supprimer_element
import com.mesfinances.resources.type_depenses
import com.mesfinances.resources.type_revenus
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.libelle
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private fun CategorieUtilisation.versEntite() = CategorieEntity(id, nom, icone, couleur, type, enveloppe)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranCategories(onRetour: () -> Unit, vm: CategoriesViewModel = koinViewModel()) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    var type by rememberSaveable { mutableStateOf(TypeFlux.DEPENSE) }
    var edition by remember { mutableStateOf<CategorieUtilisation?>(null) }
    var creation by remember { mutableStateOf(false) }
    var aSupprimer by remember { mutableStateOf<CategorieUtilisation?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.messages.collect { m -> snackbar.showSnackbar(getString(m.texte, m.nom)) } }

    val visibles = categories.filter { it.type == type }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.categories_titre)) },
                navigationIcon = {
                    IconButton(onClick = onRetour) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour)) }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creation = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.categories_nouvelle)) },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { marges ->
        LazyColumn(Modifier.fillMaxSize().padding(marges), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(16.dp)) {
                    listOf(TypeFlux.DEPENSE to Res.string.type_depenses, TypeFlux.REVENU to Res.string.type_revenus).forEachIndexed { i, (t, libelle) ->
                        SegmentedButton(
                            selected = type == t,
                            onClick = { type = t },
                            shape = SegmentedButtonDefaults.itemShape(i, 2),
                        ) { Text(stringResource(libelle)) }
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
                    PastilleCategorie(c.icone, c.couleur)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.nom, style = MaterialTheme.typography.bodyLarge)
                        val utilisations = when (c.utilisations) {
                            0 -> stringResource(Res.string.categories_non_utilisee)
                            else -> pluralStringResource(Res.plurals.categories_utilisations, c.utilisations, c.utilisations)
                        }
                        Text(
                            if (c.type == TypeFlux.DEPENSE) "${stringResource(Enveloppe.depuisCode(c.enveloppe).libelle)} · $utilisations"
                            else utilisations,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { aSupprimer = c }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(Res.string.supprimer_element, c.nom),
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
            title = { Text(stringResource(Res.string.confirmer_suppression, c.nom)) },
            text = {
                Text(
                    if (c.utilisations > 0)
                        stringResource(Res.string.categories_utilisee_detail, c.utilisations)
                    else stringResource(Res.string.categories_budget_supprime)
                )
            },
            confirmButton = {
                if (c.utilisations == 0) {
                    TextButton(onClick = { vm.supprimer(c); aSupprimer = null }) {
                        Text(stringResource(Res.string.action_supprimer), color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    TextButton(onClick = { aSupprimer = null }) { Text(stringResource(Res.string.action_compris)) }
                }
            },
            dismissButton = {
                if (c.utilisations == 0) TextButton(onClick = { aSupprimer = null }) { Text(stringResource(Res.string.action_annuler)) }
            },
        )
    }
}
