package com.example.lab5mobile.domain.repository

import com.example.lab5mobile.domain.models.AirportSuggestion
import com.example.lab5mobile.domain.models.FavoriteFlight
import com.example.lab5mobile.domain.models.Flight
import kotlinx.coroutines.flow.Flow

interface FlightRepository {
    fun searchAirports(query: String): Flow<List<AirportSuggestion>>
    fun getFlightsFromAirport(iataCode: String): Flow<List<Flight>>
    fun getFavoriteFlights(): Flow<List<FavoriteFlight>>
    suspend fun addFavorite(departureCode: String, destinationCode: String)
    suspend fun removeFavorite(departureCode: String, destinationCode: String)
    fun isFavorite(departureCode: String, destinationCode: String): Flow<Boolean>
    suspend fun getAirportByCode(iataCode: String): AirportSuggestion?
}