package com.mesfinances.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.data.TypeFlux
import com.mesfinances.resources.Res
import com.mesfinances.resources.stats_titre
import com.mesfinances.resources.stats_vide_detail
import com.mesfinances.resources.stats_vide_titre
import com.mesfinances.resources.type_depenses
import com.mesfinances.resources.type_revenus
import com.mesfinances.ui.components.AnneauRepartition
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.EtatVide
import com.mesfinances.ui.components.SelecteurMois
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranStats(vm: StatsViewModel = koinViewModel()) {
    val e by vm.etat.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.stats_titre)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { marges ->
        LazyColumn(
            Modifier.fillMaxSize().padding(marges),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { SelecteurMois(e.mois, vm::moisPrecedent, vm::moisSuivant) }
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf(TypeFlux.DEPENSE to Res.string.type_depenses, TypeFlux.REVENU to Res.string.type_revenus).forEachIndexed { i, (t, libelle) ->
                        SegmentedButton(
                            selected = e.type == t,
                            onClick = { vm.type(t) },
                            shape = SegmentedButtonDefaults.itemShape(i, 2),
                        ) { Text(stringResource(libelle)) }
                    }
                }
            }
            item {
                if (e.totaux.isEmpty()) {
                    EtatVide(Icons.Outlined.BarChart, stringResource(Res.string.stats_vide_titre), stringResource(Res.string.stats_vide_detail))
                } else {
                    Carte {
                        AnneauRepartition(e.totaux, e.devise)
                    }
                }
            }
        }
    }
}
