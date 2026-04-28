package com.stephan.todoappcs.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.stephan.todoappcs.data.repository.TacheRepository

class TacheViewModelFactory(private val repository: TacheRepository)
    : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TacheViewModel(repository) as T
    }
}
