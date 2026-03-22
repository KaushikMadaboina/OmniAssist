package com.omniassist.shared.presentation

import androidx.compose.ui.window.ComposeUIViewController
import com.omniassist.shared.di.SharedDi
import platform.UIKit.UIViewController

fun createOmniViewController(): UIViewController {
    SharedDi.init(null)
    return ComposeUIViewController { OmniApp() }
}
