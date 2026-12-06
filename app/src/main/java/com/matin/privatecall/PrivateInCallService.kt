package com.matin.privatecall
import android.content.Intent
import android.telecom.Call
import android.telecom.InCallService
class PrivateInCallService:InCallService(){
 override fun onCallAdded(call:Call){super.onCallAdded(call);activeCall=call
 val target=getSharedPreferences("privatecall",MODE_PRIVATE).getString("number","").orEmpty()
 val incoming=call.details.handle?.schemeSpecificPart.orEmpty()
 protectedCall=sameNumber(incoming,target)
 call.registerCallback(object:Call.Callback(){override fun onStateChanged(call:Call,state:Int){if(state==Call.STATE_DISCONNECTED&&activeCall==call)activeCall=null}})
 startActivity(Intent(this,IncomingCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP))
 }
 override fun onCallRemoved(call:Call){if(activeCall==call)activeCall=null;super.onCallRemoved(call)}
 private fun sameNumber(a:String,b:String):Boolean{val x=a.filter(Char::isDigit);val y=b.filter(Char::isDigit);return x.isNotEmpty()&&y.isNotEmpty()&&(x==y||(x.length>=10&&y.length>=10&&x.takeLast(10)==y.takeLast(10)))}
 companion object{@Volatile var activeCall:Call?=null;@Volatile var protectedCall=false}
}
