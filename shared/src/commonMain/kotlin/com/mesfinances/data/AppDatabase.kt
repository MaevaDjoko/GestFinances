package com.mesfinances.data

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [
        CategorieEntity::class, TransactionEntity::class, BudgetEntity::class,
        ReglageEntity::class, RecurrenceEntity::class, ObjectifEntity::class,
    ],
    version = 4,
    autoMigrations = [
        // v2 : opérations récurrentes (nouvelle table + colonne transactions.recurrenceId).
        AutoMigration(from = 1, to = 2),
        // v3 : objectifs du vision board (nouvelle table).
        AutoMigration(from = 2, to = 3),
        // v4 : emojis remplacés par des icônes Material (voir MIGRATION_3_4).
    ],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): FinancesDao
}

// Implémenté automatiquement par Room (KSP) pour chaque plateforme.
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

const val NOM_BASE = "mes_finances.db"

fun RoomDatabase.Builder<AppDatabase>.construire(): AppDatabase =
    setDriver(BundledSQLiteDriver())
        .addMigrations(MIGRATION_3_4)
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
