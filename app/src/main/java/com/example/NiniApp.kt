package com.example

import android.app.Application
import com.example.audio.AudioEngine
import com.example.audio.SpeechEffortDetector
import com.example.data.local.NiniDatabase
import com.example.data.repository.NiniRepository

class AppContainer(application: Application) {
    val database: NiniDatabase = NiniDatabase.getInstance(application)
    val repository: NiniRepository = NiniRepository(database.niniDao())
    val audioEngine: AudioEngine = AudioEngine(application)
    val speechDetector: SpeechEffortDetector = SpeechEffortDetector(application)
}

class NiniApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
