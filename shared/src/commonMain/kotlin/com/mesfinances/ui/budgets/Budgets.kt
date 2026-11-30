package com.mesfinances.ui.budgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.domain.Devise
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.components.SelecteurMois
import com.mesfinances.ui.theme.LocalPalette
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranBudgets(vm: BudgetsViewModel = koinViewModel()) {
    val e by vm.etat.collectAsStateWithLifecycle()
    var edition by remember { mutableStateOf<LigneBudget?>(null) }
    val palette = LocalPalette.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budgets") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { marges ->
        LazyColumn(
            Modifier.fillMaxSize().padding(marges),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SelecteurMois(e.mois, vm::moisPrecedent, vm::moisSuivant) }
            if (e.totalPlafond > 0) {
                item {
                    Carte {
                        Column {
                            Libelle("Budget du mois")
                            Text(
                                "${e.devise.formater(e.totalDepenseBudgete)} / ${e.devise.formater(e.totalPlafond)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            val reste = e.totalPlafond - e.totalDepenseBudgete
                            Text(
                                if (reste >= 0) "Il reste ${e.devise.formater(reste)}" else "Dépassement de ${e.devise.formater(-reste)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (reste >= 0) MaterialTheme.colorScheme.onSurfaceVariant else palette.critique,
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    "Touchez une catégorie pour définir son plafond mensuel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(e.lignes, key = { it.categorie.id }) { l ->
                Carte(Modifier.clickable { edition = l }) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PastilleCategorie(l.categorie.emoji, l.categorie.couleur, 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(l.categorie.nom, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    if (l.plafond == null) "Pas de plafond · ${e.devise.formater(l.depense)} dépensés"
                                    else "${e.devise.formater(l.depense)} sur ${e.devise.formater(l.plafond)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (l.plafond != null) {
                                val statut = when {
                                    l.ratio > 1f -> "⛔ Dépassé"
                                    l.ratio >= 0.8f -> "⚠️ ${(l.ratio * 100).toInt()} %"
                                    else -> "${(l.ratio * 100).toInt()} %"
                                }
                                Text(statut, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (l.plafond != null) {
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { l.ratio.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = when {
                                    l.ratio > 1f -> palette.critique
                                    l.ratio >= 0.8f -> palette.alerte
                                    else -> palette.couleur(l.categorie.couleur)
                                },
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round,
                                gapSize = 0.dp,
                                drawStopIndicator = {},
                            )
                        }
                    }
                }
            }
        }
    }

    edition?.let { l ->
        var saisie by remember(l) { mutableStateOf(l.plafond?.let { Devise.versSaisie(it, e.devise) } ?: "") }
        AlertDialog(
            onDismissRequest = { edition = null },
            title = { Text("${l.categorie.emoji} ${l.categorie.nom}") },
            text = {
                OutlinedTextField(
                    value = saisie,
                    onValueChange = { v -> saisie = v.filter { it.isDigit() || it == ',' || it == '.' } },
                    label = { Text("Plafond mensuel") },
                    suffix = { Text(e.devise.symbole) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.definir(l.categorie.id, saisie); edition = null }) { Text("Enregistrer") }
            },
            dismissButton = {
                if (l.plafond != null) {
                    TextButton(onClick = { vm.definir(l.categorie.id, ""); edition = null }) { Text("Retirer") }
                } else {
                    TextButton(onClick = { edition = null }) { Text("Annuler") }
                }
            },
        )
    }
}
