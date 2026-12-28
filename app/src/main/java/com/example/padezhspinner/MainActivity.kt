package com.example.padezhspinner

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        // Tier 1: Possessives (Mixed / Special Endings & Invariables)
        "мой",
        "твой",
        "свой",
        "наш",
        "ваш",
        "его́/её/их",
        // Tier 2: Special / Irregular Pronominal Declensions
        "э́тот",
        "тот",
        "весь",
        "оди́н",
        "сам",
        "чей",
        // Tier 3: Standard Adjective Endings — Question & Clause Connectors
        "како́й",
        "тако́й",
        "кото́рый",
        // Tier 4: Standard Adjective Endings — Quantifiers & Contrast
        "ка́ждый",
        "любо́й",
        "друго́й",
        "са́мый"
    )
    val secondWords = listOf(
        "но́вый",
        "просто́й",
        "си́ний",
        "ру́сский",
        "плохо́й",
        "хоро́ший",
        "большо́й"
    )
    val thirdWords = listOf(
        "зал/кот",
        "ключ/врач",
        "музе́й/геро́й",
        "рубль/царь",
        "ме́сто",
        "мо́ре",
        "зда́ние",
        "и́мя",
        "ви́за/ма́ма",
        "во́ля/тётя",
        "ли́ния/бе́стия",
        "сеть/моль"
    )

    // Controls when a spin happens and tracks if reels are currently moving
    var spinTrigger by rememberSaveable { mutableIntStateOf(0) }
    var lastHandledTrigger by rememberSaveable { mutableIntStateOf(0) }
    var isSpinning by remember { mutableStateOf(false) }

    var firstTargetIndex by rememberSaveable { mutableIntStateOf(0) }
    var secondTargetIndex by rememberSaveable { mutableIntStateOf(0) }
    var thirdTargetIndex by rememberSaveable { mutableIntStateOf(0) }

    // Detect screen orientation
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Падеж Спиннер",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 1.dp)
        )

        Text(
            text = "Powered by Лера @ RLC",
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 1.dp)
        )

        Text(
            text = "Выпиши эти слова во всех падежах, в единственном и множественном числе",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (isLandscape) {
            // LANDSCAPE: 3 spinners side-by-side in a Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WordSpinnerReel(
                    title = "местоимение (determiner)",
                    words = firstWords,
                    targetWordIndex = firstTargetIndex,
                    onWordSelected = { firstTargetIndex = it },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger, // <-- Pass this
                    extraSpins = 2,
                    modifier = Modifier.weight(0.85f)
                )

                WordSpinnerReel(
                    title = "прилагательное (adjective)",
                    words = secondWords,
                    targetWordIndex = secondTargetIndex,
                    onWordSelected = { secondTargetIndex = it },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger, // <-- Pass this
                    extraSpins = 4,
                    modifier = Modifier.weight(1f)
                )

                WordSpinnerReel(
                    title = "существительное (noun [inanimate/animate])",
                    words = thirdWords,
                    targetWordIndex = thirdTargetIndex,
                    onWordSelected = { thirdTargetIndex = it },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger, // <-- Pass this
                    extraSpins = 3,
                    onSpinComplete = {
                        lastHandledTrigger = spinTrigger // <-- Mark spin as done
                        isSpinning = false
                    },
                    modifier = Modifier.weight(1.35f)
                )

            }
        } else {
            // PORTRAIT: 3 spinners stacked vertically in a Column
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WordSpinnerReel(
                    title = "местоимение (determiner)",
                    words = firstWords,
                    targetWordIndex = firstTargetIndex,
                    onWordSelected = { firstTargetIndex = it },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger, // <-- Pass this
                    extraSpins = 2,
                    modifier = Modifier.weight(0.85f)
                )

                WordSpinnerReel(
                    title = "прилагательное (adjective)",
                    words = secondWords,
                    targetWordIndex = secondTargetIndex,
                    onWordSelected = { secondTargetIndex = it },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger, // <-- Pass this
                    extraSpins = 4,
                    modifier = Modifier.weight(1f)
                )

                WordSpinnerReel(
                    title = "существительное (noun [inanimate/animate])",
                    words = thirdWords,
                    targetWordIndex = thirdTargetIndex,
                    onWordSelected = { thirdTargetIndex = it },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger, // <-- Pass this
                    extraSpins = 3,
                    onSpinComplete = {
                        lastHandledTrigger = spinTrigger // <-- Mark spin as done
                        isSpinning = false
                    },
                    modifier = Modifier.weight(1.35f)
                )

            }
        }

        // The single 'Spin' button
        Button(
            onClick = {
                isSpinning = true
                firstTargetIndex = Random.nextInt(firstWords.size)
                secondTargetIndex = Random.nextInt(secondWords.size)
                thirdTargetIndex = Random.nextInt(thirdWords.size)
                spinTrigger++
            },
            enabled = !isSpinning,
            modifier = Modifier
                .width(160.dp)
                .height(54.dp)
        ) {
            Text(text = "Вращать", fontSize = 20.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WordSpinnerReel(
    title: String,
    words: List<String>,
    targetWordIndex: Int,
    onWordSelected: (Int) -> Unit,
    spinTrigger: Int,
    lastHandledTrigger: Int, // <-- Add parameter
    extraSpins: Int,
    durationMillis: Int = 1800,
    modifier: Modifier = Modifier,
    onSpinComplete: (() -> Unit)? = null
) {
    // ... keep itemHeight, initialIndex, listState, snapBehavior, centerIndex ...

    // DELETE: var lastHandledTrigger by rememberSaveable { mutableIntStateOf(spinTrigger) }

    // ... keep snapshotFlow block ...

    // Handle automated spin animation
    LaunchedEffect(spinTrigger) {
        if (spinTrigger > lastHandledTrigger) {
            val currentWordIndex = (listState.firstVisibleItemIndex + 1) % words.size
            val stepsToTarget = (targetWordIndex - currentWordIndex + words.size) % words.size
            val itemsToScroll = (extraSpins * words.size) + stepsToTarget
            val distancePx = itemsToScroll * itemHeightPx

            listState.animateScrollBy(
                value = distancePx,
                animationSpec = tween(
                    durationMillis = durationMillis,
                    easing = FastOutSlowInEasing
                )
            )

            val snappedIndex = listState.firstVisibleItemIndex +
                if (listState.firstVisibleItemScrollOffset > itemHeightPx / 2f) 1 else 0
            listState.scrollToItem(snappedIndex)

            onSpinComplete?.invoke()
        }
    }



    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(bottom = 1.dp)
        )
        Box(
            modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight * 3)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(    
                modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            )

            LazyColumn(
                state = listState,
                flingBehavior = snapBehavior,
                userScrollEnabled = true,
                modifier = Modifier.fillMaxSize()
            ) {
                items(totalItems) { index ->
                    val word = words[index % words.size]
                    val isCenter = index == centerIndex
                    Box(
                        modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                    Text(
                        text = word,
                        fontSize = if (isCenter) 20.sp else 12.sp,
                        fontWeight = if (isCenter) FontWeight.Bold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.alpha(if (isCenter) 1f else 0.35f)
                    )
                    }
                }
            }
        }
    }
}
