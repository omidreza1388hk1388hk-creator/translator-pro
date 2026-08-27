package com.omidgame.translatorpro.data.repository

import com.omidgame.translatorpro.data.model.Language
import com.omidgame.translatorpro.data.model.TranslationOutcome
import com.omidgame.translatorpro.data.model.TranslationRequest

/**
 * انتزاع سرویس ترجمه. هر API واقعی (Google Cloud Translate، DeepL، LibreTranslate،
 * یا سرور اختصاصی خودتان) را با پیاده‌سازی همین Interface وصل کنید.
 *
 * هرگز API Key را داخل این فایل یا هر فایل دیگری در سورس Hard-code نکنید؛
 * از local.properties + BuildConfig یا یک Secrets Manager استفاده کنید (توضیح در README).
 */
interface TranslationRepository {
    suspend fun translate(request: TranslationRequest): TranslationOutcome
    suspend fun availableLanguages(): List<Language>
}

/**
 * پیاده‌سازی نمونه/آفلاین صرفاً برای این‌که پروژه بدون هیچ API key ای هم Build و اجرا شود.
 * این پیاده‌سازی ترجمه‌ی واقعی انجام نمی‌دهد — فقط برای تست UI و جریان داده است.
 * آن را با یک HttpTranslationRepository واقعی (Retrofit/Ktor) جایگزین کنید.
 */
class StubTranslationRepository : TranslationRepository {

    private val languages = listOf(
        Language("auto", "تشخیص خودکار"),
        Language("fa", "فارسی"),
        Language("en", "English"),
        Language("ar", "العربية"),
        Language("tr", "Türkçe"),
        Language("de", "Deutsch"),
        Language("fr", "Français"),
        Language("es", "Español"),
        Language("ru", "Русский"),
        Language("zh", "中文")
    )

    override suspend fun translate(request: TranslationRequest): TranslationOutcome {
        if (request.text.isBlank()) {
            return TranslationOutcome.Error("متن ورودی خالی است", isNetworkError = false)
        }
        // شبیه‌سازی تاخیر شبکه؛ در پیاده‌سازی واقعی این‌جا فراخوانی API قرار می‌گیرد.
        kotlinx.coroutines.delay(400)
        return TranslationOutcome.Success(
            com.omidgame.translatorpro.data.model.TranslationResult(
                originalText = request.text,
                translatedText = "[${request.targetLang}] ${request.text}",
                detectedSourceLang = if (request.sourceLang == "auto") "en" else null,
                sourceLang = request.sourceLang,
                targetLang = request.targetLang
            )
        )
    }

    override suspend fun availableLanguages(): List<Language> = languages
}
