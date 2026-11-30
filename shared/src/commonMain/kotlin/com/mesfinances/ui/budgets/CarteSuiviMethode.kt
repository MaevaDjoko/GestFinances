package com.mesfinances.ui.budgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.MethodeEpargne
import com.mesfinances.domain.Repartition
import com.mesfinances.resources.Res
import com.mesfinances.resources.methode_choisir
import com.mesfinances.resources.suivi_choisir_detail
import com.mesfinances.resources.suivi_sans_revenus
import com.mesfinances.resources.suivi_titre
import com.mesfinances.ui.components.Carte
import com.mesfinances.ui.components.Libelle
import com.mesfinances.ui.components.TexteAvecIcone
import com.mesfinances.ui.epargne.LigneEnveloppe
import com.mesfinances.ui.nomMethode
import org.jetbrains.compose.resources.stringResource

/**
 * Suivi du mois selon la méthode d'épargne choisie : part réelle de chaque enveloppe face à sa cible.
 * Sans méthode choisie, invite à en choisir une.
 */
@Composable
fun CarteSuiviMethode(methode: MethodeEpargne?, r: Repartition, devise: Devise, mois: String, onClick: () -> Unit) {
    Carte(Modifier.clickable(onClick = onClick)) {
        if (methode == null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(Res.string.methode_choisir), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                TexteAvecIcone(Icons.Filled.Savings, stringResource(Res.string.suivi_choisir_detail))
            }
            return@Carte
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Libelle(stringResource(Res.string.suivi_titre, nomMethode(methode), mois)) }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
            if (r.revenus <= 0) {
                Text(
                    stringResource(Res.string.suivi_sans_revenus),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Enveloppe.entries.forEach { env ->
                    val montant = r.montant(env)
                    LigneEnveloppe(
                        enveloppe = env,
                        part = r.part(montant),
                        cible = methode.cible(env),
                        detail = devise.formater(montant),
                    )
                }
            }
        }
    }
}
