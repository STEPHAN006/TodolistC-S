package com.stephan.todoappcs.data.repository

import com.stephan.todoappcs.data.local.TacheDao
import com.stephan.todoappcs.data.model.Tache
import kotlinx.coroutines.flow.Flow

class TacheRepository(private val dao: TacheDao) {

    // READ — expose directement les Flow du DAO
    val toutesTaches: Flow<List<Tache>>    = dao.getToutesTaches()
    val tachesEnCours: Flow<List<Tache>>   = dao.getTachesEnCours()
    val tachesTerminees: Flow<List<Tache>> = dao.getTachesTerminees()
    val nombreTotal: Flow<Int>             = dao.getNombreTotal()
    val nombreTerminees: Flow<Int>         = dao.getNombreTerminees()

    // CREATE
    suspend fun ajouter(tache: Tache)  = dao.inserer(tache)

    // READ un seul item
    suspend fun getById(id: Int): Tache? = dao.getById(id)

    // UPDATE
    suspend fun modifier(tache: Tache) = dao.modifier(tache)

    // TOGGLE terminée / en cours
    suspend fun toggleTerminee(tache: Tache) = dao.modifier(
        tache.copy(estTerminee = !tache.estTerminee)
    )

    // DELETE
    suspend fun supprimer(tache: Tache)              = dao.supprimer(tache)
    suspend fun supprimerToutesTerminees()            = dao.supprimerToutesTerminees()
}
