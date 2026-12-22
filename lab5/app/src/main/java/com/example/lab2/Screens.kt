package com.example.lab2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lab2.model.Character
import com.example.lab2.model.HorizontalList
import com.example.lab2.model.Planet
import com.example.lab2.ui.components.CharacterCard
import com.example.lab2.ui.components.HorizontalItem
import com.example.lab2.ui.components.PlanetCard

@Composable
fun ExploreScreen(viewModel: MainViewModel = viewModel()) {
    val innerNav = rememberNavController()

    NavHost(navController = innerNav, startDestination = "explore_main") {
        composable("explore_main") {
            ExploreMain(
                viewModel = viewModel,
                onOpenDetails = { innerNav.navigate("explore_details") }
            )
        }
        composable("explore_details") {
            ExploreDetails(onBack = { innerNav.popBackStack() })
        }
    }
}

@Composable
fun ExploreMain(viewModel: MainViewModel, onOpenDetails: () -> Unit) {
    val items by viewModel.items.collectAsState()
    val planets by viewModel.planets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    var showAddPlanet by remember { mutableStateOf(false) }
    var showAddCharacter by remember { mutableStateOf(false) }
    var editingPlanet by remember { mutableStateOf<Planet?>(null) }
    var editingCharacter by remember { mutableStateOf<Character?>(null) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading && items.isEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Loading data from API...")
                }
            } else if (items.isEmpty()) {
                Text(
                    text = "Database is empty.\nTap 'Load Data from API' to load data.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = items,
                        key = { item -> "${item.id}_${item::class.simpleName}" }
                    ) { item ->
                        when (item) {
                            is Character -> CharacterCard(
                                character = item,
                                onEdit = { editingCharacter = item },
                                onDelete = { viewModel.deleteCharacter(item) }
                            )
                            is Planet -> PlanetCard(
                                planet = item,
                                onEdit = { editingPlanet = item },
                                onDelete = { viewModel.deletePlanet(item) }
                            )
                            is HorizontalList -> HorizontalItem(horizontalList = item)
                        }
                    }
                }
            }
        }

        if (statusMessage != null) {
            Text(
                text = statusMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { showAddPlanet = true }) {
                Text("+ Add Planet")
            }
            Button(onClick = { showAddCharacter = true }) {
                Text("+ Add Character")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.loadDataFromApi() },
                enabled = !isLoading
            ) {
                Text("Load Data from API")
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.clearDataInDb() },
                enabled = !isLoading
            ) {
                Text("Clear Database")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(onClick = onOpenDetails) {
            Text("Open details")
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showAddPlanet || editingPlanet != null) {
        PlanetDialog(
            planet = editingPlanet,
            onDismiss = {
                showAddPlanet = false
                editingPlanet = null
            },
            onSave = { name, climate ->
                if (editingPlanet != null) {
                    viewModel.updatePlanet(editingPlanet!!, name, climate)
                } else {
                    viewModel.addPlanet(name, climate)
                }
                showAddPlanet = false
                editingPlanet = null
            }
        )
    }

    if (showAddCharacter || editingCharacter != null) {
        CharacterDialog(
            character = editingCharacter,
            planets = planets,
            onDismiss = {
                showAddCharacter = false
                editingCharacter = null
            },
            onSave = { name, species, planetId ->
                if (editingCharacter != null) {
                    viewModel.updateCharacter(editingCharacter!!, name, species, planetId)
                } else {
                    viewModel.addCharacter(name, species, planetId)
                }
                showAddCharacter = false
                editingCharacter = null
            }
        )
    }
}

@Composable
fun PlanetDialog(
    planet: Planet?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(planet?.name ?: "") }
    var climate by remember { mutableStateOf(planet?.climate ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (planet == null) "Add Planet" else "Edit Planet") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Planet Name") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = climate,
                    onValueChange = { climate = it },
                    label = { Text("Climate") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name, climate) }) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CharacterDialog(
    character: Character?,
    planets: List<Planet>,
    onDismiss: () -> Unit,
    onSave: (String, String, Int?) -> Unit
) {
    var name by remember { mutableStateOf(character?.name ?: "") }
    var species by remember { mutableStateOf(character?.species ?: "") }
    var selectedPlanet by remember { mutableStateOf(character?.planet) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (character == null) "Add Character" else "Edit Character") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Character Name") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = species,
                    onValueChange = { species = it },
                    label = { Text("Species") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(text = "Planet: ${selectedPlanet?.name ?: "None"}")
                Spacer(modifier = Modifier.height(4.dp))
                Button(onClick = { expanded = true }) {
                    Text("Select Planet")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text("None") },
                        onClick = {
                            selectedPlanet = null
                            expanded = false
                        }
                    )
                    planets.forEach { planet ->
                        DropdownMenuItem(
                            text = { Text(planet.name) },
                            onClick = {
                                selectedPlanet = planet
                                expanded = false
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name, species, selectedPlanet?.id) }) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ExploreDetails(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Product details", fontSize = 28.sp)
        Spacer(Modifier.height(12.dp))
        Text("Description of the product goes here.")
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}

@Composable
fun FavouritesScreen(onNavigate: () -> Unit) {
    var textState by rememberSaveable { mutableStateOf("Favourites Screen") }

    UniversalScreen(
        text = textState,
        fontSize = 18.sp,
        padding = 32.dp,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top,
        changeTextButtonLabel = "Change text",
        onChangeTextClick = { textState = "The text has been changed!" },
        navigateButtonLabel = "Go to Settings",
        onNavigateClick = onNavigate
    )
}

@Composable
fun SettingsScreen(onNavigate: () -> Unit, viewModel: MainViewModel = viewModel()) {
    val textState by viewModel.textUi.collectAsState()

    UniversalScreen(
        text = textState,
        fontSize = 20.sp,
        padding = 24.dp,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom,
        changeTextButtonLabel = "Update via ViewModel",
        onChangeTextClick = { viewModel.changeText() },
        navigateButtonLabel = "Go to Explore",
        onNavigateClick = onNavigate
    )
}
