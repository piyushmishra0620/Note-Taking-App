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

    val selectedTodoIds = mutableStateListOf<Todos>()

    var bottomSheet by mutableStateOf(false)
        private set

    var currentTodoToEdit by mutableStateOf<Todos?>(null)
        private set

    fun openBottomSheetForNew() {
        currentTodoToEdit = null
        bottomSheet = true
    }

    fun openBottomSheetForEdit(todo: Todos) {
        currentTodoToEdit = todo
        bottomSheet = true
    }

    fun toggleBottomSheet(value:Boolean){
        bottomSheet=value
        if (!value) {
            currentTodoToEdit = null
        }
    }

    fun toggleEditMode(enabled:Boolean){
        editMode=enabled
        if(!enabled)selectedTodoIds.clear()
    }

    fun toggleSelection(Todo:Todos){
        if(selectedTodoIds.contains(Todo))selectedTodoIds.remove(Todo)
        else selectedTodoIds.add(Todo)
    }

    private val _sortParam = MutableStateFlow("created_at")
    val sortParam:StateFlow<String> = _sortParam.asStateFlow()

    fun setSortParam(param:String){
        _sortParam.value=param
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val todos:Flow<PagingData<Todos>> = _sortParam.flatMapLatest{param->
        if(param=="created"){
            todoRepository.retrieveTodosInChunksOrderByCreatedAt()
        }else{
            todoRepository.retrieveTodosInChunksOrderBydeadLine()
        }
    }.cachedIn(viewModelScope)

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
