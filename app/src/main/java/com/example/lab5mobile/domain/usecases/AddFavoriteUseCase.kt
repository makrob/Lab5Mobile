package com.example.lab5mobile.domain.usecases

import com.example.lab5mobile.domain.repository.FlightRepository

class AddFavoriteUseCase(
    private val repository: FlightRepository
) {
    suspend operator fun invoke(departureCode: String, destinationCode: String) {
        repository.addFavorite(departureCode, destinationCode)
    }
}