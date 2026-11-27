package com.arrazyfathan.kbbi.feature.home.presentation.home

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arrazyfathan.kbbi.core.R
import com.arrazyfathan.kbbi.core.observability.EventSource
import com.arrazyfathan.kbbi.core.presentation.designsystem.InterFontFamily
import com.arrazyfathan.kbbi.core.presentation.designsystem.KBBIHapticType
import com.arrazyfathan.kbbi.core.presentation.designsystem.KBBITheme
import com.arrazyfathan.kbbi.core.presentation.designsystem.MetropolisFontFamily
import com.arrazyfathan.kbbi.core.presentation.designsystem.SpaceGroteskFontFamily
import com.arrazyfathan.kbbi.core.presentation.designsystem.TextH1
import com.arrazyfathan.kbbi.core.presentation.designsystem.TextP
import com.arrazyfathan.kbbi.core.presentation.ui.LocalAppLoadingController
import com.arrazyfathan.kbbi.core.utils.VoiceRecognitionController
import com.arrazyfathan.kbbi.core.utils.VoiceRecognitionUtils
import com.arrazyfathan.kbbi.feature.home.domain.model.HistoryModel
import com.arrazyfathan.kbbi.feature.home.domain.model.ListWordModel
import org.koin.androidx.compose.koinViewModel
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.items as lazyColumnItems
import androidx.compose.foundation.lazy.items as lazyRowItems

private const val HOME_SEARCH_LOADING_SOURCE = "home_search"
private const val EXPLORE_TOGGLE_BOTTOM_OFFSET_DP = 96
private const val EXPLORE_TOGGLE_HORIZONTAL_MARGIN_DP = 16
private const val EXPLORE_TOGGLE_CHEVRON_DURATION_MILLIS = 240
private const val EXPLORE_TOGGLE_ICON_ROTATION_DURATION_MILLIS = 520
private const val EXPLORE_TOGGLE_ICON_ROTATION_DEGREES = 180f
private const val EXPLORE_TOGGLE_CONTENT_ENTER_DURATION_MILLIS = 260
private const val EXPLORE_TOGGLE_CONTENT_EXIT_DURATION_MILLIS = 200
private const val EXPLORE_TOGGLE_FLOAT_AMPLITUDE_DP = 5
private const val EXPLORE_TOGGLE_FLOAT_DURATION_MILLIS = 1500
private const val EXPLORE_TOGGLE_MOTION_BLUR_DURATION_MILLIS = 320
private const val MORPH_MOTION_BLUR_DURATION_MILLIS = 300
private const val MORPH_MOTION_BLUR_MAX_STRETCH = 0.06f
private const val MORPH_MOTION_BLUR_ALPHA_DROP = 0.08f
private const val MORPH_MOTION_BLUR_MAX_RADIUS_PX = 14f
private const val TOP_WORD_ANIMATE_IN_DURATION_MILLIS = 260
private const val TOP_WORD_ANIMATE_OUT_DURATION_MILLIS = 180
private const val TOP_WORD_ENTER_DURATION_MILLIS = 380
private const val TOP_WORD_STAGGER_DELAY_MILLIS = 70
private const val MAX_TOP_WORD_STAGGER_STEPS = 8
private const val TOP_WORD_ENTER_OFFSET_DP = 18

/**
 * A short, front-loaded "velocity" pulse (0 -> 1 -> 0) that plays whenever [isActive] changes.
 * 0 means crisp at rest, 1 means peak motion. Used to drive [morphMotionBlur].
 */
@Composable
private fun rememberMorphMotionBlur(
    isActive: Boolean,
    blurDurationMillis: Int = MORPH_MOTION_BLUR_DURATION_MILLIS,
): Float {
    val motionBlur = remember { Animatable(0f) }
    // Skips the very first composition so entering the screen (e.g. re-navigating to Home) does not
    // fire a spurious blur pulse; only real toggles animate.
    var isFirstComposition by remember { mutableStateOf(true) }
    LaunchedEffect(isActive) {
        if (isFirstComposition) {
            isFirstComposition = false
            return@LaunchedEffect
        }
        motionBlur.snapTo(0f)
        motionBlur.animateTo(
            targetValue = 0f,
            animationSpec =
                keyframes {
                    durationMillis = blurDurationMillis
                    0f at 0
                    1f at blurDurationMillis / 3
                    0f at blurDurationMillis using LinearOutSlowInEasing
                },
        )
    }
    return motionBlur.value
}

/**
 * Fake directional motion blur along the horizontal axis: a horizontal stretch plus a slight
 * fade, upgraded to a real GPU [BlurEffect] on API 31+. [strength] must be 0f..1f.
 */
private fun Modifier.morphMotionBlur(
    strength: Float,
    maxStretch: Float = MORPH_MOTION_BLUR_MAX_STRETCH,
    maxRadiusPx: Float = MORPH_MOTION_BLUR_MAX_RADIUS_PX,
    alphaDrop: Float = MORPH_MOTION_BLUR_ALPHA_DROP,
): Modifier =
    graphicsLayer {
        if (strength > 0.001f) {
            scaleX = 1f + (maxStretch * strength)
            scaleY = 1f - (maxStretch * 0.5f * strength)
            alpha = 1f - (alphaDrop * strength)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val radius = maxRadiusPx * strength
                renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
            }
        } else {
            scaleX = 1f
            scaleY = 1f
            alpha = 1f
            renderEffect = null
        }
    }

@Composable
fun HomeScreen(
    onHaptic: (KBBIHapticType) -> Unit,
    modifier: Modifier = Modifier,
    externalSearchQuery: String? = null,
    externalSearchRequestKey: Long = 0L,
    onExternalSearchConsumed: () -> Unit = {},
    focusSearchRequestKey: Long = 0L,
    randomWordRequestKey: Long = 0L,
    onShortcutConsumed: () -> Unit = {},
    onNavigateToDetail: (ListWordModel) -> Unit,
    onNavigateToProverb: () -> Unit,
    onNavigateToFigure: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAiSettings: () -> Unit,
) {
    val viewModel: HomeViewModel = koinViewModel()
    val context = LocalContext.current
    val loadingController = LocalAppLoadingController.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val latestOnAction by rememberUpdatedState(viewModel::onAction)
    var ignoreNextVoiceError by remember { mutableStateOf(false) }
    val voiceRecognitionController =
        remember(context) {
            if (VoiceRecognitionUtils.isRecognitionAvailable(context)) {
                VoiceRecognitionController(
                    context = context,
                    onPartialResults = { recognizedTexts ->
                        latestOnAction(HomeAction.OnVoiceSearchPartialResult(recognizedTexts))
                    },
                    onResults = { recognizedTexts ->
                        latestOnAction(HomeAction.OnVoiceSearchFinished)
                        if (recognizedTexts.isEmpty()) {
                            latestOnAction(HomeAction.OnVoiceSearchEmptyResult)
                        } else {
                            latestOnAction(HomeAction.OnVoiceSearchResult(recognizedTexts))
                        }
                    },
                    onError = { error ->
                        latestOnAction(HomeAction.OnVoiceSearchFinished)
                        if (ignoreNextVoiceError) {
                            ignoreNextVoiceError = false
                        } else {
                            latestOnAction(HomeAction.OnVoiceSearchError(error))
                        }
                    },
                )
            } else {
                null
            }
        }

    val microphonePermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                viewModel.onAction(HomeAction.OnVoiceSearchStarted)
                voiceRecognitionController?.startListening()
                onHaptic(KBBIHapticType.ToggleOn)
            } else {
                viewModel.onAction(HomeAction.OnVoiceSearchPermissionDenied)
            }
        }

    fun startVoiceSearch() {
        if (voiceRecognitionController == null) {
            viewModel.onAction(HomeAction.OnVoiceSearchUnavailable)
            return
        }

        if (VoiceRecognitionUtils.hasRecordAudioPermission(context)) {
            viewModel.onAction(HomeAction.OnVoiceSearchStarted)
            voiceRecognitionController.startListening()
            onHaptic(KBBIHapticType.ToggleOn)
        } else {
            microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onAction(HomeAction.OnStarted)
    }

    LaunchedEffect(externalSearchRequestKey) {
        val query = externalSearchQuery?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        viewModel.onAction(HomeAction.OnSearchSubmitted(query, EventSource.ExternalIntent))
        onExternalSearchConsumed()
    }

    LaunchedEffect(randomWordRequestKey) {
        if (randomWordRequestKey <= 0L) return@LaunchedEffect
        viewModel.onAction(HomeAction.OnRandomWordRequested)
        onShortcutConsumed()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.NavigateToDetail -> {
                    onHaptic(KBBIHapticType.Confirm)
                    onNavigateToDetail(event.word)
                }

                is HomeEvent.ShowMessage -> {
                    Toast.makeText(context, event.message.asString(context), Toast.LENGTH_SHORT).show()
                    if (event.isError) {
                        onHaptic(KBBIHapticType.Reject)
                    }
                }
            }
        }
    }

    LaunchedEffect(state.isLoading) {
        loadingController.setBlocking(HOME_SEARCH_LOADING_SOURCE, state.isLoading)
    }

    DisposableEffect(Unit) {
        onDispose {
            loadingController.setBlocking(HOME_SEARCH_LOADING_SOURCE, false)
        }
    }

    DisposableEffect(voiceRecognitionController) {
        onDispose {
            voiceRecognitionController?.destroy()
        }
    }

    HomeContent(
        state = state,
        focusSearchRequestKey = focusSearchRequestKey,
        onSearchFocusConsumed = onShortcutConsumed,
        onVoiceSearchClick = ::startVoiceSearch,
        onVoiceSearchCancel = {
            ignoreNextVoiceError = true
            voiceRecognitionController?.cancel()
            viewModel.onAction(HomeAction.OnVoiceSearchFinished)
            viewModel.onAction(HomeAction.OnVoiceSearchCancelled)
            onHaptic(KBBIHapticType.ToggleOff)
        },
        onAction = viewModel::onAction,
        onHaptic = onHaptic,
        onNavigateToProverb = onNavigateToProverb,
        onNavigateToFigure = onNavigateToFigure,
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToAiSettings = onNavigateToAiSettings,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    state: HomeState,
    focusSearchRequestKey: Long = 0L,
    onSearchFocusConsumed: () -> Unit = {},
    onVoiceSearchClick: () -> Unit = {},
    onVoiceSearchCancel: () -> Unit = {},
    onAction: (HomeAction) -> Unit,
    onHaptic: (KBBIHapticType) -> Unit = {},
    onNavigateToProverb: () -> Unit = {},
    onNavigateToFigure: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToAiSettings: () -> Unit = {},
) {
    val focusManager = LocalFocusManager.current
    val searchFocusRequester = remember { FocusRequester() }
    var showExploreMenu by remember { mutableStateOf(false) }

    val voiceSheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )

    BackHandler(enabled = showExploreMenu) {
        showExploreMenu = false
    }

    LaunchedEffect(focusSearchRequestKey) {
        if (focusSearchRequestKey <= 0L) return@LaunchedEffect
        searchFocusRequester.requestFocus()
        onSearchFocusConsumed()
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                ),
                        ),
                ).statusBarsPadding(),
    ) {
        // Hero Image at Bottom-Right
        Image(
            painter = painterResource(id = R.drawable.hero_home),
            contentDescription = stringResource(id = R.string.hero_image_text),
            modifier = Modifier.align(Alignment.BottomEnd).fillMaxHeight(0.35f),
            contentScale = ContentScale.FillHeight,
        )

        // Main Content Container
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            // Welcome Text
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                text = stringResource(id = R.string.welcome_text),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 28.sp,
                fontFamily = MetropolisFontFamily,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 36.sp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                text = stringResource(id = R.string.subtitle_text),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 14.sp,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Normal,
                lineHeight = 20.sp,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.weight(1f).height(55.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            TextField(
                                value = state.searchQuery,
                                onValueChange = { text ->
                                    onAction(HomeAction.OnSearchQueryChanged(text))
                                },
                                modifier = Modifier.fillMaxWidth().height(55.dp).focusRequester(searchFocusRequester),
                                placeholder = {
                                    Text(
                                        text = stringResource(id = R.string.search_word_list_hint),
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = TextP,
                                    )
                                },
                                textStyle =
                                    TextStyle(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = TextH1,
                                    ),
                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Search,
                                    ),
                                keyboardActions =
                                    KeyboardActions(
                                        onSearch = {
                                            if (state.searchQuery.isNotBlank()) {
                                                onAction(HomeAction.OnSearchSubmitted(state.searchQuery))
                                                focusManager.clearFocus()
                                            }
                                        },
                                    ),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors =
                                    TextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = TextH1,
                                        unfocusedTextColor = TextH1,
                                        cursorColor = MaterialTheme.colorScheme.primary,
                                    ),
                            )
                        }

                        val hasQuery = state.searchQuery.isNotBlank()
                        val searchWordContentDescription = stringResource(id = R.string.button_search)
                        val voiceSearchContentDescription = stringResource(id = R.string.button_voice_search)

                        val iconMorph by animateFloatAsState(
                            targetValue = if (hasQuery) 1f else 0f,
                            animationSpec =
                                spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            label = "searchVoiceButtonIconMorph",
                        )

                        Surface(
                            onClick = {
                                if (hasQuery) {
                                    onAction(HomeAction.OnSearchSubmitted(state.searchQuery))
                                    focusManager.clearFocus()
                                } else {
                                    onVoiceSearchClick()
                                }
                            },
                            modifier =
                                Modifier.size(55.dp).semantics {
                                    contentDescription =
                                        if (hasQuery) {
                                            searchWordContentDescription
                                        } else {
                                            voiceSearchContentDescription
                                        }
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                val wheelOffsetPx = with(LocalDensity.current) { 28.dp.toPx() }
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_microphone),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier =
                                        Modifier.size(24.dp).graphicsLayer {
                                            translationY = -wheelOffsetPx * iconMorph
                                            alpha = (1f - iconMorph).coerceIn(0f, 1f)
                                        },
                                )
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_search),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier =
                                        Modifier.size(18.dp).graphicsLayer {
                                            translationY = wheelOffsetPx * (1f - iconMorph)
                                            alpha = iconMorph.coerceIn(0f, 1f)
                                        },
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (state.histories.isNotEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                        ) {
                            LazyRow(
                                modifier = Modifier.wrapContentWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                lazyRowItems(state.histories.take(3), key = { it.word }) { history ->
                                    val firstIndex = state.histories.indexOf(history) == 0
                                    val paddingStart = if (firstIndex) 16.dp else 0.dp
                                    Card(
                                        modifier =
                                            Modifier
                                                .clickable {
                                                    onAction(HomeAction.OnSearchSubmitted(history.word))
                                                }.padding(start = paddingStart),
                                        shape = RoundedCornerShape(100.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(0.dp, Color.Transparent),
                                        elevation = CardDefaults.cardElevation(0.dp),
                                    ) {
                                        Row(
                                            modifier =
                                                Modifier
                                                    .wrapContentSize()
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_history),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = history.word,
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.topWords.isNotEmpty(),
                        enter =
                            expandVertically(
                                animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                                expandFrom = Alignment.Top,
                            ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing)),
                        exit =
                            shrinkVertically(
                                animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing),
                                shrinkTowards = Alignment.Top,
                            ) + fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutLinearInEasing)),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                text = stringResource(id = R.string.top_words_label),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 14.sp,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            TopWordsGrid(
                                topWords = state.topWords,
                                onTopWordClick = { word -> onAction(HomeAction.OnTopWordClick(word)) },
                                modifier = Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 16.dp),
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = state.suggestions.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopStart).padding(top = 63.dp, start = 16.dp, end = 16.dp),
                ) {
                    SearchSuggestions(
                        suggestions = state.suggestions,
                        suggestionMode = state.suggestionMode,
                        onSuggestionClick = { suggestion ->
                            onAction(HomeAction.OnSuggestionClick(suggestion))
                            focusManager.clearFocus()
                        },
                    )
                }
            }
        }

        ExploreToggle(
            isExpanded = showExploreMenu,
            onToggle = {
                onHaptic(if (showExploreMenu) KBBIHapticType.ToggleOff else KBBIHapticType.ToggleOn)
                showExploreMenu = !showExploreMenu
            },
            onNavigateToProverb = {
                showExploreMenu = false
                onNavigateToProverb()
            },
            onNavigateToFigure = {
                showExploreMenu = false
                onNavigateToFigure()
            },
            onNavigateToSettings = {
                showExploreMenu = false
                onNavigateToSettings()
            },
            onNavigateToAiSettings = {
                showExploreMenu = false
                onNavigateToAiSettings()
            },
            modifier =
                Modifier.align(Alignment.BottomCenter).padding(
                    start = EXPLORE_TOGGLE_HORIZONTAL_MARGIN_DP.dp,
                    end = EXPLORE_TOGGLE_HORIZONTAL_MARGIN_DP.dp,
                    bottom = EXPLORE_TOGGLE_BOTTOM_OFFSET_DP.dp,
                ),
        )

        if (state.isVoiceListening) {
            ModalBottomSheet(
                onDismissRequest = onVoiceSearchCancel,
                sheetState = voiceSheetState,
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
            ) {
                VoiceSearchBottomSheetContent(
                    partialText = state.voicePartialText,
                    onCancel = onVoiceSearchCancel,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).padding(bottom = 32.dp),
                )
            }
        }
    }
}

@Composable
private fun TopWordsGrid(
    topWords: List<TopWordUi>,
    onTopWordClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyHorizontalStaggeredGrid(
        rows = StaggeredGridCells.Fixed(2),
        modifier = modifier,
        horizontalItemSpacing = 6.dp,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        itemsIndexed(topWords, key = { _, topWord -> topWord.word }) { index, topWord ->
            TopWordChip(
                topWord = topWord,
                onClick = { onTopWordClick(topWord.word) },
                // On first appearance each item "pulls up" from below, staggered by its index so the
                // list cascades in. Keyed by word so a word that persists keeps its identity and
                // slides to its new position when ranks shift on a later refresh.
                entrance = rememberTopWordEntrance(index = index, key = topWord.word),
                modifier =
                    Modifier.animateItem(
                        fadeInSpec = tween(durationMillis = TOP_WORD_ANIMATE_IN_DURATION_MILLIS),
                        placementSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        fadeOutSpec = tween(durationMillis = TOP_WORD_ANIMATE_OUT_DURATION_MILLIS),
                    ),
            )
        }
    }
}

/**
 * Drives the staggered "pull up" entrance for a single top-word item. Returns a progress value
 * 0f..1f that starts at 0 on first composition and animates to 1 after a per-[index] delay. A stable
 * [key] keeps the progress at rest for items that already played, so only genuinely new items
 * animate when the list refreshes.
 */
@Composable
private fun rememberTopWordEntrance(
    index: Int,
    key: String,
): Float {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec =
                tween(
                    durationMillis = TOP_WORD_ENTER_DURATION_MILLIS,
                    delayMillis = index.coerceIn(0, MAX_TOP_WORD_STAGGER_STEPS) * TOP_WORD_STAGGER_DELAY_MILLIS,
                    easing = LinearOutSlowInEasing,
                ),
        )
    }
    return progress.value
}

@Composable
private fun TopWordChip(
    topWord: TopWordUi,
    onClick: () -> Unit,
    entrance: Float,
    modifier: Modifier = Modifier,
) {
    val pullUpPx = with(LocalDensity.current) { TOP_WORD_ENTER_OFFSET_DP.dp.toPx() }
    val easedEntrance = entrance.coerceIn(0f, 1f)
    Card(
        modifier =
            modifier
                .graphicsLayer {
                    translationY = pullUpPx * (1f - easedEntrance)
                    alpha = easedEntrance
                    val scale = 0.94f + (0.06f * easedEntrance)
                    scaleX = scale
                    scaleY = scale
                }.clickable(onClick = onClick),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .defaultMinSize(minHeight = 34.dp)
                    .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${topWord.rank}.",
                color = MaterialTheme.colorScheme.onPrimary,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = topWord.word,
                color = MaterialTheme.colorScheme.onPrimary,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun ExploreToggle(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onNavigateToProverb: () -> Unit,
    onNavigateToFigure: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAiSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "exploreTogglePress",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = EXPLORE_TOGGLE_CHEVRON_DURATION_MILLIS),
        label = "exploreToggleChevron",
    )
    val exploreIconRotation by animateFloatAsState(
        targetValue = if (isExpanded) EXPLORE_TOGGLE_ICON_ROTATION_DEGREES else 0f,
        animationSpec =
            tween(
                durationMillis = EXPLORE_TOGGLE_ICON_ROTATION_DURATION_MILLIS,
                easing = LinearOutSlowInEasing,
            ),
        label = "exploreToggleIconRotation",
    )
    val floatTransition = rememberInfiniteTransition(label = "exploreToggleFloat")
    val floatProgress by floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                animation =
                    tween(
                        durationMillis = EXPLORE_TOGGLE_FLOAT_DURATION_MILLIS,
                        easing = LinearOutSlowInEasing,
                    ),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "exploreToggleFloatProgress",
    )
    val floatFactor by animateFloatAsState(
        targetValue = if (isExpanded) 0f else 1f,
        animationSpec = tween(durationMillis = EXPLORE_TOGGLE_CONTENT_ENTER_DURATION_MILLIS),
        label = "exploreToggleFloatFactor",
    )
    val cornerPercent by animateFloatAsState(
        targetValue = if (isExpanded) 8f else 50f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        label = "exploreToggleCorner",
    )
    val toggleStateDescription =
        stringResource(
            if (isExpanded) {
                R.string.explore_toggle_state_expanded
            } else {
                R.string.explore_toggle_state_collapsed
            },
        )

    val toggleShape = RoundedCornerShape(percent = cornerPercent.roundToInt())
    val toggleElevation by animateDpAsState(
        targetValue = if (isExpanded) 12.dp else 2.dp,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        label = "exploreToggleElevation",
    )

    // Motion blur: a short pulse fired on every morph.
    // Peaks early (front-loaded velocity), then eases back to crisp at rest.
    val motionBlurStrength =
        rememberMorphMotionBlur(
            isActive = isExpanded,
            blurDurationMillis = EXPLORE_TOGGLE_MOTION_BLUR_DURATION_MILLIS,
        )

    Box(
        modifier = modifier.fillMaxWidth().morphMotionBlur(strength = motionBlurStrength),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier =
                Modifier
                    .offset {
                        IntOffset(
                            x = 0,
                            y =
                                ((floatProgress - 0.5f) * floatFactor * EXPLORE_TOGGLE_FLOAT_AMPLITUDE_DP * 2)
                                    .dp
                                    .roundToPx(),
                        )
                    }.wrapContentWidth()
                    .shadow(elevation = toggleElevation, shape = toggleShape, clip = false)
                    .clip(toggleShape)
                    .background(MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.wrapContentWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedContent(
                    targetState = isExpanded,
                    transitionSpec = {
                        fadeIn(
                            animationSpec = tween(durationMillis = EXPLORE_TOGGLE_CONTENT_ENTER_DURATION_MILLIS),
                        ) togetherWith
                            fadeOut(
                                animationSpec = tween(durationMillis = EXPLORE_TOGGLE_CONTENT_EXIT_DURATION_MILLIS),
                            ) using
                            SizeTransform(clip = false) { _, _ ->
                                spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                )
                            }
                    },
                    contentAlignment = Alignment.BottomCenter,
                    label = "exploreToggleContent",
                ) { expanded ->
                    if (expanded) {
                        ExploreMenuContent(
                            onNavigateToProverb = onNavigateToProverb,
                            onNavigateToFigure = onNavigateToFigure,
                            onNavigateToSettings = onNavigateToSettings,
                            onNavigateToAiSettings = onNavigateToAiSettings,
                        )
                    } else {
                        Spacer(modifier = Modifier)
                    }
                }

                Row(
                    modifier =
                        Modifier
                            .clickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                                onClick = onToggle,
                            ).graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }.defaultMinSize(minHeight = 18.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .semantics {
                                stateDescription = toggleStateDescription
                            },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter =
                            painterResource(
                                id = if (isExpanded) R.drawable.ic_explore_selected else R.drawable.ic_explore,
                            ),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp).rotate(exploreIconRotation),
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(id = R.string.explore_title),
                        color = TextH1,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = TextP,
                        modifier = Modifier.size(16.dp).rotate(chevronRotation),
                    )
                }

                if (isExpanded) Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun VoiceSearchBottomSheetContent(
    partialText: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        VoiceListeningAnimation()

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(id = R.string.voice_search_sheet_title),
            color = TextH1,
            fontSize = 20.sp,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(id = R.string.voice_search_sheet_subtitle),
            color = TextP,
            fontSize = 14.sp,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    text = stringResource(id = R.string.voice_search_detected_label),
                    color = TextP,
                    fontSize = 12.sp,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = partialText.ifBlank { stringResource(id = R.string.voice_search_listening) },
                    color = if (partialText.isBlank()) TextP else TextH1,
                    fontSize = 16.sp,
                    fontFamily = InterFontFamily,
                    fontWeight = if (partialText.isBlank()) FontWeight.Normal else FontWeight.Medium,
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondary,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.cancel),
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 14.sp,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun VoiceListeningAnimation(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "voice_listening")
    val outerPulseScale by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 1100),
                repeatMode = RepeatMode.Restart,
            ),
        label = "voice_outer_pulse_scale",
    )
    val outerPulseAlpha by transition.animateFloat(
        initialValue = 0.34f,
        targetValue = 0f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 1100),
                repeatMode = RepeatMode.Restart,
            ),
        label = "voice_outer_pulse_alpha",
    )
    val innerPulseScale by transition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.08f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 860),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "voice_inner_pulse_scale",
    )

    Box(
        modifier = modifier.size(132.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(108.dp)
                    .graphicsLayer {
                        scaleX = outerPulseScale
                        scaleY = outerPulseScale
                        alpha = outerPulseAlpha
                    }.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(999.dp)),
        )

        Box(
            modifier =
                Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        scaleX = innerPulseScale
                        scaleY = innerPulseScale
                    }.background(MaterialTheme.colorScheme.background, RoundedCornerShape(999.dp)),
        )

        Surface(
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_microphone),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchSuggestions(
    suggestions: List<String>,
    suggestionMode: HomeSuggestionMode,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        shadowElevation = 4.dp,
    ) {
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
            if (suggestionMode == HomeSuggestionMode.DidYouMean) {
                item {
                    Text(
                        text = stringResource(id = R.string.did_you_mean_label),
                        color = TextP,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        modifier =
                            Modifier.padding(
                                start = 16.dp,
                                top = 16.dp,
                                end = 16.dp,
                                bottom = 8.dp,
                            ),
                    )
                }
            }

            lazyColumnItems(suggestions, key = { it }) { suggestion ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSuggestionClick(suggestion) }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = null,
                        tint = TextP,
                        modifier = Modifier.size(16.dp),
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = suggestion,
                        color = TextH1,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentPreview() {
    KBBITheme {
        HomeContent(
            state =
                HomeState(
                    histories =
                        listOf(
                            HistoryModel("Kamus"),
                            HistoryModel("Indonesia"),
                            HistoryModel("Pintar"),
                            HistoryModel("Belajar"),
                            HistoryModel("Membaca"),
                        ),
                    topWords =
                        listOf(
                            TopWordUi(1, "hati"),
                            TopWordUi(2, "aturan"),
                            TopWordUi(3, "abah"),
                            TopWordUi(4, "audio"),
                            TopWordUi(5, "bahagia"),
                        ),
                ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentLoadingPreview() {
    KBBITheme {
        HomeContent(
            state = HomeState(searchQuery = "Belajar", isLoading = true),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentSuggestionsPreview() {
    KBBITheme {
        HomeContent(
            state =
                HomeState(
                    searchQuery = "bel",
                    suggestions = listOf("belajar", "belakang", "belanja", "pembelajaran"),
                ),
            onAction = {},
        )
    }
}
