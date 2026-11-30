package com.mesfinances.ui

import androidx.compose.runtime.Composable
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.Frequence
import com.mesfinances.domain.Horizon
import com.mesfinances.domain.MethodeEpargne
import com.mesfinances.domain.Mois
import com.mesfinances.domain.aujourdhui
import com.mesfinances.resources.Res
import com.mesfinances.resources.date_aujourdhui
import com.mesfinances.resources.date_hier
import com.mesfinances.resources.devise_cad
import com.mesfinances.resources.devise_chf
import com.mesfinances.resources.devise_eur
import com.mesfinances.resources.devise_usd
import com.mesfinances.resources.devise_xaf
import com.mesfinances.resources.devise_xof
import com.mesfinances.resources.enveloppe_charges
import com.mesfinances.resources.enveloppe_epargne
import com.mesfinances.resources.enveloppe_loisirs
import com.mesfinances.resources.frequence_annuelle
import com.mesfinances.resources.frequence_hebdomadaire
import com.mesfinances.resources.frequence_mensuelle
import com.mesfinances.resources.frequence_trimestrielle
import com.mesfinances.resources.horizon_court
import com.mesfinances.resources.horizon_court_duree
import com.mesfinances.resources.horizon_court_exemple
import com.mesfinances.resources.horizon_long
import com.mesfinances.resources.horizon_long_duree
import com.mesfinances.resources.horizon_long_exemple
import com.mesfinances.resources.horizon_moyen
import com.mesfinances.resources.horizon_moyen_duree
import com.mesfinances.resources.horizon_moyen_exemple
import com.mesfinances.resources.jours_semaine
import com.mesfinances.resources.methode_nom
import com.mesfinances.resources.noms_mois
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

// Libellés affichés pour les types du domaine, qui restent indépendants des ressources.

val Devise.libelle: StringResource
    get() = when (this) {
        Devise.EUR -> Res.string.devise_eur
        Devise.XAF -> Res.string.devise_xaf
        Devise.XOF -> Res.string.devise_xof
        Devise.USD -> Res.string.devise_usd
        Devise.CAD -> Res.string.devise_cad
        Devise.CHF -> Res.string.devise_chf
    }

val Frequence.libelle: StringResource
    get() = when (this) {
        Frequence.HEBDOMADAIRE -> Res.string.frequence_hebdomadaire
        Frequence.MENSUELLE -> Res.string.frequence_mensuelle
        Frequence.TRIMESTRIELLE -> Res.string.frequence_trimestrielle
        Frequence.ANNUELLE -> Res.string.frequence_annuelle
    }

val Horizon.libelle: StringResource
    get() = when (this) {
        Horizon.COURT -> Res.string.horizon_court
        Horizon.MOYEN -> Res.string.horizon_moyen
        Horizon.LONG -> Res.string.horizon_long
    }

val Horizon.duree: StringResource
    get() = when (this) {
        Horizon.COURT -> Res.string.horizon_court_duree
        Horizon.MOYEN -> Res.string.horizon_moyen_duree
        Horizon.LONG -> Res.string.horizon_long_duree
    }

val Horizon.exemple: StringResource
    get() = when (this) {
        Horizon.COURT -> Res.string.horizon_court_exemple
        Horizon.MOYEN -> Res.string.horizon_moyen_exemple
        Horizon.LONG -> Res.string.horizon_long_exemple
    }

/** « Novembre 2026 ». */
@Composable
fun libelleMois(mois: Mois): String = "${stringArrayResource(Res.array.noms_mois)[mois.numero - 1]} ${mois.annee}"

/** « Aujourd'hui », « Hier » ou « Lundi 3 novembre ». */
@Composable
fun libelleJour(jour: Long): String {
    val ajd = aujourdhui()
    val nomsMois = stringArrayResource(Res.array.noms_mois)
    val joursSemaine = stringArrayResource(Res.array.jours_semaine)
    val texte = when (jour) {
        ajd.toEpochDays() -> stringResource(Res.string.date_aujourdhui)
        ajd.toEpochDays() - 1 -> stringResource(Res.string.date_hier)
        else -> {
            val date = LocalDate.fromEpochDays(jour)
            val base = "${joursSemaine[date.dayOfWeek.ordinal]} ${date.day} ${nomsMois[date.month.ordinal].lowercase()}"
            if (date.year != ajd.year) "$base ${date.year}" else base
        }
    }
    return texte.replaceFirstChar { it.uppercase() }
}

val Enveloppe.libelle: StringResource
    get() = when (this) {
        Enveloppe.CHARGES -> Res.string.enveloppe_charges
        Enveloppe.LOISIRS -> Res.string.enveloppe_loisirs
        Enveloppe.EPARGNE -> Res.string.enveloppe_epargne
    }

/** « 50/30/20 ». */
@Composable
fun nomMethode(methode: MethodeEpargne): String =
    stringResource(Res.string.methode_nom, methode.charges, methode.loisirs, methode.epargne)
