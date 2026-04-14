package com.nozcodex.growgreen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nozcodex.growgreen.data.ShadowNoteDao
import com.nozcodex.growgreen.data.ShadowNoteEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ShadowViewModel(private val dao: ShadowNoteDao) : ViewModel() {
    
    // Estado que controla se estamos vendo notas fakes ou reais
    private val _isShowingSensitive = MutableStateFlow(false)
    val isShowingSensitive: StateFlow<Boolean> = _isShowingSensitive

    // Fluxo dinâmico baseado no estado de visualização
    val currentNotes: StateFlow<List<ShadowNoteEntity>> = _isShowingSensitive
        .flatMapLatest { showSensitive ->
            dao.getNotes(showSensitive)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleMode() {
        _isShowingSensitive.value = !_isShowingSensitive.value
    }

    fun addNote(content: String, isSensitive: Boolean = false) {
        viewModelScope.launch {
            dao.insertNote(ShadowNoteEntity(content = content, isSensitive = isSensitive))
        }
    }

    fun deleteNote(note: ShadowNoteEntity) {
        viewModelScope.launch {
            dao.deleteNote(note)
        }
    }
}
