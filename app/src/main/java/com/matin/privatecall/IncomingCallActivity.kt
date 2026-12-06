package com.matin.privatecall
import android.os.Build
import android.os.Bundle
import android.telecom.Call
import android.telecom.VideoProfile
import android.view.WindowManager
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
private fun checkHash(v:String)=MessageDigest.getInstance("SHA-256").digest(v.toByteArray()).joinToString(""){"%02x".format(it)}
class IncomingCallActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
 if(Build.VERSION.SDK_INT>=27){setShowWhenLocked(true);setTurnScreenOn(true)}else{@Suppress("DEPRECATION") window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)}
 window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
 val prefs=getSharedPreferences("privatecall",MODE_PRIVATE);val protected=PrivateInCallService.protectedCall;val call=PrivateInCallService.activeCall
 val caller=call?.details?.callerDisplayName?:call?.details?.handle?.schemeSpecificPart?:"تماس ورودی"
 setContent{MaterialTheme(colorScheme=darkColorScheme()){
 var pin by remember{mutableStateOf("")};var unlocked by remember{mutableStateOf(!protected)};var error by remember{mutableStateOf("")};var callState by remember{mutableIntStateOf(call?.state?:Call.STATE_DISCONNECTED)}
 DisposableEffect(call){val cb=object:Call.Callback(){override fun onStateChanged(c:Call,s:Int){callState=s;if(s==Call.STATE_DISCONNECTED)finish()}};call?.registerCallback(cb);onDispose{if(call!=null)runCatching{call.unregisterCallback(cb)}}}
 Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){Column(Modifier.fillMaxSize().padding(26.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
 Text("PrivateCall",style=MaterialTheme.typography.headlineLarge);Spacer(Modifier.height(18.dp));Text(caller,style=MaterialTheme.typography.titleLarge);Text(if(protected)"این مخاطب با رمز محافظت شده است" else "تماس ورودی")
 if(!unlocked){Spacer(Modifier.height(20.dp));OutlinedTextField(pin,{pin=it.filter(Char::isDigit).take(8);error=""},label={Text("رمز تماس")},visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword))
 Button(onClick={if(prefs.getString("pin",null)==checkHash(pin)){unlocked=true;pin="";error=""}else{error="رمز اشتباه است";pin=""}}){Text("تأیید رمز")};if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
 }else{Spacer(Modifier.height(24.dp));Button(onClick={PrivateInCallService.activeCall?.answer(VideoProfile.STATE_AUDIO_ONLY);finish()},enabled=callState==Call.STATE_RINGING,modifier=Modifier.fillMaxWidth()){Text("پاسخ به تماس")}}
 Spacer(Modifier.height(12.dp));OutlinedButton(onClick={PrivateInCallService.activeCall?.reject(false,null);finish()},modifier=Modifier.fillMaxWidth()){Text("رد تماس")}
 }}}
 }
 override fun onStart(){super.onStart();if(PrivateInCallService.activeCall==null||PrivateInCallService.activeCall?.state==Call.STATE_DISCONNECTED)finish()}
}
