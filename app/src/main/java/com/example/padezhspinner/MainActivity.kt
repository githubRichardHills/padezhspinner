package com.example.padezhspinner // Make sure this matches your project's package name

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.random.Random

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
    val firstWords = listOf(
        "мой",
        "твой",
        "свой",
        "наш",
        "ваш",
        "чей",
        "э́тот",
        "тот",
        "весь",
        "ка́ждый",
        "тако́й",
        "оди́н"
    )
    val secondWords = listOf(
        "но́вый",
        "си́ний",
        "ру́сский",
        "хоро́ший",
        "просто́й",
        "плохо́й",
        "большо́й"
    )
    val thirdWords = listOf(
        "биле́т/кот",
        "ключ/врач",
        "рубль/води́тель",
        "трамва́й/геро́й",
        "ме́сто",
        "мо́ре",
        "зда́ние",
        "вре́мя",
        "ви́за/соба́ка",
        "пло́щадь/моль",
        "неде́ля/тётя",
        "коме́дия/бе́стия"
    )

    // Controls when a spin happens and tracks if reels are currently moving
    var spinTrigger by remember { mutableIntStateOf(0) }
    var isSpinning by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Row containing the 3 spinning reels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WordSpinnerReel(
                words = firstWords,
                spinTrigger = spinTrigger,
                extraSpins = 15, // Stops first
                modifier = Modifier.weight(0.8f)
            )
            WordSpinnerReel(
                words = secondWords,
                spinTrigger = spinTrigger,
                extraSpins = 25, // Stops second
                modifier = Modifier.weight(1f)
            )
            WordSpinnerReel(
                words = thirdWords,
                spinTrigger = spinTrigger,
                extraSpins = 35, // Stops last for dramatic effect
                onSpinComplete = { isSpinning = false },
                modifier = Modifier.weight(1.4f) // Wider to fit longer noun pairs
            )
        }

        // The single 'Spin' button
        Button(
            onClick = {
                isSpinning = true
                spinTrigger++ // Incrementing this triggers the animation in all 3 reels
            },
            enabled = !isSpinning, // Prevents double-clicking mid-spin
            modifier = Modifier
                .width(160.dp)
                .height(56.dp)
        ) {
            Text(text = "Вращать", fontSize = 20.sp)
        }
    }
}

@Composable
fun WordSpinnerReel(
    words: List<String>,
    spinTrigger: Int,
    extraSpins: Int,
    modifier: Modifier = Modifier,
    onSpinComplete: (() -> Unit)? = null
) {
    // Create a massive virtual list so it can scroll downwards infinitely
    val totalItems = Int.MAX_VALUE
    // Start roughly in the middle, aligned to the first word ("мой", "но́вый", "билет/кот")
    val initialIndex = remember(words) {
        val mid = totalItems / 2
        mid - (mid % words.size)
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    // Runs whenever spinTrigger increments (ignoring the initial 0 state)
    LaunchedEffect(spinTrigger) {
        if (spinTrigger > 0) {
            val currentIndex = listState.firstVisibleItemIndex
            val randomOffset = Random.nextInt(words.size)
            // Calculate a new target further down the list
            val targetIndex = currentIndex + extraSpins + randomOffset

            // Smoothly animates the scroll and slows down at the end
            listState.animateScrollToItem(targetIndex)
            onSpinComplete?.invoke()
        }
    }

    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = listState,
            userScrollEnabled = true, // false to prevent user from manually dragging the wheel
            modifier = Modifier.fillMaxSize()
        ) {
            items(totalItems) { index ->
                val word = words[index % words.size]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp) // Matches the Box height so 1 word fills the window
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = word,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
