package com.stephan.todoappcs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.stephan.todoappcs.data.model.*
import com.stephan.todoappcs.viewmodel.TacheViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranModification(
    tacheId: Int,
    viewModel: TacheViewModel,
    onNavigateBack: () -> Unit
) {
    // Tâche chargée depuis Room au démarrage de l'écran
    var tacheInitiale by remember { mutableStateOf<Tache?>(null) }

    // LaunchedEffect s'exécute une seule fois quand tacheId est connu
    LaunchedEffect(tacheId) {
        tacheInitiale = viewModel.getById(tacheId)
    }

    tacheInitiale?.let { tache ->
        // Pré-remplir les champs avec les valeurs existantes
        var titre       by remember { mutableStateOf(tache.titre) }
        var description by remember { mutableStateOf(tache.description ?: "") }
        var priorite    by remember { mutableStateOf(tache.priorite) }
        var menuEtendu  by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Modifier la tâche") },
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

                OutlinedTextField(
                    value = titre,
                    onValueChange = { titre = it },
                    label = { Text("Titre *") },
                    isError = titre.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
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

                Button(
                    onClick = {
                        // copy() conserve l'id → Room met à jour la BONNE ligne
                        viewModel.modifier(
                            tache.copy(
                                titre       = titre.trim(),
                                description = description.trim().ifBlank { null },
                                priorite    = priorite
                            )
                        )
                        onNavigateBack()
                    },
                    enabled  = titre.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enregistrer les modifications")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()  // affiché pendant le chargement Room
    }
}
