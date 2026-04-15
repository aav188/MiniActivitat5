package com.example.myapplication3v2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class GoodbyeViewModel : ViewModel() {
    var message by mutableStateOf("")
        private set

    fun initialize(text: String, repetitions: Int) {
        if (message.isEmpty()) {
            message = buildString {
                repeat(repetitions) {
                    append(text)
                    append(" ")
                }
            }.trim()
        }
    }
}
