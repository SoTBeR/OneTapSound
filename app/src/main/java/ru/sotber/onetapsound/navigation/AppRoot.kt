package ru.sotber.onetapsound.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ru.sotber.onetapsound.ui.screens.home.HomeScreen
import ru.sotber.onetapsound.ui.screens.settings.SecretSettingsScreen

private const val TRANSITION_DURATION_MS = 220

@Composable
fun AppRoot() {
    val backStack = rememberNavBackStack(AppRoute.Home)

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = {
            fadeIn(tween(TRANSITION_DURATION_MS)) togetherWith
                fadeOut(tween(TRANSITION_DURATION_MS))
        },
        popTransitionSpec = {
            fadeIn(tween(TRANSITION_DURATION_MS)) togetherWith
                fadeOut(tween(TRANSITION_DURATION_MS))
        },
        entryProvider = entryProvider {
            entry<AppRoute.Home> {
                HomeScreen(
                    onOpenSecretSettings = {
                        if (backStack.lastOrNull() != AppRoute.SecretSettings) {
                            backStack.add(AppRoute.SecretSettings)
                        }
                    },
                )
            }
            entry<AppRoute.SecretSettings> {
                SecretSettingsScreen(
                    onNavigateBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
        },
    )
}
