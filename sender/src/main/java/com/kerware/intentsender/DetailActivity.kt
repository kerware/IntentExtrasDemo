package com.kerware.intentsender

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kerware.intentsender.ui.theme.AppTheme

class DetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val name = intent.getStringExtra(Extras.EXTRA_NAME) ?: "N/A"
        val age = intent.getIntExtra(Extras.EXTRA_AGE, -1)
        val isTeacher = intent.getBooleanExtra(Extras.EXTRA_IS_TEACHER, false)

        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DetailScreen(
                        title = "DetailActivity (même process)",
                        lines = listOf(
                            "name = $name",
                            "age = $age",
                            "isTeacher = $isTeacher"
                        ),
                        onClose = { finish() }
                    )
                }
            }
        }
    }

    companion object {
        fun buildIntent(context: Context, name: String, age: Int, isTeacher: Boolean): Intent {
            return Intent(context, DetailActivity::class.java).apply {
                putExtra(Extras.EXTRA_NAME, name)
                putExtra(Extras.EXTRA_AGE, age)
                putExtra(Extras.EXTRA_IS_TEACHER, isTeacher)
            }
        }
    }
}

@Composable
internal fun DetailScreen(
    title: String,
    lines: List<String>,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        lines.forEach { Text(it) }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onClose) { Text("Fermer") }
    }
}
