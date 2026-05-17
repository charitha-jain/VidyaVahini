package com.example.vidyavahini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.vidyavahini.data.Route
import com.example.vidyavahini.data.VahiniRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RouteViewModel(private val repository: VahiniRepository) : ViewModel() {

    val allRoutes: StateFlow<List<Route>> = repository.allRoutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addRoute(name: String, stops: String) {
        viewModelScope.launch {
            repository.insertRoute(Route(name = name, stops = stops))
        }
    }

    fun seedDefaultRoutes() {
        viewModelScope.launch {
            if (repository.allRoutes.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList()).value.isEmpty()) {
                repository.insertRoute(Route(name = "Ramanagara → RVCE", stops = "Ramanagara,Bidadi,Kengeri,NICE Road,RVCE"))
                repository.insertRoute(Route(name = "Tumkur → BMS College", stops = "Tumkur,Nelamangala,Peenya,Yeshwantpur,BMS College"))
                repository.insertRoute(Route(name = "Anekal → Christ University", stops = "Anekal,Electronic City,Silk Board,Koramangala,Christ University"))
                repository.insertRoute(Route(name = "Doddaballapur → DSCE", stops = "Doddaballapur,Yelahanka,Hebbal,Mekhri Circle,DSCE"))
            }
        }
    }
}

class RouteViewModelFactory(private val repository: VahiniRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RouteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RouteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
