package com.mesfinances

import androidx.compose.ui.window.ComposeUIViewController
import com.mesfinances.di.initKoin
import platform.UIKit.UIViewController

private var koinDemarre = false

/** Point d'entrée appelé depuis Swift (ContentView.swift). */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    if (!koinDemarre) {
        initKoin()
        koinDemarre = true
    }
    return ComposeUIViewController { App() }
}
