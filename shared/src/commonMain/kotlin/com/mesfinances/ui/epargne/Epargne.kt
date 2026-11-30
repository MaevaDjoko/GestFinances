package com.mesfinances.ui.epargne

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.mesfinances.data.AnalyseEpargne
import com.mesfinances.domain.Conseil
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.MethodeEpargne
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_retour
import com.mesfinances.resources.conseil_50_30_20
import com.mesfinances.resources.conseil_75_10_15
import com.mesfinances.resources.conseil_charges_fixes
import com.mesfinances.resources.conseil_charges_trop_elevees
import com.mesfinances.resources.conseil_donnees_insuffisantes
import com.mesfinances.resources.epargne_classer_categories
import com.mesfinances.resources.epargne_dont_fixes
import com.mesfinances.resources.epargne_dont_variables
import com.mesfinances.resources.epargne_explication
import com.mesfinances.resources.epargne_par_mois
import com.mesfinances.resources.epargne_periode
import com.mesfinances.resources.epargne_revenus_moyens
import com.mesfinances.resources.methode_choisir
import com.mesfinances.resources.methode_cibles
import com.mesfinances.resources.methode_conseillee
import com.mesfinances.resources.methode_detail
import com.mesfinances.resources.methode_retirer
import com.mesfinances.resources.methode_titre
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.libelleMois
import com.mesfinances.ui.nomMethode
import com.mesfinances.ui.theme.LocalPalette
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Choix de la méthode d'épargne (50/30/20 ou 75/10/15), conseillée d'après les 3 derniers mois. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranMethodeEpargne(
    onRetour: () -> Unit,
    onCategories: () -> Unit,
    vm: EpargneViewModel = koinViewModel(),
) {
    val e by vm.etat.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.methode_titre)) },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_retour))
                    }
                },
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
            e.analyse?.let { a ->
                if (a.repartition.revenus > 0) item { CarteAnalyse(a, e.devise) }
            }
            item { CarteConseil(e.conseil, e.analyse, e.devise) }
            item {
                Text(
                    stringResource(Res.string.methode_choisir),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            MethodeEpargne.entries.forEach { m ->
                item(key = m.name) {
                    CarteMethode(
                        methode = m,
                        choisie = e.methode == m,
                        conseillee = e.conseil.methode == m,
                        revenusMoyens = e.analyse?.repartition?.let { it.parMois(it.revenus) } ?: 0,
                        devise = e.devise,
                        onChoisir = { vm.choisir(m) },
                    )
                }
            }
            if (e.methode != null) {
                item {
                    TextButton(onClick = vm::retirer) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(Res.string.methode_retirer), Modifier.padding(start = 6.dp))
                    }
                }
            }
            item {
                Column {
                    Text(
                        stringResource(Res.string.epargne_explication),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = onCategories) { Text(stringResource(Res.string.epargne_classer_categories)) }
                }
            }
        }
    }
}

@Composable
private fun CarteAnalyse(a: AnalyseEpargne, devise: Devise) {
    val r = a.repartition
    Carte {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Libelle(stringResource(Res.string.epargne_periode, libelleMois(a.premierMois), libelleMois(a.dernierMois)))
                Text(
                    stringResource(Res.string.epargne_revenus_moyens, devise.formater(r.parMois(r.revenus))),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Enveloppe.entries.forEach { env ->
                LigneEnveloppe(
                    enveloppe = env,
                    part = r.part(r.montant(env)),
                    cible = null,
                    detail = stringResource(Res.string.epargne_par_mois, devise.formater(r.parMois(r.montant(env)))),
                    sousDetails = if (env == Enveloppe.CHARGES) listOf(
                        stringResource(Res.string.epargne_dont_fixes, devise.formater(r.parMois(r.chargesFixes))),
                        stringResource(Res.string.epargne_dont_variables, devise.formater(r.parMois(r.chargesVariables))),
                    ) else emptyList(),
                )
            }
        }
    }
}

@Composable
private fun CarteConseil(conseil: Conseil, analyse: AnalyseEpargne?, devise: Devise) {
    val palette = LocalPalette.current
    val r = analyse?.repartition
    val partCharges = r?.part(r.charges) ?: 0
    val (icone, couleur) = when (conseil) {
        Conseil.DONNEES_INSUFFISANTES -> Icons.Filled.HourglassEmpty to MaterialTheme.colorScheme.onSurfaceVariant
        Conseil.CINQUANTE_TRENTE_VINGT -> Icons.Filled.CheckCircle to palette.revenu
        Conseil.SOIXANTE_QUINZE_DIX_QUINZE -> Icons.Filled.Info to MaterialTheme.colorScheme.primary
        Conseil.CHARGES_TROP_ELEVEES -> Icons.Filled.Warning to palette.critique
    }
    val texte = when (conseil) {
        Conseil.DONNEES_INSUFFISANTES -> stringResource(Res.string.conseil_donnees_insuffisantes)
        Conseil.CINQUANTE_TRENTE_VINGT -> stringResource(Res.string.conseil_50_30_20, partCharges)
        Conseil.SOIXANTE_QUINZE_DIX_QUINZE -> stringResource(Res.string.conseil_75_10_15, partCharges)
        Conseil.CHARGES_TROP_ELEVEES -> stringResource(Res.string.conseil_charges_trop_elevees, partCharges)
    }
    Carte {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row {
                Icon(icone, contentDescription = null, tint = couleur)
                Spacer(Modifier.width(12.dp))
                Text(texte, style = MaterialTheme.typography.bodyMedium)
            }
            if (conseil == Conseil.CHARGES_TROP_ELEVEES && analyse != null) {
                val aReduire = analyse.chargesVariables.take(3)
                if (aReduire.isEmpty()) {
                    Text(
                        stringResource(Res.string.conseil_charges_fixes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                aReduire.forEach { c ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PastilleCategorie(c.icone, c.couleur, 32.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(c.nom, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(
                            stringResource(Res.string.epargne_par_mois, devise.formater(analyse.repartition.parMois(c.variable))),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarteMethode(
    methode: MethodeEpargne,
    choisie: Boolean,
    conseillee: Boolean,
    revenusMoyens: Long,
    devise: Devise,
    onChoisir: () -> Unit,
) {
    Card(
        onClick = onChoisir,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (choisie) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = choisie, onClick = onChoisir)
            Spacer(Modifier.width(4.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(nomMethode(methode), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (conseillee) {
                        Spacer(Modifier.width(8.dp))
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                            Text(
                                stringResource(Res.string.methode_conseillee),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    stringResource(Res.string.methode_detail, methode.charges, methode.loisirs, methode.epargne),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (revenusMoyens > 0) {
                    Text(
                        stringResource(
                            Res.string.methode_cibles,
                            devise.formater(revenusMoyens * methode.charges / 100),
                            devise.formater(revenusMoyens * methode.loisirs / 100),
                            devise.formater(revenusMoyens * methode.epargne / 100),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}
