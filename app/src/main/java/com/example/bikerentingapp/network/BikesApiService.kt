package com.example.bikerentingapp.network

import com.example.bikerentingapp.model.Bike
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.model.BikeSizeAdult
import com.example.bikerentingapp.model.BikeSizeKid
import com.example.bikerentingapp.model.Brand
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query



interface BikesApiService {
    @GET("brands") suspend fun getAllBrands(): List<Brand>
    @GET("bikeCategories") suspend fun getAllBikeCategories(): List<BikeCategory>
    @GET("roadBikeSizes") suspend fun getAllRoadBikeSizes(): List<BikeSizeAdult>
    @GET("mountainBikeSizes") suspend fun getAllMountainBikeSizes(): List<BikeSizeAdult>
    @GET("hybridBikeSizes") suspend fun getAllHybridBikeSizes(): List<BikeSizeAdult>
    @GET("gravelBikeSizes") suspend fun getAllGravelBikeSizes(): List<BikeSizeAdult>
    @GET("kidsBikeSizes") suspend fun getAllKidsBikeSizes(): List<BikeSizeKid>
    @GET("roadBikes") suspend fun getAllRoadBikes(): List<Bike>
    @GET("mountainBikes") suspend fun getAllMountainBikes(): List<Bike>
    @GET("hybridBikes") suspend fun getAllHybridBikes(): List<Bike>
    @GET("gravelBikes") suspend fun getAllGravelBikes(): List<Bike>
    @GET("kidsBikes") suspend fun getAllKidsBikes(): List<Bike>
}
