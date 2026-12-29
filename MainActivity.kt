package com.liochat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

private val Purple = Color(0xFF7652E8)
private val Dark = Color(0xFF171326)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalActivity provides this) {
                MaterialTheme { LoginScreen() }
            }
        }
    }
}

private val LocalActivity = staticCompositionLocalOf<ComponentActivity> {
    error("Activity not provided")
}

@Composable
fun LoginScreen() {
    val activity = LocalActivity.current
    var phone by remember { mutableStateOf("+880") }
    var code by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("তোমার ফোন নম্বর দিয়ে LIO CHAT-এ প্রবেশ করো") }
    var waiting by remember { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize(), color = Dark) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("LIO", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
            Text("CHAT", color = Purple, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(message, color = Color.LightGray)
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = phone, onValueChange = { phone = it },
                label = { Text("ফোন নম্বর (+880...)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            if (verificationId != null) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = code, onValueChange = { code = it },
                    label = { Text("SMS OTP কোড") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val auth = FirebaseAuth.getInstance()
                    if (verificationId == null) {
                        if (!phone.startsWith("+") || phone.length < 10) {
                            message = "দেশের কোডসহ সঠিক নম্বর লিখো, যেমন +8801XXXXXXXXX"
                        } else {
                            waiting = true
                            val options = PhoneAuthOptions.newBuilder(auth)
                                .setPhoneNumber(phone)
                                .setTimeout(60L, TimeUnit.SECONDS)
                                .setActivity(activity)
                                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                    override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                                        auth.signInWithCredential(credential).addOnCompleteListener {
                                            waiting = false
                                            message = if (it.isSuccessful) "লগইন সফল হয়েছে!" else "লগইন সম্পন্ন হয়নি।"
                                        }
                                    }
                                    override fun onVerificationFailed(e: Exception) {
                                        waiting = false
                                        message = "OTP পাঠানো যায়নি: ${e.localizedMessage}"
                                    }
                                    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                                        waiting = false
                                        verificationId = id
                                        message = "SMS-এ আসা OTP লিখো।"
                                    }
                                }).build()
                            PhoneAuthProvider.verifyPhoneNumber(options)
                        }
                    } else {
                        val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
                        auth.signInWithCredential(credential).addOnCompleteListener {
                            message = if (it.isSuccessful) "লগইন সফল হয়েছে!" else "OTP সঠিক নয় বা মেয়াদ শেষ।"
                        }
                    }
                },
                enabled = !waiting,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple)
            ) {
                Text(if (waiting) "অপেক্ষা করো..." else if (verificationId == null) "OTP পাঠাও" else "যাচাই করে লগইন")
            }
            Spacer(Modifier.height(18.dp))
            Text("তোমার OTP কাউকে দেবে না।", color = Color.Gray, fontSize = 12.sp)
        }
    }
}
