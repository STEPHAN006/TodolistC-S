package com.stephan.todoappcs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.stephan.todoappcs.data.model.Tache
import com.stephan.todoappcs.ui.components.CarteTache
import com.stephan.todoappcs.viewmodel.TacheViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranListe(
    viewModel: TacheViewModel,
    onNavigateToAjout: () -> Unit,
    onNavigateToModification: (Int) -> Unit,
    onNavigateToStats: () -> Unit
) {
    // Filtre sélectionné : 0 = Toutes, 1 = En cours, 2 = Terminées
    var filtreActif by remember { mutableStateOf(0) }

    val toutesTaches    by viewModel.toutesTaches.collectAsState()
    val tachesEnCours   by viewModel.tachesEnCours.collectAsState()
    val tachesTerminees by viewModel.tachesTerminees.collectAsState()

    val listeFiltree = when (filtreActif) {
        1    -> tachesEnCours
        2    -> tachesTerminees
        else -> toutesTaches
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mes tâches") },
                actions = {
                    var afficherConfirmGlobal by remember { mutableStateOf(false) }

                    IconButton(onClick = onNavigateToStats) {
                        Icon(Icons.Default.BarChart, contentDescription = "Statistiques")
                    }

                    IconButton(onClick = { afficherConfirmGlobal = true }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Vider terminées")
                    }

                    if (afficherConfirmGlobal) {
                        AlertDialog(
                            onDismissRequest = { afficherConfirmGlobal = false },
                            title = { Text("Supprimer toutes les tâches terminées ?") },
                            text  = { Text("Cette action est irréversible.") },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        viewModel.supprimerToutesTerminees()
                                        afficherConfirmGlobal = false
                                    },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) { Text("Supprimer tout") }
                            },
                            dismissButton = {
                                TextButton(onClick = { afficherConfirmGlobal = false }) { Text("Annuler") }
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAjout) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Filtres — TabRow
            TabRow(selectedTabIndex = filtreActif) {
                listOf("Toutes", "En cours", "Terminées").forEachIndexed { index, titre ->
                    Tab(
                        selected = filtreActif == index,
                        onClick  = { filtreActif = index },
                        text     = { Text(titre) }
                    )
                }
            }

            if (listeFiltree.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Aucune tâche. Appuyer sur + pour commencer.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listeFiltree, key = { it.id }) { tache ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = {
                                if (it == SwipeToDismissBoxValue.EndToStart) {
                                    viewModel.supprimer(tache)
                                    true
                                } else false
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                val color = when (dismissState.dismissDirection) {
                                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                                    else -> Color.Transparent
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp)
                                        .background(color, MaterialTheme.shapes.medium),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Supprimer",
                                        modifier = Modifier.padding(end = 16.dp),
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            },
                            enableDismissFromStartToEnd = false,
                            content = {
                                CarteTache(
                                    tache = tache,
                                    onToggleTerminee = { viewModel.toggleTerminee(tache) },
                                    onModifier = { onNavigateToModification(tache.id) },
                                    onSupprimer = { viewModel.supprimer(tache) }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
