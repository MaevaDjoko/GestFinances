package com.mesfinances.ui.visionboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mesfinances.data.ObjectifEntity
import com.mesfinances.data.PorteMonnaieDetaille
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Horizon
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_plus_tard
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.action_supprimer
import com.mesfinances.resources.confirmer_suppression
import com.mesfinances.resources.supprimer_element
import com.mesfinances.resources.visionboard_ajouter
import com.mesfinances.resources.visionboard_bienvenue
import com.mesfinances.resources.visionboard_commencer
import com.mesfinances.resources.visionboard_creer_porte_monnaie
import com.mesfinances.resources.visionboard_exemple
import com.mesfinances.resources.visionboard_intro
import com.mesfinances.resources.visionboard_mis_de_cote
import com.mesfinances.resources.visionboard_montant_vise
import com.mesfinances.resources.visionboard_titre
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.duree
import com.mesfinances.ui.exemple
import com.mesfinances.ui.icone
import com.mesfinances.ui.libelle
import com.mesfinances.ui.vecteur
import com.mesfinances.ui.vecteurIcone
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Vision board : objectifs à court, moyen et long terme.
 * [premierLancement] = affiché à l'ouverture de l'appli, avec les boutons pour passer à la suite.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranVisionBoard(
    premierLancement: Boolean,
    onTermine: () -> Unit,
    /** Ouvre le porte-monnaie d'un objectif (création si besoin) ; null = indisponible (premier lancement). */
    onPorteMonnaie: ((objectifId: Long) -> Unit)? = null,
    vm: VisionBoardViewModel = koinViewModel(),
) {
    val e by vm.etat.collectAsStateWithLifecycle()
    var creation by remember { mutableStateOf<Horizon?>(null) }
    var edition by remember { mutableStateOf<ObjectifEntity?>(null) }
    var aSupprimer by remember { mutableStateOf<ObjectifEntity?>(null) }
    val terminer = { vm.terminer(); onTermine() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.visionboard_titre), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (!premierLancement) {
                        IconButton(onClick = onTermine) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            if (premierLancement) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = terminer) { Text(stringResource(Res.string.action_plus_tard)) }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = terminer, enabled = e.objectifs.isNotEmpty()) { Text(stringResource(Res.string.visionboard_commencer)) }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { marges ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(marges),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (premierLancement) {
                        Text(stringResource(Res.string.visionboard_bienvenue), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        stringResource(Res.string.visionboard_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Horizon.entries.forEach { h ->
                item(key = h.name) {
                    CarteHorizon(
                        horizon = h,
                        objectifs = e.parHorizon(h),
                        porteMonnaies = e.porteMonnaies,
                        devise = e.devise,
                        onAjouter = { creation = h },
                        onOuvrir = { edition = it },
                        onSupprimer = { aSupprimer = it },
                        onPorteMonnaie = onPorteMonnaie,
                    )
                }
            }
        }
    }

    creation?.let { h ->
        DialogueObjectif(
            objectif = null,
            horizonInitial = h,
            devise = e.devise,
            onValider = { vm.enregistrer(it); creation = null },
            onAnnuler = { creation = null },
        )
    }
    edition?.let { o ->
        DialogueObjectif(
            objectif = o,
            horizonInitial = Horizon.depuisCode(o.horizon),
            devise = e.devise,
            onValider = { vm.enregistrer(it); edition = null },
            onAnnuler = { edition = null },
        )
    }
    aSupprimer?.let { o ->
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text(stringResource(Res.string.confirmer_suppression, o.titre)) },
            confirmButton = {
                TextButton(onClick = { vm.supprimer(o.id); aSupprimer = null }) {
                    Text(stringResource(Res.string.action_supprimer), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { aSupprimer = null }) { Text(stringResource(Res.string.action_annuler)) } },
        )
    }
}

@Composable
private fun CarteHorizon(
    horizon: Horizon,
    objectifs: List<ObjectifEntity>,
    porteMonnaies: Map<Long, PorteMonnaieDetaille>,
    devise: Devise,
    onAjouter: () -> Unit,
    onOuvrir: (ObjectifEntity) -> Unit,
    onSupprimer: (ObjectifEntity) -> Unit,
    onPorteMonnaie: ((Long) -> Unit)?,
) {
    Carte {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(horizon.icone.vecteur, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(horizon.libelle), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(horizon.duree), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (objectifs.isEmpty()) {
                Text(
                    stringResource(Res.string.visionboard_exemple, stringResource(horizon.exemple).replaceFirstChar { it.lowercase() }),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            } else {
                objectifs.forEach { o ->
                    LigneObjectif(o, porteMonnaies[o.id], devise, { onOuvrir(o) }, { onSupprimer(o) }, onPorteMonnaie?.let { { it(o.id) } })
                }
            }
            TextButton(onClick = onAjouter) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(stringResource(Res.string.visionboard_ajouter), Modifier.padding(start = 4.dp))
            }
        }
    }
}

@Composable
private fun LigneObjectif(
    o: ObjectifEntity,
    porteMonnaie: PorteMonnaieDetaille?,
    devise: Devise,
    onClick: () -> Unit,
    onSupprimer: () -> Unit,
    onPorteMonnaie: (() -> Unit)?,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(vecteurIcone(o.icone), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(o.titre, style = MaterialTheme.typography.bodyLarge)
            o.montantCible?.let {
                Text(
                    stringResource(Res.string.visionboard_montant_vise, devise.formater(it)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (porteMonnaie != null) {
                val progression = if (porteMonnaie.cible <= 0) 1f else (porteMonnaie.solde.toFloat() / porteMonnaie.cible).coerceIn(0f, 1f)
                Column(Modifier.clickable(enabled = onPorteMonnaie != null) { onPorteMonnaie?.invoke() }.padding(vertical = 4.dp)) {
                    LinearProgressIndicator(
                        progress = { progression },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {},
                    )
                    Text(
                        stringResource(Res.string.visionboard_mis_de_cote, devise.formater(porteMonnaie.solde), devise.formater(porteMonnaie.cible)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (onPorteMonnaie != null) {
                TextButton(onClick = onPorteMonnaie, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(Res.string.visionboard_creer_porte_monnaie), Modifier.padding(start = 6.dp))
                }
            }
        }
        IconButton(onClick = onSupprimer) {
            Icon(Icons.Filled.Delete, contentDescription = stringResource(Res.string.supprimer_element, o.titre), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
