package com.mesfinances.di

import androidx.room.Room
import com.mesfinances.data.AppDatabase
import com.mesfinances.data.NOM_BASE
import com.mesfinances.data.construire
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual val modulePlateforme: Module = module {
    single<AppDatabase> {
        Room.databaseBuilder<AppDatabase>(name = "${dossierDocuments()}/$NOM_BASE").construire()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun dossierDocuments(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "Dossier Documents introuvable" }
}
