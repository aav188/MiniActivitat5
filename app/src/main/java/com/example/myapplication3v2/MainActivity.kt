package com.example.myapplication3v2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class MainViewModel : ViewModel() {
    var text by mutableStateOf("")
    var repetitions by mutableStateOf("")
    var message by mutableStateOf("Hello World!")
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GreetingScreenStateful()
        }
    }
}

@Composable
fun GreetingScreenStateful(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val returnedMessage = result.data?.getStringExtra("byeMessage")
            if (!returnedMessage.isNullOrEmpty()) {
                viewModel.message = returnedMessage
            }
        }
    }

    GreetingScreenStateless(
        message = viewModel.message,
        text = viewModel.text,
        repetitions = viewModel.repetitions,
        onTextChange = { viewModel.text = it },
        onRepetitionsChange = { viewModel.repetitions = it },
        onGoToByeScreen = {
            val intent = Intent(context, Activity2::class.java)
            intent.putExtra("text", viewModel.text)
            intent.putExtra("repetitions", viewModel.repetitions)
            launcher.launch(intent)
        }
    )
}

@Composable
fun GreetingScreenStateless(
    message: String,
    text: String,
    repetitions: String,
    onTextChange: (String) -> Unit,
    onRepetitionsChange: (String) -> Unit,
    onGoToByeScreen: () -> Unit
) {
    val repetitionsNumber = repetitions.toIntOrNull()
    val textError = text.isBlank()
    val repetitionsError = repetitions.isBlank() || repetitionsNumber == null || repetitionsNumber <= 0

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

        Spacer(modifier = Modifier.height(30.dp))

        Text("Introdueix text:")

        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = { Text("Text a repetir") },
            isError = textError
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text("Número de repeticions:")

        OutlinedTextField(
            value = repetitions,
            onValueChange = onRepetitionsChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            placeholder = { Text("Número") },
            isError = repetitionsError
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onGoToByeScreen,
            enabled = !textError && !repetitionsError
        ) {
            Text("Ves a la pantalla 'bye'")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingScreenPreview() {
    GreetingScreenStateless(
        message = "Holaaaaa!",
        text = "Àdeuu",
        repetitions = "3",
        onTextChange = {},
        onRepetitionsChange = {},
        onGoToByeScreen = {}
    )
}