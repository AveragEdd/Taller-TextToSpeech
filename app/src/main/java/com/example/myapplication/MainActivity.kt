package com.example.myapplication

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TextToSpeechApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextToSpeechApp() {
    val context = LocalContext.current
    var textToSpeak by remember { mutableStateOf("") }
    var selectedVoice by remember { mutableStateOf<Voice?>(null) }
    var voiceList by remember { mutableStateOf<List<Voice>>(emptyList()) }
    var isTtsReady by remember { mutableStateOf(false) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    // Inicializar TTS al inicio
    LaunchedEffect(Unit) {
        var tts: TextToSpeech? = null
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setLanguage(Locale("es", "ES"))

                val voices = tts?.voices
                    ?.filter { !it.isNetworkConnectionRequired }
                    ?.sortedBy { it.locale.displayName }
                    ?: emptyList()

                voiceList = voices
                selectedVoice = voices.firstOrNull()
                isTtsReady = true
                ttsInstance = tts
            }
        }
    }
    // Liberar TTS al salir
    DisposableEffect(Unit) {
        onDispose {
            ttsInstance?.stop()
            ttsInstance?.shutdown()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = textToSpeak,
            onValueChange = { textToSpeak = it },
            label = { Text("Escribe el texto a leer") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 6
        )

        if (voiceList.isNotEmpty()) {
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                TextField(
                    value = selectedVoice?.name ?: "Selecciona una voz",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Voz") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    voiceList.forEach { voice ->
                        DropdownMenuItem(
                            text = { Text(voice.name) },
                            onClick = {
                                selectedVoice = voice
                                expanded = false
                            }
                        )
                    }
                }
            }
        } else {
            Text(
                "No se encontraron voces. Se usará la predeterminada.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                if (textToSpeak.isNotEmpty() && isTtsReady) {
                    selectedVoice?.let { ttsInstance?.voice = it }
                    ttsInstance?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, null)
                }
            },
            enabled = isTtsReady && textToSpeak.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Leer texto")
        }
    }
}