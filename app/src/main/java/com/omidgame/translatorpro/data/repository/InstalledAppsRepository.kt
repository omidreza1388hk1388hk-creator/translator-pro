package com.omidgame.translatorpro.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.omidgame.translatorpro.data.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * فقط لیست برنامه‌های نصب‌شده روی خود گوشی کاربر را می‌خواند (با QUERY_ALL_PACKAGES).
 * این کلاس هیچ توانایی برای مخفی‌کردن، غیرفعال‌کردن یا حذف اپ‌های دیگر ندارد —
 * چنین قابلیتی بدون دسترسی Device Owner/سیستمی در اندروید عادی وجود ندارد.
 * «علامت‌گذاری» فقط یک یادداشت محلی است که به کاربر کمک می‌کند بداند
 * کدام اپ‌ها را باید خودش، دستی، داخل Secure Folder سامسونگ قرار دهد.
 */
class InstalledAppsRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("marked_apps_private", Context.MODE_PRIVATE)

    suspend fun listUserVisibleApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val marked = prefs.getStringSet("marked", emptySet()) ?: emptySet()

        pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { app ->
                // فقط اپ‌هایی که کاربر می‌تواند از لانچر ببیند (نه سرویس‌های داخلی سیستم)
                pm.getLaunchIntentForPackage(app.packageName) != null
            }
            .map { app ->
                InstalledAppInfo(
                    packageName = app.packageName,
                    label = pm.getApplicationLabel(app).toString(),
                    isSystemApp = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                    isMarkedForSecureFolder = marked.contains(app.packageName)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun toggleMarked(packageName: String) {
        val current = (prefs.getStringSet("marked", emptySet()) ?: emptySet()).toMutableSet()
        if (!current.add(packageName)) current.remove(packageName)
        prefs.edit().putStringSet("marked", current).apply()
    }
}

/** Intentهای رسمی سامسونگ برای باز کردن Secure Folder / تنظیمات آن. */
object SecureFolderIntents {

    /** تلاش برای باز کردن مستقیم اپ Secure Folder (در صورت نصب بودن روی گوشی). */
    fun openSecureFolder(context: Context): Boolean {
        val pkg = "com.samsung.knox.securefolder"
        val intent = context.packageManager.getLaunchIntentForPackage(pkg)
        return if (intent != null) {
            context.startActivity(intent)
            true
        } else {
            false
        }
    }

    /** باز کردن مسیر تنظیمات بیومتریک/امنیت که Secure Folder معمولاً زیر آن است. */
    fun openSecuritySettings(context: Context) {
        val intent = Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)
        context.startActivity(intent)
    }
}
