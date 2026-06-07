package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.PersonEntity
import com.example.data.repository.RabbitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RabbitViewModel(
    application: Application,
    private val repository: RabbitRepository
) : AndroidViewModel(application) {

    val weeklyPersons: StateFlow<List<PersonEntity>> = repository.getPersons("weekly")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val monthlyPersons: StateFlow<List<PersonEntity>> = repository.getPersons("monthly")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val yearlyPersons: StateFlow<List<PersonEntity>> = repository.getPersons("yearly")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isNewYearResetDetected = MutableStateFlow(false)
    val isNewYearResetDetected: StateFlow<Boolean> = _isNewYearResetDetected.asStateFlow()

    init {
        checkNewYearReset()
    }

    private fun checkNewYearReset() {
        viewModelScope.launch {
            val wasReset = repository.checkAndResetNewYear()
            if (wasReset) {
                _isNewYearResetDetected.value = true
            }
        }
    }

    fun dismissResetNotification() {
        _isNewYearResetDetected.value = false
    }

    fun addPerson(name: String, period: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addPerson(name, period)
        }
    }

    fun incrementCount(person: PersonEntity) {
        viewModelScope.launch {
            repository.updateCount(person, person.count + 1)
        }
    }

    fun decrementCount(person: PersonEntity) {
        viewModelScope.launch {
            if (person.count > 0) {
                repository.updateCount(person, person.count - 1)
            }
        }
    }

    fun deletePerson(person: PersonEntity) {
        viewModelScope.launch {
            repository.deletePerson(person)
        }
    }

    fun clearPeriod(period: String) {
        viewModelScope.launch {
            repository.clearPeriod(period)
        }
    }

    fun forceResetAll() {
        viewModelScope.launch {
            repository.forceNewYearReset()
        }
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getDatabase(application)
                    val repository = RabbitRepository(database.personDao(), database.metadataDao())
                    return RabbitViewModel(application, repository) as T
                }
            }
        }
    }
}
