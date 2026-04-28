package com.stephan.todoappcs.viewmodel

import androidx.lifecycle.*
import com.stephan.todoappcs.data.model.Tache
import com.stephan.todoappcs.data.repository.TacheRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TacheViewModel(private val repository: TacheRepository) : ViewModel() {

    // StateFlow pour chaque liste — initialValue obligatoire
    val toutesTaches: StateFlow<List<Tache>> = repository.toutesTaches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tachesEnCours: StateFlow<List<Tache>> = repository.tachesEnCours
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tachesTerminees: StateFlow<List<Tache>> = repository.tachesTerminees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nombreTotal: StateFlow<Int> = repository.nombreTotal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val nombreTerminees: StateFlow<Int> = repository.nombreTerminees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // CREATE
    fun ajouter(tache: Tache) { viewModelScope.launch { repository.ajouter(tache) } }

    // READ — utilisé par EcranModification pour pré-remplir les champs
    suspend fun getById(id: Int): Tache? = repository.getById(id)

    // UPDATE
    fun modifier(tache: Tache)    { viewModelScope.launch { repository.modifier(tache) } }
    fun toggleTerminee(tache: Tache) { viewModelScope.launch { repository.toggleTerminee(tache) } }

    // DELETE
    fun supprimer(tache: Tache)   { viewModelScope.launch { repository.supprimer(tache) } }
    fun supprimerToutesTerminees(){ viewModelScope.launch { repository.supprimerToutesTerminees() } }
}
