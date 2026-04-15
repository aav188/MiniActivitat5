package com.example.myapplication3v2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {
    var text by mutableStateOf("")
        private set
    var repetitions by mutableStateOf("")
        private set
    var message by mutableStateOf("Hello World!")
        private set

    fun updateText(newText: String) {
        text = newText
    }

    fun updateRepetitions(newRepetitions: String) {
        repetitions = newRepetitions
    }

    fun updateMessage(newMessage: String) {
        message = newMessage
    }
}
