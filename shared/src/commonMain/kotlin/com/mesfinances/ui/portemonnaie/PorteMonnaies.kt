package com.mesfinances.ui.portemonnaie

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import com.mesfinances.domain.Devise
import com.mesfinances.domain.libelleDateCourte
import com.mesfinances.resources.Res
import com.mesfinances.resources.pm_a_verser
import com.mesfinances.resources.pm_atteint
import com.mesfinances.resources.pm_echeance
import com.mesfinances.resources.pm_echeance_annuelle
import com.mesfinances.resources.pm_echeance_depassee
import com.mesfinances.resources.pm_echeance_depassee_incomplet
import com.mesfinances.resources.pm_mis_de_cote
import com.mesfinances.resources.pm_nouveau
import com.mesfinances.resources.pm_regler
import com.mesfinances.resources.pm_rempli_ce_mois
import com.mesfinances.resources.pm_remplir
import com.mesfinances.resources.pm_section_annuelles
import com.mesfinances.resources.pm_section_objectifs
import com.mesfinances.resources.pm_solde_cible
import com.mesfinances.resources.pm_titre
import com.mesfinances.resources.pm_tout_verse
import com.mesfinances.resources.pm_versement_conseille
import com.mesfinances.resources.pm_vide_detail
import com.mesfinances.resources.pm_vide_titre
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.EtatVide
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.theme.LocalPalette
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Porte-monnaie remplis chaque mois : dépenses annuelles et objectifs du vision board. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranPorteMonnaies(
    onNouveau: () -> Unit,
    onOuvrir: (Long) -> Unit,
    vm: PorteMonnaiesViewModel = koinViewModel(),
) {
    val e by vm.etat.collectAsStateWithLifecycle()
    var aRemplir by remember { mutableStateOf<LignePorteMonnaie?>(null) }
    var aRegler by remember { mutableStateOf<LignePorteMonnaie?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.pm_titre)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNouveau,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.pm_nouveau)) },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { marges ->
        LazyColumn(
            Modifier.fillMaxSize().padding(marges),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (e.lignes.isEmpty()) {
                item {
                    EtatVide(
                        Icons.Outlined.AccountBalanceWallet,
                        stringResource(Res.string.pm_vide_titre),
                        stringResource(Res.string.pm_vide_detail),
                    )
                }
                return@LazyColumn
            }
            item { CarteResume(e) }
            listOf(Res.string.pm_section_annuelles to e.annuelles, Res.string.pm_section_objectifs to e.objectifs)
                .filter { (_, lignes) -> lignes.isNotEmpty() }
                .forEach { (titre, lignes) ->
                    item(key = titre.key) {
                        Text(stringResource(titre), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
                    }
                    items(lignes, key = { it.porteMonnaie.id }) { l ->
                        CartePorteMonnaie(
                            l = l,
                            devise = e.devise,
                            onOuvrir = { onOuvrir(l.porteMonnaie.id) },
                            onRemplir = { aRemplir = l },
                            onRegler = { aRegler = l },
                        )
                    }
                }
        }
    }

    aRemplir?.let { l ->
        DialogueRemplir(l, e.devise, onValider = { if (vm.remplir(l.porteMonnaie, it)) aRemplir = null }, onAnnuler = { aRemplir = null })
    }
    aRegler?.let { l ->
        DialogueRegler(l, e.devise, onValider = { if (vm.regler(l.porteMonnaie, it)) aRegler = null }, onAnnuler = { aRegler = null })
    }
}

@Composable
private fun CarteResume(e: EtatPorteMonnaies) {
    Carte {
        Column {
            Libelle(stringResource(Res.string.pm_mis_de_cote))
            Text(e.devise.formater(e.misDeCote), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                if (e.aVerserCeMois > 0) stringResource(Res.string.pm_a_verser, e.devise.formater(e.aVerserCeMois))
                else stringResource(Res.string.pm_tout_verse),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CartePorteMonnaie(
    l: LignePorteMonnaie,
    devise: Devise,
    onOuvrir: () -> Unit,
    onRemplir: () -> Unit,
    onRegler: () -> Unit,
) {
    val p = l.porteMonnaie
    val palette = LocalPalette.current
    Carte(Modifier.clickable(onClick = onOuvrir)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PastilleCategorie(p.icone, p.couleur, 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.nom, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (p.annuel) stringResource(Res.string.pm_echeance_annuelle, libelleDateCourte(p.echeance))
                        else stringResource(Res.string.pm_echeance, libelleDateCourte(p.echeance)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    stringResource(Res.string.pm_solde_cible, devise.formater(p.solde), devise.formater(p.cible)),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { l.progression },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (l.cibleAtteinte) palette.revenu else palette.couleur(p.couleur),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(8.dp))
            // Où en est-on ce mois-ci ?
            val (icone, texte, couleur) = when {
                l.echeanceDepassee && l.cibleAtteinte -> Triple(Icons.Filled.Warning, stringResource(Res.string.pm_echeance_depassee), palette.alerte)
                l.echeanceDepassee -> Triple(
                    Icons.Filled.Warning,
                    stringResource(Res.string.pm_echeance_depassee_incomplet, devise.formater(p.cible - p.solde)),
                    palette.alerte,
                )
                l.cibleAtteinte -> Triple(Icons.Filled.CheckCircle, stringResource(Res.string.pm_atteint), palette.revenu)
                l.rempliCeMois -> Triple(Icons.Filled.CheckCircle, stringResource(Res.string.pm_rempli_ce_mois), palette.revenu)
                else -> Triple(null, stringResource(Res.string.pm_versement_conseille, devise.formater(l.versementConseille)), MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                icone?.let {
                    Icon(it, contentDescription = null, tint = couleur, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(texte, style = MaterialTheme.typography.bodySmall, color = couleur, modifier = Modifier.weight(1f))
                // On ne règle la dépense qu'une fois le montant prévu entièrement mis de côté.
                if (l.cibleAtteinte) TextButton(onClick = onRegler) { Text(stringResource(Res.string.pm_regler)) }
                FilledTonalButton(onClick = onRemplir) { Text(stringResource(Res.string.pm_remplir)) }
            }
        }
    }
}
