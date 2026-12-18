package com.cynora.luna.feature.fortune.dreams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cynora.luna.core.data.model.DreamCategory
import com.cynora.luna.core.data.model.DreamSymbol
import com.cynora.luna.core.data.repository.DreamRepository
import com.cynora.luna.core.database.datastore.UserPreferencesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PersonalDreamAnalysis(
    val dreamText: String,
    val matchedSymbols: List<DreamSymbol>,
    val synthesisBody: String,
    val cosmicGuidance: String
)

data class DreamUiState(
    val searchQuery: String = "",
    val selectedCategory: DreamCategory? = null,
    val symbols: List<DreamSymbol> = emptyList(),
    val selectedSymbolForDetail: DreamSymbol? = null,
    val personalDreamInput: String = "",
    val personalAnalysis: PersonalDreamAnalysis? = null
)

@HiltViewModel
class DreamInterpreterViewModel @Inject constructor(
    private val dreamRepository: DreamRepository,
    private val dataStore: UserPreferencesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DreamUiState(symbols = dreamRepository.getAllSymbols())
    )
    val uiState: StateFlow<DreamUiState> = _uiState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                symbols = dreamRepository.searchSymbols(query, current.selectedCategory)
            )
        }
    }

    fun onCategorySelected(category: DreamCategory?) {
        _uiState.update { current ->
            val newCategory = if (current.selectedCategory == category) null else category
            current.copy(
                selectedCategory = newCategory,
                symbols = dreamRepository.searchSymbols(current.searchQuery, newCategory)
            )
        }
    }

    fun selectSymbol(symbol: DreamSymbol?) {
        _uiState.update { it.copy(selectedSymbolForDetail = symbol) }
    }

    fun onPersonalDreamChanged(text: String) {
        _uiState.update { it.copy(personalDreamInput = text.take(400)) }
    }

    fun analyzePersonalDream(fallbackBody: String, fallbackGuidance: String, journalTitle: String) {
        val raw = _uiState.value.personalDreamInput.trim()
        if (raw.length < 3) return
        val lower = raw.lowercase()
        val all = dreamRepository.getAllSymbols()
        val matched = all.filter { sym ->
            lower.contains(sym.keyword.lowercase()) ||
                (sym.turkishKeyword.isNotBlank() && lower.contains(sym.turkishKeyword.lowercase()))
        }.take(4)

        val synthesis = if (matched.isNotEmpty()) {
            matched.joinToString("\n\n") { "${it.icon} ${it.keyword}: ${it.detailedInterpretation}" }
        } else {
            fallbackBody
        }
        val guidance = matched.firstOrNull()?.cosmicAdvice ?: fallbackGuidance

        val analysis = PersonalDreamAnalysis(
            dreamText = raw,
            matchedSymbols = matched,
            synthesisBody = synthesis,
            cosmicGuidance = guidance
        )
        _uiState.update { it.copy(personalAnalysis = analysis) }

        viewModelScope.launch {
            dataStore.addJournalEntry(
                type = "DREAM",
                title = journalTitle,
                body = "$raw\n\n$synthesis"
            )
        }
    }

    fun dismissPersonalAnalysis() {
        _uiState.update { it.copy(personalAnalysis = null) }
    }
}
