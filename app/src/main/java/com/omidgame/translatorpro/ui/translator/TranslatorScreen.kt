package com.omidgame.translatorpro.ui.translator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.omidgame.translatorpro.data.model.Language
import com.omidgame.translatorpro.viewmodel.TranslatorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslatorScreen(
    uiState: TranslatorUiState,
    onInputChanged: (String) -> Unit,
    onTranslate: () -> Unit,
    onClear: () -> Unit,
    onSwapLanguages: () -> Unit,
    onSourceLangChanged: (String) -> Unit,
    onTargetLangChanged: (String) -> Unit,
    onLogoTap: () -> Unit, // ژست مخفی: هفت لمس روی لوگو
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "مترجم حرفه‌ای",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickableNoRipple { onLogoTap() }
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            Spacer(Modifier.height(8.dp))

            LanguageSelectorRow(
                languages = uiState.availableLanguages,
                sourceLang = uiState.sourceLang,
                targetLang = uiState.targetLang,
                onSourceLangChanged = onSourceLangChanged,
                onTargetLangChanged = onTargetLangChanged,
                onSwap = onSwapLanguages
            )

            Spacer(Modifier.height(16.dp))

            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = uiState.inputText,
                        onValueChange = onInputChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 96.dp),
                        placeholder = { Text("متن را وارد کنید…") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        maxLines = 6
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onClear) {
                            Icon(Icons.Default.Clear, contentDescription = "پاک کردن")
                        }
                        IconButton(onClick = { /* voice input hook */ }) {
                            Icon(Icons.Default.Mic, contentDescription = "ورودی صوتی")
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onTranslate,
                enabled = uiState.inputText.isNotBlank() && !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("ترجمه")
                }
            }

            Spacer(Modifier.height(12.dp))

            AnimatedVisibility(visible = uiState.errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        uiState.errorMessage ?: "",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            AnimatedVisibility(visible = uiState.translatedText.isNotBlank(), enter = fadeIn(), exit = fadeOut()) {
                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(uiState.translatedText, style = MaterialTheme.typography.bodyLarge)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = onCopy) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "کپی")
                            }
                            IconButton(onClick = onShare) {
                                Icon(Icons.Default.Share, contentDescription = "اشتراک‌گذاری")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun LanguageSelectorRow(
    languages: List<Language>,
    sourceLang: String,
    targetLang: String,
    onSourceLangChanged: (String) -> Unit,
    onTargetLangChanged: (String) -> Unit,
    onSwap: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        LanguageDropdown(
            modifier = Modifier.weight(1f),
            languages = languages,
            selected = sourceLang,
            onSelected = onSourceLangChanged
        )
        IconButton(onClick = onSwap) {
            Icon(Icons.Default.SwapHoriz, contentDescription = "جابه‌جایی زبان‌ها")
        }
        LanguageDropdown(
            modifier = Modifier.weight(1f),
            languages = languages.filter { it.code != "auto" },
            selected = targetLang,
            onSelected = onTargetLangChanged
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageDropdown(
    modifier: Modifier = Modifier,
    languages: List<Language>,
    selected: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val label = languages.find { it.code == selected }?.displayName ?: selected

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = label,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            textStyle = MaterialTheme.typography.bodyMedium
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            languages.forEach { lang ->
                DropdownMenuItem(
                    text = { Text(lang.displayName) },
                    onClick = {
                        onSelected(lang.code)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** کلیک بدون ripple تا لمسِ لوگو کاملاً شبیه یک عنوان معمولی برنامه به‌نظر برسد. */
@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return this.clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
    )
}
