package com.omidgame.translatorpro

import android.content.Context
import com.omidgame.translatorpro.data.repository.HistoryRepository
import com.omidgame.translatorpro.data.repository.InstalledAppsRepository
import com.omidgame.translatorpro.data.repository.StubTranslationRepository
import com.omidgame.translatorpro.data.repository.TranslationRepository
import com.omidgame.translatorpro.security.PinManager

class AppContainer(context: Context) {
    // این خط را با پیاده‌سازی واقعی API خودتان جایگزین کنید، مثلا:
    // val translationRepository: TranslationRepository = HttpTranslationRepository(apiKeyProvider)
    val translationRepository: TranslationRepository = StubTranslationRepository()

    val historyRepository = HistoryRepository(context)
    val installedAppsRepository = InstalledAppsRepository(context)
    val pinManager = PinManager(context)
}
