package com.example.lab5mobile.domain.usecases

import com.example.lab5mobile.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow

class IsFavoriteUseCase(
    private val repository: FlightRepository
) {
    operator fun invoke(departureCode: String, destinationCode: String): Flow<Boolean> {
        return repository.isFavorite(departureCode, destinationCode)
    }
}