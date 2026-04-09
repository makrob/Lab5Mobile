package com.example.lab5mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab5mobile.domain.models.AirportSuggestion
import com.example.lab5mobile.domain.models.FavoriteFlight
import com.example.lab5mobile.domain.models.Flight
import com.example.lab5mobile.domain.usecases.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FlightSearchViewModel(
    private val getAirportSuggestionsUseCase: GetAirportSuggestionsUseCase,
    private val getFlightsFromAirportUseCase: GetFlightsFromAirportUseCase,
    private val getFavoriteFlightsUseCase: GetFavoriteFlightsUseCase,
    private val addFavoriteUseCase: AddFavoriteUseCase,
    private val removeFavoriteUseCase: RemoveFavoriteUseCase,
    private val isFavoriteUseCase: IsFavoriteUseCase
) : ViewModel() {

    data class UIState(
        val searchQuery: String = "",
        val suggestions: List<AirportSuggestion> = emptyList(),
        val flights: List<Flight> = emptyList(),
        val favoriteFlights: List<FavoriteFlight> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val showSuggestions: Boolean = false,
        val selectedAirport: AirportSuggestion? = null,
        val errorCode: String? = null
    )

    private val _uiState = MutableStateFlow(UIState())
    val uiState: StateFlow<UIState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, showSuggestions = query.isNotEmpty()) }

        if (query.length >= 2) {
            viewModelScope.launch {
                getAirportSuggestionsUseCase(query).collect { suggestions ->
                    _uiState.update { state ->
                        state.copy(suggestions = suggestions)
                    }
                }
            }
        } else {
            _uiState.update { it.copy(suggestions = emptyList()) }
            if (query.isEmpty()) {
                loadFavoriteFlights()
            }
        }
    }

    fun selectAirport(airport: AirportSuggestion) {
        _uiState.update {
            it.copy(
                searchQuery = airport.iataCode,
                selectedAirport = airport,
                showSuggestions = false,
                suggestions = emptyList()
            )
        }
        searchFlights(airport.iataCode)
    }

    fun searchFlights(iataCode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                getFlightsFromAirportUseCase(iataCode).collect { flights ->
                    _uiState.update { state ->
                        state.copy(
                            flights = flights,
                            isLoading = false,
                            favoriteFlights = emptyList()
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "loading_flights_error",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun loadFavoriteFlights() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                getFavoriteFlightsUseCase().collect { favorites ->
                    _uiState.update { state ->
                        state.copy(
                            favoriteFlights = favorites,
                            flights = emptyList(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "loading_favorite_error",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun toggleFavorite(flight: Flight) {
        viewModelScope.launch {
            try {
                if (flight.isFavorite) {
                    removeFavoriteUseCase(flight.departureAirport.iataCode, flight.arrivalAirport.iataCode)
                    _uiState.update { state ->
                        state.copy(
                            flights = state.flights.map { f ->
                                if (f.flightId == flight.flightId) {
                                    f.copy(isFavorite = false)
                                } else f
                            }
                        )
                    }
                } else {
                    addFavoriteUseCase(flight.departureAirport.iataCode, flight.arrivalAirport.iataCode)
                    _uiState.update { state ->
                        state.copy(
                            flights = state.flights.map { f ->
                                if (f.flightId == flight.flightId) {
                                    f.copy(isFavorite = true)
                                } else f
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    error = "update_favorite_error"
                )}
            }
        }
    }

    fun deleteFavorite(favorite: FavoriteFlight) {
        viewModelScope.launch {
            try {
                removeFavoriteUseCase(favorite.departureCode, favorite.destinationCode)
                loadFavoriteFlights()
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    error = "error_remove_favorite"
                )}
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}