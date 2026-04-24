package com.example.lab5mobile.domain.models

data class Flight(
    val flightId: String,
    val departureAirport: AirportSuggestion,
    val arrivalAirport: AirportSuggestion,
    val isFavorite: Boolean = false
)