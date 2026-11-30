package com.mesfinances.ui.recurrences

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.data.RecurrenceDetaillee
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Frequence
import com.mesfinances.domain.libelleDateCourte
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_nouvelle
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.recurrence_en_pause
import com.mesfinances.resources.recurrences_charges_fixes
import com.mesfinances.resources.recurrences_prochaine
import com.mesfinances.resources.recurrences_revenus_fixes
import com.mesfinances.resources.recurrences_titre
import com.mesfinances.resources.recurrences_vide_detail
import com.mesfinances.resources.recurrences_vide_titre
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.EtatVide
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.libelle
import com.mesfinances.ui.theme.LocalPalette
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranRecurrences(
    onRetour: () -> Unit,
    onNouvelle: () -> Unit,
    onOuvrir: (Long) -> Unit,
    vm: RecurrencesViewModel = koinViewModel(),
) {
    val e by vm.etat.collectAsStateWithLifecycle()
    val palette = LocalPalette.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.recurrences_titre)) },
                navigationIcon = {
                    IconButton(onClick = onRetour) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour)) }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNouvelle,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.action_nouvelle)) },
            )
        },
    ) { marges ->
        LazyColumn(
            Modifier.fillMaxSize().padding(marges),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (e.liste.isEmpty()) {
                item {
                    EtatVide(
                        Icons.Filled.Repeat,
                        stringResource(Res.string.recurrences_vide_titre),
                        stringResource(Res.string.recurrences_vide_detail),
                    )
                }
            } else {
                item {
                    Carte {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Libelle(stringResource(Res.string.recurrences_revenus_fixes))
                                Text(
                                    e.devise.formater(e.revenusFixes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.revenu,
                                )
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Libelle(stringResource(Res.string.recurrences_charges_fixes))
                                Text(
                                    e.devise.formater(e.chargesFixes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
            items(e.liste, key = { it.id }) { r ->
                LigneRecurrence(r, e.devise, onClick = { onOuvrir(r.id) }, onActiver = { vm.activer(r.id, it) })
            }
        }
    }
}

@Composable
private fun LigneRecurrence(r: RecurrenceDetaillee, devise: Devise, onClick: () -> Unit, onActiver: (Boolean) -> Unit) {
    val palette = LocalPalette.current
    val revenu = r.type == TypeFlux.REVENU
    val f = Frequence.depuisCode(r.frequence)
    val attenue = MaterialTheme.colorScheme.onSurfaceVariant
    Carte(Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PastilleCategorie(r.categorieIcone, r.categorieCouleur)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    r.note.ifBlank { r.categorieNom },
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (r.active) MaterialTheme.colorScheme.onSurface else attenue,
                )
                Text(
                    devise.formater(if (revenu) r.montant else -r.montant, signe = true) + " · " + stringResource(f.libelle).lowercase(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (!r.active) attenue else if (revenu) palette.revenu else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    if (r.active) stringResource(Res.string.recurrences_prochaine, libelleDateCourte(r.prochaineEcheance))
                    else stringResource(Res.string.recurrence_en_pause),
                    style = MaterialTheme.typography.bodySmall,
                    color = attenue,
                )
            }
            Switch(checked = r.active, onCheckedChange = onActiver)
        }
    }
}
