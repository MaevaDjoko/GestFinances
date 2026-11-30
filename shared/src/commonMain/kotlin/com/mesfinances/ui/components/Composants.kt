package com.mesfinances.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mesfinances.data.TransactionDetaillee
import com.mesfinances.data.TypeFlux
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Mois
import com.mesfinances.resources.Res
import com.mesfinances.resources.mois_precedent
import com.mesfinances.resources.mois_suivant
import com.mesfinances.resources.recurrence_titre
import com.mesfinances.ui.libelleMois
import com.mesfinances.ui.theme.LocalPalette
import com.mesfinances.ui.vecteurIcone
import org.jetbrains.compose.resources.stringResource

@Composable
fun SelecteurMois(mois: Mois, onPrecedent: () -> Unit, onSuivant: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        IconButton(onClick = onPrecedent) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(Res.string.mois_precedent))
        }
        Text(
            libelleMois(mois),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(170.dp),
        )
        IconButton(onClick = onSuivant) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(Res.string.mois_suivant))
        }
    }
}

/** Pastille ronde colorée contenant l'icône de la catégorie ([icone] = nom d'une Icone). */
@Composable
fun PastilleCategorie(icone: String, couleur: Int, taille: Dp = 40.dp) {
    val c = LocalPalette.current.couleur(couleur)
    Box(
        modifier = Modifier.size(taille).background(c.copy(alpha = 0.18f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(vecteurIcone(icone), contentDescription = null, tint = c, modifier = Modifier.size(taille * 0.55f))
    }
}

@Composable
fun LigneTransaction(t: TransactionDetaillee, devise: Devise, onClick: () -> Unit) {
    val revenu = t.type == TypeFlux.REVENU
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PastilleCategorie(t.categorieIcone, t.categorieCouleur)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    t.categorieNom,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (t.recurrenceId != null) {
                    Icon(
                        Icons.Filled.Repeat,
                        contentDescription = stringResource(Res.string.recurrence_titre),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp).size(16.dp),
                    )
                }
            }
            if (t.note.isNotBlank()) {
                Text(
                    t.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            devise.formater(if (revenu) t.montant else -t.montant, signe = true),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (revenu) LocalPalette.current.revenu else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun Carte(modifier: Modifier = Modifier, contenu: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
    ) {
        Box(Modifier.padding(16.dp)) { contenu() }
    }
}

@Composable
fun EtatVide(icone: ImageVector, titre: String, detail: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
        Spacer(Modifier.size(8.dp))
        Text(titre, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.size(4.dp))
        Text(
            detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Texte d'aide précédé d'une icône. */
@Composable
fun TexteAvecIcone(icone: ImageVector, texte: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(texte, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Petite étiquette « titre » au-dessus d'une valeur. */
@Composable
fun Libelle(texte: String) {
    Text(texte, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
