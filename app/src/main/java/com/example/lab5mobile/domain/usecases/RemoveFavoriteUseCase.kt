package com.example.lab5mobile.domain.usecases

import com.example.lab5mobile.domain.repository.FlightRepository

class RemoveFavoriteUseCase(
    private val repository: FlightRepository
) {
    suspend operator fun invoke(departureCode: String, destinationCode: String) {
        repository.removeFavorite(departureCode, destinationCode)
    }
}