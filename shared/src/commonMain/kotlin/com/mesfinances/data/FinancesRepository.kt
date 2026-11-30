package com.mesfinances.data

import com.mesfinances.domain.Devise
import com.mesfinances.domain.Frequence
import com.mesfinances.domain.Mois
import com.mesfinances.domain.aujourdhui
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FinancesRepository(private val dao: FinancesDao) {

    private val verrouInit = Mutex()
    private val verrouRecurrences = Mutex()

    /** Les catégories par défaut sont créées à la première lecture. */
    val categories: Flow<List<CategorieEntity>> = dao.categories().onStart { initialiser() }
    val categoriesAvecUtilisation: Flow<List<CategorieUtilisation>> =
        dao.categoriesAvecUtilisation().onStart { initialiser() }
    val budgets: Flow<List<BudgetEntity>> = dao.budgets()
    val soldeTotal: Flow<Long> = dao.soldeTotal()
    val recurrences: Flow<List<RecurrenceDetaillee>> = dao.recurrences()

    val devise: Flow<Devise> = dao.reglage(CLE_DEVISE).map { code -> Devise.depuisCode(code) }

    // ---- Transactions ----

    fun transactions(mois: Mois): Flow<List<TransactionDetaillee>> =
        dao.transactionsEntre(mois.premierJour, mois.dernierJour)

    fun totauxParCategorie(type: Int, mois: Mois): Flow<List<TotalCategorie>> =
        dao.totauxParCategorie(type, mois.premierJour, mois.dernierJour)

    suspend fun transaction(id: Long): TransactionEntity? = dao.transaction(id)

    suspend fun enregistrer(transaction: TransactionEntity) = dao.enregistrerTransaction(transaction)

    suspend fun supprimer(id: Long) = dao.supprimerTransaction(id)

    // ---- Catégories ----

    suspend fun enregistrerCategorie(categorie: CategorieEntity): Long {
        val id = dao.enregistrerCategorie(categorie.copy(nom = categorie.nom.trim()))
        // Upsert renvoie -1 quand il s'agit d'une mise à jour.
        return if (id > 0) id else categorie.id
    }

    /** Supprime la catégorie si elle n'est utilisée nulle part ; renvoie false sinon. */
    suspend fun supprimerCategorie(id: Long): Boolean {
        if (dao.utilisationsCategorie(id) > 0) return false
        dao.supprimerCategorie(id)
        return true
    }

    // ---- Opérations récurrentes ----

    suspend fun recurrence(id: Long): RecurrenceEntity? = dao.recurrence(id)

    /** Crée une récurrence puis génère immédiatement les échéances déjà passées (dont celle du jour). */
    suspend fun creerRecurrence(recurrence: RecurrenceEntity) {
        dao.insererRecurrence(recurrence.copy(id = 0, prochainRang = 0))
        appliquerRecurrences()
    }

    /** Modifie montant, catégorie et note des prochaines échéances (le passé n'est pas réécrit). */
    suspend fun modifierRecurrence(id: Long, montant: Long, categorieId: Long, note: String) {
        val r = dao.recurrence(id) ?: return
        dao.enregistrerRecurrence(r.copy(montant = montant, categorieId = categorieId, note = note.trim()))
    }

    /**
     * Met en pause ou relance une récurrence. À la reprise, les échéances manquées
     * pendant la pause sont sautées : on repart de la prochaine date à venir.
     */
    suspend fun definirActive(id: Long, active: Boolean) {
        val r = dao.recurrence(id) ?: return
        if (active) {
            val rang = Frequence.depuisCode(r.frequence)
                .premierRangAPartirDe(r.depart, aujourdhui().toEpochDays())
            dao.enregistrerRecurrence(r.copy(active = true, prochainRang = maxOf(r.prochainRang, rang)))
            appliquerRecurrences()
        } else {
            dao.enregistrerRecurrence(r.copy(active = false))
        }
    }

    /** Supprime la récurrence ; les opérations déjà générées sont conservées. */
    suspend fun supprimerRecurrence(id: Long) = dao.supprimerRecurrence(id)

    /** Transforme en opérations toutes les échéances arrivées à terme. Idempotent. */
    suspend fun appliquerRecurrences(jour: Long = aujourdhui().toEpochDays()) = verrouRecurrences.withLock {
        for (r in dao.recurrencesActives()) {
            val dates = echeancesDues(r, jour)
            if (dates.isEmpty()) continue
            val operations = dates.map { d ->
                TransactionEntity(
                    montant = r.montant,
                    type = r.type,
                    categorieId = r.categorieId,
                    note = r.note,
                    jour = d,
                    recurrenceId = r.id,
                )
            }
            dao.genererEcheances(r, operations)
        }
    }

    // ---- Budgets & réglages ----

    suspend fun definirBudget(categorieId: Long, plafond: Long?) {
        if (plafond == null || plafond <= 0) dao.supprimerBudget(categorieId)
        else dao.enregistrerBudget(BudgetEntity(categorieId, plafond))
    }

    suspend fun definirDevise(devise: Devise) =
        dao.enregistrerReglage(ReglageEntity(CLE_DEVISE, devise.code))

    /** Crée les catégories par défaut au premier lancement. */
    suspend fun initialiser() = verrouInit.withLock {
        if (dao.nombreCategories() > 0) return@withLock
        dao.insererCategories(
            listOf(
                CategorieEntity(nom = "Alimentation", emoji = "🛒", couleur = 0, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Logement", emoji = "🏠", couleur = 1, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Transport", emoji = "🚌", couleur = 2, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Factures", emoji = "💡", couleur = 3, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Loisirs", emoji = "🎉", couleur = 4, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Santé", emoji = "💊", couleur = 5, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Shopping", emoji = "🛍️", couleur = 6, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Autres dépenses", emoji = "📦", couleur = -1, type = TypeFlux.DEPENSE),
                CategorieEntity(nom = "Salaire", emoji = "💼", couleur = 0, type = TypeFlux.REVENU),
                CategorieEntity(nom = "Activité annexe", emoji = "💻", couleur = 1, type = TypeFlux.REVENU),
                CategorieEntity(nom = "Cadeaux", emoji = "🎁", couleur = 2, type = TypeFlux.REVENU),
                CategorieEntity(nom = "Autres revenus", emoji = "💰", couleur = -1, type = TypeFlux.REVENU),
            )
        )
    }

    private companion object {
        const val CLE_DEVISE = "devise"
    }
}

/** Nombre maximal d'échéances rattrapées en une fois (protection contre une date de départ aberrante). */
private const val RATTRAPAGE_MAX = 400

/** Dates des échéances non encore générées tombant au plus tard le [jour] donné. */
internal fun echeancesDues(r: RecurrenceEntity, jour: Long): List<Long> {
    val f = Frequence.depuisCode(r.frequence)
    val dates = mutableListOf<Long>()
    var rang = r.prochainRang
    while (dates.size < RATTRAPAGE_MAX) {
        val d = f.echeance(r.depart, rang)
        if (d > jour) break
        dates += d
        rang++
    }
    return dates
}
