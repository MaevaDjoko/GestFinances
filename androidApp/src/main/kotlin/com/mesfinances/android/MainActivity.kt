package com.mesfinances.android

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mesfinances.App
import com.mesfinances.di.initKoin
import org.koin.android.ext.koin.androidContext

class MesFinancesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@MesFinancesApp) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}
