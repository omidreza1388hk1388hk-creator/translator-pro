package com.omidgame.translatorpro

import android.app.Application

/**
 * فقط برای مقداردهی اولیه ساده‌ی dependencyها.
 * از هیچ DI framework سنگینی استفاده نشده تا پروژه ساده و قابل build بماند؛
 * در صورت نیاز می‌توانید Hilt اضافه کنید.
 */
class TranslatorProApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
