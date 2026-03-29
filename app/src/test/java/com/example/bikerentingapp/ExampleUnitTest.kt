package com.example.bikerentingapp

import com.example.bikerentingapp.data.DataSource
import com.example.bikerentingapp.model.Bike
import com.example.bikerentingapp.viewmodel.BikeRentalViewModel
import org.junit.Test

import org.junit.Assert.*
import org.junit.Before

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class BikeRentalViewModelTest {

    private lateinit var viewModel: BikeRentalViewModel
    private lateinit var dataSource: DataSource

    @Before
    fun setup() {
        viewModel = BikeRentalViewModel()
        dataSource = DataSource()
    }

    @Test
    fun priceCalculation_adultNonElectric_1day() {
        viewModel.setIsAdult(true)
        viewModel.setBike(dataSource.hybridBikes.first { !it.electric })
        viewModel.setNumOfDays(1)

        assertEquals(70.0, viewModel.uiState.value.priceTotal, 0.0)
    }

    @Test
    fun priceCalculation_adultElectric_3days() {
        viewModel.setIsAdult(true)
        viewModel.setBike(dataSource.hybridBikes.first { it.electric })
        viewModel.setNumOfDays(3)

        assertEquals(315.0, viewModel.uiState.value.priceTotal, 0.0)
    }

    @Test
    fun priceCalculation_childNonElectric_2days() {
        viewModel.setIsAdult(false)
        viewModel.setBike(dataSource.kidsBikes.first { !it.electric })
        viewModel.setNumOfDays(2)

        assertEquals(98.0, viewModel.uiState.value.priceTotal, 0.0)
    }
}