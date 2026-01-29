package com.kerware.intentreceiver

import android.os.Build
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kerware.intentreceiver.ui.theme.AppTheme
import com.kerware.shared.UserProfile

class ReceiverActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val message = intent.getStringExtra(Extras.EXTRA_MESSAGE) ?: "(aucun message)"
        val profile = intent.getParcelableExtra<UserProfile>(Extras.EXTRA_PROFILE, UserProfile::class.java)

        val pid = Process.myPid()
        val processName = try {
            applicationContext.applicationInfo.processName.takeIf { it.isNotBlank() }
                ?: android.app.Application.getProcessName()
        } catch (_: Throwable) {
            "unknown"
        }

        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ReceiverScreen(
                        message = message,
                        profile = profile,
                        pid = pid,
                        processName = processName
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiverScreen(
    message: String,
    profile: UserProfile?,
    pid: Int,
    processName: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("ReceiverActivity (autre app)", style = MaterialTheme.typography.titleLarge)
        Text("PID = $pid")
        Text("processName = $processName")
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        Text("Message : $message")
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        if (profile == null) {
            Text("Profile : (absent)")
        } else {
            Text("Profile.id = ${profile.id}")
            Text("Profile.displayName = ${profile.displayName}")
            Text("Profile.score = ${profile.score}")
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Note : cette Activity accepte un Intent implicite via action com.kerware.intentdemo.ACTION_SEND_PROFILE, " +
                    "ou un Intent explicite via ComponentName.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
