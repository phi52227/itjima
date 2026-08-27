package com.itjima.reminder.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itjima.reminder.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditUiState(
    val title: String = "",
    val dueAt: Long? = null,
    val isLoading: Boolean = false,
)

class EditViewModel(
    private val repository: TodoRepository,
    private val todoId: Long,
) : ViewModel() {

    val isNew: Boolean = todoId == 0L

    private val _uiState = MutableStateFlow(EditUiState(isLoading = !isNew))
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    init {
        if (!isNew) {
            viewModelScope.launch {
                val todo = repository.getById(todoId)
                _uiState.update {
                    if (todo != null) {
                        it.copy(title = todo.title, dueAt = todo.dueAt, isLoading = false)
                    } else {
                        it.copy(isLoading = false)
                    }
                }
            }
        }
    }

    suspend fun save(title: String, dueAt: Long?) {
        repository.save(todoId, title, dueAt)
    }

    suspend fun delete() {
        repository.delete(todoId)
    }
}
