package com.mesfinances.ui.epargne

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mesfinances.domain.Enveloppe
import com.mesfinances.resources.Res
import com.mesfinances.resources.epargne_part
import com.mesfinances.resources.epargne_part_cible
import com.mesfinances.ui.libelle
import com.mesfinances.ui.theme.LocalPalette
import com.mesfinances.ui.vecteur
import org.jetbrains.compose.resources.stringResource

/**
 * Une enveloppe (charges, loisirs ou épargne) : part réelle des revenus, comparée à la [cible] si une méthode est choisie.
 * [detail] = montant ou précisions affichés sous le libellé.
 */
@Composable
fun LigneEnveloppe(enveloppe: Enveloppe, part: Int, cible: Int?, detail: String, sousDetails: List<String> = emptyList()) {
    val palette = LocalPalette.current
    val respecte = when {
        cible == null -> true
        enveloppe == Enveloppe.EPARGNE -> part >= cible
        else -> part <= cible
    }
    val couleur = when {
        !respecte && enveloppe == Enveloppe.EPARGNE -> palette.alerte
        !respecte -> palette.critique
        enveloppe == Enveloppe.EPARGNE -> palette.revenu
        else -> MaterialTheme.colorScheme.primary
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(enveloppe.vecteur, contentDescription = null, tint = couleur, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(enveloppe.libelle), style = MaterialTheme.typography.bodyLarge)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                sousDetails.forEach {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                if (cible == null) stringResource(Res.string.epargne_part, part)
                else stringResource(Res.string.epargne_part_cible, part, cible),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (respecte) MaterialTheme.colorScheme.onSurface else couleur,
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            // Sans cible, la barre montre la part des revenus ; avec une cible, le niveau atteint par rapport à elle.
            progress = { (if (cible == null || cible == 0) part / 100f else part.toFloat() / cible).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).padding(start = 28.dp),
            color = couleur,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}
