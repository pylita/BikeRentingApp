package com.example.bikerentingapp

import android.app.Activity
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bikerentingapp.screens.CategoryScreen
import com.example.bikerentingapp.screens.DetailScreen
import com.example.bikerentingapp.screens.HomeScreen
import com.example.bikerentingapp.screens.DateInfoScreen
import com.example.bikerentingapp.screens.PaymentScreen
import com.example.bikerentingapp.screens.SummaryScreen
import com.example.bikerentingapp.viewmodel.BikeRentalViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bikerentingapp.R

/*enum class BikeRentingScreen(@StringRes val title: Int) {
    Home(title = R.string.home),
    DateInfo(title = R.string.date_info),
    Category(title = R.string.category),
    Detail(title = R.string.detail),
    Summary(title = R.string.summary),
    Payment(title = R.string.payment)
}

 */
enum class BikeRentingScreen(@StringRes val title: Int) {
    Home(R.string.home),
    DateInfo(R.string.date_info),
    Category(R.string.category),
    Detail(R.string.detail),
    Summary(R.string.summary),
    Payment(R.string.payment)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BikeRentingAppBar(
    //currentScreen: BikeRentingScreen,
    modifier: Modifier = Modifier
) {

    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        navigationIcon = {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.bike_icon),
                    contentDescription = stringResource(R.string.bike_logo),
                    modifier = Modifier.size(48.dp),
                    contentScale = ContentScale.Fit
                )
            }
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BikeRentingApp(
    // Use hiltViewModel() so Hilt can inject the Repository into the ViewModel
    viewModel: BikeRentalViewModel = hiltViewModel(),
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { BikeRentingAppBar() }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BikeRentingScreen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            // --- HOME SCREEN ---
            composable(route = BikeRentingScreen.Home.name) {
                HomeScreen(
                    onStartButtonClicked = { navController.navigate(BikeRentingScreen.DateInfo.name) },
                    onCancelButtonClicked = {
                        viewModel.resetSelection()
                        (context as Activity).finish()
                    }
                )
            }

            // --- DATE & USER INFO SCREEN ---
            composable(route = BikeRentingScreen.DateInfo.name) {
                DateInfoScreen(
                    uiState = uiState,
                    onDateChange = { viewModel.setStartDate(it) },
                    onDurationChange = { viewModel.setNumOfDays(it) },
                    ageGroup = viewModel.ageOptions,
                    onAgeGroupChange = { selected ->
                        viewModel.setIsAdult(selected == "Adult")
                    },
                    onAgeChange = { viewModel.setAge(it) },
                    onHeightChange = { viewModel.setHeight(it) },
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Category.name) },
                    onPreviousButtonClicked = { navController.popBackStack() }
                )
            }

            // --- CATEGORY SELECTION SCREEN ---
            composable(route = BikeRentingScreen.Category.name) {
                CategoryScreen(
                    uiState = uiState,
                    onCategoryChange = { viewModel.setCategory(it) },
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Detail.name) },
                    onPreviousButtonClicked = { navController.popBackStack() }
                )
            }

            // --- BIKE & SIZE DETAIL SCREEN ---
            composable(route = BikeRentingScreen.Detail.name) {
                DetailScreen(
                    uiState = uiState,
                    powerTypeGroup = viewModel.powerTypeOptions,
                    onPowerTypeGroupChange = { option ->
                        val type = when (option) {
                            "Non-Electrical" -> 1
                            "Electrical" -> 2
                            else -> 0
                        }
                        viewModel.setPowerType(type)
                    },
                    onBikeChoiceChange = { viewModel.setBike(it) },
                    onBikeSizeChange = { viewModel.setBikeSize(it) },
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Summary.name) },
                    onPreviousButtonClicked = { navController.popBackStack() }
                )
            }

            // --- SUMMARY SCREEN ---
            composable(route = BikeRentingScreen.Summary.name) {
                SummaryScreen(
                    uiState = uiState,
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Payment.name) },
                    onPreviousButtonClicked = { navController.popBackStack() }
                )
            }

            // --- PAYMENT SCREEN ---
            composable(route = BikeRentingScreen.Payment.name) {
                PaymentScreen(
                    priceTotal = uiState.priceTotal,
                    onHomeClicked = {
                        viewModel.resetSelection()
                        navController.popBackStack(BikeRentingScreen.Home.name, inclusive = false)
                    },
                    onPayButtonClicked = {
                        // Typically you'd process payment here
                        viewModel.resetSelection()
                        navController.popBackStack(BikeRentingScreen.Home.name, inclusive = false)
                    },
                    onPreviousButtonClicked = { navController.popBackStack() }
                )
            }
        }
    }
}

