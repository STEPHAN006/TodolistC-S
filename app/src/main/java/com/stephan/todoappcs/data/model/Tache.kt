package com.stephan.todoappcs.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Priorité d'une tâche — enum Kotlin → stocké comme String en BD
enum class Priorite { HAUTE, NORMALE, BASSE }

@Entity(tableName = "taches")
data class Tache(

    // @PrimaryKey(autoGenerate = true) : Room génère un id unique automatiquement
    // id = 0 par défaut → Room l'incrémente au moment de l'insertion
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val titre: String,

    // Description optionnelle — peut être null
    val description: String? = null,

    // Priorité stockée sous forme de String ("HAUTE", "NORMALE", "BASSE")
    val priorite: Priorite = Priorite.NORMALE,

    // false = en cours, true = terminée
    val estTerminee: Boolean = false,

    // Timestamp de création en millisecondes (pour le tri)
    val dateCreation: Long = System.currentTimeMillis()
)
