# مترجم حرفه‌ای (TranslatorPro) — پروژه Android Studio

## ۱. معماری کوتاه

- **UI**: 100% Jetpack Compose + Material 3، یک `MainActivity` (که برای پشتیبانی از `BiometricPrompt`، از `FragmentActivity` ارث‌بری می‌کند) و یک state-machine ساده بین سه حالت: `PUBLIC` (تب‌های مترجم/تاریخچه/علاقه‌مندی)، `PIN`، `PRIVATE_APPS`.
- **State/Logic**: `TranslatorViewModel`, `PrivateSectionViewModel`, `PrivateAppsViewModel` — همه با `StateFlow`، بدون کار روی Main Thread برای عملیات شبکه/IO (`Dispatchers.IO` + `viewModelScope`).
- **Data**:
  - `TranslationRepository` یک Interface است. پیاده‌سازی فعلی (`StubTranslationRepository`) واقعاً چیزی ترجمه نمی‌کند — فقط برای این‌ است که پروژه بدون هیچ API key ای Build و اجرا شود. شما آن را با یک `HttpTranslationRepository` واقعی (Retrofit/Ktor به Google Cloud Translate، DeepL، LibreTranslate یا سرور خودتان) جایگزین می‌کنید. **هیچ API Key ای داخل سورس هارد-کد نشده است.**
  - `HistoryRepository`: تاریخچه/علاقه‌مندی‌ها را در SharedPreferences معمولی (JSON) نگه می‌دارد — این داده عمومی است.
  - `InstalledAppsRepository`: فقط لیست اپ‌های نصب‌شده روی خود گوشی را می‌خواند و اجازه می‌دهد کاربر آن‌ها را «علامت‌گذاری» کند (یک یادداشت محلی، نه یک قابلیت کنترلی).
- **Security** (`security/`):
  - `PinManager`: PIN هرگز plain-text ذخیره نمی‌شود؛ هش PBKDF2-HmacSHA256 (۱۲۰٬۰۰۰ تکرار) + salt تصادفی، داخل `EncryptedSharedPreferences` که کلیدش در Android Keystore است. بعد از هر ۵ تلاش ناموفق، lockout موقت با زمان تصاعدی (حداکثر ۳۰ دقیقه) فعال می‌شود.
  - `BiometricHelper`: پوششی روی `BiometricPrompt` با `BIOMETRIC_STRONG` یا `DEVICE_CREDENTIAL`.
- **ژست مخفی ورود**: هفت لمس روی عنوان/لوگوی بالای صفحه‌ی مترجم (در بازه‌ی ۳ ثانیه‌ای) صفحه‌ی PIN را باز می‌کند. بدون تکمیل این ژست و بدون PIN/بایومتریک صحیح، هیچ متن، آیکون یا مسیر UI به «بخش خصوصی» اشاره نمی‌کند.

## ۲. محدودیت واقعی مخفی‌سازی برنامه‌ها (مهم‌ترین بخش)

طبق درخواست شما، این محدودیت‌ها را صادقانه اعلام می‌کنم، نه چیزی جعلی:

- یک اپ عادی اندروید (بدون Device Owner/Profile Owner یا دسترسی سیستمی preinstalled) **هیچ API عمومی‌ای** برای موارد زیر ندارد:
  - حذف/مخفی‌کردن آیکون اپ دیگر از لانچر سامسونگ
  - غیرفعال‌کردن یا launch را برای اپ دیگر مسدود کردن
  - جلوگیری از دیده‌شدن اپ دیگر در «Recent Apps» یا تنظیمات
- تنها راه رسمی و واقعی روی Galaxy S23 FE / One UI برای «پنهان کردن دسترسی به اپ‌های خاص پشت احراز هویت»، **Samsung Secure Folder** است — یک فضای ایزوله‌ی رسمی که خود سامسونگ مدیریت می‌کند.
- Secure Folder یک API عمومی برای کنترل برنامه‌نویسی‌شده (افزودن/حذف خودکار اپ از بیرون) ندارد. یعنی این پروژه **نمی‌تواند** به‌صورت خودکار اپ‌ها را داخل Secure Folder جابه‌جا کند.
- به همین دلیل، `PrivateAppsScreen`:
  1. صادقانه همین محدودیت را به کاربر توضیح می‌دهد.
  2. با `SecureFolderIntents.openSecureFolder()` تلاش می‌کند مستقیماً اپ Secure Folder را باز کند (اگر نصب باشد).
  3. در غیر این صورت با `ACTION_SECURITY_SETTINGS` کاربر را به تنظیمات امنیتی گوشی می‌برد.
  4. اپ‌های «علامت‌گذاری‌شده» فقط یک چک‌لیست محلی هستند تا کاربر خودش، یک‌بار و دستی، آن‌ها را داخل Secure Folder سامسونگ قرار دهد.
- هیچ‌کدام از Root / Exploit / Accessibility abuse / Device-admin abuse در این پروژه استفاده نشده است.

## ۳. ساختار پروژه

```
TranslatorPro/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/omidgame/translatorpro/
        │   ├── TranslatorProApp.kt
        │   ├── AppContainer.kt
        │   ├── MainActivity.kt
        │   ├── data/
        │   │   ├── model/Models.kt
        │   │   └── repository/{TranslationRepository, HistoryRepository, InstalledAppsRepository}.kt
        │   ├── security/{PinManager, BiometricHelper}.kt
        │   ├── viewmodel/{TranslatorViewModel, PrivateSectionViewModel, PrivateAppsViewModel}.kt
        │   └── ui/
        │       ├── theme/{Color, Type, Theme}.kt
        │       ├── translator/{TranslatorScreen, HistoryScreen}.kt
        │       ├── pin/PinScreen.kt
        │       └── privateapps/PrivateAppsScreen.kt
        └── res/{values, drawable, mipmap-anydpi-v26, xml}
```

## ۴. ساخت (Build) و نصب روی Galaxy S23 FE

1. پروژه را در **Android Studio (Ladybug یا جدیدتر)** باز کنید — Gradle wrapper jar خودکار توسط Android Studio ساخته/دانلود می‌شود (یا دستی: `gradle wrapper --gradle-version 8.9`).
2. `Build > Make Project` را بزنید تا مطمئن شوید Sync/Build بدون خطا انجام می‌شود.
3. برای نصب مستقیم روی گوشی (با فعال بودن USB Debugging):
   ```
   ./gradlew installDebug
   ```
4. یا برای گرفتن APK قابل انتقال:
   ```
   ./gradlew assembleDebug
   # خروجی: app/build/outputs/apk/debug/app-debug.apk
   ```
   سپس APK را روی گوشی کپی و نصب کنید (نیاز به فعال‌کردن «نصب از منابع ناشناس» برای همان اپ منتقل‌کننده فایل).

## ۵. مراحل تست روی گوشی واقعی (S23 FE)

1. باز کردن اپ → باید فقط یک مترجم معمولی ببینید؛ زبان‌ها، ترجمه، تاریخچه، علاقه‌مندی‌ها کار می‌کنند (ترجمه‌ی نمایشی است تا API واقعی وصل کنید).
2. قطع اینترنت گوشی → دکمه‌ی «ترجمه» را بزنید → پیام خطا نمایش داده می‌شود و متن ورودی شما پاک نمی‌شود.
3. روی عنوان بالای صفحه (لوگو/نام اپ) هفت‌بار سریع (در کمتر از ۳ ثانیه) لمس کنید → صفحه‌ی PIN باز می‌شود.
4. بار اول: یک PIN حداقل ۴ رقمی تنظیم کنید. بار بعد: باید همان PIN را وارد کنید یا از دکمه‌ی اثر انگشت استفاده کنید.
5. پنج بار پشت‌سرهم PIN اشتباه وارد کنید → پیام lockout و شمارش معکوس را ببینید.
6. بعد از ورود موفق → صفحه‌ی «برنامه‌های محافظت‌شده» باز می‌شود؛ توضیح محدودیت واقعی + لیست اپ‌های نصب‌شده + دکمه‌های «باز کردن Secure Folder» و «تنظیمات امنیتی» را تست کنید.
7. اپ را کامل ببندید و دوباره باز کنید → باید مستقیم به صفحه‌ی عمومی مترجم برگردید، نه به بخش خصوصی (auto-lock).

## اتصال API ترجمه‌ی واقعی

در `app/src/main/java/.../AppContainer.kt`:
```kotlin
val translationRepository: TranslationRepository = HttpTranslationRepository(apiKeyProvider)
```
API Key را در `local.properties` (که در `.gitignore` قرار دارد) بگذارید و از طریق `BuildConfig` بخوانید — هرگز داخل کد کامیت نکنید.
