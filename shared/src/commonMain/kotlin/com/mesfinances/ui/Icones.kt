package com.mesfinances.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SportsBar
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.Horizon
import com.mesfinances.domain.Icone

/** Dessin Material de chaque icône de catégorie ou d'objectif. */
val Icone.vecteur: ImageVector
    get() = when (this) {
        Icone.COURSES -> Icons.Filled.ShoppingCart
        Icone.MAISON -> Icons.Filled.Home
        Icone.BUS -> Icons.Filled.DirectionsBus
        Icone.VOITURE -> Icons.Filled.DirectionsCar
        Icone.CARBURANT -> Icons.Filled.LocalGasStation
        Icone.ENERGIE -> Icons.Filled.Lightbulb
        Icone.TELEPHONE -> Icons.Filled.Smartphone
        Icone.INTERNET -> Icons.Filled.Wifi
        Icone.FETE -> Icons.Filled.Celebration
        Icone.RESTAURANT -> Icons.Filled.Restaurant
        Icone.CAFE -> Icons.Filled.LocalCafe
        Icone.BAR -> Icons.Filled.SportsBar
        Icone.SANTE -> Icons.Filled.Medication
        Icone.HOPITAL -> Icons.Filled.LocalHospital
        Icone.SHOPPING -> Icons.Filled.ShoppingBag
        Icone.VETEMENTS -> Icons.Filled.Checkroom
        Icone.BEAUTE -> Icons.Filled.ContentCut
        Icone.ETUDES -> Icons.Filled.School
        Icone.LIVRES -> Icons.AutoMirrored.Filled.MenuBook
        Icone.ENFANTS -> Icons.Filled.ChildCare
        Icone.ANIMAUX -> Icons.Filled.Pets
        Icone.VOYAGE -> Icons.Filled.Flight
        Icone.VACANCES -> Icons.Filled.BeachAccess
        Icone.JEUX -> Icons.Filled.SportsEsports
        Icone.CINEMA -> Icons.Filled.Movie
        Icone.SPORT -> Icons.Filled.FitnessCenter
        Icone.CADEAU -> Icons.Filled.CardGiftcard
        Icone.CULTE -> Icons.Filled.Church
        Icone.DON -> Icons.Filled.VolunteerActivism
        Icone.BANQUE -> Icons.Filled.AccountBalance
        Icone.CARTE -> Icons.Filled.CreditCard
        Icone.DIVERS -> Icons.Filled.Inventory2
        Icone.TRAVAIL -> Icons.Filled.Work
        Icone.ORDINATEUR -> Icons.Filled.Computer
        Icone.EPARGNE -> Icons.Filled.Savings
        Icone.INVESTISSEMENT -> Icons.AutoMirrored.Filled.TrendingUp
        Icone.MAISON_JARDIN -> Icons.Filled.Cottage
        Icone.MONDE -> Icons.Filled.Public
        Icone.TRAVAUX -> Icons.Filled.Construction
        Icone.MEUBLES -> Icons.Filled.Weekend
        Icone.MARIAGE -> Icons.Filled.Diamond
        Icone.MUSIQUE -> Icons.Filled.MusicNote
        Icone.ETOILE -> Icons.Filled.Star
    }

/** Icône enregistrée en base (nom de [Icone]) → dessin Material. */
fun vecteurIcone(nom: String): ImageVector = Icone.depuis(nom).vecteur

/** Icône représentant chaque horizon du vision board. */
val Horizon.icone: Icone
    get() = when (this) {
        Horizon.COURT -> Icone.VOITURE
        Horizon.MOYEN -> Icone.MAISON_JARDIN
        Horizon.LONG -> Icone.TRAVAUX
    }

/** Icône de chaque enveloppe de la méthode d'épargne. */
val Enveloppe.vecteur: ImageVector
    get() = when (this) {
        Enveloppe.CHARGES -> Icons.Filled.Payments
        Enveloppe.LOISIRS -> Icons.Filled.Celebration
        Enveloppe.EPARGNE -> Icons.Filled.Savings
    }
