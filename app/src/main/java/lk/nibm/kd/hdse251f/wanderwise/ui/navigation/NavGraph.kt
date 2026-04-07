package lk.nibm.kd.hdse251f.wanderwise.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.auth.AuthViewModel
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.auth.LoginScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.auth.RegisterScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.dashboard.DashboardScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.itinerary.ItineraryScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.journal.AddEditJournalScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.journal.JournalScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.place.AddEditPlaceScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.place.PlaceDetailsScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.place.PlaceSearchScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.place.ReviewPlaceScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.settings.SettingsScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip.CreateTripScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip.EditTripScreen
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.trip.TripDetailsScreen

@Composable
fun WanderWiseNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel(),
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
    ) {
        // ── Auth ──
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // ── Dashboard ──
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                authViewModel = authViewModel,
                onTripClick = { tripId -> navController.navigate(Screen.TripDetails.createRoute(tripId)) },
                onCreateTrip = { navController.navigate(Screen.CreateTrip.route) },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                },
                onDiscoverPlaces = { navController.navigate(Screen.PlaceSearch.route) }
            )
        }

        // ── Trip CRUD ──
        composable(Screen.CreateTrip.route) {
            CreateTripScreen(
                onTripCreated = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TripDetails.route,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
            TripDetailsScreen(
                tripId = tripId,
                onBack = { navController.popBackStack() },
                onEditTrip = { navController.navigate(Screen.EditTrip.createRoute(tripId)) },
                onViewJournal = { navController.navigate(Screen.Journal.createRoute(tripId)) },
                onViewItinerary = { navController.navigate(Screen.Itinerary.createRoute(tripId)) },
                onSearchPlaces = { navController.navigate(Screen.PlaceSearch.route) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditTrip.route,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
            EditTripScreen(
                tripId = tripId,
                onTripUpdated = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Itinerary ──
        composable(
            route = Screen.Itinerary.route,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
            ItineraryScreen(
                tripId = tripId,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Journal ──
        composable(
            route = Screen.Journal.route,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
            JournalScreen(
                tripId = tripId,
                onBack = { navController.popBackStack() },
                onAddEntry = { navController.navigate(Screen.AddEditJournal.createRoute(tripId)) },
                onEditEntry = { entryId -> navController.navigate(Screen.AddEditJournal.createRoute(tripId, entryId)) }
            )
        }

        composable(
            route = Screen.AddEditJournal.route,
            arguments = listOf(
                navArgument("tripId") { type = NavType.LongType },
                navArgument("entryId") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
            val entryId = backStackEntry.arguments?.getLong("entryId")?.takeIf { it > 0 }
            AddEditJournalScreen(
                tripId = tripId,
                entryId = entryId,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Places ──
        composable(Screen.PlaceSearch.route) {
            PlaceSearchScreen(
                onBack = { navController.popBackStack() },
                onPlaceClick = { placeId -> navController.navigate(Screen.PlaceDetails.createRoute(placeId)) },
                onAddPlace = { navController.navigate(Screen.AddEditPlace.createRoute()) }
            )
        }

        composable(
            route = Screen.PlaceDetails.route,
            arguments = listOf(navArgument("placeId") { type = NavType.LongType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getLong("placeId") ?: 0L
            PlaceDetailsScreen(
                placeId = placeId,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Screen.AddEditPlace.createRoute(placeId)) },
                onReview = { navController.navigate(Screen.ReviewPlace.createRoute(placeId)) }
            )
        }

        composable(
            route = Screen.AddEditPlace.route,
            arguments = listOf(navArgument("placeId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getLong("placeId")?.takeIf { it > 0 }
            AddEditPlaceScreen(
                placeId = placeId,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ReviewPlace.route,
            arguments = listOf(navArgument("placeId") { type = NavType.LongType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getLong("placeId") ?: 0L
            ReviewPlaceScreen(
                placeId = placeId,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Settings ──
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                }
            )
        }
    }
}
