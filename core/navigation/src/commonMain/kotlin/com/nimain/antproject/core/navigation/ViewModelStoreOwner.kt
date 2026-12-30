package com.nimain.antproject.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

@Composable
fun rememberViewModelStoreOwner(key: Any): ViewModelStoreOwner {
    val owner =
        remember(key) {
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        }

    DisposableEffect(owner) {
        onDispose { owner.viewModelStore.clear() }
    }

    return owner
}
