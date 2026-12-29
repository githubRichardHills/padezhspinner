package com.example.padezhspinner

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.os.Bundle
import android.view.MotionEvent
import android.media.AudioManager
import android.media.ToneGenerator
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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
        "са́мый",
        "оди́н"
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

    // Persists mute/unmute state across screen rotations
    var isSoundEnabled by rememberSaveable { mutableStateOf(true) }

    val determinerDocUrl = "https://docs.google.com/document/d/e/2PACX-1vTNwovovuEz1-Ud6CDKLhFT7oL_96DGOUMeHQM6sD4dMyXI5WVUymrHTB5diNyORegRirdX06bsyGzo/pub?embedded=true&hl=en"
    val adjectiveDocUrl = "https://docs.google.com/document/d/e/2PACX-1vTmmIfiw4vW5eHk0XsT25Re6qYHbmIcTO8RnA-vWgqeIblzM9eqEzLPu6sLcVUfyfT8Ive6GpCOwnQw/pub?embedded=true&hl=en"
    val nounDocUrl = "https://docs.google.com/document/d/e/2PACX-1vSTFJCa3xMRT1sjZ3js_K4KSZoz5hR7cCUhDr861zGCjsQot8VBNQ8NLP14xBMDERlGJkbMvBtS3QWX/pub?embedded=true&hl=en"

    // Detect screen orientation
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE





    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Mute / Unmute toggle in top-right corner
        IconButton(
            onClick = { isSoundEnabled = !isSoundEnabled },
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = if (isSoundEnabled) {
                    Icons.AutoMirrored.Outlined.VolumeUp
                } else {
                    Icons.AutoMirrored.Outlined.VolumeOff
                },
                contentDescription = if (isSoundEnabled) "Mute sound" else "Unmute sound",
                tint = if (isSoundEnabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                }
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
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
                    isSoundEnabled = isSoundEnabled,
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
                    onTitleClick = { activeReferenceSheet = 2 },
                    isSoundEnabled = isSoundEnabled,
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
                    onTitleClick = { activeReferenceSheet = 3 },
                    isSoundEnabled = isSoundEnabled,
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
                    isSoundEnabled = isSoundEnabled,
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
                    onTitleClick = { activeReferenceSheet = 2 },
                    isSoundEnabled = isSoundEnabled,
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
                    onTitleClick = { activeReferenceSheet = 3 },
                    isSoundEnabled = isSoundEnabled,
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
isSoundEnabled: Boolean,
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
val toneGen = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 45) } // 45 = subtle volume (0–100)
DisposableEffect(Unit) {
    onDispose { toneGen.release() }
}   
val itemHeightPx = with(density) { itemHeight.toPx() }
val totalItems = Int.MAX_VALUE
val linkBlue = Color(0xFF1A73E8)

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
toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 15) // 15ms crisp tick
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


if (isSoundEnabled) {
                    toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 80) // Pleasant double-beep on lock
                }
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
color = linkBlue,
textDecoration = TextDecoration.Underline,
maxLines = 1,
overflow = TextOverflow.Ellipsis
)
Spacer(modifier = Modifier.width(4.dp))
Icon(
imageVector = Icons.Outlined.Info,
contentDescription = "Open reference sheet",
tint = linkBlue,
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
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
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
sheetState = sheetState
) {
Column(
modifier = Modifier
.fillMaxWidth()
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

            // Google Doc WebView with touch pass-through and clean mobile page margins (using various changes for css)
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                                super.onPageFinished(view, loadedUrl)
                                // Remove Google Docs' wide desktop page margins and fit tables to screen width
                                view?.evaluateJavascript(
                                    """
                                    (function() {
                                        var style = document.createElement('style');
                                        style.innerHTML = 'body { padding: 8px 10px !important; margin: 0 !important; max-width: 100% !important; } table { width: 100% !important; }';
                                        document.head.appendChild(style);
                                    })();
                                    """.trimIndent(),
                                    null
                                )
                            }
                        }
                        settings.apply {
                            javaScriptEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = false
                            textZoom = if (isLandscape) 100 else 95
                            builtInZoomControls = true
                            displayZoomControls = false
                        }
                        setOnTouchListener { view, event ->
                            when (event.action) {
                                MotionEvent.ACTION_DOWN,
                                MotionEvent.ACTION_MOVE -> {
                                    view.parent?.requestDisallowInterceptTouchEvent(true)
                                }
                                MotionEvent.ACTION_UP,
                                MotionEvent.ACTION_CANCEL -> {
                                    view.parent?.requestDisallowInterceptTouchEvent(false)
                                }
                            }
                            false
                        }
                        loadUrl(url)
                    }
                },
                update = { webView ->
                    webView.settings.textZoom = if (isLandscape) 100 else 95
                    if (webView.url != url) {
                        webView.loadUrl(url)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )



}
}
}
