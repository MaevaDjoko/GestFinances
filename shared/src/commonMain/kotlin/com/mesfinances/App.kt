package com.mesfinances

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mesfinances.data.FinancesRepository
import com.mesfinances.ui.Route
import com.mesfinances.ui.accueil.EcranAccueil
import com.mesfinances.ui.budgets.EcranBudgets
import com.mesfinances.ui.categories.EcranCategories
import com.mesfinances.ui.edition.EcranEdition
import com.mesfinances.ui.recurrences.EcranEditionRecurrence
import com.mesfinances.ui.recurrences.EcranRecurrences
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import com.mesfinances.ui.reglages.EcranReglages
import com.mesfinances.ui.stats.EcranStats
import com.mesfinances.ui.theme.ThemeFinances
import com.mesfinances.ui.transactions.EcranTransactions
import kotlin.reflect.KClass

private data class Onglet(val route: Route, val classe: KClass<*>, val titre: String, val icone: ImageVector)

private val ONGLETS = listOf(
    Onglet(Route.Accueil, Route.Accueil::class, "Accueil", Icons.Filled.Home),
    Onglet(Route.Transactions, Route.Transactions::class, "Opérations", Icons.AutoMirrored.Filled.List),
    Onglet(Route.Budgets, Route.Budgets::class, "Budgets", Icons.Filled.Star),
    Onglet(Route.Stats, Route.Stats::class, "Stats", Icons.Filled.Info),
)

@Composable
fun App() {
    // Génère les échéances récurrentes arrivées à terme au lancement et à chaque retour dans l'appli.
    val repo = koinInject<FinancesRepository>()
    val portee = rememberCoroutineScope()
    LifecycleResumeEffect(Unit) {
        portee.launch { repo.appliquerRecurrences() }
        onPauseOrDispose { }
    }

    ThemeFinances {
        val nav = rememberNavController()
        val entree by nav.currentBackStackEntryAsState()
        val destination = entree?.destination
        val afficherBarre = ONGLETS.any { o -> destination?.hasRoute(o.classe) == true }

        Scaffold(
            bottomBar = {
                if (afficherBarre) {
                    NavigationBar {
                        ONGLETS.forEach { o ->
                            NavigationBarItem(
                                selected = destination?.hasRoute(o.classe) == true,
                                onClick = {
                                    nav.navigate(o.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(o.icone, contentDescription = null) },
                                label = { Text(o.titre) },
                            )
                        }
                    }
                }
            },
        ) { marges ->
            val ouvrirEdition: (Long, Int) -> Unit = { id, type -> nav.navigate(Route.Edition(id, type)) }
            val ouvrirRecurrence: (Long) -> Unit = { id -> nav.navigate(Route.EditionRecurrence(id)) }
            NavHost(nav, startDestination = Route.Accueil, modifier = Modifier.padding(bottom = marges.calculateBottomPadding())) {
                composable<Route.Accueil> {
                    EcranAccueil(
                        onAjouter = { type -> ouvrirEdition(-1, type) },
                        onOuvrir = { id -> ouvrirEdition(id, 0) },
                        onReglages = { nav.navigate(Route.Reglages) },
                        onRecurrences = { nav.navigate(Route.Recurrences) },
                        onOuvrirRecurrence = ouvrirRecurrence,
                        onVoirTout = {
                            nav.navigate(Route.Transactions) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable<Route.Transactions> {
                    EcranTransactions(
                        onAjouter = { ouvrirEdition(-1, 0) },
                        onOuvrir = { id -> ouvrirEdition(id, 0) },
                    )
                }
                composable<Route.Budgets> { EcranBudgets() }
                composable<Route.Stats> { EcranStats() }
                composable<Route.Reglages> {
                    EcranReglages(
                        onRetour = { nav.popBackStack() },
                        onCategories = { nav.navigate(Route.Categories) },
                        onRecurrences = { nav.navigate(Route.Recurrences) },
                    )
                }
                composable<Route.Categories> { EcranCategories(onRetour = { nav.popBackStack() }) }
                composable<Route.Recurrences> {
                    EcranRecurrences(
                        onRetour = { nav.popBackStack() },
                        onNouvelle = { nav.navigate(Route.Edition(-1, 0, recurrente = true)) },
                        onOuvrir = ouvrirRecurrence,
                    )
                }
                composable<Route.EditionRecurrence> { e ->
                    EcranEditionRecurrence(id = e.toRoute<Route.EditionRecurrence>().id, onTermine = { nav.popBackStack() })
                }
                composable<Route.Edition> { e ->
                    val r = e.toRoute<Route.Edition>()
                    EcranEdition(
                        id = r.id,
                        typeInitial = r.type,
                        recurrente = r.recurrente,
                        onTermine = { nav.popBackStack() },
                        onOuvrirRecurrence = ouvrirRecurrence,
                    )
                }
            }
        }
    }
}
