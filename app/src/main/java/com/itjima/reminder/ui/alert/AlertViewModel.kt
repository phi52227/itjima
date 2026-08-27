package com.itjima.reminder.ui.alert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itjima.reminder.data.TodoRepository
import com.itjima.reminder.reminder.SnoozeOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AlertUiState(
    val isLoading: Boolean = true,
    val title: String = "",
    val dueAt: Long? = null,
    val notAvailable: Boolean = false,
)

class AlertViewModel(
    private val repository: TodoRepository,
    private val todoId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlertUiState())
    val uiState: StateFlow<AlertUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val todo = repository.getById(todoId)
            _uiState.update {
                if (todo == null || todo.isDone) {
                    it.copy(isLoading = false, notAvailable = true)
                } else {
                    it.copy(isLoading = false, title = todo.title, dueAt = todo.dueAt)
                }
            }
        }
    }

    suspend fun complete() {
        repository.setDone(todoId, true)
    }

    suspend fun snooze(option: SnoozeOption) {
        repository.snooze(todoId, option)
    }
}
