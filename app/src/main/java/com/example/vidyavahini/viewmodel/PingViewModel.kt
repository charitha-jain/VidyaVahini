package com.example.vidyavahini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.vidyavahini.data.BusPing
import com.example.vidyavahini.data.VahiniRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PingViewModel(private val repository: VahiniRepository) : ViewModel() {

    fun pingsForRoute(routeId: Int): StateFlow<List<BusPing>> =
        repository.getPingsForRoute(routeId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun latestPing(routeId: Int): StateFlow<BusPing?> =
        repository.getLatestPing(routeId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val recentPings: StateFlow<List<BusPing>> = repository.getRecentPings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sendPing(routeId: Int, stopName: String, pingType: String, note: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.insertPing(
                BusPing(routeId = routeId, stopName = stopName, pingType = pingType, note = note)
            )
            onComplete()
        }
    }

    /** Simulate ETA in minutes based on stop index difference */
    fun calculateEta(stops: List<String>, lastSeenStop: String, myStop: String): Int {
        val lastIndex = stops.indexOf(lastSeenStop)
        val myIndex = stops.indexOf(myStop)
        if (lastIndex == -1 || myIndex == -1 || myIndex <= lastIndex) return 0
        val stopsAway = myIndex - lastIndex
        return stopsAway * 5 // simulate 5 min per stop
    }
}

class PingViewModelFactory(private val repository: VahiniRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
