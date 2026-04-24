package com.example.lab5mobile.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab5mobile.data.database.AppDatabase
import com.example.lab5mobile.data.datastore.PreferencesDataStore
import com.example.lab5mobile.data.repository.FlightRepositoryImpl
import com.example.lab5mobile.domain.usecases.*
import com.example.lab5mobile.ui.theme.FlightSearchAppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var preferencesDataStore: PreferencesDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        preferencesDataStore = PreferencesDataStore(this)

        val database = AppDatabase.getDatabase(this)
        val repository = FlightRepositoryImpl(
            airportDao = database.airportDao(),
            favoriteDao = database.favoriteDao()
        )

        val getAirportSuggestionsUseCase = GetAirportSuggestionsUseCase(repository)
        val getFlightsFromAirportUseCase = GetFlightsFromAirportUseCase(repository)
        val getFavoriteFlightsUseCase = GetFavoriteFlightsUseCase(repository)
        val addFavoriteUseCase = AddFavoriteUseCase(repository)
        val removeFavoriteUseCase = RemoveFavoriteUseCase(repository)
        val isFavoriteUseCase = IsFavoriteUseCase(repository)

        val viewModelFactory = FlightSearchViewModelFactory(
            getAirportSuggestionsUseCase = getAirportSuggestionsUseCase,
            getFlightsFromAirportUseCase = getFlightsFromAirportUseCase,
            getFavoriteFlightsUseCase = getFavoriteFlightsUseCase,
            addFavoriteUseCase = addFavoriteUseCase,
            removeFavoriteUseCase = removeFavoriteUseCase,
            isFavoriteUseCase = isFavoriteUseCase
        )

        setContent {
            FlightSearchAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: FlightSearchViewModel = viewModel(factory = viewModelFactory)
                    FlightSearchScreen(viewModel = viewModel)
                }
            }
        }

        CoroutineScope(Dispatchers.IO).launch {
            launch(Dispatchers.Main) {
                kotlinx.coroutines.delay(100)
            }
        }
    }

    override fun onPause() {
        super.onPause()
    }
}

class FlightSearchViewModelFactory(
    private val getAirportSuggestionsUseCase: GetAirportSuggestionsUseCase,
    private val getFlightsFromAirportUseCase: GetFlightsFromAirportUseCase,
    private val getFavoriteFlightsUseCase: GetFavoriteFlightsUseCase,
    private val addFavoriteUseCase: AddFavoriteUseCase,
    private val removeFavoriteUseCase: RemoveFavoriteUseCase,
    private val isFavoriteUseCase: IsFavoriteUseCase
) : androidx.lifecycle.ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
            return FlightSearchViewModel(
                getAirportSuggestionsUseCase = getAirportSuggestionsUseCase,
                getFlightsFromAirportUseCase = getFlightsFromAirportUseCase,
                getFavoriteFlightsUseCase = getFavoriteFlightsUseCase,
                addFavoriteUseCase = addFavoriteUseCase,
                removeFavoriteUseCase = removeFavoriteUseCase,
                isFavoriteUseCase = isFavoriteUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}