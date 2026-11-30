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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.action_retirer
import com.mesfinances.resources.budgets_aide
import com.mesfinances.resources.budgets_consommation
import com.mesfinances.resources.budgets_depasse
import com.mesfinances.resources.budgets_depassement
import com.mesfinances.resources.budgets_depense_sur_plafond
import com.mesfinances.resources.budgets_du_mois
import com.mesfinances.resources.budgets_plafond_mensuel
import com.mesfinances.resources.budgets_pourcentage
import com.mesfinances.resources.budgets_reste
import com.mesfinances.resources.budgets_sans_plafond
import com.mesfinances.resources.budgets_titre
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.components.SelecteurMois
import com.mesfinances.ui.libelleMois
import com.mesfinances.ui.theme.LocalPalette
import com.mesfinances.ui.vecteurIcone
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranBudgets(onMethode: () -> Unit, vm: BudgetsViewModel = koinViewModel()) {
    val e by vm.etat.collectAsStateWithLifecycle()
    var edition by remember { mutableStateOf<LigneBudget?>(null) }
    val palette = LocalPalette.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.budgets_titre)) },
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
            item { CarteSuiviMethode(e.methode, e.repartition, e.devise, libelleMois(e.mois), onMethode) }
            if (e.totalPlafond > 0) {
                item {
                    Carte {
                        Column {
                            Libelle(stringResource(Res.string.budgets_du_mois))
                            Text(
                                stringResource(Res.string.budgets_consommation, e.devise.formater(e.totalDepenseBudgete), e.devise.formater(e.totalPlafond)),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            val reste = e.totalPlafond - e.totalDepenseBudgete
                            Text(
                                if (reste >= 0) stringResource(Res.string.budgets_reste, e.devise.formater(reste))
                                else stringResource(Res.string.budgets_depassement, e.devise.formater(-reste)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (reste >= 0) MaterialTheme.colorScheme.onSurfaceVariant else palette.critique,
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    stringResource(Res.string.budgets_aide),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(e.lignes, key = { it.categorie.id }) { l ->
                Carte(Modifier.clickable { edition = l }) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PastilleCategorie(l.categorie.icone, l.categorie.couleur, 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(l.categorie.nom, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    if (l.plafond == null) stringResource(Res.string.budgets_sans_plafond, e.devise.formater(l.depense))
                                    else stringResource(Res.string.budgets_depense_sur_plafond, e.devise.formater(l.depense), e.devise.formater(l.plafond)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (l.plafond != null) {
                                val alerte = when {
                                    l.ratio > 1f -> Icons.Filled.Block
                                    l.ratio >= 0.8f -> Icons.Filled.Warning
                                    else -> null
                                }
                                alerte?.let {
                                    Icon(
                                        it,
                                        contentDescription = null,
                                        tint = if (l.ratio > 1f) palette.critique else palette.alerte,
                                        modifier = Modifier.padding(end = 4.dp).size(18.dp),
                                    )
                                }
                                val statut = if (l.ratio > 1f) stringResource(Res.string.budgets_depasse)
                                else stringResource(Res.string.budgets_pourcentage, (l.ratio * 100).toInt())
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
            icon = { Icon(vecteurIcone(l.categorie.icone), contentDescription = null) },
            title = { Text(l.categorie.nom) },
            text = {
                OutlinedTextField(
                    value = saisie,
                    onValueChange = { v -> saisie = v.filter { it.isDigit() || it == ',' || it == '.' } },
                    label = { Text(stringResource(Res.string.budgets_plafond_mensuel)) },
                    suffix = { Text(e.devise.symbole) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.definir(l.categorie.id, saisie); edition = null }) { Text(stringResource(Res.string.action_enregistrer)) }
            },
            dismissButton = {
                if (l.plafond != null) {
                    TextButton(onClick = { vm.definir(l.categorie.id, ""); edition = null }) { Text(stringResource(Res.string.action_retirer)) }
                } else {
                    TextButton(onClick = { edition = null }) { Text(stringResource(Res.string.action_annuler)) }
                }
            },
        )
    }
}
