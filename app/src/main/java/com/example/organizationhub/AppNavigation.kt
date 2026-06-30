package com.example.organizationhub

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "signin") {
        composable("signin") {
            SignInScreen(navController)
        }
        composable("signup") {
            SignUpScreen(navController)
        }
        composable("officer_dashboard") {
            OfficerDashboardScreen(navController)
        }

        composable("payment_screen") {
            PaymentScreen(navController = navController, preselectedId = null)
        }

        composable("payment_screen/{collectionId}") { backStackEntry ->
            val passedId = backStackEntry.arguments?.getString("collectionId")
            PaymentScreen(navController = navController, preselectedId = passedId)
        }

        composable("active_collection") {
            ActiveCollectionScreen(
                onUploadClick = { collectionId -> // Catches the dynamic ID string here
                    navController.navigate("payment_screen/$collectionId") // Forwards it to the payment page route
                },
                onLogoutClick = {
                    navController.navigate("signin") { popUpTo(0) }
                }
            )
        }
    }
}