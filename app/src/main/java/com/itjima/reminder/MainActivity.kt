package com.itjima.reminder

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.itjima.reminder.ui.alert.AlertScreen
import com.itjima.reminder.ui.edit.EditScreen
import com.itjima.reminder.ui.home.HomeScreen
import com.itjima.reminder.ui.permission.PermissionContext
import com.itjima.reminder.ui.permission.PermissionScreen
import com.itjima.reminder.ui.theme.ItjimaTheme

private object Routes {
    const val HOME = "home"
    const val EDIT = "edit/{todoId}"
    const val PERMISSION = "permission?context={context}"
    const val ALERT = "alert/{todoId}"

    fun edit(todoId: Long) = "edit/$todoId"
    fun permission(context: String) = "permission?context=$context"
    fun alert(todoId: Long) = "alert/$todoId"
}

private const val EXTRA_TODO_ID = "todoId"

class MainActivity : ComponentActivity() {

    private var deepLinkTodoId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkTodoId = extractTodoId(intent)

        setContent {
            ItjimaTheme {
                ItjimaApp(
                    deepLinkTodoId = deepLinkTodoId,
                    onDeepLinkConsumed = { deepLinkTodoId = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkTodoId = extractTodoId(intent)
    }

    private fun extractTodoId(intent: Intent): Long? {
        val id = intent.getLongExtra(EXTRA_TODO_ID, -1L)
        return if (id != -1L) id else null
    }
}

@Composable
private fun ItjimaApp(
    deepLinkTodoId: Long?,
    onDeepLinkConsumed: () -> Unit,
) {
    val app = LocalContext.current.applicationContext as ItjimaApplication

    val startAtOnboarding by produceState<Boolean?>(initialValue = null) {
        app.settingsStore.hasSeenOnboarding.collect { seen -> value = !seen }
    }
    val onboardingResolved = startAtOnboarding ?: return

    val navController = rememberNavController()

    LaunchedEffect(deepLinkTodoId) {
        if (deepLinkTodoId != null) {
            navController.navigate(Routes.alert(deepLinkTodoId))
            onDeepLinkConsumed()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        NavHost(
            navController = navController,
            startDestination = if (onboardingResolved) Routes.permission("onboarding") else Routes.HOME,
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onAddClick = { navController.navigate(Routes.edit(0L)) },
                    onItemClick = { id -> navController.navigate(Routes.edit(id)) },
                    onSettingsClick = { navController.navigate(Routes.permission("settings")) },
                )
            }
            composable(
                route = Routes.EDIT,
                arguments = listOf(navArgument("todoId") { type = NavType.LongType }),
            ) { backStackEntry ->
                val todoId = backStackEntry.arguments?.getLong("todoId") ?: 0L
                EditScreen(todoId = todoId, onDone = { navController.popBackStack() })
            }
            composable(
                route = Routes.PERMISSION,
                arguments = listOf(navArgument("context") { type = NavType.StringType; defaultValue = "settings" }),
            ) { backStackEntry ->
                val contextArg = backStackEntry.arguments?.getString("context") ?: "settings"
                val permissionContext = if (contextArg == "onboarding") {
                    PermissionContext.ONBOARDING
                } else {
                    PermissionContext.SETTINGS
                }
                PermissionScreen(
                    context = permissionContext,
                    onDone = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }
            composable(
                route = Routes.ALERT,
                arguments = listOf(navArgument("todoId") { type = NavType.LongType }),
            ) { backStackEntry ->
                val todoId = backStackEntry.arguments?.getLong("todoId") ?: 0L
                AlertScreen(
                    todoId = todoId,
                    onDone = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}
