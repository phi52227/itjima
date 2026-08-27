package com.itjima.reminder.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itjima.reminder.data.TodoEntity
import com.itjima.reminder.data.TodoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val active: List<TodoEntity> = emptyList(),
    val done: List<TodoEntity> = emptyList(),
)

class HomeViewModel(private val repository: TodoRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeActive(),
        repository.observeDone(),
    ) { active, done -> HomeUiState(active, done) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun setDone(id: Long, done: Boolean) {
        viewModelScope.launch { repository.setDone(id, done) }
    }
}
