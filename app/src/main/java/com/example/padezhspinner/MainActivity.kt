package com.example.padezhspinner

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.viewinterop.AndroidView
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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

    // Tracks which reference sheet is open (null = closed, 1 = determiners, 2 = adjectives, 3 = nouns)
    var activeReferenceSheet by rememberSaveable { mutableStateOf<Int?>(null) }

    // Replace these with your actual Google Doc "/preview" URLs
    val determinerDocUrl = "https://docs.google.com/document/d/19kVqFQ0M0L4WmnDuDRYSOti3IFPbBIWzi4-c1MnBGZc/preview"
    val adjectiveDocUrl = "https://docs.google.com/document/d/11T9M0xaSM_Im0TRS7vSZ42rHkxBJIo_c2ZgHGqSXE1Q/preview"
    val nounDocUrl = "https://docs.google.com/document/d/1AIuBi23BwmKsHDp18SdmJgS0rC_6Zb9JJzYBziA0u90/preview"
    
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
                    onTitleClick = { activeReferenceSheet = 1 },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger,
                    extraSpins = 2,
                    modifier = Modifier.weight(0.85f)
                )

                WordSpinnerReel(
                    title = "прилагательное (adjective)",
                    words = secondWords,
                    targetWordIndex = secondTargetIndex,
                    onWordSelected = { secondTargetIndex = it },
                    onTitleClick = { activeReferenceSheet = 1 },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger,
                    extraSpins = 4,
                    modifier = Modifier.weight(1f)
                )

                WordSpinnerReel(
                    title = "существительное (noun [inanimate/animate])",
                    words = thirdWords,
                    targetWordIndex = thirdTargetIndex,
                    onWordSelected = { thirdTargetIndex = it },
                    onTitleClick = { activeReferenceSheet = 1 },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger,
                    extraSpins = 3,
                    onSpinComplete = {
                        lastHandledTrigger = spinTrigger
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
                    onTitleClick = { activeReferenceSheet = 1 },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger,
                    extraSpins = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                WordSpinnerReel(
                    title = "прилагательное (adjective)",
                    words = secondWords,
                    targetWordIndex = secondTargetIndex,
                    onWordSelected = { secondTargetIndex = it },
                    onTitleClick = { activeReferenceSheet = 1 },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger,
                    extraSpins = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                WordSpinnerReel(
                    title = "существительное (noun [inanimate/animate])",
                    words = thirdWords,
                    targetWordIndex = thirdTargetIndex,
                    onWordSelected = { thirdTargetIndex = it },
                    onTitleClick = { activeReferenceSheet = 1 },
                    spinTrigger = spinTrigger,
                    lastHandledTrigger = lastHandledTrigger,
                    extraSpins = 3,
                    onSpinComplete = {
                        lastHandledTrigger = spinTrigger
                        isSpinning = false
                    },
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
    
    if (activeReferenceSheet != null) {
        val (sheetTitle, docUrl) = when (activeReferenceSheet) {
            1 -> "Местоимения (Determiners)" to determinerDocUrl
            2 -> "Прилагательные (Adjectives)" to adjectiveDocUrl
            else -> "Существительные (Nouns)" to nounDocUrl
        }

        ReferenceDocBottomSheet(
            title = sheetTitle,
            url = docUrl,
            isLandscape = isLandscape,
            onDismiss = { activeReferenceSheet = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WordSpinnerReel(
    title: String,
    words: List<String>,
    targetWordIndex: Int,
    onWordSelected: (Int) -> Unit,
    onTitleClick: () -> Unit,
    spinTrigger: Int,
    lastHandledTrigger: Int,
    extraSpins: Int,
    durationMillis: Int = 1800,
    modifier: Modifier = Modifier,
    onSpinComplete: (() -> Unit)? = null
) {
    val itemHeight = 40.dp
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val itemHeightPx = with(density) { itemHeight.toPx() }
    val totalItems = Int.MAX_VALUE
    

    // Start with targetWordIndex already centered
    val initialIndex = remember(words) {
        val mid = totalItems / 2
        val alignedToZero = mid - (mid % words.size)
        alignedToZero + targetWordIndex - 1
    }

    // Use remember (not rememberLazyListState) so rotation uses initialIndex instead of stale scroll state
    val listState = remember { LazyListState(firstVisibleItemIndex = initialIndex) }
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centerIndex by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex + 1
        }
    }

    // Tick softly each time a new word enters the center slot
    LaunchedEffect(centerIndex) {
        if (listState.isScrollInProgress) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    var isAutoSpinning by remember { mutableStateOf(false) }

    // Report the centered word ONLY when manual user scrolling settles
    LaunchedEffect(listState) {
        var wasScrolling = false
        snapshotFlow { listState.isScrollInProgress }
            .collect { isScrolling ->
                if (isScrolling) {
                    wasScrolling = true
                } else if (wasScrolling) {
                    wasScrolling = false
                    if (!isAutoSpinning) {
                        val settledCenter = listState.firstVisibleItemIndex +
                            if (listState.firstVisibleItemScrollOffset > itemHeightPx / 2f) 2 else 1
                        onWordSelected(settledCenter % words.size)
                    }
                }
            }
    }

    // Handle automated spin animation
    LaunchedEffect(spinTrigger) {
        if (spinTrigger > lastHandledTrigger) {
            isAutoSpinning = true
            try {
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
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)              
            } finally {
                isAutoSpinning = false
                onSpinComplete?.invoke()
            }
        }
    }


    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { onTitleClick() }
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Open reference sheet",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
        }
        Box(
            modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight * 3)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {

    // Center highlight band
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

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferenceDocBottomSheet(
    title: String,
    url: String,
    isLandscape: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        // Prevent dragging the sheet down accidentally while scrolling the Google Doc
        sheetGesturesEnabled = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Full height in landscape, 88% height in portrait so you see a full page
                .fillMaxHeight(if (isLandscape) 0.95f else 0.88f)
        ) {
            // Header bar with title and Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onDismiss) {
                    Text("Закрыть")
                }
            }

            HorizontalDivider()

            // Google Doc WebView
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        webViewClient = WebViewClient()
                        settings.apply {
                            javaScriptEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            builtInZoomControls = true
                            displayZoomControls = false
                        }
                        loadUrl(url)
                    }
                },
                update = { webView ->
                    if (webView.url != url) {
                        webView.loadUrl(url)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

        
