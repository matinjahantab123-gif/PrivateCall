package com.matin.privatecall
import android.app.role.RoleManager
import android.content.Intent
import android.database.Cursor
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.net.Uri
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
private fun pinHash(value:String)=MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString(""){"%02x".format(it)}
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val prefs=getSharedPreferences("privatecall",MODE_PRIVATE)
 setContent { MaterialTheme(colorScheme=darkColorScheme()){
 var savedPin by remember{mutableStateOf(prefs.getString("pin",null))}
 var unlocked by remember{mutableStateOf(savedPin==null)}
 var pin by remember{mutableStateOf("")}
 var contactName by remember{mutableStateOf(prefs.getString("contact_name","")?:"")}
 var protectedNumber by remember{mutableStateOf(prefs.getString("number","")?:"")}
 var message by remember{mutableStateOf("")}
 var isDialer by remember{mutableStateOf(Build.VERSION.SDK_INT>=29 && getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_DIALER)==true)}
 val roleManager=if(Build.VERSION.SDK_INT>=29)getSystemService(RoleManager::class.java) else null
 val roleLauncher=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){isDialer=Build.VERSION.SDK_INT>=29&&roleManager?.isRoleHeld(RoleManager.ROLE_DIALER)==true;message=if(isDialer)"PrivateCall برنامه پیش‌فرض تماس شد" else "انتخاب PrivateCall را تأیید کن"}
 val contactLauncher=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){res->
 if(res.resultCode==RESULT_OK){val uri:Uri?=res.data?.data;if(uri!=null){var n="";var p="";val c:Cursor?=contentResolver.query(uri,arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER),null,null,null);c?.use{if(it.moveToFirst()){n=it.getString(0)?:"";p=it.getString(1)?:""}}
 if(p.isNotBlank()){contactName=n;protectedNumber=p;prefs.edit().putString("contact_name",n).putString("number",p).apply();message="مخاطب انتخاب و ذخیره شد"}else message="شماره‌ای برای مخاطب پیدا نشد"}}}
 val contactPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->if(granted)contactLauncher.launch(Intent(Intent.ACTION_PICK,ContactsContract.CommonDataKinds.Phone.CONTENT_URI))else message="اجازه دسترسی به مخاطبین لازم است"}
 Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
 Text("PrivateCall",style=MaterialTheme.typography.headlineLarge);Text("قفل تماس با انتخاب مخاطب")
 Spacer(Modifier.height(22.dp))
 if(!unlocked){Text("رمز ورود برنامه");OutlinedTextField(pin,{pin=it.filter(Char::isDigit).take(8)},label={Text("رمز")},visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword));Button(onClick={if(pinHash(pin)==savedPin){unlocked=true;pin=""}else message="رمز اشتباه است"}){Text("ورود")}}
 else if(savedPin==null){Text("یک رمز ۴ تا ۸ رقمی تعیین کن");OutlinedTextField(pin,{pin=it.filter(Char::isDigit).take(8)},label={Text("رمز جدید")},visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword));Button(onClick={if(pin.length in 4..8){val h=pinHash(pin);prefs.edit().putString("pin",h).apply();savedPin=h;pin="";message="رمز ذخیره شد"}else message="رمز باید ۴ تا ۸ رقم باشد"}){Text("ذخیره رمز")}}
 else {Text("مخاطب محافظت‌شده");Text(if(contactName.isNotBlank())"$contactName • $protectedNumber" else "هنوز مخاطبی انتخاب نشده")
 Button(onClick={if(checkSelfPermission(android.Manifest.permission.READ_CONTACTS)==android.content.pm.PackageManager.PERMISSION_GRANTED)contactLauncher.launch(Intent(Intent.ACTION_PICK,ContactsContract.CommonDataKinds.Phone.CONTENT_URI))else contactPermission.launch(android.Manifest.permission.READ_CONTACTS)},modifier=Modifier.fillMaxWidth()){Text("انتخاب از مخاطبین")}
 Spacer(Modifier.height(12.dp))
 Button(onClick={if(Build.VERSION.SDK_INT>=29&&roleManager?.isRoleAvailable(RoleManager.ROLE_DIALER)==true)roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER))else message="انتخاب برنامه پیش‌فرض تماس در این نسخه پشتیبانی نمی‌شود"},modifier=Modifier.fillMaxWidth()){Text(if(isDialer)"PrivateCall برنامه پیش‌فرض تماس است" else "تنظیم PrivateCall به‌عنوان برنامه تماس")}
 Text("برای نمایش رمز قبل از پاسخ، PrivateCall باید برنامه پیش‌فرض تماس گوشی باشد.",style=MaterialTheme.typography.bodySmall)
 TextButton(onClick={unlocked=false}){Text("قفل تنظیمات")}
 }
 if(message.isNotBlank())Text(message,color=MaterialTheme.colorScheme.primary)
 }}}
 }
}
