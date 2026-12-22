package com.example.lab2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab2.model.Character
import com.example.lab2.model.MyListable
import com.example.lab2.model.Planet
import com.example.lab2.repository.AppRepository
import com.example.lab2.repository.AppRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppRepository = AppRepositoryImpl(application)

    private val _text = MutableStateFlow("Profile")
    val textUi: StateFlow<String> = _text.asStateFlow()
    
    private val _items = MutableStateFlow<List<MyListable>>(emptyList())
    val items: StateFlow<List<MyListable>> = _items.asStateFlow()

    private val _planets = MutableStateFlow<List<Planet>>(emptyList())
    val planets: StateFlow<List<Planet>> = _planets.asStateFlow()
    
    init {
        loadItems()
    }

    private fun loadItems() {
        viewModelScope.launch {
            repository.getItems().collectLatest { list ->
                _items.value = list
                _planets.value = list.filterIsInstance<Planet>()
            }
        }
    }

    fun changeText() {
        _text.value = "The text has been changed via the ViewModel!"
    }

    fun addPlanet(name: String, climate: String) {
        viewModelScope.launch {
            repository.addPlanet(name, climate)
        }
    }

    fun updatePlanet(planet: Planet, name: String, climate: String) {
        viewModelScope.launch {
            repository.updatePlanet(planet.id, name, climate)
        }
    }

    fun deletePlanet(planet: Planet) {
        viewModelScope.launch {
            repository.deletePlanet(planet)
        }
    }

    fun addCharacter(name: String, species: String, planetId: Int?) {
        viewModelScope.launch {
            repository.addCharacter(name, species, planetId)
        }
    }

    fun updateCharacter(character: Character, name: String, species: String, planetId: Int?) {
        viewModelScope.launch {
            repository.updateCharacter(character.id, name, species, planetId)
        }
    }

    fun deleteCharacter(character: Character) {
        viewModelScope.launch {
            repository.deleteCharacter(character)
        }
    }
}
