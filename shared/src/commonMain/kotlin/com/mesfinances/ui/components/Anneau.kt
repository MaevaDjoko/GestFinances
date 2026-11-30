package com.mesfinances.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mesfinances.data.TotalCategorie
import com.mesfinances.domain.Devise
import com.mesfinances.resources.Res
import com.mesfinances.resources.stats_repartition
import com.mesfinances.resources.total
import com.mesfinances.ui.theme.LocalPalette
import com.mesfinances.ui.vecteurIcone
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt
import org.jetbrains.compose.resources.stringResource

/**
 * Anneau de répartition par catégorie.
 * Toucher un segment (ou une ligne de la légende) l'isole et affiche son détail au centre.
 * La légende sous l'anneau sert aussi de tableau : nom, montant et part de chaque catégorie.
 */
@Composable
fun AnneauRepartition(totaux: List<TotalCategorie>, devise: Devise, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    val description = stringResource(Res.string.stats_repartition)
    val fond = MaterialTheme.colorScheme.surface
    val somme = totaux.sumOf { it.total }.coerceAtLeast(1)
    var selection by remember(totaux) { mutableStateOf<Long?>(null) }
    val selectionne = totaux.firstOrNull { it.categorieId == selection }

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            Canvas(
                Modifier
                    .size(220.dp)
                    .semantics { contentDescription = description }
                    .pointerInput(totaux) {
                        detectTapGestures { p ->
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val dx = p.x - c.x
                            val dy = p.y - c.y
                            val r = sqrt(dx * dx + dy * dy)
                            val rayon = size.width / 2f
                            if (r < rayon * 0.55f || r > rayon) {
                                selection = null
                                return@detectTapGestures
                            }
                            // Angle depuis midi, sens horaire, en [0, 360).
                            var angle = (atan2(dy, dx) * 180f / PI.toFloat()) + 90f
                            if (angle < 0) angle += 360f
                            var cumul = 0f
                            for (t in totaux) {
                                val balayage = t.total.toFloat() / somme * 360f
                                if (angle < cumul + balayage) {
                                    selection = if (selection == t.categorieId) null else t.categorieId
                                    break
                                }
                                cumul += balayage
                            }
                        }
                    },
            ) {
                val epaisseur = size.width * 0.16f
                val inset = epaisseur / 2f + 6.dp.toPx()
                val arc = Size(size.width - inset * 2, size.height - inset * 2)
                val coin = Offset(inset, inset)
                // Écart de 2 px (couleur de fond) entre segments.
                val ecart = if (totaux.size > 1) (2.dp.toPx() / (arc.width / 2f)) * 180f / PI.toFloat() else 0f
                var depart = -90f
                for (t in totaux) {
                    val balayage = t.total.toFloat() / somme * 360f
                    val actif = selection == null || selection == t.categorieId
                    val couleur = palette.couleur(t.couleur).copy(alpha = if (actif) 1f else 0.25f)
                    val ep = if (selection == t.categorieId) epaisseur * 1.25f else epaisseur
                    drawArc(
                        color = couleur,
                        startAngle = depart + ecart / 2f,
                        sweepAngle = (balayage - ecart).coerceAtLeast(0.5f),
                        useCenter = false,
                        topLeft = coin,
                        size = arc,
                        style = Stroke(width = ep),
                    )
                    depart += balayage
                }
                if (totaux.isEmpty()) {
                    drawArc(fond, 0f, 360f, false, coin, arc, style = Stroke(epaisseur))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    selectionne?.nom ?: stringResource(Res.string.total),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(120.dp),
                    maxLines = 2,
                )
                Text(
                    devise.formater(selectionne?.total ?: totaux.sumOf { it.total }),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (selectionne != null) {
                    Text(
                        "${pourcentage(selectionne.total, somme)} %",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.size(12.dp))
        // Légende + tableau des valeurs.
        totaux.forEach { t ->
            val actif = selection == null || selection == t.categorieId
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { selection = if (selection == t.categorieId) null else t.categorieId }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier.size(12.dp).background(
                        palette.couleur(t.couleur).copy(alpha = if (actif) 1f else 0.25f),
                        CircleShape,
                    ),
                )
                Icon(
                    vecteurIcone(t.icone),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Text(t.nom, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    "${pourcentage(t.total, somme)} %",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(52.dp),
                )
                Text(
                    devise.formater(t.total),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun pourcentage(part: Long, total: Long): String {
    val dixiemes = (part * 1000.0 / total).roundToInt()
    return "${dixiemes / 10},${dixiemes % 10}"
}
