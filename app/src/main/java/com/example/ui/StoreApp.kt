package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AddressScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartModal
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReturnPolicyScreen
import com.example.ui.screens.SirenDialog
import com.example.ui.screens.UserOrdersScreen
import com.example.viewmodel.StoreViewModel
import kotlinx.coroutines.launch

@Composable
fun StoreApp(viewModel: StoreViewModel) {
    val isAdminOpen by viewModel.isAdminOpen.collectAsState()
    val isCartOpen by viewModel.isCartOpen.collectAsState()
    val isReturnPolicyOpen by viewModel.isReturnPolicyOpen.collectAsState()
    val isAddressPageOpen by viewModel.isAddressPageOpen.collectAsState()
    val isFavouritesOpen by viewModel.isFavouritesOpen.collectAsState()
    val isUserOrdersOpen by viewModel.isUserOrdersOpen.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val newOrderSiren by viewModel.newOrderSiren.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        if (isAdminOpen) {
            AdminScreen(viewModel = viewModel)
        } else if (selectedTab == "you") {
            AccountScreen(viewModel = viewModel)
        } else {
            HomeScreen(viewModel = viewModel)
        }

        if (isCartOpen) {
            CartModal(viewModel = viewModel, onOrderPlaced = {
                scope.launch {
                    snackbarHostState.showSnackbar("🎉 Order placed successfully! (ஆர்டர் பெறப்பட்டது)")
                }
            })
        }

        if (isAddressPageOpen) {
            AddressScreen(viewModel = viewModel)
        }

        if (isFavouritesOpen) {
            FavouritesScreen(viewModel = viewModel)
        }

        if (isUserOrdersOpen) {
            UserOrdersScreen(viewModel = viewModel)
        }

        if (isReturnPolicyOpen) {
            ReturnPolicyScreen(viewModel = viewModel)
        }

        newOrderSiren?.let { order ->
            SirenDialog(order = order, viewModel = viewModel)
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
