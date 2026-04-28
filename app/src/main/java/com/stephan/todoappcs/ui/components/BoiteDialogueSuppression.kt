









package com.stephan.todoappcs.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.stephan.todoappcs.data.model.Tache

@Composable
fun BoiteDialogueSuppression(
    tache: Tache,
    onConfirmer: () -> Unit,
    onAnnuler: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onAnnuler,
        title = { Text("Supprimer la tâche ?") },
        text  = {
            Text("\"${tache.titre}\" sera supprimée définitivement.")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmer,
                colors  = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) { Text("Supprimer") }
        },
        dismissButton = {
            TextButton(onClick = onAnnuler) { Text("Annuler") }
        }
    )
}
