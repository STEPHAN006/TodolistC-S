package com.stephan.todoappcs.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.stephan.todoappcs.data.model.*

@Composable
fun CarteTache(
    tache: Tache,
    onToggleTerminee: () -> Unit,
    onModifier: () -> Unit,
    onSupprimer: () -> Unit
) {
    // Dans CarteTache.kt — ajouter au début du composable :
    var afficherDialogue by remember { mutableStateOf(false) }

    // Couleur selon la priorité
    val couleurPriorite = when (tache.priorite) {
        Priorite.HAUTE   -> Color(0xFFB71C1C)
        Priorite.NORMALE -> Color(0xFF1565C0)
        Priorite.BASSE   -> Color(0xFF2E7D32)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Case à cocher pour marquer terminée
            Checkbox(
                checked = tache.estTerminee,
                onCheckedChange = { onToggleTerminee() }
            )

            Spacer(Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Titre barré si terminée
                Text(
                    text = tache.titre,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (tache.estTerminee)
                        TextDecoration.LineThrough else null
                )
                // Badge priorité
                Surface(
                    color = couleurPriorite.copy(alpha = 0.12f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = tache.priorite.name,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = couleurPriorite
                    )
                }
                // Description si présente
                tache.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Boutons action
            IconButton(onClick = onModifier) {
                Icon(Icons.Default.Edit, contentDescription = "Modifier")
            }
            IconButton(onClick = { afficherDialogue = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (afficherDialogue) {
        BoiteDialogueSuppression(
            tache      = tache,
            onConfirmer = {
                onSupprimer()           // appelle viewModel.supprimer(tache)
                afficherDialogue = false
            },
            onAnnuler = { afficherDialogue = false }
        )
    }
}
