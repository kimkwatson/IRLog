package com.example.irlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.irlog.ui.theme.IRLogTheme
import androidx.compose.material3.Button
import androidx.compose.runtime.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.metabolic.MetabolicValues

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IRLogTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text("IR Log") }
                        )
                    },
                    bottomBar = {
                        BottomAppBar{
                            Text("*This insulin resistance calculator is for educational purposes only and does not replace professional medical advice, diagnosis, or treatment.")
                        }
                    }
                ) { innerPadding ->
                    MainScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {

    var showResultScreen by remember { mutableStateOf(false) }

    var glucoseInput by remember { mutableStateOf("") }
    var glucose by remember { mutableStateOf("") }
    var ketonesInput by remember { mutableStateOf("") }
    var ketones by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    var feedbackText by remember { mutableStateOf("") }

    if (showResultScreen) {
        ResultScreen(
            resultText = resultText,
            feedbackText = feedbackText,
            onBack = { showResultScreen = false }
        )
    } else {

        Column(modifier = modifier) {

            OutlinedTextField(
                value = glucoseInput,
                onValueChange = { newValue: String -> glucoseInput = newValue },
                label = { Text("Glucose (mg/dL)" )}
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    glucose = glucoseInput + " mg/dL"
                }
            ) {
                Text("Glucose")
            }
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Glucose: " + glucose
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = ketonesInput,
                onValueChange = { newValue: String -> ketonesInput = newValue },
                label = { Text("Ketones (mmol/L)" )}
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    ketones = ketonesInput + " mmol/L"
                }
            ) {
                Text("Ketones")
            }
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Ketones: " +ketones,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val glucoseInt = glucoseInput.toIntOrNull()
                    val ketonesDouble = ketonesInput.toDoubleOrNull()

                    if (glucoseInt == null || ketonesDouble == null) {
                        errorText = "Please enter valid numbers for glucose and ketones"
                        resultText = ""
                        feedbackText = ""
                        return@Button
                    }

                    if (ketonesDouble == 0.0) {
                        errorText = "Ketones cannot be 0"
                        resultText = ""
                        feedbackText = ""
                        return@Button
                    }

                    val mv = MetabolicValues(glucoseInt, ketonesDouble)
                    val ratio = mv.calculateRatio()
                    val feedback = mv.results(ratio)

                    resultText = "Boz ratio: ${"%.1f".format(ratio)}"
                    feedbackText = feedback
                    errorText = ""
                    showResultScreen = true
                }
            ) {
                Text("Calculate")
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (errorText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorText)
            }
            if (resultText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(resultText)
            }
            if (feedbackText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(feedbackText)
            }
        }
    }

}

@Composable
fun ResultScreen(
    resultText: String,
    feedbackText: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val resultIcon = when (feedbackText) {
            "Glucose-burning mode" -> R.drawable.state_glucose_burning
            "Moderate ketosis" -> R.drawable.state_moderate_ketosis
            "Deep ketosis" -> R.drawable.state_deep_ketosis
            else -> R.drawable.state_moderate_ketosis
        }

        Text(resultText)
        Spacer(modifier = Modifier.height(12.dp))
        Image(
            painter = painterResource(id = resultIcon),
            contentDescription = feedbackText,
            modifier = Modifier.size(160.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(feedbackText)
        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onBack) {
            Text("Back")
        }
    }
}
