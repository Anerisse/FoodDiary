package com.example.fooddiary.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class SearchResponse(
    val products: List<Product> = emptyList()
)

@Serializable
data class Product(
    @SerialName("product_name") val productName: String? = null,
    val brands: String? = null,
    @SerialName("nutriments") val nutriments: Nutriments? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    val code: String? = null
)

@Serializable
data class Nutriments(
    @SerialName("energy-kcal_100g") val energyKcal: Double? = null
)


interface OpenFoodFactsService {
    @GET("cgi/search.pl")
    suspend fun searchProducts(
        @Query("search_terms") query: String,
        @Query("search_simple") simple: Int = 1,
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): SearchResponse
}