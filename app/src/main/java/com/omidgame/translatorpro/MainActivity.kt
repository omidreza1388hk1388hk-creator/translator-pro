package com.omidgame.translatorpro

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.omidgame.translatorpro.data.model.InstalledAppInfo
import com.omidgame.translatorpro.security.BiometricHelper
import com.omidgame.translatorpro.ui.pin.PinScreen
import com.omidgame.translatorpro.ui.privateapps.PrivateAppsScreen
import com.omidgame.translatorpro.ui.theme.TranslatorProTheme
import com.omidgame.translatorpro.ui.translator.HistoryScreen
import com.omidgame.translatorpro.ui.translator.TranslatorScreen
import com.omidgame.translatorpro.viewmodel.PrivateAppsViewModel
import com.omidgame.translatorpro.viewmodel.PrivateSectionViewModel
import com.omidgame.translatorpro.viewmodel.TranslatorViewModel

private enum class PublicTab { TRANSLATE, HISTORY, FAVORITES }
private enum class Screen { PUBLIC, PIN, PRIVATE_APPS }

class MainActivity : FragmentActivity() {

    private val app get() = application as TranslatorProApp

    private val translatorViewModel: TranslatorViewModel by viewModels {
        TranslatorViewModel.Factory(app.container.translationRepository, app.container.historyRepository)
    }
    private val privateSectionViewModel: PrivateSectionViewModel by viewModels {
        PrivateSectionViewModel.Factory(app.container.pinManager)
    }
    private val privateAppsViewModel: PrivateAppsViewModel by viewModels {
        PrivateAppsViewModel.Factory(app.container.installedAppsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TranslatorProTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot()
                }
            }
        }
    }

    @Composable
    private fun AppRoot() {
        var screen by remember { mutableStateOf(Screen.PUBLIC) }
        var publicTab by remember { mutableStateOf(PublicTab.TRANSLATE) }

        val gestureTriggered by privateSectionViewModel.gestureTriggered.collectAsState()
        val isAuthenticated by privateSectionViewModel.isAuthenticated.collectAsState()

        // وقتی ژست مخفی (۷ لمس) کامل شد، مسیر PIN باز می‌شود
        LaunchedEffect(gestureTriggered) {
            if (gestureTriggered) {
                privateSectionViewModel.consumeGestureTrigger()
                screen = Screen.PIN
            }
        }

        when (screen) {
            Screen.PUBLIC -> PublicScreens(
                tab = publicTab,
                onTabChange = { publicTab = it },
                onLogoTap = { privateSectionViewModel.onLogoTapped() }
            )

            Screen.PIN -> PinFlow(
                onAuthenticated = {
                    privateSectionViewModel.markAuthenticated()
                    privateAppsViewModel.load()
                    screen = Screen.PRIVATE_APPS
                },
                onCancelToPublic = { screen = Screen.PUBLIC }
            )

            Screen.PRIVATE_APPS -> {
                if (!isAuthenticated) {
                    // حفاظت اضافه: بدون احراز هویت معتبر هرگز این صفحه رندر نشود
                    screen = Screen.PIN
                } else {
                    val apps by privateAppsViewModel.apps.collectAsState()
                    val loading by privateAppsViewModel.isLoading.collectAsState()
                    PrivateAppsScreen(
                        apps = apps,
                        isLoading = loading,
                        onToggleMarked = { privateAppsViewModel.toggleMarked(it) },
                        onOpenSecureFolder = {
                            com.omidgame.translatorpro.data.repository.SecureFolderIntents.openSecureFolder(this@MainActivity)
                        },
                        onOpenSecuritySettings = {
                            com.omidgame.translatorpro.data.repository.SecureFolderIntents.openSecuritySettings(this@MainActivity)
                        },
                        onLock = {
                            privateSectionViewModel.lock()
                            screen = Screen.PUBLIC
                        }
                    )
                }
            }
        }
    }

    @Composable
    private fun PublicScreens(tab: PublicTab, onTabChange: (PublicTab) -> Unit, onLogoTap: () -> Unit) {
        val uiState by translatorViewModel.uiState.collectAsState()
        val history by translatorViewModel.history.collectAsState()
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (tab) {
                    PublicTab.TRANSLATE -> TranslatorScreen(
                        uiState = uiState,
                        onInputChanged = translatorViewModel::onInputChanged,
                        onTranslate = translatorViewModel::translate,
                        onClear = translatorViewModel::clear,
                        onSwapLanguages = translatorViewModel::swapLanguages,
                        onSourceLangChanged = translatorViewModel::onSourceLangChanged,
                        onTargetLangChanged = translatorViewModel::onTargetLangChanged,
                        onLogoTap = onLogoTap,
                        onCopy = {
                            clipboard.setPrimaryClip(ClipData.newPlainText("translation", uiState.translatedText))
                        },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, uiState.translatedText)
                            }
                            startActivity(Intent.createChooser(intent, null))
                        }
                    )
                    PublicTab.HISTORY -> HistoryScreen(
                        items = history,
                        favoritesOnly = false,
                        onToggleFavorite = translatorViewModel::toggleFavorite,
                        onClearHistory = translatorViewModel::clearHistory
                    )
                    PublicTab.FAVORITES -> HistoryScreen(
                        items = history,
                        favoritesOnly = true,
                        onToggleFavorite = translatorViewModel::toggleFavorite,
                        onClearHistory = translatorViewModel::clearHistory
                    )
                }
            }
            NavigationBar {
                NavigationBarItem(
                    selected = tab == PublicTab.TRANSLATE,
                    onClick = { onTabChange(PublicTab.TRANSLATE) },
                    icon = { Icon(Icons.Default.Translate, contentDescription = null) },
                    label = { Text("مترجم") }
                )
                NavigationBarItem(
                    selected = tab == PublicTab.HISTORY,
                    onClick = { onTabChange(PublicTab.HISTORY) },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("تاریخچه") }
                )
                NavigationBarItem(
                    selected = tab == PublicTab.FAVORITES,
                    onClick = { onTabChange(PublicTab.FAVORITES) },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    label = { Text("علاقه‌مندی") }
                )
            }
        }
    }

    @Composable
    private fun PinFlow(onAuthenticated: () -> Unit, onCancelToPublic: () -> Unit) {
        val pinManager = app.container.pinManager
        var isSettingNewPin by remember { mutableStateOf(!pinManager.isPinSet()) }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        var isLockedOut by remember { mutableStateOf(pinManager.isLockedOut()) }

        PinScreen(
            isSettingNewPin = isSettingNewPin,
            isLockedOut = isLockedOut,
            lockoutSecondsRemaining = pinManager.lockoutRemainingSeconds(),
            errorMessage = errorMessage,
            canUseBiometric = !isSettingNewPin && BiometricHelper.canAuthenticate(this@MainActivity),
            onSubmitPin = { pin ->
                if (isSettingNewPin) {
                    if (pin.length < 4) {
                        errorMessage = "حداقل ۴ رقم وارد کنید"
                    } else {
                        pinManager.setPin(pin)
                        isSettingNewPin = false
                        errorMessage = null
                        onAuthenticated()
                    }
                } else {
                    if (pinManager.verify(pin)) {
                        errorMessage = null
                        onAuthenticated()
                    } else {
                        isLockedOut = pinManager.isLockedOut()
                        errorMessage = if (isLockedOut) null else "کد اشتباه است"
                    }
                }
            },
            onBiometricRequested = {
                BiometricHelper.authenticate(
                    activity = this@MainActivity,
                    title = "تایید هویت",
                    subtitle = "برای ادامه هویت خود را تایید کنید",
                    onSuccess = onAuthenticated,
                    onError = { errorMessage = it }
                )
            }
        )
    }
}
