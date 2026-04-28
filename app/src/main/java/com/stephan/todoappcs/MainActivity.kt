package com.stephan.todoappcs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.stephan.todoappcs.data.local.AppDatabase
import com.stephan.todoappcs.data.repository.TacheRepository
import com.stephan.todoappcs.ui.screens.*
import com.stephan.todoappcs.ui.theme.TodoAppCSTheme
import com.stephan.todoappcs.viewmodel.TacheViewModel
import com.stephan.todoappcs.viewmodel.TacheViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoAppCSTheme {
                // Initialisation de la chaîne Room → Repository → ViewModel
                val database   = AppDatabase.getInstance(applicationContext)
                val repository = TacheRepository(database.tacheDao())
                val viewModel: TacheViewModel = viewModel(
                    factory = TacheViewModelFactory(repository)
                )
                AppNavigation(viewModel)
            }
        }
    }
}

// ─── Routes de navigation ───────────────────────────────────────────────
sealed class Ecran(val route: String) {
    object Liste        : Ecran("liste")
    object Ajout        : Ecran("ajout")
    object Stats        : Ecran("stats")
    object Modification : Ecran("modification/{id}") {
        fun route(id: Int) = "modification/$id"
    }
}

@Composable
fun AppNavigation(viewModel: TacheViewModel) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = Ecran.Liste.route) {

        composable(Ecran.Liste.route) {
            EcranListe(
                viewModel             = viewModel,
                onNavigateToAjout     = { navController.navigate(Ecran.Ajout.route) },
                onNavigateToModification = { id ->
                    navController.navigate(Ecran.Modification.route(id))
                },
                onNavigateToStats = { navController.navigate(Ecran.Stats.route) }
            )
        }

        composable(Ecran.Ajout.route) {
            EcranAjout(
                viewModel      = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route     = Ecran.Modification.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id") ?: return@composable
            EcranModification(
                tacheId        = id,
                viewModel      = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Ecran.Stats.route) {
            EcranStats(
                viewModel      = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}