// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import helium314.keyboard.latin.settings.Settings

/** Use the device's speech service when a separate voice IME is not enabled. */
class PersonalVoiceInput(private val ime: LatinIME) {
    private var recognizer: SpeechRecognizer? = null

    fun toggle() {
        recognizer?.let {
            // Second tap finishes the utterance early.
            it.stopListening()
            return
        }
        val hasDefault = SpeechRecognizer.isRecognitionAvailable(ime)
        val hasOnDevice = SpeechRecognizer.isOnDeviceRecognitionAvailable(ime)
        if (!hasDefault && !hasOnDevice) {
            toast(R.string.personal_voice_no_service)
            return
        }
        if (ime.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            try {
                ime.startActivity(Intent(ime, VoicePermissionActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                toast(R.string.personal_voice_permission)
            }
            return
        }
        val connection = ime.currentInputConnection ?: return
        try {
            val speech = if (hasDefault) SpeechRecognizer.createSpeechRecognizer(ime)
                else SpeechRecognizer.createOnDeviceSpeechRecognizer(ime)
            recognizer = speech
            speech.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { toast(R.string.personal_voice_listening) }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
                override fun onError(error: Int) {
                    if (recognizer !== speech) return
                    close()
                    toast(R.string.personal_voice_error)
                }
                override fun onResults(results: Bundle?) {
                    if (recognizer !== speech) return
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    close()
                    if (!text.isNullOrBlank() && ime.currentInputConnection === connection &&
                        ime.isInputViewShown && Settings.getValues().mShowsVoiceInputKey) {
                        ime.onTextInput(text)
                    }
                }
            })
            val language = RichInputMethodManager.getInstance().currentSubtypeLocale.toLanguageTag()
            speech.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            })
        } catch (_: Exception) {
            close()
            toast(R.string.personal_voice_error)
        }
    }

    fun close() {
        val previous = recognizer ?: return
        recognizer = null
        previous.cancel()
        previous.destroy()
    }

    private fun toast(id: Int) = Toast.makeText(ime, id, Toast.LENGTH_SHORT).show()

}

/** Only requested after a deliberate press of the microphone button. */
class VoicePermissionActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            finish()
            return
        }
        requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val message = if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED)
            R.string.personal_voice_tap_again else R.string.personal_voice_permission
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
