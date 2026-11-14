package com.example.note.viewmodels

import androidx.lifecycle.*
import com.example.note.data.repository.NoteRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.example.note.data.local.entities.Notes
import androidx.paging.*

class NoteViewModel(private val noteRepository:NoteRepository):ViewModel() {

    private val _sortParam = MutableStateFlow("created_at")
    val sortParam:StateFlow<String> =_sortParam.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val notes:Flow<PagingData<Notes>> = _sortParam.flatMapLatest{param->noteRepository.retrieveNotesInChunks(param)}.cachedIn(viewModelScope)

    fun insertNote(note:Notes){
        viewModelScope.launch{
            noteRepository.insertNote(note)
        }
    }

    fun updateNote(note:Notes){
        viewModelScope.launch{
            noteRepository.updateNote(note)
        }
    }

    fun deleteNotes(notes:List<Notes>){
        viewModelScope.launch{
            noteRepository.deleteNotes(notes)
        }
    }
}
