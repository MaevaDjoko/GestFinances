package com.mesfinances.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.operations_ajouter
import com.mesfinances.resources.operations_titre
import com.mesfinances.resources.operations_vide_detail
import com.mesfinances.resources.operations_vide_titre
import com.mesfinances.ui.components.EtatVide
import com.mesfinances.ui.components.LigneTransaction
import com.mesfinances.ui.components.SelecteurMois
import com.mesfinances.ui.libelleJour
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranTransactions(
    onRetour: () -> Unit,
    onAjouter: () -> Unit,
    onOuvrir: (Long) -> Unit,
    vm: TransactionsViewModel = koinViewModel(),
) {
    val e by vm.etat.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.operations_titre)) },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAjouter) { Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.operations_ajouter)) }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { marges ->
        LazyColumn(Modifier.fillMaxSize().padding(marges), contentPadding = PaddingValues(bottom = 88.dp)) {
            item { SelecteurMois(e.mois, vm::moisPrecedent, vm::moisSuivant) }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Filtre.entries.forEach { f ->
                        FilterChip(selected = e.filtre == f, onClick = { vm.filtrer(f) }, label = { Text(stringResource(f.libelle)) })
                    }
                }
            }
            if (e.groupes.isEmpty()) {
                item { EtatVide(Icons.Outlined.Receipt, stringResource(Res.string.operations_vide_titre), stringResource(Res.string.operations_vide_detail)) }
            }
            e.groupes.forEach { g ->
                item(key = "j${g.jour}") {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(libelleJour(g.jour), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.weight(1f))
                        Text(e.devise.formater(g.solde, signe = true), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(g.operations, key = { it.id }) { t -> LigneTransaction(t, e.devise) { onOuvrir(t.id) } }
            }
        }
    }
}
