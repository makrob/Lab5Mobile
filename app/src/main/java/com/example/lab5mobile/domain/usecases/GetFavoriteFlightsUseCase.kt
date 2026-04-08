package com.example.lab5mobile.domain.usecases

import com.example.lab5mobile.domain.models.FavoriteFlight
import com.example.lab5mobile.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow

class GetFavoriteFlightsUseCase(
    private val repository: FlightRepository
) {
    operator fun invoke(): Flow<List<FavoriteFlight>> {
        return repository.getFavoriteFlights()
    }
}