package com.example.lab5mobile.data.repository

import com.example.lab5mobile.data.database.dao.AirportDao
import com.example.lab5mobile.data.database.dao.FavoriteDao
import com.example.lab5mobile.data.database.entities.AirportEntity
import com.example.lab5mobile.data.database.entities.FavoriteEntity
import com.example.lab5mobile.domain.models.AirportSuggestion
import com.example.lab5mobile.domain.models.FavoriteFlight
import com.example.lab5mobile.domain.models.Flight
import com.example.lab5mobile.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FlightRepositoryImpl(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) : FlightRepository {

    override fun searchAirports(query: String): Flow<List<AirportSuggestion>> {
        return airportDao.searchAirports(query).map { airports ->
            airports.map { airport ->
                AirportSuggestion(
                    iataCode = airport.iata_code,
                    name = airport.name,
                    passengers = airport.passengers
                )
            }
        }
    }

    override fun getFlightsFromAirport(iataCode: String): Flow<List<Flight>> {
        return flow {
            val allAirports = airportDao.getAllAirports().first()

            val favorites = favoriteDao.getAllFavorites().first()

            val flights = allAirports
                .filter { airport -> airport.iata_code != iataCode }
                .map { destination ->
                    val isFav = favorites.any { favorite ->
                        favorite.departure_code == iataCode &&
                                favorite.destination_code == destination.iata_code
                    }

                    Flight(
                        flightId = "${iataCode}${destination.iata_code}",
                        departureAirport = AirportSuggestion(
                            iataCode = iataCode,
                            name = getAirportName(allAirports, iataCode),
                            passengers = getAirportPassengers(allAirports, iataCode)
                        ),
                        arrivalAirport = AirportSuggestion(
                            iataCode = destination.iata_code,
                            name = destination.name,
                            passengers = destination.passengers
                        ),
                        isFavorite = isFav
                    )
                }
                .sortedByDescending { it.arrivalAirport.passengers }

            emit(flights)
        }
    }

    override fun getFavoriteFlights(): Flow<List<FavoriteFlight>> {
        return flow {
            val favorites = favoriteDao.getAllFavorites().first()
            val airports = airportDao.getAllAirports().first()

            val favoriteFlights = favorites.map { favorite ->
                FavoriteFlight(
                    departureCode = favorite.departure_code,
                    destinationCode = favorite.destination_code,
                    departureName = getAirportName(airports, favorite.departure_code),
                    destinationName = getAirportName(airports, favorite.destination_code)
                )
            }
            emit(favoriteFlights)
        }
    }

    override suspend fun addFavorite(departureCode: String, destinationCode: String) {
        favoriteDao.addFavorite(
            FavoriteEntity(
                departure_code = departureCode,
                destination_code = destinationCode
            )
        )
    }

    override suspend fun removeFavorite(departureCode: String, destinationCode: String) {
        favoriteDao.removeFavorite(departureCode, destinationCode)
    }

    override fun isFavorite(departureCode: String, destinationCode: String): Flow<Boolean> {
        return favoriteDao.isFavorite(departureCode, destinationCode)
    }

    override suspend fun getAirportByCode(iataCode: String): AirportSuggestion? {
        return airportDao.getAirportByIataCode(iataCode)?.let {
            AirportSuggestion(
                iataCode = it.iata_code,
                name = it.name,
                passengers = it.passengers
            )
        }
    }

    private fun getAirportName(airports: List<AirportEntity>, iataCode: String): String {
        return airports.find { it.iata_code == iataCode }?.name ?: iataCode
    }

    private fun getAirportPassengers(airports: List<AirportEntity>, iataCode: String): Int {
        return airports.find { it.iata_code == iataCode }?.passengers ?: 0
    }
}