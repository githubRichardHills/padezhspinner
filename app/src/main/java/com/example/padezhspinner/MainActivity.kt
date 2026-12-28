package com.example.padezhspinner

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.platform.LocalDensity

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontStyle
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
        // All words indicating ownership, split between those with special short/soft-style endings and the invariable 3rd-person forms.
        "мой",
        "твой",
        "свой",
        "наш",
        "ваш",
        "его́/её/их",
        // Tier 2: Special / Irregular Pronominal Declensions
        // High-frequency determiners that do not follow standard adjective endings and each have unique stem or vowel quirks you have to memorize individually.
        "э́тот",
        "тот",
        "весь",
        "оди́н",
        "сам",
        "чей",
        // Tier 3: Standard Adjective Endings — Question & Clause Connectors
        // Words that decline 100% like normal hard-stem adjectives (with standard velar spelling rule adjustments on к), used to ask questions, point out qualities, or link clauses.
        "како́й",
        "тако́й",
        "кото́рый",
        // Tier 4: Standard Adjective Endings — Quantifiers & Contrast
        // Words that also follow 100% standard adjective endings, used to express distribution, free choice, or distinction.
        "ка́ждый",
        "любо́й",
        "друго́й",
        "са́мый"
        // 19 in total
    )
    val secondWords = listOf(
        // Hard, stem-stressed
        "но́вый", 
        // Hard, ending-stressed
        "просто́й", 
        // Soft (all stem-stressed)
        "си́ний", 
        // Velar, stem-stressed
        "ру́сский", 
        // Velar, ending-stressed
        "плохо́й", 
        // Sibilant, stem-stressed
        "хоро́ший", 
        // Sibilant, ending-stressed
        "большо́й" 
        // 7 in total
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
        // 12 in total
    )

    // Controls when a spin happens and tracks if reels are currently moving
    var spinTrigger by rememberSaveable { mutableIntStateOf(0) }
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
            // This is the title line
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
                    spinTrigger = spinTrigger,
                    extraSpins = 1,
                    // durationMillis = 1500,
                    modifier = Modifier.weight(0.85f)
                )
                WordSpinnerReel(
                    title = "прилагательное (adjective)",
                    words = secondWords,
                    targetWordIndex = secondTargetIndex,
                    spinTrigger = spinTrigger,
                    extraSpins = 13,
                    // durationMillis = 1800,
                    modifier = Modifier.weight(1f)
                )
                WordSpinnerReel(
                    title = "существительное (noun [inanimate/animate])",
                    words = thirdWords,
                    targetWordIndex = thirdTargetIndex,
                    spinTrigger = spinTrigger,
                    extraSpins = 8,
                    // durationMillis = 2100,
                    onSpinComplete = { isSpinning = false },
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
                    spinTrigger = spinTrigger,
                    extraSpins = 1,
                    // durationMillis = 1500,
                    modifier = Modifier.fillMaxWidth()
                )
                WordSpinnerReel(
                    title = "прилагательное (adjective)",
                    words = secondWords,
                    targetWordIndex = secondTargetIndex,
                    spinTrigger = spinTrigger,
                    extraSpins = 13,
                    // durationMillis = 1800,
                    modifier = Modifier.fillMaxWidth()
                )
                WordSpinnerReel(
                    title = "существительное (noun [inanimate/animate])",
                    words = thirdWords,
                    targetWordIndex = thirdTargetIndex,
                    spinTrigger = spinTrigger,
                    extraSpins = 8,
                    // durationMillis = 2100,
                    onSpinComplete = { isSpinning = false },
                    modifier = Modifier.fillMaxWidth()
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
    extraSpins: Int,
    durationMillis: Int = 1800,
    modifier: Modifier = Modifier,
    onSpinComplete: (() -> Unit)? = null
) {
    val itemHeight = 40.dp
    val density = LocalDensity.current
    val itemHeightPx = with(density) { itemHeight.toPx() }
    val totalItems = Int.MAX_VALUE

    // Start with targetWordIndex already centered (survives rotation!)
    val initialIndex = remember(words) {
        val mid = totalItems / 2
        val alignedToZero = mid - (mid % words.size)
        alignedToZero + targetWordIndex - 1
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centerIndex by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex + 1
        }
    }


    
    // Track the last spinTrigger handled so rotating doesn't re-trigger an old spin
    var lastHandledTrigger by rememberSaveable { mutableIntStateOf(spinTrigger) }




    // Report the centered word whenever manual scrolling settles
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .collect { isScrolling ->
                if (!isScrolling) {
                    val settledCenter = listState.firstVisibleItemIndex +
                        if (listState.firstVisibleItemScrollOffset > itemHeightPx / 2f) 2 else 1
                    onWordSelected(settledCenter % words.size)
                }
            }
    }




    
    LaunchedEffect(spinTrigger) {
        if (spinTrigger > lastHandledTrigger) {
            lastHandledTrigger = spinTrigger

            val currentWordIndex = (listState.firstVisibleItemIndex + 1) % words.size
            // Calculate how many steps forward to reach targetWordIndex
            val stepsToTarget = (targetWordIndex - currentWordIndex + words.size) % words.size
            // Multiply extraSpins by words.size so extraSpins = full wheel rotations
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
    
    // 2. Wrap the title and the spinner Box in a Column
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

        // 3. Change `modifier` to `Modifier.fillMaxWidth()` on the inner Box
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
