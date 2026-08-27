package com.omidgame.translatorpro.data.model

data class Language(
    val code: String,
    val displayName: String
)

data class TranslationRequest(
    val text: String,
    val sourceLang: String, // "auto" یا کد زبان
    val targetLang: String
)

data class TranslationResult(
    val originalText: String,
    val translatedText: String,
    val detectedSourceLang: String?,
    val sourceLang: String,
    val targetLang: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class HistoryItem(
    val id: String,
    val originalText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val timestamp: Long,
    val isFavorite: Boolean = false
)

/** نتیجه‌ی عملیات ترجمه به صورت sealed تا خطاها به شکل type-safe مدیریت شوند. */
sealed class TranslationOutcome {
    data class Success(val result: TranslationResult) : TranslationOutcome()
    data class Error(val message: String, val isNetworkError: Boolean) : TranslationOutcome()
}

/** یک برنامه‌ی نصب‌شده روی گوشی، برای نمایش در لیست انتخاب بخش خصوصی. */
data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean,
    val isMarkedForSecureFolder: Boolean = false
)
