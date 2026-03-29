package com.example.bikerentingapp.viewmodel

import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikerentingapp.R
import com.example.bikerentingapp.data.DataSource
import com.example.bikerentingapp.model.Bike
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.model.BikeSize
import com.example.bikerentingapp.ui.screens.BikeRentalUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Date

class BikeRentalViewModel: ViewModel()  {
    // Datasource som inneholder alle syklene, kategoriene og størrelsene:
    val dataSource: DataSource = DataSource()

    private val _uiState = MutableStateFlow(BikeRentalUiState())
    val uiState: StateFlow<BikeRentalUiState> = _uiState.asStateFlow()

    val ageOptions = listOf<String>("Adult", "Child")
    val powerTypeOptions = listOf<String>("All", "Non-Electrical", "Electrical")

    init {
        setDefaultHeight()
        updateCategories()
        updateBikes()
        updateBikeSizes()
        updatePriceTotal()
    }

    fun setStartDate(newDate: Date) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    startDate = newDate
                )
            )
        }
    }

    fun setNumOfDays(duration: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    numberOfDays = duration
                )
            )
        }
        updatePriceTotal()
    }

    fun setHeight(newHeight: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    height = newHeight
                )
            )
        }
        updateBikeSizes()
    }


    fun setIsAdult(isAdult: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    isAdult = isAdult
                )
            )
        }
        setDefaultHeight()
        updateCategories()
        updatePriceTotal()
    }

    fun setAge(newAge: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    age = newAge
                )
            )
        }
    }

    fun setCategory(newCategory: BikeCategory) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    category = newCategory
                )
            )
        }
        updateBikes()
        updateBikeSizes()
    }

    fun updateCategories() {
        _uiState.update {currentState ->

            val isAdult = currentState.customerSelection.isAdult

            val categories = if (isAdult) {
                BikeCategory.entries.filter { it != BikeCategory.KidsBike }
            } else {
                listOf(BikeCategory.KidsBike)
            }

            currentState.copy(
                currentCategories = categories
            )
        }
    }

    fun setDefaultHeight() {
        _uiState.update {currentState ->

            val isAdult = currentState.customerSelection.isAdult

            val defaultHeight = if (isAdult) {
                175
            } else {
                120
            }

            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    height = defaultHeight
                )
            )
        }
    }

    fun setElBikeChoice(powerType: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    showBikesOfType = powerType
                )
            )
        }
        updateBikes()
        updateBikeSizes()
        updatePriceTotal()
    }


    fun updateBikes() {
        _uiState.update { currentState ->

            val category = currentState.customerSelection.category
            val powerType = currentState.customerSelection.showBikesOfType

            val bikesFromCategory = when (category) {
                BikeCategory.Road -> dataSource.roadBikes
                BikeCategory.Mountain -> dataSource.mountainBikes
                BikeCategory.Hybrid -> dataSource.hybridBikes
                BikeCategory.Gravel -> dataSource.gravelBikes
                else -> dataSource.kidsBikes
            }

            val filteredBikes = when (powerType) {
                1 -> bikesFromCategory.filter { !it.electric }
                2 -> bikesFromCategory.filter { it.electric }
                else -> bikesFromCategory
            }


            currentState.copy(
                currentBikes = filteredBikes
            )

        }
    }

    fun setBike(newBike: Bike) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    bike = newBike
                )
            )
        }

        updatePriceTotal()
    }

    fun updateBikeSizes() {
        _uiState.update { currentState ->

            val category = currentState.customerSelection.category

            val userHeight = currentState.customerSelection.height

            val bikeSizeList = when (category) {
                BikeCategory.Road -> dataSource.roadBikeSizes
                BikeCategory.Mountain -> dataSource.mountainBikeSizes
                BikeCategory.Hybrid -> dataSource.hybridBikeSizes
                BikeCategory.Gravel -> dataSource.gravelBikeSizes
                else -> dataSource.kidsBikeSizes
            }

            val sizeRecommendation = sizeRecommendation(userHeight, bikeSizeList)

            currentState.copy(
                currentBikeSizes = bikeSizeList,
                recommendedBikeSize = sizeRecommendation,
                customerSelection = currentState.customerSelection.copy(
                    bikeSize = sizeRecommendation
                )
            )
        }
    }

    fun sizeRecommendation(userHeight: Int,bikeSizeList: List<BikeSize>): BikeSize{
        var recommendedSize: BikeSize = bikeSizeList.first()

        for (bikeSize in bikeSizeList) {
            if((bikeSize.heightFrom <= userHeight) && (userHeight < bikeSize.heightTo)) {
                recommendedSize = bikeSize
            }
            else if(userHeight > bikeSize.heightTo){
                recommendedSize = bikeSizeList.last()
            }
        }

        return recommendedSize
    }

    fun setBikeSize(newBikeSize: BikeSize) {
        _uiState.update { currentState ->
            currentState.copy(
                customerSelection = currentState.customerSelection.copy(
                    bikeSize = newBikeSize
                )
            )
        }
    }

    fun updatePriceTotal() {
        _uiState.update { currentState ->

            val isElBike = currentState.customerSelection.bike.electric
            val isAdult = currentState.customerSelection.isAdult
            val numOfDays = currentState.customerSelection.numberOfDays

            val basePricePerDay = 70
            var finalPrice = (basePricePerDay * numOfDays).toDouble()

            // Electrical bike price: finalPrice * 1.5
            if (isElBike) {
                finalPrice *= 1.5
            }
            // Kid bike price: finalPrice * 0.7
            if (!isAdult) {
                finalPrice *= 0.7
            }

            currentState.copy(
                priceTotal = finalPrice
            )
        }
    }

    fun resetSelection() {
        _uiState.value = BikeRentalUiState()
        updateCategories()
        updateBikes()
        updateBikeSizes()
        updatePriceTotal()
    }
}