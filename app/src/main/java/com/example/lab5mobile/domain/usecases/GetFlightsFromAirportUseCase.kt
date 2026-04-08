package com.example.lab5mobile.domain.usecases

import com.example.lab5mobile.domain.models.Flight
import com.example.lab5mobile.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow

class GetFlightsFromAirportUseCase(
    private val repository: FlightRepository
) {
    operator fun invoke(iataCode: String): Flow<List<Flight>> {
        return repository.getFlightsFromAirport(iataCode)
    }
}