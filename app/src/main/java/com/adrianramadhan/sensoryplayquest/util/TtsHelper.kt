package com.adrianramadhan.sensoryplayquest.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID

class TtsHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("id", "ID").let { loc ->
                    if (tts?.isLanguageAvailable(loc) == TextToSpeech.LANG_AVAILABLE) loc
                    else Locale.getDefault()
                }
                ready = true
            }
        }
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (!ready) { onDone?.invoke(); return }
        val id = UUID.randomUUID().toString()
        if (onDone != null) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { if (utteranceId == id) onDone() }
                override fun onError(utteranceId: String?) { if (utteranceId == id) onDone() }
            })
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stop() { tts?.stop() }

    fun shutdown() { tts?.shutdown() }
}
