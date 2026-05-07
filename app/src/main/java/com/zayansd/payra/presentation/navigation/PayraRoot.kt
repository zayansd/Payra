package com.zayansd.payra.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zayansd.payra.presentation.analytics.AnalyticsRoute
import com.zayansd.payra.presentation.auth.AuthViewModel
import com.zayansd.payra.presentation.auth.OnboardingScreen
import com.zayansd.payra.presentation.home.HomeRoute
import com.zayansd.payra.presentation.payments.PaymentDetailsRoute
import com.zayansd.payra.presentation.payments.PaymentsRoute
import com.zayansd.payra.presentation.profile.ProfileRoute
import com.zayansd.payra.presentation.qr.MyQrRoute
import com.zayansd.payra.presentation.qr.ScanQrRoute
import com.zayansd.payra.presentation.transfer.RecipientSelectionRoute
import com.zayansd.payra.presentation.transfer.TransactionAuthRoute
import com.zayansd.payra.presentation.transfer.TransferAmountRoute
import com.zayansd.payra.presentation.transfer.TransferSuccessScreen

@Composable
fun PayraRoot(
    viewModel: AuthViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isAuthenticated) {
        if (state.isAuthenticated) {
            navController.navigate(PayraRoutes.Home) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = PayraRoutes.Onboarding
    ) {

        // ── Onboarding / Auth ──────────────────────────────────────────────
        composable(route = PayraRoutes.Onboarding) {
            OnboardingScreen(
                state = state,
                onContinueWithGoogle = { ctx -> viewModel.signInWithGoogle(ctx) },
                onLogin = { ctx -> viewModel.signInWithGoogle(ctx) }
            )
        }

        // ── Home ───────────────────────────────────────────────────────────
        composable(route = PayraRoutes.Home) {
            HomeRoute(
                onOpenSendMoney = { navController.navigate(PayraRoutes.SendRecipient) },
                onOpenScanQr = { navController.navigate(PayraRoutes.ScanQr) },
                onOpenPayments = { navController.navigate(PayraRoutes.Payments) },
                onOpenAnalytics = { navController.navigate(PayraRoutes.Analytics) },
                onOpenProfile = { navController.navigate(PayraRoutes.Profile) }
            )
        }

        // ── Send Money Flow ────────────────────────────────────────────────
        composable(route = PayraRoutes.SendRecipient) {
            RecipientSelectionRoute(
                onRecipientSelected = { recipient ->
                    navController.navigate(PayraRoutes.sendAmount(recipient.id))
                }
            )
        }

        composable(
            route = PayraRoutes.SendAmount,
            arguments = listOf(
                navArgument(name = "recipientId") { type = NavType.StringType }
            )
        ) { backStack ->
            val recipientId = backStack.arguments?.getString("recipientId").orEmpty()
            TransferAmountRoute(
                recipientId = recipientId,
                onContinueToAuth = { rId, amount, note ->
                    navController.navigate(PayraRoutes.txAuth(rId, amount, note))
                }
            )
        }

        composable(
            route = PayraRoutes.TransactionAuth,
            arguments = listOf(
                navArgument(name = "recipientId") { type = NavType.StringType },
                navArgument(name = "amount") { type = NavType.StringType },
                navArgument(name = "note") { type = NavType.StringType }
            )
        ) { backStack ->
            val recipientId = backStack.arguments?.getString("recipientId").orEmpty()
            val amount = Uri.decode(backStack.arguments?.getString("amount").orEmpty())
            val note = Uri.decode(backStack.arguments?.getString("note").orEmpty())
            TransactionAuthRoute(
                recipientId = recipientId,
                amount = amount,
                note = note,
                onSuccess = { recipientName, amt, txId ->
                    navController.navigate(PayraRoutes.sendSuccess(recipientName, amt, txId)) {
                        popUpTo(PayraRoutes.Home)
                    }
                }
            )
        }

        composable(
            route = PayraRoutes.SendSuccess,
            arguments = listOf(
                navArgument(name = "recipientName") { type = NavType.StringType },
                navArgument(name = "amount") { type = NavType.StringType },
                navArgument(name = "txId") { type = NavType.StringType }
            )
        ) { backStack ->
            TransferSuccessScreen(
                recipientName = Uri.decode(backStack.arguments?.getString("recipientName").orEmpty()),
                amount = Uri.decode(backStack.arguments?.getString("amount").orEmpty()),
                transactionId = Uri.decode(backStack.arguments?.getString("txId").orEmpty()),
                onDone = {
                    navController.navigate(PayraRoutes.Home) {
                        popUpTo(PayraRoutes.Home) { inclusive = true }
                    }
                }
            )
        }

        // ── QR ─────────────────────────────────────────────────────────────
        composable(route = PayraRoutes.ScanQr) {
            ScanQrRoute(
                onOpenMyQr = { navController.navigate(PayraRoutes.MyQr) }
            )
        }

        composable(route = PayraRoutes.MyQr) {
            MyQrRoute()
        }

        // ── Payments / Transactions ────────────────────────────────────────
        composable(route = PayraRoutes.Payments) {
            PaymentsRoute(
                onOpenDetails = { txId ->
                    navController.navigate(PayraRoutes.paymentDetails(txId))
                }
            )
        }

        composable(
            route = PayraRoutes.PaymentDetails,
            arguments = listOf(
                navArgument(name = "txId") { type = NavType.StringType }
            )
        ) {
            PaymentDetailsRoute()
        }

        // ── Analytics ──────────────────────────────────────────────────────
        composable(route = PayraRoutes.Analytics) {
            AnalyticsRoute()
        }

        // ── Profile ────────────────────────────────────────────────────────
        composable(route = PayraRoutes.Profile) {
            ProfileRoute(
                onLoggedOut = {
                    navController.navigate(PayraRoutes.Onboarding) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
