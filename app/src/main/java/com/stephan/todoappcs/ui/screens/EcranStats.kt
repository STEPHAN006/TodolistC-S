package com.stephan.todoappcs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.stephan.todoappcs.viewmodel.TacheViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranStats(
    viewModel: TacheViewModel,
    onNavigateBack: () -> Unit
) {
    val total     by viewModel.nombreTotal.collectAsState()
    val terminees by viewModel.nombreTerminees.collectAsState()
    val toutesTaches by viewModel.toutesTaches.collectAsState()

    val enCours    = total - terminees
    val tauxFloat  = if (total > 0) terminees.toFloat() / total else 0f
    val tauxPct    = (tauxFloat * 100).toInt()

    // Calcul de la priorité la plus fréquente (Bonus)
    val prioriteFrequente = if (toutesTaches.isNotEmpty()) {
        toutesTaches.groupBy { it.priorite }
            .maxByOrNull { it.value.size }?.key?.name ?: "N/A"
    } else "N/A"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistiques") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Carte statistique réutilisable
            CarteStatistique(label = "Tâches totales",   valeur = total.toString())
            CarteStatistique(label = "En cours",          valeur = enCours.toString())
            CarteStatistique(label = "Terminées",         valeur = terminees.toString())
            CarteStatistique(label = "Priorité dominante", valeur = prioriteFrequente)

            // Barre de progression
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Taux de complétion : $tauxPct%",
                        style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { tauxFloat },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun CarteStatistique(label: String, valeur: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valeur,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
