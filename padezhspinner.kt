package com.example.padezhspinner // Make sure this matches your project's package name

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PadezhSpinnerScreen()
                }
            }
        }
    }
}

@Composable
fun PadezhSpinnerScreen() {
    // Word pools
    val firstWords = listOf("мой", "свой", "чей", "ваш")
    val secondWords = listOf("[word 2a]", "[word 2b]", "[word 2c]") // Replace with your 2nd list
    val thirdWords = listOf("[word 3a]", "[word 3b]", "[word 3c]")   // Replace with your 3rd list

    // Holds the generated result text
    var resultText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Displays the 3 random words when generated
        if (resultText.isNotEmpty()) {
            Text(
                text = resultText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }

        // The single 'Spin' button
        Button(
            onClick = {
                val word1 = firstWords.random()
                val word2 = secondWords.random()
                val word3 = thirdWords.random()
                resultText = "$word1 $word2 $word3"
            },
            modifier = Modifier
                .width(160.dp)
                .height(56.dp)
        ) {
            Text(text = "Spin", fontSize = 20.sp)
        }
    }
}
