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
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.mesfinances.domain.Enveloppe
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.action_repartir
import com.mesfinances.resources.action_retirer
import com.mesfinances.resources.budgets_aide
import com.mesfinances.resources.budgets_aide_methode
import com.mesfinances.resources.budgets_consommation
import com.mesfinances.resources.budgets_depasse
import com.mesfinances.resources.budgets_depassement
import com.mesfinances.resources.budgets_depense_sur_plafond
import com.mesfinances.resources.budgets_du_mois
import com.mesfinances.resources.budgets_montant_mensuel
import com.mesfinances.resources.budgets_plafond_mensuel
import com.mesfinances.resources.budgets_pourcentage
import com.mesfinances.resources.budgets_reste
import com.mesfinances.resources.budgets_sans_plafond
import com.mesfinances.resources.budgets_titre
import com.mesfinances.resources.repartition_au_dela
import com.mesfinances.resources.repartition_aucune_categorie
import com.mesfinances.resources.repartition_auto
import com.mesfinances.resources.repartition_auto_detail
import com.mesfinances.resources.repartition_auto_titre
import com.mesfinances.resources.repartition_enveloppe
import com.mesfinances.resources.repartition_montant
import com.mesfinances.resources.repartition_montant_epargne
import com.mesfinances.resources.repartition_reste
import com.mesfinances.resources.repartition_sans_revenus
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.PastilleCategorie
import com.mesfinances.ui.components.SelecteurMois
import com.mesfinances.ui.libelle
import com.mesfinances.ui.libelleMois
import com.mesfinances.ui.theme.LocalPalette
import com.mesfinances.ui.vecteur
import com.mesfinances.ui.vecteurIcone
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranBudgets(onMethode: () -> Unit, vm: BudgetsViewModel = koinViewModel()) {
    val e by vm.etat.collectAsStateWithLifecycle()
    var edition by remember { mutableStateOf<LigneBudget?>(null) }
    var aRepartir by remember { mutableStateOf<Enveloppe?>(null) }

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
            if (e.methode == null) {
                // Sans méthode : la liste simple des catégories, avec le total des budgets.
                if (e.totalPlafond > 0) item { CarteTotal(e) }
                item { Aide(stringResource(Res.string.budgets_aide)) }
                items(e.lignes, key = { it.categorie.id }) { l -> CarteBudget(l, e.devise) { edition = l } }
            } else {
                // Avec une méthode : chaque enveloppe et la répartition de son montant entre ses catégories.
                item { Aide(stringResource(Res.string.budgets_aide_methode)) }
                Enveloppe.entries.forEach { env ->
                    item(key = "enveloppe-${env.name}") { EnteteEnveloppe(env, e) { aRepartir = env } }
                    items(e.lignesDe(env), key = { it.categorie.id }) { l -> CarteBudget(l, e.devise) { edition = l } }
                }
            }
        }
    }

    edition?.let { l -> DialogueMontant(l, e.devise, onValider = { vm.definir(l.categorie.id, it); edition = null }, onFermer = { edition = null }) }

    aRepartir?.let { env ->
        AlertDialog(
            onDismissRequest = { aRepartir = null },
            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null) },
            title = { Text(stringResource(Res.string.repartition_auto_titre, stringResource(env.libelle))) },
            text = { Text(stringResource(Res.string.repartition_auto_detail)) },
            confirmButton = {
                TextButton(onClick = { vm.repartirAutomatiquement(env); aRepartir = null }) { Text(stringResource(Res.string.action_repartir)) }
            },
            dismissButton = { TextButton(onClick = { aRepartir = null }) { Text(stringResource(Res.string.action_annuler)) } },
        )
    }
}

@Composable
private fun Aide(texte: String) {
    Text(texte, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun CarteTotal(e: EtatBudgets) {
    val palette = LocalPalette.current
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

/** En-tête d'une enveloppe : son montant selon la méthode, ce qui est réparti entre ses catégories et ce qui reste. */
@Composable
private fun EnteteEnveloppe(env: Enveloppe, e: EtatBudgets, onRepartir: () -> Unit) {
    val palette = LocalPalette.current
    val methode = e.methode ?: return
    val montant = e.montantEnveloppe(env)
    val reparti = e.reparti(env)
    val sansCategorie = e.lignesDe(env).isEmpty()
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(env.vecteur, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(Res.string.repartition_enveloppe, stringResource(env.libelle), methode.cible(env)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        when {
            sansCategorie -> Aide(stringResource(Res.string.repartition_aucune_categorie))
            montant == null -> Aide(stringResource(Res.string.repartition_sans_revenus))
            else -> {
                Text(
                    stringResource(
                        if (env == Enveloppe.EPARGNE) Res.string.repartition_montant_epargne else Res.string.repartition_montant,
                        e.devise.formater(montant),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val reste = montant - reparti
                Text(
                    if (reste >= 0) stringResource(Res.string.repartition_reste, e.devise.formater(reparti), e.devise.formater(reste))
                    else stringResource(Res.string.repartition_au_dela, e.devise.formater(reparti), e.devise.formater(-reste)),
                    style = MaterialTheme.typography.bodySmall,
                    // Dépasser l'enveloppe est un problème pour les charges et les loisirs, pas pour l'épargne.
                    color = if (reste < 0 && env != Enveloppe.EPARGNE) palette.critique else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRepartir, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(Res.string.repartition_auto), Modifier.padding(start = 6.dp))
                }
            }
        }
    }
}

/** Une catégorie et son montant du mois. Pour l'épargne, dépasser le montant est une bonne nouvelle. */
@Composable
private fun CarteBudget(l: LigneBudget, devise: Devise, onClick: () -> Unit) {
    val palette = LocalPalette.current
    val epargne = l.categorie.enveloppe == Enveloppe.EPARGNE.code
    Carte(Modifier.clickable(onClick = onClick)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PastilleCategorie(l.categorie.icone, l.categorie.couleur, 36.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(l.categorie.nom, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (l.plafond == null) stringResource(Res.string.budgets_sans_plafond, devise.formater(l.depense))
                        else stringResource(Res.string.budgets_depense_sur_plafond, devise.formater(l.depense), devise.formater(l.plafond)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (l.plafond != null) {
                    val alerte = when {
                        epargne -> null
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
                    val statut = if (l.ratio > 1f && !epargne) stringResource(Res.string.budgets_depasse)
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
                        epargne && l.ratio >= 1f -> palette.revenu
                        epargne -> palette.couleur(l.categorie.couleur)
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

/** Saisie du montant mensuel d'une catégorie : plafond pour une dépense, montant visé pour l'épargne. */
@Composable
private fun DialogueMontant(l: LigneBudget, devise: Devise, onValider: (String) -> Unit, onFermer: () -> Unit) {
    var saisie by remember(l) { mutableStateOf(l.plafond?.let { Devise.versSaisie(it, devise) } ?: "") }
    val epargne = l.categorie.enveloppe == Enveloppe.EPARGNE.code
    AlertDialog(
        onDismissRequest = onFermer,
        icon = { Icon(vecteurIcone(l.categorie.icone), contentDescription = null) },
        title = { Text(l.categorie.nom) },
        text = {
            OutlinedTextField(
                value = saisie,
                onValueChange = { v -> saisie = v.filter { it.isDigit() || it == ',' || it == '.' } },
                label = { Text(stringResource(if (epargne) Res.string.budgets_montant_mensuel else Res.string.budgets_plafond_mensuel)) },
                suffix = { Text(devise.symbole) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        },
        confirmButton = {
            TextButton(onClick = { onValider(saisie) }) { Text(stringResource(Res.string.action_enregistrer)) }
        },
        dismissButton = {
            if (l.plafond != null) {
                TextButton(onClick = { onValider("") }) { Text(stringResource(Res.string.action_retirer)) }
            } else {
                TextButton(onClick = onFermer) { Text(stringResource(Res.string.action_annuler)) }
            }
        },
    )
}
