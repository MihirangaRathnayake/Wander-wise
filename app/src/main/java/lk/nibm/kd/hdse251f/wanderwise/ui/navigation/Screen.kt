package lk.nibm.kd.hdse251f.wanderwise.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")
    data object CreateTrip : Screen("create_trip")
    data object TripDetails : Screen("trip_details/{tripId}") {
        fun createRoute(tripId: Long) = "trip_details/$tripId"
    }
    data object EditTrip : Screen("edit_trip/{tripId}") {
        fun createRoute(tripId: Long) = "edit_trip/$tripId"
    }
    data object Journal : Screen("journal/{tripId}") {
        fun createRoute(tripId: Long) = "journal/$tripId"
    }
    data object AddEditJournal : Screen("add_edit_journal/{tripId}?entryId={entryId}") {
        fun createRoute(tripId: Long, entryId: Long? = null) =
            if (entryId != null) "add_edit_journal/$tripId?entryId=$entryId"
            else "add_edit_journal/$tripId"
    }
    data object Settings : Screen("settings")
    data object PlaceSearch : Screen("place_search")
    data object PlaceDetails : Screen("place_details/{placeId}") {
        fun createRoute(placeId: Long) = "place_details/$placeId"
    }
    data object AddEditPlace : Screen("add_edit_place?placeId={placeId}") {
        fun createRoute(placeId: Long? = null) =
            if (placeId != null) "add_edit_place?placeId=$placeId"
            else "add_edit_place"
    }
    data object Itinerary : Screen("itinerary/{tripId}") {
        fun createRoute(tripId: Long) = "itinerary/$tripId"
    }
    data object ReviewPlace : Screen("review_place/{placeId}") {
        fun createRoute(placeId: Long) = "review_place/$placeId"
    }
}

