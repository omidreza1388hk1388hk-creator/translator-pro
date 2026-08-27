package com.omidgame.translatorpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.omidgame.translatorpro.data.model.HistoryItem
import com.omidgame.translatorpro.data.model.Language
import com.omidgame.translatorpro.data.model.TranslationOutcome
import com.omidgame.translatorpro.data.model.TranslationRequest
import com.omidgame.translatorpro.data.repository.HistoryRepository
import com.omidgame.translatorpro.data.repository.TranslationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TranslatorUiState(
    val inputText: String = "",
    val sourceLang: String = "auto",
    val targetLang: String = "fa",
    val availableLanguages: List<Language> = emptyList(),
    val translatedText: String = "",
    val detectedLang: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class TranslatorViewModel(
    private val repository: TranslationRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TranslatorUiState())
    val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

    val history = historyRepository.items

    init {
        viewModelScope.launch {
            val langs = repository.availableLanguages()
            _uiState.value = _uiState.value.copy(availableLanguages = langs)
        }
    }

    fun onInputChanged(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text, errorMessage = null)
    }

    fun onSourceLangChanged(code: String) {
        _uiState.value = _uiState.value.copy(sourceLang = code)
    }

    fun onTargetLangChanged(code: String) {
        _uiState.value = _uiState.value.copy(targetLang = code)
    }

    fun swapLanguages() {
        val s = _uiState.value
        if (s.sourceLang == "auto") return // نمی‌توان auto را به عنوان مقصد گذاشت
        _uiState.value = s.copy(sourceLang = s.targetLang, targetLang = s.sourceLang)
    }

    fun clear() {
        _uiState.value = _uiState.value.copy(inputText = "", translatedText = "", errorMessage = null)
    }

    fun translate() {
        val state = _uiState.value
        if (state.inputText.isBlank() || state.isLoading) return

        _uiState.value = state.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            // متن کاربر همیشه در inputText باقی می‌ماند حتی اگر خطا رخ دهد
            when (val outcome = repository.translate(
                TranslationRequest(state.inputText, state.sourceLang, state.targetLang)
            )) {
                is TranslationOutcome.Success -> {
                    val result = outcome.result
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        translatedText = result.translatedText,
                        detectedLang = result.detectedSourceLang
                    )
                    historyRepository.add(
                        HistoryItem(
                            id = HistoryRepository.newId(),
                            originalText = result.originalText,
                            translatedText = result.translatedText,
                            sourceLang = result.sourceLang,
                            targetLang = result.targetLang,
                            timestamp = result.timestamp
                        )
                    )
                }
                is TranslationOutcome.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = outcome.message
                    )
                }
            }
        }
    }

    fun toggleFavorite(id: String) = historyRepository.toggleFavorite(id)
    fun clearHistory() = historyRepository.clearHistory()

    class Factory(
        private val repository: TranslationRepository,
        private val historyRepository: HistoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TranslatorViewModel(repository, historyRepository) as T
        }
    }
}
