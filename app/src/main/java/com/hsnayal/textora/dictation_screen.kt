package com.hsnayal.textora

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontStyle

@Composable
fun DictationScreen() {

    val context = LocalContext.current

    var fullText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("en-US") }

    val speechRecognizer = remember {
        SpeechRecognizer.createSpeechRecognizer(context)
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer.destroy()
        }
    }

    fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, selectedLanguage)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {

            override fun onResults(results: Bundle) {
                val spokenText =
                    results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()

                if (!spokenText.isNullOrBlank()) {

                    val formatted = formatWithPunctuation(
                        input = spokenText,
                        isStartOfParagraph = fullText.isBlank()
                    )

                    fullText = if (fullText.isBlank()) {
                        formatted
                    } else {
                        "$fullText $formatted"
                    }
                }

                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer.startListening(intent)
        isListening = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Textora - Speech to Text",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(5.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            Button(
                onClick = { selectedLanguage = "en-US" },
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (selectedLanguage == "en-US")
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("English")
            }

            Button(
                onClick = { selectedLanguage = "hi-IN" },
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (selectedLanguage == "hi-IN")
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Hindi")
            }
        }

        Spacer(Modifier.height(1.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    color = Color(0xFFb3ffff),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(vertical = 18.dp, horizontal = 20.dp)
        ) {

            if (fullText.isEmpty()) {
                Text(
                    text = "Tap here to type or tap the mic to speak",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    fontStyle = FontStyle.Italic
                )
            }

            BasicTextField(
                value = fullText,
                onValueChange = { fullText = it },
                textStyle = TextStyle(
                    fontSize = 17.sp,
                    color = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(1.dp))

        Button(
            onClick = { startListening() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isListening
        ) {
            Text(if (isListening) "Listening…" else "🎙 Speak")
        }
    }
}

private fun detectSentenceEnding(text: String): String {
    val t = text.lowercase().trim()

    // 🔹 Question detection (English)
    val questionStarters = listOf(
        "what", "why", "how", "when", "where",
        "who", "whom", "which", "is", "are",
        "do", "does", "did", "can", "could",
        "should", "would", "will", "shall"
    )

    if (questionStarters.any { t.startsWith("$it ") }) {
        return "?"
    }

    // 🔹 Hindi question detection
    if (
        t.contains("क्या") ||
        t.endsWith("है क्या") ||
        t.endsWith("होगा क्या") ||
        t.endsWith("था क्या")
    ) {
        return "?"
    }

    // 🔹 Excitement / emphasis
    if (
        t.contains("wow") ||
        t.contains("amazing") ||
        t.contains("great") ||
        t.contains("awesome") ||
        t.contains("excellent")
    ) {
        return "!"
    }

    // 🔹 Default
    return if (t.any { it in 'अ'..'ह' }) "।" else "."
}


private fun formatWithPunctuation(
    input: String,
    isStartOfParagraph: Boolean
): String {
    if (input.isBlank()) return ""

    var text = input.trim().lowercase()

    // Spoken punctuation
    val punctuationMap = mapOf(
        " comma" to ",",
        " full stop" to ".",
        " dot" to ".",
        " period" to ".",
        " question mark" to "?",
        " exclamation mark" to "!",
        " semicolon" to ";",
        " colon" to ":",
        " विराम" to "।",
        " प्रश्न चिन्ह" to "?"
    )

    punctuationMap.forEach { (word, symbol) ->
        text = text.replace(word, symbol)
    }

    text = text.trim()

    // Capitalize
    text = text.replaceFirstChar { it.uppercase() }

    // If user already spoke punctuation, respect it
    if (text.endsWith(".") ||
        text.endsWith("?") ||
        text.endsWith("!") ||
        text.endsWith(";") ||
        text.endsWith(":") ||
        text.endsWith("।")
    ) {
        return text
    }

    // 🔥 Auto-detect intent
    val ending = detectSentenceEnding(text)

    return text + ending
}
