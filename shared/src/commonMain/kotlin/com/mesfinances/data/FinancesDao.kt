package com.mesfinances.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FinancesDao {

    // ---- Catégories ----
    @Query("SELECT * FROM categories ORDER BY type, id")
    fun categories(): Flow<List<CategorieEntity>>

    @Query(
        """
        SELECT c.id, c.nom, c.icone, c.couleur, c.type, c.enveloppe,
               (SELECT COUNT(*) FROM transactions t WHERE t.categorieId = c.id)
             + (SELECT COUNT(*) FROM recurrences r WHERE r.categorieId = c.id)
             + (SELECT COUNT(*) FROM porte_monnaies p WHERE p.categorieId = c.id) AS utilisations
        FROM categories c
        ORDER BY c.type, c.id
        """
    )
    fun categoriesAvecUtilisation(): Flow<List<CategorieUtilisation>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun nombreCategories(): Int

    @Insert
    suspend fun insererCategories(categories: List<CategorieEntity>)

    @Upsert
    suspend fun enregistrerCategorie(categorie: CategorieEntity): Long

    @Query(
        """
        SELECT (SELECT COUNT(*) FROM transactions WHERE categorieId = :id)
             + (SELECT COUNT(*) FROM recurrences WHERE categorieId = :id)
             + (SELECT COUNT(*) FROM porte_monnaies WHERE categorieId = :id)
        """
    )
    suspend fun utilisationsCategorie(id: Long): Int

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun supprimerCategorie(id: Long)

    // ---- Transactions ----
    @Query(
        """
        SELECT t.id, t.montant, t.type, t.categorieId, t.note, t.jour, t.recurrenceId,
               c.nom AS categorieNom, c.icone AS categorieIcone, c.couleur AS categorieCouleur
        FROM transactions t JOIN categories c ON c.id = t.categorieId
        WHERE t.jour BETWEEN :debut AND :fin
        ORDER BY t.jour DESC, t.id DESC
        """
    )
    fun transactionsEntre(debut: Long, fin: Long): Flow<List<TransactionDetaillee>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun transaction(id: Long): TransactionEntity?

    @Upsert
    suspend fun enregistrerTransaction(transaction: TransactionEntity)

    @Insert
    suspend fun insererTransactions(transactions: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun supprimerTransaction(id: Long)

    @Query("SELECT COALESCE(SUM(CASE WHEN type = 1 THEN montant ELSE -montant END), 0) FROM transactions")
    fun soldeTotal(): Flow<Long>

    @Query(
        """
        SELECT c.id AS categorieId, c.nom, c.icone, c.couleur, SUM(t.montant) AS total
        FROM transactions t JOIN categories c ON c.id = t.categorieId
        WHERE t.type = :type AND t.jour BETWEEN :debut AND :fin
        GROUP BY c.id
        ORDER BY total DESC
        """
    )
    fun totauxParCategorie(type: Int, debut: Long, fin: Long): Flow<List<TotalCategorie>>

    @Query(
        """
        SELECT c.id AS categorieId, c.nom, c.icone, c.couleur, c.enveloppe,
               SUM(CASE WHEN t.recurrenceId IS NULL THEN 0 ELSE t.montant END) AS fixe,
               SUM(CASE WHEN t.recurrenceId IS NULL THEN t.montant ELSE 0 END) AS variable
        FROM transactions t JOIN categories c ON c.id = t.categorieId
        WHERE t.type = 0 AND t.jour BETWEEN :debut AND :fin
        GROUP BY c.id
        ORDER BY variable DESC
        """
    )
    fun depensesParCategorie(debut: Long, fin: Long): Flow<List<DepenseCategorie>>

    @Query("SELECT COALESCE(SUM(montant), 0) FROM transactions WHERE type = 1 AND jour BETWEEN :debut AND :fin")
    fun revenusEntre(debut: Long, fin: Long): Flow<Long>

    /** Date de la toute première opération enregistrée, null si aucune. */
    @Query("SELECT MIN(jour) FROM transactions")
    fun premierJour(): Flow<Long?>

    // ---- Récurrences ----
    @Query(
        """
        SELECT r.id, r.montant, r.type, r.categorieId, r.note, r.frequence, r.depart, r.prochainRang, r.active,
               c.nom AS categorieNom, c.icone AS categorieIcone, c.couleur AS categorieCouleur
        FROM recurrences r JOIN categories c ON c.id = r.categorieId
        ORDER BY r.active DESC, r.type DESC, r.montant DESC
        """
    )
    fun recurrences(): Flow<List<RecurrenceDetaillee>>

    @Query("SELECT * FROM recurrences WHERE id = :id")
    suspend fun recurrence(id: Long): RecurrenceEntity?

    @Query("SELECT * FROM recurrences WHERE active = 1")
    suspend fun recurrencesActives(): List<RecurrenceEntity>

    @Insert
    suspend fun insererRecurrence(recurrence: RecurrenceEntity): Long

    @Upsert
    suspend fun enregistrerRecurrence(recurrence: RecurrenceEntity)

    @Query("DELETE FROM recurrences WHERE id = :id")
    suspend fun supprimerRecurrence(id: Long)

    /** Insère les échéances générées et avance le compteur, de façon atomique. */
    @Transaction
    suspend fun genererEcheances(recurrence: RecurrenceEntity, echeances: List<TransactionEntity>) {
        insererTransactions(echeances)
        enregistrerRecurrence(recurrence.copy(prochainRang = recurrence.prochainRang + echeances.size))
    }

    // ---- Budgets ----
    @Query("SELECT * FROM budgets")
    fun budgets(): Flow<List<BudgetEntity>>

    @Upsert
    suspend fun enregistrerBudget(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE categorieId = :categorieId")
    suspend fun supprimerBudget(categorieId: Long)

    // ---- Vision board ----
    @Query("SELECT * FROM objectifs ORDER BY horizon, id")
    fun objectifs(): Flow<List<ObjectifEntity>>

    @Upsert
    suspend fun enregistrerObjectif(objectif: ObjectifEntity)

    @Query("DELETE FROM objectifs WHERE id = :id")
    suspend fun supprimerObjectif(id: Long)

    @Query("SELECT * FROM objectifs WHERE id = :id")
    suspend fun objectif(id: Long): ObjectifEntity?

    // ---- Porte-monnaie ----
    @Query(
        """
        SELECT p.id, COALESCE(o.titre, p.nom) AS nom, COALESCE(o.icone, p.icone) AS icone, c.couleur, c.nom AS categorieNom,
               COALESCE(o.montantCible, p.cible) AS cible, p.echeance, p.annuel, p.categorieId, p.objectifId,
               (SELECT COALESCE(SUM(t.montant), 0) FROM transactions t WHERE t.porteMonnaieId = p.id)
             - (SELECT COALESCE(SUM(r.montant), 0) FROM paiements_porte_monnaie r WHERE r.porteMonnaieId = p.id) AS solde,
               (SELECT MAX(t.jour) FROM transactions t WHERE t.porteMonnaieId = p.id) AS dernierVersement
        FROM porte_monnaies p
        JOIN categories c ON c.id = p.categorieId
        LEFT JOIN objectifs o ON o.id = p.objectifId
        ORDER BY p.objectifId IS NOT NULL, p.echeance
        """
    )
    fun porteMonnaies(): Flow<List<PorteMonnaieDetaille>>

    @Query("SELECT * FROM porte_monnaies WHERE id = :id")
    suspend fun porteMonnaie(id: Long): PorteMonnaieEntity?

    @Query("SELECT * FROM porte_monnaies WHERE objectifId = :objectifId")
    suspend fun porteMonnaieDeLObjectif(objectifId: Long): PorteMonnaieEntity?

    @Upsert
    suspend fun enregistrerPorteMonnaie(porteMonnaie: PorteMonnaieEntity): Long

    @Query("DELETE FROM porte_monnaies WHERE id = :id")
    suspend fun supprimerPorteMonnaie(id: Long)

    @Insert
    suspend fun insererPaiement(paiement: PaiementPorteMonnaieEntity)

    /** Enregistre un paiement et, pour une dépense annuelle, reporte l'échéance d'un an. */
    @Transaction
    suspend fun regler(paiement: PaiementPorteMonnaieEntity, porteMonnaie: PorteMonnaieEntity) {
        insererPaiement(paiement)
        enregistrerPorteMonnaie(porteMonnaie)
    }

    // ---- Réglages ----
    @Query("SELECT valeur FROM reglages WHERE cle = :cle")
    fun reglage(cle: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enregistrerReglage(reglage: ReglageEntity)

    @Query("DELETE FROM reglages WHERE cle = :cle")
    suspend fun supprimerReglage(cle: String)
}
