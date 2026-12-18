package com.example.note.viewmodels

import com.example.note.data.repository.TodoRepository
import com.example.note.data.local.entities.Todos
import androidx.compose.runtime.*
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import androidx.paging.*

class TodoViewModel(private val todoRepository:TodoRepository):ViewModel() {

    var editMode by mutableStateOf(false)
        private set

    val selectedTodoIds = mutableStateListOf<Int>()

    fun toggleEditMode(enabled:Boolean){
        editMode=enabled
        if(!enabled)selectedTodoIds.clear()
    }

    fun toggleSelection(id:Int){
        if(selectedTodoIds.contains(id))selectedTodoIds.remove(id)
        else selectedTodoIds.add(id)
    }

    private val _sortParam = MutableStateFlow("created_at")
    val sortParam:StateFlow<String> = _sortParam.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val todos:Flow<PagingData<Todos>> = _sortParam.flatMapLatest{param->todoRepository.retrieveTodosInChunks(param)}.cachedIn(viewModelScope)

    fun insertTodo(todo:Todos){
        viewModelScope.launch{
            todoRepository.insertTodo(todo)
        }
    }

    fun updateTodo(todo:Todos){
        viewModelScope.launch{
            todoRepository.updateTodo(todo)
        }
    }

    fun deleteTodos(todos:List<Todos>){
        viewModelScope.launch{
            todoRepository.deleteTodos(todos)
        }
    }
}
