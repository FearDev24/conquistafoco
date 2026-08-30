package com.conquistafoco.app.feature.braindump

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.conquistafoco.app.core.database.BrainDumpItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrainDumpUiState(
    val text: String = "",
    val items: List<BrainDumpItemEntity> = emptyList(),
    val deleteCandidate: BrainDumpItemEntity? = null,
    val error: String? = null,
)

class BrainDumpViewModel(
    private val service: BrainDumpService,
    private val origin: BrainDumpOrigin,
) : ViewModel() {
    private val editor = MutableStateFlow(BrainDumpUiState())
    val state: StateFlow<BrainDumpUiState> = combine(editor, service.observeAll()) { local, items ->
        local.copy(items = items)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BrainDumpUiState())

    fun setText(value: String) = editor.update { it.copy(text = value, error = null) }

    fun save(onSaved: () -> Unit) {
        val text = editor.value.text
        if (text.isBlank()) {
            editor.update { it.copy(error = "Escreva algo para guardar.") }
            return
        }
        viewModelScope.launch {
            service.save(text, origin)
            editor.update { it.copy(text = "", error = null) }
            onSaved()
        }
    }

    fun resolve(item: BrainDumpItemEntity) = updateStatus(item, BrainDumpStatus.RESOLVED)
    fun archive(item: BrainDumpItemEntity) = updateStatus(item, BrainDumpStatus.ARCHIVED)
    fun requestDelete(item: BrainDumpItemEntity) = editor.update { it.copy(deleteCandidate = item) }
    fun dismissDelete() = editor.update { it.copy(deleteCandidate = null) }

    fun confirmDelete() {
        val item = editor.value.deleteCandidate ?: return
        viewModelScope.launch {
            service.delete(item)
            editor.update { it.copy(deleteCandidate = null) }
        }
    }

    private fun updateStatus(item: BrainDumpItemEntity, status: BrainDumpStatus) {
        viewModelScope.launch { service.setStatus(item, status) }
    }

    companion object {
        fun factory(service: BrainDumpService, origin: BrainDumpOrigin) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = BrainDumpViewModel(service, origin) as T
        }
    }
}
