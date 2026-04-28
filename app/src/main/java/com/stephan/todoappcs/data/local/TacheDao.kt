package com.stephan.todoappcs.data.local

import androidx.room.*
import com.stephan.todoappcs.data.model.Tache
import kotlinx.coroutines.flow.Flow

@Dao
interface TacheDao {

    // ─── CREATE ──────────────────────────────────────────────────────────
    // suspend = fonction asynchrone (doit s'exécuter dans une coroutine)
    // REPLACE = si id déjà existant, remplace la ligne (utile pour @Update aussi)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserer(tache: Tache)

    // ─── READ ─────────────────────────────────────────────────────────────
    // Flow<List<T>> : résultat réactif — Room notifie automatiquement
    // l'observateur quand la table change. PAS de suspend ici.
    @Query("SELECT * FROM taches ORDER BY priorite ASC, dateCreation DESC")
    fun getToutesTaches(): Flow<List<Tache>>

    // Tâches en cours uniquement (estTerminee = 0 en SQLite)
    @Query("SELECT * FROM taches WHERE estTerminee = 0 ORDER BY priorite ASC, dateCreation DESC")
    fun getTachesEnCours(): Flow<List<Tache>>

    // Tâches terminées uniquement
    @Query("SELECT * FROM taches WHERE estTerminee = 1 ORDER BY dateCreation DESC")
    fun getTachesTerminees(): Flow<List<Tache>>

    // Charger une tâche par son id (pour l'écran de modification)
    @Query("SELECT * FROM taches WHERE id = :id")
    suspend fun getById(id: Int): Tache?

    // Statistiques — COUNT est une fonction SQL
    @Query("SELECT COUNT(*) FROM taches")
    fun getNombreTotal(): Flow<Int>

    @Query("SELECT COUNT(*) FROM taches WHERE estTerminee = 1")
    fun getNombreTerminees(): Flow<Int>

    // ─── UPDATE ──────────────────────────────────────────────────────────
    // @Update compare par @PrimaryKey — met à jour la ligne dont l'id correspond
    @Update
    suspend fun modifier(tache: Tache)

    // ─── DELETE ──────────────────────────────────────────────────────────
    @Delete
    suspend fun supprimer(tache: Tache)

    // Supprimer toutes les tâches terminées d'un coup
    @Query("DELETE FROM taches WHERE estTerminee = 1")
    suspend fun supprimerToutesTerminees()
}
