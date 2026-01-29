package com.kerware.intentsender

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kerware.intentsender.ui.theme.AppTheme
import com.kerware.shared.UserProfile

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SenderHome(
                        onOpenDetailSameApp = { name, age, isTeacher ->
                            startActivity(DetailActivity.buildIntent(this, name, age, isTeacher))
                        },
                        onOpenRemoteProcess = { sessionId ->
                            startActivity(RemoteDetailActivity.buildIntent(this, sessionId))
                        },
                        onSendToReceiverImplicit = { profile, message ->
                            try {
                                startActivity(buildImplicitReceiverIntent(profile, message))
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(
                                    this,
                                    "Receiver app non installée (ou intent-filter manquant).",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        onSendToReceiverExplicit = { profile, message ->
                            try {
                                startActivity(buildExplicitReceiverIntent(profile, message))
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(
                                    this,
                                    "Receiver app non installée (component introuvable).",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )
                }
            }
        }
    }

    private fun buildImplicitReceiverIntent(profile: UserProfile, message: String): Intent {
        return Intent("com.kerware.intentdemo.ACTION_SEND_PROFILE").apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            putExtra(Extras.EXTRA_PROFILE, profile)
            putExtra(Extras.EXTRA_MESSAGE, message)
        }
    }

    private fun buildExplicitReceiverIntent(profile: UserProfile, message: String): Intent {
        val component = ComponentName(
            "com.kerware.intentreceiver",
            "com.kerware.intentreceiver.ReceiverActivity"
        )
        return Intent().apply {
            this.component = component
            putExtra(Extras.EXTRA_PROFILE, profile)
            putExtra(Extras.EXTRA_MESSAGE, message)
        }
    }
}

@Composable
private fun SenderHome(
    onOpenDetailSameApp: (name: String, age: Int, isTeacher: Boolean) -> Unit,
    onOpenRemoteProcess: (sessionId: String) -> Unit,
    onSendToReceiverImplicit: (profile: UserProfile, message: String) -> Unit,
    onSendToReceiverExplicit: (profile: UserProfile, message: String) -> Unit
) {
    var name by remember { mutableStateOf("Olivier") }
    var ageText by remember { mutableStateOf("35") }
    var isTeacher by remember { mutableStateOf(true) }
    var scoreText by remember { mutableStateOf("100") }
    var message by remember { mutableStateOf("Bonjour depuis l'app Sender !") }

    val age = ageText.toIntOrNull() ?: 0
    val score = scoreText.toIntOrNull() ?: 0
    val profile = remember(name, score) { UserProfile(id = 42L, displayName = name, score = score) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Intent + putExtra/getExtra (Sender)", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = ageText,
            onValueChange = { ageText = it },
            label = { Text("Âge") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Formateur ?")
            Switch(checked = isTeacher, onCheckedChange = { isTeacher = it })
        }

        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

        OutlinedTextField(
            value = scoreText,
            onValueChange = { scoreText = it },
            label = { Text("Score (Parcelable UserProfile)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message") },
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

        Button(
            onClick = {
                if (age <= 0) return@Button
                onOpenDetailSameApp(name, age, isTeacher)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("1) Ouvrir DetailActivity (même app / même process)")
        }

        Button(
            onClick = { onOpenRemoteProcess("SESSION-" + System.currentTimeMillis()) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("2) Ouvrir RemoteDetailActivity (même app / process différent)")
        }

        Button(
            onClick = { onSendToReceiverImplicit(profile, message) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("3) Envoyer vers Receiver (autre app) — Intent implicite")
        }

        Button(
            onClick = { onSendToReceiverExplicit(profile, message) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("4) Envoyer vers Receiver (autre app) — Intent explicite (ComponentName)")
        }

        Spacer(Modifier.height(6.dp))
        Text(
            "Installe d'abord l'app Receiver pour les boutons 3/4.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
