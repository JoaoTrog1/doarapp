package com.doar.app.navigator

import androidx.navigation.NavOptions
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class NavigationCommand {
    data object NavigateUp : NavigationCommand()
    data class NavigateTo(val route: String, val options: NavOptions? = null) : NavigationCommand()
}

@Singleton
class AppNavigator @Inject constructor() {
    private val _commands = Channel<NavigationCommand>(Channel.UNLIMITED)
    val commands = _commands.receiveAsFlow()

    fun navigateUp() {
        _commands.trySend(NavigationCommand.NavigateUp)
    }

    fun navigateTo(route: String, options: NavOptions? = null) {
        _commands.trySend(NavigationCommand.NavigateTo(route, options))
    }
}