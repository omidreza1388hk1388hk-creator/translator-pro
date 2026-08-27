package com.omidgame.translatorpro.ui.privateapps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.omidgame.translatorpro.data.model.InstalledAppInfo

/**
 * این صفحه فقط بعد از احراز هویت موفق قابل مشاهده است.
 * صادقانه توضیح می‌دهد که چرا اپلیکیشن‌های معمولی نمی‌توانند اپ‌های دیگر را
 * از لانچر سامسونگ مخفی/کنترل کنند، و کاربر را به Secure Folder رسمی هدایت می‌کند.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateAppsScreen(
    apps: List<InstalledAppInfo>,
    isLoading: Boolean,
    onToggleMarked: (String) -> Unit,
    onOpenSecureFolder: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onLock: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("برنامه‌های محافظت‌شده") },
                actions = {
                    IconButton(onClick = onLock) {
                        Icon(Icons.Default.Lock, contentDescription = "قفل کردن")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            ElevatedCard(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "محدودیت واقعی اندروید",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "اندروید و One UI اجازه نمی‌دهند یک اپ معمولی، اپ دیگری را از لانچر مخفی، " +
                            "غیرفعال یا کنترل کند. تنها راه رسمی و واقعی روی گلکسی شما «Secure Folder» " +
                            "سامسونگ است. لیست پایین فقط برای علامت‌گذاری و یادآوری شماست — انتقال واقعی " +
                            "برنامه به داخل Secure Folder را باید خودتان، یک‌بار، از طریق تنظیمات رسمی سامسونگ انجام دهید.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    Row {
                        FilledTonalButton(onClick = onOpenSecureFolder) {
                            Icon(Icons.Default.Folder, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("باز کردن Secure Folder")
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = onOpenSecuritySettings) {
                            Icon(Icons.Default.Settings, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تنظیمات امنیتی")
                        }
                    }
                }
            }

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    ListItem(
                        headlineContent = { Text(app.label) },
                        supportingContent = { Text(app.packageName, style = MaterialTheme.typography.bodyMedium) },
                        trailingContent = {
                            Checkbox(
                                checked = app.isMarkedForSecureFolder,
                                onCheckedChange = { onToggleMarked(app.packageName) }
                            )
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
