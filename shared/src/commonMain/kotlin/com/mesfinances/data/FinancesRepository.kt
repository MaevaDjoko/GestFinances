package com.mesfinances.data

import com.mesfinances.domain.Devise
import com.mesfinances.domain.Enveloppe
import com.mesfinances.domain.Frequence
import com.mesfinances.domain.Icone
import com.mesfinances.domain.MethodeEpargne
import com.mesfinances.domain.Mois
import com.mesfinances.domain.Repartition
import com.mesfinances.domain.anneeSuivante
import com.mesfinances.domain.aujourdhui
import com.mesfinances.resources.Res
import com.mesfinances.resources.categorie_defaut_activite_annexe
import com.mesfinances.resources.categorie_defaut_alimentation
import com.mesfinances.resources.categorie_defaut_autres_depenses
import com.mesfinances.resources.categorie_defaut_autres_revenus
import com.mesfinances.resources.categorie_defaut_cadeaux
import com.mesfinances.resources.categorie_defaut_epargne
import com.mesfinances.resources.categorie_defaut_factures
import com.mesfinances.resources.categorie_defaut_logement
import com.mesfinances.resources.categorie_defaut_loisirs
import com.mesfinances.resources.categorie_defaut_salaire
import com.mesfinances.resources.categorie_defaut_sante
import com.mesfinances.resources.categorie_defaut_shopping
import com.mesfinances.resources.categorie_defaut_transport
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.getString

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
    val objectifs: Flow<List<ObjectifEntity>> = dao.objectifs()
    val porteMonnaies: Flow<List<PorteMonnaieDetaille>> = dao.porteMonnaies()

    val methodeEpargne: Flow<MethodeEpargne?> = dao.reglage(CLE_METHODE_EPARGNE).map { MethodeEpargne.depuis(it) }

    /** Vrai une fois le vision board rempli (ou reporté) au premier lancement. */
    val visionBoardFait: Flow<Boolean> = dao.reglage(CLE_VISION_BOARD).map { it == "1" }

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

    // ---- Vision board ----

    suspend fun enregistrerObjectif(objectif: ObjectifEntity) =
        dao.enregistrerObjectif(objectif.copy(titre = objectif.titre.trim()))

    suspend fun supprimerObjectif(id: Long) = dao.supprimerObjectif(id)

    suspend fun terminerVisionBoard() = dao.enregistrerReglage(ReglageEntity(CLE_VISION_BOARD, "1"))

    suspend fun objectif(id: Long): ObjectifEntity? = dao.objectif(id)

    // ---- Porte-monnaie ----

    suspend fun porteMonnaie(id: Long): PorteMonnaieEntity? = dao.porteMonnaie(id)

    suspend fun porteMonnaieDeLObjectif(objectifId: Long): PorteMonnaieEntity? = dao.porteMonnaieDeLObjectif(objectifId)

    suspend fun enregistrerPorteMonnaie(porteMonnaie: PorteMonnaieEntity) =
        dao.enregistrerPorteMonnaie(porteMonnaie.copy(nom = porteMonnaie.nom.trim()))

    /** Supprime le porte-monnaie et ses paiements ; les versements restent dans les opérations. */
    suspend fun supprimerPorteMonnaie(id: Long) = dao.supprimerPorteMonnaie(id)

    /** Versement du mois : une dépense dans la catégorie du porte-monnaie, qui alimente son solde. */
    suspend fun remplir(porteMonnaie: PorteMonnaieDetaille, montant: Long, jour: Long) =
        dao.enregistrerTransaction(
            TransactionEntity(
                montant = montant,
                type = TypeFlux.DEPENSE,
                categorieId = porteMonnaie.categorieId,
                note = porteMonnaie.nom,
                jour = jour,
                porteMonnaieId = porteMonnaie.id,
            )
        )

    /**
     * Règle une dépense avec l'argent du porte-monnaie : elle n'est pas comptée une seconde fois
     * (les versements l'ont déjà été). Une dépense annuelle passe à l'échéance de l'année suivante.
     */
    suspend fun regler(porteMonnaieId: Long, montant: Long, jour: Long) {
        val p = dao.porteMonnaie(porteMonnaieId) ?: return
        dao.regler(
            PaiementPorteMonnaieEntity(porteMonnaieId = p.id, montant = montant, jour = jour),
            if (p.annuel) p.copy(echeance = anneeSuivante(p.echeance)) else p,
        )
    }

    // ---- Méthode d'épargne ----

    suspend fun choisirMethodeEpargne(methode: MethodeEpargne) =
        dao.enregistrerReglage(ReglageEntity(CLE_METHODE_EPARGNE, methode.name))

    /** Arrête le suivi d'une méthode d'épargne : l'appli revient à l'invitation à en choisir une. */
    suspend fun retirerMethodeEpargne() = dao.supprimerReglage(CLE_METHODE_EPARGNE)

    /** Répartition des revenus entre charges (fixes + variables), loisirs et épargne, de [premier] à [dernier] inclus. */
    fun analyseEpargne(premier: Mois, dernier: Mois): Flow<AnalyseEpargne> = combine(
        dao.depensesParCategorie(premier.premierJour, dernier.dernierJour),
        dao.revenusEntre(premier.premierJour, dernier.dernierJour),
        dao.premierJour(),
    ) { depenses, revenus, debutDonnees ->
        val charges = depenses.filter { it.enveloppe == Enveloppe.CHARGES.code }
        AnalyseEpargne(
            premierMois = premier,
            dernierMois = dernier,
            repartition = Repartition(
                revenus = revenus,
                chargesFixes = charges.sumOf { it.fixe },
                chargesVariables = charges.sumOf { it.variable },
                loisirs = depenses.filter { it.enveloppe == Enveloppe.LOISIRS.code }.sumOf { it.fixe + it.variable },
                mois = moisCouverts(premier, dernier, debutDonnees),
            ),
            chargesVariables = charges.filter { it.variable > 0 }.sortedByDescending { it.variable },
            depenses = depenses,
        )
    }

    // ---- Budgets & réglages ----

    suspend fun definirBudget(categorieId: Long, plafond: Long?) {
        if (plafond == null || plafond <= 0) dao.supprimerBudget(categorieId)
        else dao.enregistrerBudget(BudgetEntity(categorieId, plafond))
    }

    /** Enregistre plusieurs plafonds d'un coup (catégorie → plafond ; 0 retire le plafond). */
    suspend fun definirBudgets(plafonds: Map<Long, Long>) = plafonds.forEach { (id, plafond) -> definirBudget(id, plafond) }

    suspend fun definirDevise(devise: Devise) =
        dao.enregistrerReglage(ReglageEntity(CLE_DEVISE, devise.code))

    /** Crée les catégories par défaut au premier lancement. */
    suspend fun initialiser() = verrouInit.withLock {
        if (dao.nombreCategories() > 0) return@withLock
        dao.insererCategories(
            listOf(
                CategorieEntity(nom = getString(Res.string.categorie_defaut_alimentation), icone = Icone.COURSES.name, couleur = 0, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.COURSES).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_logement), icone = Icone.MAISON.name, couleur = 1, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.MAISON).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_transport), icone = Icone.BUS.name, couleur = 2, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.BUS).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_factures), icone = Icone.ENERGIE.name, couleur = 3, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.ENERGIE).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_loisirs), icone = Icone.FETE.name, couleur = 4, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.FETE).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_sante), icone = Icone.SANTE.name, couleur = 5, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.SANTE).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_shopping), icone = Icone.SHOPPING.name, couleur = 6, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.SHOPPING).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_epargne), icone = Icone.EPARGNE.name, couleur = 5, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.EPARGNE.code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_autres_depenses), icone = Icone.DIVERS.name, couleur = -1, type = TypeFlux.DEPENSE, enveloppe = Enveloppe.parDefaut(Icone.DIVERS).code),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_salaire), icone = Icone.TRAVAIL.name, couleur = 0, type = TypeFlux.REVENU),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_activite_annexe), icone = Icone.ORDINATEUR.name, couleur = 1, type = TypeFlux.REVENU),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_cadeaux), icone = Icone.CADEAU.name, couleur = 2, type = TypeFlux.REVENU),
                CategorieEntity(nom = getString(Res.string.categorie_defaut_autres_revenus), icone = Icone.EPARGNE.name, couleur = -1, type = TypeFlux.REVENU),
            )
        )
    }

    private companion object {
        const val CLE_DEVISE = "devise"
        const val CLE_VISION_BOARD = "vision_board_fait"
        const val CLE_METHODE_EPARGNE = "methode_epargne"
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

/** Nombre de mois de [premier] à [dernier] qui suivent la première opération enregistrée ([debutDonnees]). */
internal fun moisCouverts(premier: Mois, dernier: Mois, debutDonnees: Long?): Int {
    if (debutDonnees == null) return 0
    var n = 0
    var m = premier
    while (m.premierJour <= dernier.premierJour) {
        if (m.dernierJour >= debutDonnees) n++
        m = m.suivant()
    }
    return n
}
