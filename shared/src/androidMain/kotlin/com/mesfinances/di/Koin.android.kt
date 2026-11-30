package com.mesfinances.di

import androidx.room.Room
import com.mesfinances.data.AppDatabase
import com.mesfinances.data.NOM_BASE
import com.mesfinances.data.construire
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val modulePlateforme: Module = module {
    single<AppDatabase> {
        val contexte = androidContext()
        Room.databaseBuilder<AppDatabase>(
            context = contexte,
            name = contexte.getDatabasePath(NOM_BASE).absolutePath,
        ).construire()
    }
}
