package com.example.bikerentingapp.viewmodel

import android.util.Log
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikerentingapp.R
import com.example.bikerentingapp.model.Bike
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.model.BikeSize
import com.example.bikerentingapp.model.BikeSizeAdult
import com.example.bikerentingapp.model.BikeSizeKid
import com.example.bikerentingapp.model.BikeWithBrand
import com.example.bikerentingapp.model.Brand
import com.example.bikerentingapp.repository.BikeRepository
import com.example.bikerentingapp.ui.screens.BikeRentalUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class BikeRentalViewModel @Inject constructor(
    private val repository: BikeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BikeRentalUiState())
    val uiState: StateFlow<BikeRentalUiState> = _uiState.asStateFlow()

    val ageOptions = listOf("Adult", "Child")
    val powerTypeOptions = listOf("All", "Non-Electrical", "Electrical")

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                repository.loadData()

                Log.d("BikeVM", "Categories: ${repository.bikeCategories.size}")
                Log.d("BikeVM", "Road bikes: ${repository.roadBikes.size}")
                // Use IDs from your JSON (5 = KidsBike)
                val defaultCategory = repository.bikeCategories.firstOrNull { it.id != "5" }

                _uiState.update { it.copy(
                    currentCategories = repository.bikeCategories,
                    customerSelection = it.customerSelection.copy(category = defaultCategory)
                )}

                updateBikes()
                updateBikeSizes()
                updatePriceTotal()
            } catch (e: Exception) {
                Log.e("BikeVM", "Error loading data", e)
            }
        }
    }

    fun setCategory(newCategory: BikeCategory) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(category = newCategory)) }
        updateBikes()
        updateBikeSizes()
    }

    // MAPS IDs to Objects: Converts Bike (brandId: "1") to BikeWithBrand (Trek)
    fun updateBikes() {
        val selection = _uiState.value.customerSelection
        val catId = selection.category?.id ?: "1"

        val rawList = when (catId) {
            "1" -> repository.roadBikes
            "2" -> repository.mountainBikes
            "3" -> repository.hybridBikes
            "4" -> repository.gravelBikes
            else -> repository.kidsBikes
        }

        val filtered = rawList.filter { bike ->
            when (selection.showBikesOfType) {
                1 -> !bike.electric
                2 -> bike.electric
                else -> true
            }
        }.map { bike ->
            // Join Bike with its Brand info
            val brand = repository.brands.find { it.id == bike.brandId } ?: Brand(
                "0",
                "Unknown",
                ""
            )
            BikeWithBrand(bike, brand)
        }

        _uiState.update { it.copy(currentBikes = filtered) }
    }

    fun updateBikeSizes() {
        val selection = _uiState.value.customerSelection
        val catId = selection.category?.id ?: "1"

        val sizeList: List<BikeSize> = if (catId == "5") repository.kidsBikeSizes else {
            when (catId) {
                "1" -> repository.roadBikeSizes
                "2" -> repository.mountainBikeSizes
                "3" -> repository.hybridBikeSizes
                else -> repository.gravelBikeSizes
            }
        }

        val recommended = sizeRecommendation(selection.height, sizeList)

        _uiState.update { it.copy(
            currentBikeSizes = sizeList,
            recommendedBikeSize = recommended,
            customerSelection = it.customerSelection.copy(bikeSize = recommended)
        )}
    }

    private fun sizeRecommendation(userHeight: Int, list: List<BikeSize>): BikeSize? {
        if (list.isEmpty()) return null
        return list.find { userHeight in it.heightFrom until it.heightTo } ?: list.last()
    }

    // Logic for price calculation based on JSON fields
    fun updatePriceTotal() {
        _uiState.update { state ->
            val bike = state.customerSelection.bikeWithBrand?.bike
            val days = state.customerSelection.numberOfDays
            if (bike == null) return@update state

            var price = bike.pricePerDay * days
            // Custom business logic can still apply here
            state.copy(priceTotal = price)
        }
    }

    // Add setters for UI
    fun setAge(newAge: Int) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(age = newAge)) }
    }


    fun resetSelection() {
        // Resets UI State to default values
        _uiState.value = BikeRentalUiState(
            currentCategories = repository.bikeCategories // Keep the loaded categories
        )
        // Re-run defaults
        val defaultCategory = repository.bikeCategories.firstOrNull { it.id != "5" }
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(category = defaultCategory)) }
        updateBikes()
        updateBikeSizes()
        updatePriceTotal()
    }
    fun setBike(choice: BikeWithBrand) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(bikeWithBrand = choice)) }
        updatePriceTotal()
    }

    fun setHeight(h: Int) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(height = h)) }
        updateBikeSizes()
    }

    fun setStartDate(d: java.util.Date) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(startDate = d)) }
    }

    fun setNumOfDays(n: Int) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(numberOfDays = n)) }
        updatePriceTotal()
    }

    fun setPowerType(type: Int) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(showBikesOfType = type)) }
        updateBikes()
    }

    fun setBikeSize(s: BikeSize) {
        _uiState.update { it.copy(customerSelection = it.customerSelection.copy(bikeSize = s)) }
    }

    fun setIsAdult(isAdult: Boolean) {
        _uiState.update { state ->
            state.copy(
                customerSelection = state.customerSelection.copy(
                    isAdult = isAdult,
                    height = if (isAdult) 175 else 120,
                )
            )
        }

        val filteredCategories = if (isAdult) {
            repository.bikeCategories.filter { it.id != "5" } // remove Kids
        } else {
            repository.bikeCategories.filter { it.id == "5" } // only Kids
        }

        val newCategory = filteredCategories.firstOrNull()

        _uiState.update {
            it.copy(
                currentCategories = filteredCategories,
                customerSelection = it.customerSelection.copy(category = newCategory)
            )
        }

        // Keep rest of logic
        updateBikes()
        updateBikeSizes()
    }
}

