package com.example.bikerentingapp.repository

import com.example.bikerentingapp.model.Bike
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.model.BikeSize
import com.example.bikerentingapp.model.BikeSizeAdult
import com.example.bikerentingapp.model.BikeSizeKid
import com.example.bikerentingapp.model.BikeWithBrand
import com.example.bikerentingapp.model.Brand
import com.example.bikerentingapp.network.BikesApiService
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject


class BikeRepository @Inject constructor(
    private val apiService: BikesApiService
) {
    // Brands
    var brands: List<Brand> = emptyList()
        private set

    // Bike Categories
    var bikeCategories: List<BikeCategory> = emptyList()
        private set

    // Bikes
    var roadBikes: List<Bike> = emptyList()
        private set
    var mountainBikes: List<Bike> = emptyList()
        private set
    var hybridBikes: List<Bike> = emptyList()
        private set
    var gravelBikes: List<Bike> = emptyList()
        private set
    var kidsBikes: List<Bike> = emptyList()
        private set

    // Bike Sizes
    var roadBikeSizes: List<BikeSizeAdult> = emptyList()
        private set
    var mountainBikeSizes: List<BikeSizeAdult> = emptyList()
        private set
    var hybridBikeSizes: List<BikeSizeAdult> = emptyList()
        private set
    var gravelBikeSizes: List<BikeSizeAdult> = emptyList()
        private set
    var kidsBikeSizes: List<BikeSizeKid> = emptyList()
        private set

    // Inside BikeRepository.kt

    // 1. A single list of ALL bikes joined with their Brands
    val bikesWithBrands: List<BikeWithBrand>
        get() = (roadBikes + mountainBikes + hybridBikes + gravelBikes + kidsBikes).map { bike ->
            BikeWithBrand(
                bike = bike,
                brand = brands.find { it.id == bike.brandId } ?: brands.first()
            )
        }

    // 2. A single list of ALL sizes using the polymorphic interface
    val allBikeSizes: List<BikeSize>
        get() = roadBikeSizes + mountainBikeSizes + hybridBikeSizes + gravelBikeSizes + kidsBikeSizes

    suspend fun loadData() = coroutineScope {
        // Get all requests at the same time
        val brandsDeferred = async { apiService.getAllBrands() }
        val bikeCategoriesDeferred = async { apiService.getAllBikeCategories() }
        val roadBikesDeferred = async { apiService.getAllRoadBikes() }
        val mountainBikesDeferred = async { apiService.getAllMountainBikes() }
        val hybridBikesDeferred = async { apiService.getAllHybridBikes() }
        val gravelBikesDeferred = async { apiService.getAllGravelBikes() }
        val kidsBikesDeferred = async { apiService.getAllKidsBikes() }
        val roadBikeSizeDeferred = async { apiService.getAllRoadBikeSizes() }
        val mountainBikeSizeDeferred = async { apiService.getAllMountainBikeSizes() }
        val hybridBikeSizeDeferred = async { apiService.getAllHybridBikeSizes() }
        val gravelBikeSizeDeferred = async { apiService.getAllGravelBikeSizes() }
        val kidsBikeSizeDeferred = async { apiService.getAllKidsBikeSizes() }

        // Wait until all of them to finished
        brands = brandsDeferred.await()
        bikeCategories = bikeCategoriesDeferred.await()
        roadBikes = roadBikesDeferred.await()
        mountainBikes = mountainBikesDeferred.await()
        hybridBikes = hybridBikesDeferred.await()
        gravelBikes = gravelBikesDeferred.await()
        kidsBikes = kidsBikesDeferred.await()
        roadBikeSizes = roadBikeSizeDeferred.await()
        mountainBikeSizes = mountainBikeSizeDeferred.await()
        hybridBikeSizes = hybridBikeSizeDeferred.await()
        gravelBikeSizes = gravelBikeSizeDeferred.await()
        kidsBikeSizes = kidsBikeSizeDeferred.await()
    }
}