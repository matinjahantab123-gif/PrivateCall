package com.matin.privatecall

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.security.MessageDigest

private fun pinHash(value: String): String = MessageDigest.getInstance("SHA-256")\n    .digest(value.toByteArray())\n    .joinToString("") { "%02x".format(it) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("privatecall", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF8DA2FF),
                background = androidx.compose.ui.graphics.Color(0xFF101522),
                surface = androidx.compose.ui.graphics.Color(0xFF1A2233)
            )) {
                var savedPin by remember { mutableStateOf(prefs.getString("pin", null)) }
                var unlocked by remember { mutableStateOf(savedPin == null) }
                var pin by remember { mutableStateOf("") }
                var number by remember { mutableStateOf(prefs.getString("number", "") ?: "") }
                var message by remember { mutableStateOf("") }

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("PrivateCall", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text("قفل حریم خصوصی", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(28.dp))

                        if (!unlocked) {
                            Text("رمز ورود را وارد کن")
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = pin, onValueChange = { pin = it.take(8); message = "" },
                                label = { Text("رمز") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = {
                                if (pinHash(pin) == savedPin) { unlocked = true; pin = "" }
                                else message = "رمز واردشده درست نیست"
                            }) { Text("ورود") }
                            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error)
                        } else {
                            Text(if (savedPin == null) "برای شروع یک رمز ۴ تا ۸ رقمی تعیین کن" else "برنامه باز است")
                            Spacer(Modifier.height(12.dp))
                            if (savedPin == null) {
                                OutlinedTextField(
                                    value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(8) },
                                    label = { Text("رمز جدید") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = {
                                    if (pin.length in 4..8) {
                                        prefs.edit().putString("pin", pinHash(pin)).apply()
                                        savedPin = pinHash(pin); pin = ""; message = "رمز ذخیره شد"
                                    } else message = "رمز باید ۴ تا ۸ رقم باشد"
                                }) { Text("ذخیره رمز") }
                            } else {
                                OutlinedTextField(
                                    value = number, onValueChange = { number = it.take(20) },
                                    label = { Text("شماره موردنظر") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = {
                                    prefs.edit().putString("number", number.trim()).apply()
                                    message = "شماره ذخیره شد"
                                }) { Text("ذخیره شماره") }
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(onClick = { unlocked = false }) { Text("قفل برنامه") }
                            }
                            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(18.dp))
                            Text(
                                "نسخه آزمایشی: فعلاً فقط ورود با رمز و ذخیره شماره را انجام می‌دهد. " +
                                "قفل‌کردن تماس و پیامک در برنامه‌های اصلی سامسونگ هنوز پیاده‌سازی نشده است.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
