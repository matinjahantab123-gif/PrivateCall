package com.matin.privatecall

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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

private fun pinHash(value: String): String = MessageDigest.getInstance("SHA-256")
    .digest(value.toByteArray())
    .joinToString("") { "%02x".format(it) }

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
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { result ->
                    message = if (result.values.all { it }) "مجوزهای تماس و اعلان فعال شد" else "برای کارکرد درست، مجوزهای درخواستی را فعال کن"
                }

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
                            Text(if (savedPin == null) "برای شروع یک رمز ۴ تا ۸ رقمی تعیین کن" else "شماره‌ای را که می‌خواهی محافظت شود وارد کن")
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
                                Spacer(Modifier.height(10.dp))
                                Button(onClick = {
                                    val permissions = mutableListOf(Manifest.permission.READ_PHONE_STATE, Manifest.permission.READ_CALL_LOG)
                                    if (Build.VERSION.SDK_INT >= 33) permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                                    permissionLauncher.launch(permissions.toTypedArray())
                                }) { Text("فعال‌سازی مجوز تماس و اعلان") }
                                if (Build.VERSION.SDK_INT >= 34) {
                                    OutlinedButton(onClick = {
                                        startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                            data = Uri.parse("package:$packageName")
                                        })
                                    }) { Text("اجازه نمایش تمام‌صفحه") }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(onClick = { unlocked = false }) { Text("قفل برنامه") }
                            }
                            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(18.dp))
                            Text(
                                "هنگام تماس شماره ذخیره‌شده، اعلان تمام‌صفحه رمز نمایش داده می‌شود. در صورت محدودیت نسخه اندروید یا اپراتور، ممکن است فقط اعلان تماس نمایش داده شود.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
