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
import com.example.bikerentingapp.data.DataSource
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

enum class BikeRentingScreen(@StringRes val title: Int) {
    Home(title = R.string.home),
    DateInfo(title = R.string.date_info),
    Category(title = R.string.category),
    Detail(title = R.string.detail),
    Summary(title = R.string.summary),
    Payment(title = R.string.payment)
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
    viewModel: BikeRentalViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {

    val context = LocalContext.current
    Scaffold(
        topBar = {
            BikeRentingAppBar(
            )
        }
    ) { innerPadding ->
        val uiState by viewModel.uiState.collectAsState()

        /**
         * A NavHost is a Composable that
         * displays other composable destinations, based on a given route.
         */
        NavHost(
            navController = navController,
            startDestination = BikeRentingScreen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = BikeRentingScreen.Home.name) {
                HomeScreen(
                    onStartButtonClicked = {
                        navController.navigate(BikeRentingScreen.DateInfo.name)
                    },
                    onCancelButtonClicked = {
                        viewModel.resetSelection()
                        (context as Activity).finish()
                    }
                )
            }

            composable(route = BikeRentingScreen.DateInfo.name) {
                //val context = LocalContext.current
                DateInfoScreen(
                    selectedDate = uiState.customerSelection.startDate,
                    onDateChange = { newDate -> viewModel.setStartDate(newDate) },
                    numOfDays = uiState.customerSelection.numberOfDays,
                    onDurationChange = { newDuration -> viewModel.setNumOfDays(newDuration) },
                    isAdult = uiState.customerSelection.isAdult,
                    ageGroup = viewModel.ageOptions,
                    onAgeGroupChange = { selected ->
                        viewModel.setIsAdult(selected == "Adult") },
                    kidAge = uiState.customerSelection.age,
                    onAgeChange = { newAge -> viewModel.setAge(newAge)},
                    height = uiState.customerSelection.height,
                    onHeightChange = { newHeight -> viewModel.setHeight(newHeight)},
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Category.name) },
                    onPreviousButtonClicked = {
                        navController.navigate(BikeRentingScreen.Home.name)
                    },

                )
            }

            composable(route = BikeRentingScreen.Category.name) {
                CategoryScreen(
                    shownCategory = uiState.currentCategories,
                    selectedCategory = uiState.customerSelection.category,
                    onCategoryChange = { newCategory -> viewModel.setCategory(newCategory)},
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Detail.name) },
                    onPreviousButtonClicked = {
                        navController.navigate(BikeRentingScreen.DateInfo.name)
                    }
                )
            }

            composable(route = BikeRentingScreen.Detail.name) {
                DetailScreen(
                    selectedCategory = uiState.customerSelection.category,
                    powerType = uiState.customerSelection.showBikesOfType,
                    powerTypeGroup = viewModel.powerTypeOptions,
                    onPowerTypeGroupChange = { newPowerType -> viewModel.setElBikeChoice(
                        when (newPowerType) {
                            "Non-Electrical" -> 1
                            "Electrical" -> 2
                            else -> 0
                        }
                    )},
                    shownBikeList = uiState.currentBikes,
                    selectedBike = uiState.customerSelection.bike,
                    onBikeChoiceChange = { newBike -> viewModel.setBike(newBike) },
                    recommendedSize = uiState.recommendedBikeSize,
                    shownBikeSizeList = uiState.currentBikeSizes,
                    selectedBikeSize = uiState.customerSelection.bikeSize,
                    onBikeSizeChange = { newBikeSize -> viewModel.setBikeSize(newBikeSize)},
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Summary.name) },
                    onPreviousButtonClicked = {
                        navController.navigate(BikeRentingScreen.Category.name)
                    },
                )
            }

            composable(route = BikeRentingScreen.Summary.name) {
                SummaryScreen(
                    customerSelection = uiState.customerSelection,
                    priceTotal = uiState.priceTotal,
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onNextButtonClicked = { navController.navigate(BikeRentingScreen.Payment.name) },
                    onPreviousButtonClicked = {
                        navController.navigate(BikeRentingScreen.Detail.name)
                    }
                )
            }

            composable(route = BikeRentingScreen.Payment.name) {
                PaymentScreen(
                    priceTotal = uiState.priceTotal,
                    onHomeClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onPayButtonClicked = { navController.navigate(BikeRentingScreen.Home.name) },
                    onPreviousButtonClicked = {
                        navController.navigate(BikeRentingScreen.Detail.name)
                    }
                )
            }
        }
    }
}
