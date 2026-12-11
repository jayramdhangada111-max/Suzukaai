package com.suzuka.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var output: TextView
    private lateinit var input: EditText
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("hi", "IN")
            }
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER_HORIZONTAL
        layout.setPadding(24, 35, 24, 24)
        layout.setBackgroundColor(Color.rgb(10, 15, 35))

        val title = TextView(this)
        title.text = "SUZUKA AI"
        title.textSize = 32f
        title.setTextColor(Color.CYAN)
        title.gravity = Gravity.CENTER
        layout.addView(title)

        val subtitle = TextView(this)
        subtitle.text = "Your Personal AI Assistant ❤️"
        subtitle.textSize = 16f
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = Gravity.CENTER
        layout.addView(subtitle)

        output = TextView(this)
        output.text = "Hello! Main Suzuka hoon. Mujhse baat karo!"
        output.textSize = 19f
        output.setTextColor(Color.WHITE)
        output.setPadding(12, 35, 12, 35)
        layout.addView(output)

        input = EditText(this)
        input.hint = "Yahan apna sawal likho..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.LTGRAY)
        layout.addView(input)

        val sendButton = Button(this)
        sendButton.text = "Send Message"
        layout.addView(sendButton)

        val voiceButton = Button(this)
        voiceButton.text = "🎤 Speak to Suzuka"
        layout.addView(voiceButton)

        sendButton.setOnClickListener {
            val message = input.text.toString().trim()

            if (message.isNotEmpty()) {
                output.text = "You: $message\n\nSuzuka: Gemini AI connection agle step mein jodega."
                input.text.clear()
            }
        }

        voiceButton.setOnClickListener {
            startVoiceInput()
        }

        setContentView(layout)
    }

    private fun startVoiceInput() {
        if (!packageManager.hasSystemFeature(
                android.content.pm.PackageManager.FEATURE_MICROPHONE
            )) {
            output.text = "Microphone available nahi hai."
            return
        }

        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "hi-IN"
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Suzuka ko apna sawal batao"
            )
            startActivityForResult(intent, 100)
        } catch (e: Exception) {
            output.text = "Voice service available nahi hai."
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val spokenText = results?.firstOrNull()

            if (!spokenText.isNullOrEmpty()) {
                input.setText(spokenText)
                output.text = "You said: $spokenText"
                speak("Aapne kaha $spokenText")
            }
        }
    }

    private fun speak(message: String) {
        tts?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "suzuka_voice"
        )
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
