package com.mesfinances.ui.portemonnaie

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mesfinances.domain.Devise
import com.mesfinances.domain.anneeSuivante
import com.mesfinances.domain.libelleDateCourte
import com.mesfinances.resources.Res
import com.mesfinances.resources.action_annuler
import com.mesfinances.resources.action_enregistrer
import com.mesfinances.resources.champ_montant
import com.mesfinances.resources.objectif_montant_invalide
import com.mesfinances.resources.pm_regler_aide
import com.mesfinances.resources.pm_regler_annuel
import com.mesfinances.resources.pm_regler_titre
import com.mesfinances.resources.pm_regler_trop
import com.mesfinances.resources.pm_remplir_aide
import com.mesfinances.resources.pm_remplir_titre
import org.jetbrains.compose.resources.stringResource

/** Versement du mois, pré-rempli avec le montant conseillé. */
@Composable
fun DialogueRemplir(l: LignePorteMonnaie, devise: Devise, onValider: (String) -> Unit, onAnnuler: () -> Unit) {
    val p = l.porteMonnaie
    var saisie by remember { mutableStateOf(if (l.versementConseille > 0) Devise.versSaisie(l.versementConseille, devise) else "") }
    val invalide = saisie.isNotBlank() && Devise.lireMontant(saisie) == null
    DialogueMontant(
        titre = stringResource(Res.string.pm_remplir_titre, p.nom),
        aide = stringResource(Res.string.pm_remplir_aide, p.categorieNom),
        saisie = saisie,
        onSaisie = { saisie = it },
        erreur = if (invalide) stringResource(Res.string.objectif_montant_invalide) else null,
        devise = devise,
        valide = Devise.lireMontant(saisie) != null,
        onValider = { onValider(saisie) },
        onAnnuler = onAnnuler,
    )
}

/** Dépense réglée avec l'argent du porte-monnaie, dans la limite de son solde. */
@Composable
fun DialogueRegler(l: LignePorteMonnaie, devise: Devise, onValider: (String) -> Unit, onAnnuler: () -> Unit) {
    val p = l.porteMonnaie
    var saisie by remember { mutableStateOf(Devise.versSaisie(minOf(p.solde, p.cible), devise)) }
    val montant = Devise.lireMontant(saisie)
    val trop = montant != null && montant > p.solde
    val aide = buildString {
        append(stringResource(Res.string.pm_regler_aide))
        if (p.annuel) append(" ").append(stringResource(Res.string.pm_regler_annuel, libelleDateCourte(anneeSuivante(p.echeance))))
    }
    DialogueMontant(
        titre = stringResource(Res.string.pm_regler_titre, p.nom),
        aide = aide,
        saisie = saisie,
        onSaisie = { saisie = it },
        erreur = when {
            trop -> stringResource(Res.string.pm_regler_trop, devise.formater(p.solde))
            saisie.isNotBlank() && montant == null -> stringResource(Res.string.objectif_montant_invalide)
            else -> null
        },
        devise = devise,
        valide = montant != null && !trop,
        onValider = { onValider(saisie) },
        onAnnuler = onAnnuler,
    )
}

@Composable
private fun DialogueMontant(
    titre: String,
    aide: String,
    saisie: String,
    onSaisie: (String) -> Unit,
    erreur: String?,
    devise: Devise,
    valide: Boolean,
    onValider: () -> Unit,
    onAnnuler: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onAnnuler,
        title = { Text(titre) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = saisie,
                    onValueChange = { v -> onSaisie(v.filter { it.isDigit() || it == ',' || it == '.' || it == ' ' }) },
                    label = { Text(stringResource(Res.string.champ_montant)) },
                    suffix = { Text(devise.symbole) },
                    singleLine = true,
                    isError = erreur != null,
                    supportingText = erreur?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                Text(aide, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onValider, enabled = valide) { Text(stringResource(Res.string.action_enregistrer)) } },
        dismissButton = { TextButton(onClick = onAnnuler) { Text(stringResource(Res.string.action_annuler)) } },
    )
}
