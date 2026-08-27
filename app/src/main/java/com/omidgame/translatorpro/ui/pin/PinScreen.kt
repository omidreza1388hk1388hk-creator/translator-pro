package com.omidgame.translatorpro.ui.pin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/**
 * صفحه‌ی ورود بخش خصوصی. این صفحه فقط بعد از ژست مخفی (۷ لمس روی لوگو) نمایش داده می‌شود
 * و هیچ اشاره‌ی متنی به «بخش خصوصی» یا «hidden apps» در حالت قفل بیرون از این مسیر وجود ندارد.
 */
@Composable
fun PinScreen(
    isSettingNewPin: Boolean,
    isLockedOut: Boolean,
    lockoutSecondsRemaining: Long,
    errorMessage: String?,
    canUseBiometric: Boolean,
    onSubmitPin: (String) -> Unit,
    onBiometricRequested: () -> Unit
) {
    var pin by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (isSettingNewPin) "یک PIN جدید تنظیم کنید" else "ورود",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (isSettingNewPin) "این PIN فقط برای شما ذخیره می‌شود" else "کد PIN را وارد کنید",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 8) pin = it.filter(Char::isDigit) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                enabled = !isLockedOut,
                singleLine = true,
                modifier = Modifier.width(180.dp)
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            if (isLockedOut) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "تعداد تلاش‌ها زیاد بود. ${lockoutSecondsRemaining} ثانیه صبر کنید.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { onSubmitPin(pin); pin = "" },
                enabled = !isLockedOut && pin.length in 4..8,
                modifier = Modifier.width(180.dp)
            ) {
                Text(if (isSettingNewPin) "تنظیم" else "تایید")
            }

            if (!isSettingNewPin && canUseBiometric && !isLockedOut) {
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = onBiometricRequested, modifier = Modifier.width(180.dp)) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("اثر انگشت")
                }
            }
        }
    }
}
