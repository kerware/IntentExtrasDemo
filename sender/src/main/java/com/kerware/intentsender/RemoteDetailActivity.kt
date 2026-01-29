package com.kerware.intentsender

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kerware.intentsender.ui.theme.AppTheme

class RemoteDetailActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionId = intent.getStringExtra(Extras.EXTRA_MESSAGE) ?: "N/A"
        val pid = Process.myPid()
        val processName = try {
            applicationContext.applicationInfo.processName.takeIf { it.isNotBlank() }
                ?: android.app.Application.getProcessName() // API 28+
        } catch (_: Throwable) {
            "unknown"
        }

        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RemoteScreen(
                        sessionId = sessionId,
                        pid = pid,
                        processName = processName,
                        onClose = { finish() }
                    )
                }
            }
        }
    }

    companion object {
        fun buildIntent(context: Context, sessionId: String): Intent {
            return Intent(context, RemoteDetailActivity::class.java).apply {
                putExtra(Extras.EXTRA_MESSAGE, sessionId)
            }
        }
    }
}

@Composable
private fun RemoteScreen(sessionId: String, pid: Int, processName: String, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("RemoteDetailActivity (process différent)", style = MaterialTheme.typography.titleLarge)
        Text("sessionId = $sessionId")
        Text("PID = $pid")
        Text("processName = $processName")
        Spacer(Modifier.height(8.dp))
        Button(onClick = onClose) { Text("Fermer") }
    }
}
