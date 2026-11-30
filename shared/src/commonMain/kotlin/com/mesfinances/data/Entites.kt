package com.mesfinances.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Sens d'une opération. */
object TypeFlux {
    const val DEPENSE = 0
    const val REVENU = 1
}

@Entity(tableName = "categories")
data class CategorieEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    /** Nom d'une [com.mesfinances.domain.Icone]. */
    val icone: String,
    /** Index dans la palette catégorielle (0..7), -1 = gris neutre. */
    val couleur: Int,
    val type: Int,
    /** Code de [com.mesfinances.domain.Enveloppe] (catégories de dépense uniquement). */
    @ColumnInfo(defaultValue = "0") val enveloppe: Int = 0,
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategorieEntity::class,
            parentColumns = ["id"],
            childColumns = ["categorieId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = RecurrenceEntity::class,
            parentColumns = ["id"],
            childColumns = ["recurrenceId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = PorteMonnaieEntity::class,
            parentColumns = ["id"],
            childColumns = ["porteMonnaieId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("categorieId"), Index("jour"), Index("recurrenceId"), Index("porteMonnaieId")],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Montant en centimes, toujours positif ; le sens est donné par [type]. */
    val montant: Long,
    val type: Int,
    val categorieId: Long,
    val note: String,
    /** Date en nombre de jours depuis le 1er janvier 1970. */
    val jour: Long,
    /** Opération récurrente qui a généré cette ligne, le cas échéant. */
    @ColumnInfo(defaultValue = "NULL") val recurrenceId: Long? = null,
    /** Porte-monnaie rempli par ce versement, le cas échéant. */
    @ColumnInfo(defaultValue = "NULL") val porteMonnaieId: Long? = null,
)

/**
 * Modèle d'opération répétée (loyer, salaire…). Les échéances échues sont transformées
 * en transactions au lancement de l'appli et à chaque retour au premier plan.
 */
@Entity(
    tableName = "recurrences",
    foreignKeys = [
        ForeignKey(
            entity = CategorieEntity::class,
            parentColumns = ["id"],
            childColumns = ["categorieId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("categorieId")],
)
data class RecurrenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val montant: Long,
    val type: Int,
    val categorieId: Long,
    val note: String,
    /** Code de [com.mesfinances.domain.Frequence]. */
    val frequence: Int,
    /** Date de la première échéance (jours depuis 1970). */
    val depart: Long,
    /** Rang de la prochaine échéance à générer (0 = la première). */
    val prochainRang: Int = 0,
    val active: Boolean = true,
)

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategorieEntity::class,
            parentColumns = ["id"],
            childColumns = ["categorieId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class BudgetEntity(
    @PrimaryKey val categorieId: Long,
    /** Plafond mensuel en centimes. */
    val plafond: Long,
)

/**
 * Porte-monnaie rempli chaque mois : dépense annuelle (assurance, impôts…) ou objectif du vision board.
 * Ses versements sont des opérations de dépense (liées par [TransactionEntity.porteMonnaieId]),
 * son solde = versements − paiements réglés depuis le porte-monnaie.
 */
@Entity(
    tableName = "porte_monnaies",
    foreignKeys = [
        ForeignKey(
            entity = CategorieEntity::class,
            parentColumns = ["id"],
            childColumns = ["categorieId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = ObjectifEntity::class,
            parentColumns = ["id"],
            childColumns = ["objectifId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("categorieId"), Index("objectifId", unique = true)],
)
data class PorteMonnaieEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    /** Nom d'une [com.mesfinances.domain.Icone]. */
    val icone: String,
    /** Montant à atteindre, en centimes. */
    val cible: Long,
    /** Date à laquelle la somme doit être prête (jours depuis 1970). */
    val echeance: Long,
    /** Dépense qui revient chaque année : l'échéance avance d'un an quand elle est réglée. */
    val annuel: Boolean,
    /** Catégorie des opérations de versement (détermine leur enveloppe charges / loisirs / épargne). */
    val categorieId: Long,
    /** Objectif du vision board financé, le cas échéant. */
    val objectifId: Long? = null,
)

/** Dépense réglée avec l'argent d'un porte-monnaie : elle ne compte pas une seconde fois comme dépense. */
@Entity(
    tableName = "paiements_porte_monnaie",
    foreignKeys = [
        ForeignKey(
            entity = PorteMonnaieEntity::class,
            parentColumns = ["id"],
            childColumns = ["porteMonnaieId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("porteMonnaieId")],
)
data class PaiementPorteMonnaieEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val porteMonnaieId: Long,
    val montant: Long,
    val jour: Long,
)

/** Objectif du vision board (voiture, maison, voyage…). */
@Entity(tableName = "objectifs")
data class ObjectifEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titre: String,
    /** Nom d'une [com.mesfinances.domain.Icone]. */
    val icone: String,
    /** Code de [com.mesfinances.domain.Horizon]. */
    val horizon: Int,
    /** Montant visé en centimes ; null tant que l'objectif n'est pas chiffré. */
    val montantCible: Long? = null,
)

@Entity(tableName = "reglages")
data class ReglageEntity(
    @PrimaryKey val cle: String,
    val valeur: String,
)

/** Transaction jointe à sa catégorie. */
data class TransactionDetaillee(
    val id: Long,
    val montant: Long,
    val type: Int,
    val categorieId: Long,
    val note: String,
    val jour: Long,
    val categorieNom: String,
    val categorieIcone: String,
    val categorieCouleur: Int,
    val recurrenceId: Long?,
)

/** Opération récurrente jointe à sa catégorie. */
data class RecurrenceDetaillee(
    val id: Long,
    val montant: Long,
    val type: Int,
    val categorieId: Long,
    val note: String,
    val frequence: Int,
    val depart: Long,
    val prochainRang: Int,
    val active: Boolean,
    val categorieNom: String,
    val categorieIcone: String,
    val categorieCouleur: Int,
)

/** Catégorie avec son nombre d'utilisations (opérations + récurrences). */
data class CategorieUtilisation(
    val id: Long,
    val nom: String,
    /** Nom d'une [com.mesfinances.domain.Icone]. */
    val icone: String,
    val couleur: Int,
    val type: Int,
    val enveloppe: Int,
    val utilisations: Int,
)

/** Total par catégorie sur une période. */
data class TotalCategorie(
    val categorieId: Long,
    val nom: String,
    /** Nom d'une [com.mesfinances.domain.Icone]. */
    val icone: String,
    val couleur: Int,
    val total: Long,
)

/** Dépenses d'une catégorie sur une période, séparées entre fixes (récurrences) et variables. */
data class DepenseCategorie(
    val categorieId: Long,
    val nom: String,
    /** Nom d'une [com.mesfinances.domain.Icone]. */
    val icone: String,
    val couleur: Int,
    /** Code de [com.mesfinances.domain.Enveloppe]. */
    val enveloppe: Int,
    /** Opérations générées par une récurrence (loyer, abonnements…). */
    val fixe: Long,
    /** Toutes les autres opérations. */
    val variable: Long,
)

/** Porte-monnaie avec son solde ; nom, icône et cible suivent l'objectif du vision board s'il y en a un. */
data class PorteMonnaieDetaille(
    val id: Long,
    val nom: String,
    /** Nom d'une [com.mesfinances.domain.Icone]. */
    val icone: String,
    val couleur: Int,
    val categorieNom: String,
    val cible: Long,
    val echeance: Long,
    val annuel: Boolean,
    val categorieId: Long,
    val objectifId: Long?,
    /** Versements − paiements, en centimes. */
    val solde: Long,
    /** Jour du dernier versement, null si aucun. */
    val dernierVersement: Long?,
)
