package com.example.lab5mobile.domain.usecases

import com.example.lab5mobile.domain.models.AirportSuggestion
import com.example.lab5mobile.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow

class GetAirportSuggestionsUseCase(
    private val repository: FlightRepository
) {
    operator fun invoke(query: String): Flow<List<AirportSuggestion>> {
        return if (query.length >= 2) {
            repository.searchAirports(query)
        } else {
            emptyFlow()
        }
    }

    private fun <T> emptyFlow(): Flow<List<T>> = kotlinx.coroutines.flow.flow {
        emit(emptyList())
    }
}