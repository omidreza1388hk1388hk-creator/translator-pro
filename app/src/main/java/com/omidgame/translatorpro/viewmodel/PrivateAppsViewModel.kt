package com.omidgame.translatorpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.omidgame.translatorpro.data.model.InstalledAppInfo
import com.omidgame.translatorpro.data.repository.InstalledAppsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PrivateAppsViewModel(private val repository: InstalledAppsRepository) : ViewModel() {

    private val _apps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val apps: StateFlow<List<InstalledAppInfo>> = _apps.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            _apps.value = repository.listUserVisibleApps()
            _isLoading.value = false
        }
    }

    fun toggleMarked(packageName: String) {
        repository.toggleMarked(packageName)
        load()
    }

    class Factory(private val repository: InstalledAppsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrivateAppsViewModel(repository) as T
        }
    }
}
