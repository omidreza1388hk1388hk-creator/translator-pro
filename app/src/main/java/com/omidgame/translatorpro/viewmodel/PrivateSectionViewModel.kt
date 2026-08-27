package com.omidgame.translatorpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.omidgame.translatorpro.security.PinManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * وضعیت ورود به بخش خصوصی:
 *  - tapCount: شمارنده‌ی لمس روی لوگو (Gesture مخفی)
 *  - isUnlocked: فقط بعد از PIN/بایومتریک موفق true می‌شود
 *  - هیچ نشانه‌ی بصری‌ای بیرون از این ViewModel درباره‌ی وجود بخش خصوصی نمایش داده نمی‌شود
 */
class PrivateSectionViewModel(val pinManager: PinManager) : ViewModel() {

    private val requiredTaps = 7
    private val tapWindowMs = 3000L
    private var lastTapTime = 0L

    private val _tapCount = MutableStateFlow(0)
    val tapCount: StateFlow<Int> = _tapCount.asStateFlow()

    private val _gestureUnlocked = MutableStateFlow(false)
    val gestureTriggered: StateFlow<Boolean> = _gestureUnlocked.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    fun onLogoTapped() {
        val now = System.currentTimeMillis()
        if (now - lastTapTime > tapWindowMs) {
            _tapCount.value = 0 // پنجره‌ی زمانی منقضی شد، از نو بشمار
        }
        lastTapTime = now
        _tapCount.value += 1

        if (_tapCount.value >= requiredTaps) {
            _tapCount.value = 0
            _gestureUnlocked.value = true
        }
    }

    fun consumeGestureTrigger() {
        _gestureUnlocked.value = false
    }

    fun markAuthenticated() {
        _isAuthenticated.value = true
    }

    fun lock() {
        _isAuthenticated.value = false
    }

    class Factory(private val pinManager: PinManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrivateSectionViewModel(pinManager) as T
        }
    }
}
