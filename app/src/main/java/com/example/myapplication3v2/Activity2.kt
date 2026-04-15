package com.example.myapplication3v2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel


class Activity2 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val text = intent.getStringExtra("text") ?: ""
        val repetitions = intent.getStringExtra("repetitions")?.toIntOrNull() ?: 0

        setContent {
            val viewModel: GoodbyeViewModel = viewModel()
            viewModel.initialize(text, repetitions)

            GoodbyeScreen(
                message = viewModel.message,
                onGoBack = {
                    val resultIntent = Intent()
                    resultIntent.putExtra("byeMessage", viewModel.message)
                    setResult(Activity.RESULT_OK, resultIntent)
                    finish()
                }
            )
        }
    }
}

@Composable
fun GoodbyeScreen(
    message: String,
    onGoBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = message,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onGoBack
        ) {
            Text("Enrrere")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GoodbyeScreenPreview() {
    GoodbyeScreen(
        message = "Bye Bye Bye",
        onGoBack = {}
    )
}