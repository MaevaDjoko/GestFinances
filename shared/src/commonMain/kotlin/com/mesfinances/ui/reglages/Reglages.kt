package com.mesfinances.ui.reglages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.domain.Devise
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.categories_titre
import com.mesfinances.resources.methode_titre
import com.mesfinances.resources.recurrences_titre
import com.mesfinances.resources.reglages_categories_detail
import com.mesfinances.resources.reglages_devise
import com.mesfinances.resources.reglages_devise_aide
import com.mesfinances.resources.reglages_donnees_locales
import com.mesfinances.resources.reglages_methode_detail
import com.mesfinances.resources.reglages_recurrences_detail
import com.mesfinances.resources.reglages_titre
import com.mesfinances.resources.reglages_vision_board_detail
import com.mesfinances.resources.visionboard_titre
import com.mesfinances.ui.libelle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranReglages(
    onRetour: () -> Unit,
    onVisionBoard: () -> Unit,
    onMethodeEpargne: () -> Unit,
    onCategories: () -> Unit,
    onRecurrences: () -> Unit,
    vm: ReglagesViewModel = koinViewModel(),
) {
    val devise by vm.devise.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.reglages_titre)) },
                navigationIcon = {
                    IconButton(onClick = onRetour) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour)) }
                },
            )
        },
    ) { marges ->
        Column(Modifier.fillMaxSize().padding(marges).verticalScroll(rememberScrollState())) {
            EntreeMenu(Icons.Filled.Flag, stringResource(Res.string.visionboard_titre), stringResource(Res.string.reglages_vision_board_detail), onVisionBoard)
            EntreeMenu(Icons.Filled.Savings, stringResource(Res.string.methode_titre), stringResource(Res.string.reglages_methode_detail), onMethodeEpargne)
            EntreeMenu(Icons.Filled.Sell, stringResource(Res.string.categories_titre), stringResource(Res.string.reglages_categories_detail), onCategories)
            EntreeMenu(Icons.Filled.Repeat, stringResource(Res.string.recurrences_titre), stringResource(Res.string.reglages_recurrences_detail), onRecurrences)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(
                stringResource(Res.string.reglages_devise),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
            )
            Devise.entries.forEach { d ->
                Row(
                    Modifier.fillMaxWidth().clickable { vm.choisir(d) }.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = d == devise, onClick = { vm.choisir(d) })
                    Column {
                        Text(stringResource(d.libelle), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${d.code} · ${d.formater(123_456)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                stringResource(Res.string.reglages_devise_aide),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
            Text(
                stringResource(Res.string.reglages_donnees_locales),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun EntreeMenu(icone: ImageVector, titre: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(titre, style = MaterialTheme.typography.bodyLarge)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}
