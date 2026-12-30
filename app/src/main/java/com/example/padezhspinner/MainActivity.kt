package com.example.padezhspinner

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.MotionEvent
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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

////////////////////////////////////////////////  M A I N   A C T I V I T Y  /////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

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

//////////////////////////////////////////////  S P E A K E R   I C O N  ////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

@Composable
fun SpeakerIcon(isSoundEnabled: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height

        // Draws the speaker cone
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.36f)
            lineTo(w * 0.34f, h * 0.36f)
            lineTo(w * 0.56f, h * 0.18f)
            lineTo(w * 0.56f, h * 0.82f)
            lineTo(w * 0.34f, h * 0.64f)
            lineTo(w * 0.15f, h * 0.64f)
            close()
        }
        drawPath(path = path, color = tint)

        if (isSoundEnabled) {
            // Sound waves
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w * 0.48f, h * 0.30f),
                size = Size(w * 0.32f, h * 0.40f),
                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
            )
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w * 0.42f, h * 0.16f),
                size = Size(w * 0.52f, h * 0.68f),
                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
            )
        } else {
            // Mute 'X'
            drawLine(
                color = tint,
                start = Offset(w * 0.66f, h * 0.36f),
                end = Offset(w * 0.90f, h * 0.64f),
                strokeWidth = w * 0.08f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.90f, h * 0.36f),
                end = Offset(w * 0.66f, h * 0.64f),
                strokeWidth = w * 0.08f,
                cap = StrokeCap.Round
            )
        }
    }
}

///////////////////////////////////////  P A D E Z H   S P I N N E R   S C R E E N  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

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

    val maleBg = Color(0xFFCFE2F3)   // Light blue
    val neuterBg = Color(0xFFF3F3F3) // Light grey
    val femaleBg = Color(0xFFF4CCCC) // Light pink

    val thirdWordColors = listOf(
        maleBg, maleBg, maleBg, maleBg,       // 4 masculine noun pairs (inanimate and animate)
        neuterBg, neuterBg, neuterBg, neuterBg, // 4 neuter nouns
        femaleBg, femaleBg, femaleBg, femaleBg  // 4 feminine noun pairs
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

    // Replace these with your published "/pub?embedded=true&hl=en" URLs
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
            SpeakerIcon(
                isSoundEnabled = isSoundEnabled,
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
            Text(
                text = "Падеж Спиннер",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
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
                        defaultBackgroundColor = maleBg,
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
                        defaultBackgroundColor = maleBg,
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
                        wordColors = thirdWordColors,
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
                        defaultBackgroundColor = maleBg,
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
                        defaultBackgroundColor = maleBg,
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
                        wordColors = thirdWordColors,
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

///////////////////////////////////////  W O R D   S P I N N E R   R E E L   ///////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
// words: List<String>,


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
    defaultBackgroundColor: Color = Color(0xFFCFE2F3),
    wordColors: List<Color>? = null,
    modifier: Modifier = Modifier,
    onSpinComplete: (() -> Unit)? = null
) {
    val itemHeight = 40.dp
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val itemHeightPx = with(density) { itemHeight.toPx() }
    val totalItems = Int.MAX_VALUE
    val linkBlue = Color(0xFF1A73E8)

    // Initialize and cleanly release ToneGenerator
    val toneGen = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 45) }
    DisposableEffect(Unit) {
        onDispose { toneGen.release() }
    }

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
            if (isSoundEnabled) {
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 15)
            }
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
                    toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 80)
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
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            LazyColumn(
                state = listState,
                flingBehavior = snapBehavior,
                userScrollEnabled = true,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.00f to Color.Transparent,
                                0.30f to Color.Black,
                                0.70f to Color.Black,
                                1.00f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            ) {
                items(totalItems) { index ->
                    val wordIndex = index % words.size
                    val word = words[wordIndex]
                    val isCenter = index == centerIndex
                    val itemBgColor = (wordColors?.getOrNull(wordIndex) ?: defaultBackgroundColor)
                        .copy(alpha = if (isCenter) 1f else 0.35f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .background(itemBgColor)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = word,
                            fontSize = if (isCenter) 20.sp else 12.sp,
                            fontWeight = if (isCenter) FontWeight.Bold else FontWeight.Normal,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.alpha(if (isCenter) 1f else 0.65f)
                        )
                    }
                }
            }

            // Center win-line highlight border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
            )
        }
    }
}



//////////////////////////////////////  R E F E R E N C E   D O C   M O D A L   B O T T O M   S H E E T  //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////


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
    val headers = remember { mapOf("Accept-Language" to "en-GB,en;q=0.9") }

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

            // Google Doc WebView with touch pass-through and clean mobile page margins
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                                super.onPageFinished(view, loadedUrl)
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

                        loadUrl(url, headers)
                    }
                },
                update = { webView ->
                    webView.settings.textZoom = if (isLandscape) 100 else 95
                    if (webView.url != url) {
                        webView.loadUrl(url, headers)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}


/////////////////////////////////////////// E N D ////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////


