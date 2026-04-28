package com.stephan.todoappcs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.stephan.todoappcs.data.model.*
import com.stephan.todoappcs.viewmodel.TacheViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranAjout(
    viewModel: TacheViewModel,
    onNavigateBack: () -> Unit
) {
    // État local du formulaire
    var titre       by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priorite    by remember { mutableStateOf(Priorite.NORMALE) }
    var menuEtendu  by remember { mutableStateOf(false) }

    // Le bouton Enregistrer n'est actif que si le titre n'est pas vide
    val formulaireValide = titre.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nouvelle tâche") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Champ titre — obligatoire
            OutlinedTextField(
                value = titre,
                onValueChange = { titre = it },
                label = { Text("Titre *") },
                isError = titre.isBlank(),   // bordure rouge si vide
                supportingText = {
                    if (titre.isBlank()) Text("Le titre est obligatoire")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Champ description — optionnel
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optionnelle)") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                maxLines = 4
            )

            // Sélecteur de priorité — ExposedDropdownMenu
            ExposedDropdownMenuBox(
                expanded = menuEtendu,
                onExpandedChange = { menuEtendu = it }
            ) {
                OutlinedTextField(
                    value = priorite.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Priorité") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuEtendu) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuEtendu,
                    onDismissRequest = { menuEtendu = false }
                ) {
                    Priorite.entries.forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p.name) },
                            onClick = { priorite = p; menuEtendu = false }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Bouton d'enregistrement
            Button(
                onClick = {
                    viewModel.ajouter(Tache(
                        titre       = titre.trim(),
                        description = description.trim().ifBlank { null },
                        priorite    = priorite
                    ))
                    onNavigateBack()
                },
                enabled  = formulaireValide,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enregistrer")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
