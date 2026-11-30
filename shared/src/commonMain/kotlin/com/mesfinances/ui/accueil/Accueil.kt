package com.mesfinances.ui.accueil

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.data.RecurrenceDetaillee
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Devise
import com.mesfinances.domain.aujourdhui
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.EtatVide
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.LigneTransaction
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.components.SelecteurMois
import com.mesfinances.ui.recurrences.prochaineEcheance
import com.mesfinances.ui.theme.LocalPalette
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranAccueil(
    onAjouter: (type: Int) -> Unit,
    onOuvrir: (Long) -> Unit,
    onReglages: () -> Unit,
    onVoirTout: () -> Unit,
    onRecurrences: () -> Unit,
    onOuvrirRecurrence: (Long) -> Unit,
    vm: AccueilViewModel = koinViewModel(),
) {
    val e by vm.etat.collectAsStateWithLifecycle()
    val palette = LocalPalette.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mes finances", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onReglages) { Icon(Icons.Filled.Settings, contentDescription = "Réglages") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { marges ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(marges),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                // Solde global
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Solde total", style = MaterialTheme.typography.labelLarge)
                        Text(
                            e.devise.formater(e.soldeTotal),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = { onAjouter(TypeFlux.DEPENSE) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Text(" Dépense")
                            }
                            FilledTonalButton(onClick = { onAjouter(TypeFlux.REVENU) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Text(" Revenu")
                            }
                        }
                    }
                }
            }
            item { SelecteurMois(e.mois, vm::moisPrecedent, vm::moisSuivant) }
            item {
                Carte {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Libelle("Revenus")
                                Text(e.devise.formater(e.revenus), style = MaterialTheme.typography.titleLarge, color = palette.revenu, fontWeight = FontWeight.SemiBold)
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Libelle("Dépenses")
                                Text(e.devise.formater(e.depenses), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        val bilan = e.revenus - e.depenses
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Libelle("Bilan du mois")
                            Spacer(Modifier.weight(1f))
                            Text(
                                e.devise.formater(bilan, signe = true),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (bilan >= 0) palette.revenu else palette.critique,
                            )
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("À venir", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = onRecurrences) { Text(if (e.aVenir.isEmpty()) "Ajouter" else "Gérer") }
                }
            }
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large,
                ) {
                    if (e.aVenir.isEmpty()) {
                        Text(
                            "🔁 Ajoutez votre loyer, votre salaire ou vos abonnements : ils seront enregistrés automatiquement à chaque échéance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        Column(Modifier.padding(vertical = 6.dp)) {
                            e.aVenir.forEach { r -> LigneAVenir(r, e.devise) { onOuvrirRecurrence(r.id) } }
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Dernières opérations", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    if (e.recentes.isNotEmpty()) TextButton(onClick = onVoirTout) { Text("Tout voir") }
                }
            }
            if (e.recentes.isEmpty()) {
                item {
                    EtatVide("🪙", "Aucune opération ce mois-ci", "Ajoutez une dépense ou un revenu pour commencer.")
                }
            } else {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Column(Modifier.padding(vertical = 6.dp)) {
                            e.recentes.forEach { t -> LigneTransaction(t, e.devise) { onOuvrir(t.id) } }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LigneAVenir(r: RecurrenceDetaillee, devise: Devise, onClick: () -> Unit) {
    val revenu = r.type == TypeFlux.REVENU
    val dans = (r.prochaineEcheance - aujourdhui().toEpochDays()).toInt()
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PastilleCategorie(r.categorieEmoji, r.categorieCouleur)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(r.note.ifBlank { r.categorieNom }, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(
                when {
                    dans <= 0 -> "Aujourd'hui"
                    dans == 1 -> "Demain"
                    else -> "Dans $dans jours"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            devise.formater(if (revenu) r.montant else -r.montant, signe = true),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (revenu) LocalPalette.current.revenu else MaterialTheme.colorScheme.onSurface,
        )
    }
}
