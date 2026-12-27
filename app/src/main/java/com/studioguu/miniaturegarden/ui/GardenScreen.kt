package com.studioguu.miniaturegarden.ui

import com.studioguu.miniaturegarden.ui.effects.GardenEffect
import com.studioguu.miniaturegarden.data.asset.TileSetDefinition
import com.studioguu.miniaturegarden.data.asset.SpriteAtlas
import com.studioguu.miniaturegarden.ui.render.IsometricTransform
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsets
import android.content.pm.ActivityInfo
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.studioguu.miniaturegarden.BuildConfig
import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.domain.model.Gift
import com.studioguu.miniaturegarden.domain.usecase.HarvestPlantUseCase
import com.studioguu.miniaturegarden.domain.model.Sprinkler
import com.studioguu.miniaturegarden.domain.model.GardenFeature
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.model.GridCell
import com.studioguu.miniaturegarden.domain.model.GridObject
import com.studioguu.miniaturegarden.domain.model.GreenhouseDoor
import com.studioguu.miniaturegarden.domain.model.TutorialTool
import com.studioguu.miniaturegarden.domain.usecase.GardenLayout
import com.studioguu.miniaturegarden.domain.model.InventoryFilter
import com.studioguu.miniaturegarden.domain.model.InventorySlot
import com.studioguu.miniaturegarden.domain.model.NotificationAccess
import com.studioguu.miniaturegarden.domain.model.PlantStatus
import com.studioguu.miniaturegarden.domain.model.PlantSurroundings
import com.studioguu.miniaturegarden.domain.model.StructureEffect
import com.studioguu.miniaturegarden.domain.model.TutorialStep
import com.studioguu.miniaturegarden.domain.model.PlantSpecies
import com.studioguu.miniaturegarden.domain.model.Soil
import com.studioguu.miniaturegarden.domain.model.WeatherType
import com.studioguu.miniaturegarden.ui.collection.CollectionDialog
import com.studioguu.miniaturegarden.ui.components.GardenCanvas
import com.studioguu.miniaturegarden.ui.components.GardenToastHost
import com.studioguu.miniaturegarden.ui.components.GardenToastState
import com.studioguu.miniaturegarden.ui.components.RewardConfirmDialog
import com.studioguu.miniaturegarden.ui.components.findActivity
import com.studioguu.miniaturegarden.ui.components.pressScale
import com.studioguu.miniaturegarden.ui.components.withTick
import com.studioguu.miniaturegarden.ui.debug.BookPreview
import com.studioguu.miniaturegarden.ui.debug.PerchPreview
import com.studioguu.miniaturegarden.ui.debug.DebugMenuDialog
import com.studioguu.miniaturegarden.ui.debug.DebugZoomReadout
import com.studioguu.miniaturegarden.ui.debug.ShowcaseControls
import com.studioguu.miniaturegarden.ui.effects.FloatingEffectsHost
import com.studioguu.miniaturegarden.ui.effects.RainOverlay
import com.studioguu.miniaturegarden.ui.effects.SnowOverlay
import com.studioguu.miniaturegarden.ui.effects.RainStyle
import com.studioguu.miniaturegarden.ui.effects.GardenBackdrop
import com.studioguu.miniaturegarden.ui.hud.LevelDialog
import com.studioguu.miniaturegarden.ui.settings.ReplayTutorialDialog
import com.studioguu.miniaturegarden.ui.hud.LevelInfo
import com.studioguu.miniaturegarden.ui.hud.LevelUpDialog
import com.studioguu.miniaturegarden.ui.hud.ObjectStatusDialog
import com.studioguu.miniaturegarden.ui.hud.PaintDialog
import com.studioguu.miniaturegarden.ui.hud.QuickActionBar
import com.studioguu.miniaturegarden.ui.hud.RemoveConfirmDialog
import com.studioguu.miniaturegarden.ui.hud.TurnBackConfirmDialog
import com.studioguu.miniaturegarden.ui.hud.TopStatusBar
import com.studioguu.miniaturegarden.ui.hud.WeatherDialog
import com.studioguu.miniaturegarden.ui.hud.RainCloud
import com.studioguu.miniaturegarden.ui.render.SceneTint
import com.studioguu.miniaturegarden.ui.inventory.InventoryBottomSheet
import com.studioguu.miniaturegarden.ui.notifications.NotificationInviteDialog
import com.studioguu.miniaturegarden.ui.notifications.hasNotificationPermission
import com.studioguu.miniaturegarden.ui.notifications.rememberNotificationPermissionRequest
import com.studioguu.miniaturegarden.ui.onboarding.FeatureRevealCard
import com.studioguu.miniaturegarden.ui.post.PostDialog
import com.studioguu.miniaturegarden.ui.onboarding.RevealBadge
import com.studioguu.miniaturegarden.ui.onboarding.GardenTipSign
import com.studioguu.miniaturegarden.ui.gift.DailyGiftDialog
import com.studioguu.miniaturegarden.ui.onboarding.GiftDialog
import com.studioguu.miniaturegarden.ui.onboarding.PracticeDoneDialog
import com.studioguu.miniaturegarden.ui.onboarding.PracticeGrowDialog
import com.studioguu.miniaturegarden.ui.onboarding.SkipTutorialButton
import com.studioguu.miniaturegarden.ui.onboarding.WelcomeDialog
import com.studioguu.miniaturegarden.ui.onboarding.TutorialDoneDialog
import com.studioguu.miniaturegarden.ui.onboarding.revealGlow
import com.studioguu.miniaturegarden.ui.onboarding.TutorialHint
import com.studioguu.miniaturegarden.ui.onboarding.tutorialHint
import com.studioguu.miniaturegarden.ui.render.Occlusion
import com.studioguu.miniaturegarden.ui.settings.SettingsDialog
import com.studioguu.miniaturegarden.ui.share.CAMERA_MARGIN
import com.studioguu.miniaturegarden.ui.share.CAMERA_RESERVED_BOTTOM
import com.studioguu.miniaturegarden.ui.share.CameraFrame
import com.studioguu.miniaturegarden.ui.share.CameraOverlay
import com.studioguu.miniaturegarden.ui.share.cropToFrame
import com.studioguu.miniaturegarden.ui.share.shareGardenImage
import com.studioguu.miniaturegarden.ui.shop.ShopStageScreen
import com.studioguu.miniaturegarden.ui.theme.GardenColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How long the walk between the garden and the shop takes. */
private const val SHOP_SWITCH_MILLIS = 320

/** How often plants are advanced while the garden is on screen. */
private const val SYNC_INTERVAL_MILLIS = 30_000L

/** How long the garden takes to fade in once it has been read. */
private const val GARDEN_FADE_IN_MILLIS = 250

@Composable
fun GardenScreen(viewModel: GardenViewModel = hiltViewModel()) {
    val gridObjects by viewModel.gridObjects.collectAsStateWithLifecycle()
    val selectedTile by viewModel.selectedTile.collectAsStateWithLifecycle()
    val selectedObject by viewModel.selectedObject.collectAsStateWithLifecycle()
    val placingSlot by viewModel.placingSlot.collectAsStateWithLifecycle()
    val placingFlipped by viewModel.placingFlipped.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val weather by viewModel.weather.collectAsStateWithLifecycle()
    val atlas by viewModel.atlas.collectAsStateWithLifecycle()
    val terrain by viewModel.terrain.collectAsStateWithLifecycle()
    val effects by viewModel.effects.collectAsStateWithLifecycle()
    val rainCloud by viewModel.rainCloud.collectAsStateWithLifecycle()
    val rainGlints by viewModel.rainGlints.collectAsStateWithLifecycle()
    val blessedRainFalling by viewModel.blessedRainFalling.collectAsStateWithLifecycle()
    val collectionReady by viewModel.collectionReady.collectAsStateWithLifecycle()
    val hoeActive by viewModel.hoeActive.collectAsStateWithLifecycle()
    val brokenGround by viewModel.brokenGround.collectAsStateWithLifecycle()
    val editMode by viewModel.editMode.collectAsStateWithLifecycle()
    val gardenMap by viewModel.gardenMap.collectAsStateWithLifecycle()
    val notificationInviteDue by viewModel.notificationInviteDue.collectAsStateWithLifecycle()
    val visitors by viewModel.visitors.collectAsStateWithLifecycle()
    val movingObject by viewModel.movingObject.collectAsStateWithLifecycle()
    val closedCells by viewModel.closedCells.collectAsStateWithLifecycle()
    val bridgeCells by viewModel.bridgeCells.collectAsStateWithLifecycle()
    val tutorialStep by viewModel.tutorialStep.collectAsStateWithLifecycle()
    val hintCells by viewModel.hintCells.collectAsStateWithLifecycle()
    val openingGift by viewModel.openingGift.collectAsStateWithLifecycle()
    val practising by viewModel.practising.collectAsStateWithLifecycle()
    val bringingOn by viewModel.bringingOn.collectAsStateWithLifecycle()
    val gardenTip by viewModel.gardenTip.collectAsStateWithLifecycle()
    val reviewDue by viewModel.reviewDue.collectAsStateWithLifecycle()
    val season by viewModel.season.collectAsStateWithLifecycle()
    val seasonPhase by viewModel.seasonPhase.collectAsStateWithLifecycle()
    val clockHour by viewModel.clockHour.collectAsStateWithLifecycle()
    val clockOffset by viewModel.clockOffset.collectAsStateWithLifecycle()
    val letters by viewModel.letters.collectAsStateWithLifecycle()
    val inventorySlots by viewModel.inventorySlots.collectAsStateWithLifecycle()
    val gardenReady by viewModel.gardenReady.collectAsStateWithLifecycle()
    val inventorySort by viewModel.inventorySort.collectAsStateWithLifecycle()
    val levelUp by viewModel.levelUp.collectAsStateWithLifecycle()
    // A fixed look for promotional pictures, set from a debug build only (docs/promo/README.md).
    val showcase by ShowcaseControls.showcase.collectAsStateWithLifecycle()
    val hideUi = showcase?.hideUi == true
    // Only the buttons down the right edge (debug builds only): the rain cloud's pictures.
    val sideOnly = showcase?.sideOnly == true && !hideUi
    val hideBars = hideUi || sideOnly
    // The showcase may put the hoe in hand (debug builds only), for the tilling clip.
    val showcaseHoe = showcase?.hoe == true
    LaunchedEffect(showcaseHoe) { viewModel.holdHoe(showcaseHoe) }

    var showInventory by rememberSaveable { mutableStateOf(false) }
    // Why the seed just tapped stays in the bag: said in the bag, which stays open over the toasts.
    var bagNotice by rememberSaveable { mutableStateOf<Int?>(null) }
    // The bag's tab is kept while the app is open; its sort order is kept in the settings.
    var inventoryFilter by rememberSaveable { mutableStateOf(InventoryFilter.ALL) }
    var showShop by rememberSaveable { mutableStateOf(false) }
    var showDebugMenu by rememberSaveable { mutableStateOf(false) }
    // The garden's zoom as it is now, for the debug read-out; 0 until the garden is laid out.
    var debugZoom by remember { mutableFloatStateOf(0f) }
    var showPost by rememberSaveable { mutableStateOf(false) }
    var showDailyGift by rememberSaveable { mutableStateOf(false) }
    val dailyGift by viewModel.dailyGift.collectAsStateWithLifecycle()
    var showWeather by rememberSaveable { mutableStateOf(false) }
    var showLevel by rememberSaveable { mutableStateOf(false) }
    var confirmReplay by rememberSaveable { mutableStateOf(false) }
    var confirmTurnBack by rememberSaveable { mutableStateOf(false) }
    val pulledIds by viewModel.pulled.collectAsStateWithLifecycle()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showCollection by rememberSaveable { mutableStateOf(false) }
    var confirmRain by rememberSaveable { mutableStateOf(false) }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }
    var paintingBuilding by rememberSaveable { mutableStateOf(false) }
    // Growing the garden is asked about first (#55).
    // Camera mode: nothing on screen but the garden, a viewfinder and a shutter.
    var cameraMode by rememberSaveable { mutableStateOf(false) }
    // A level-up waits on its board until OK; it holds back while another board is up, so two
    // never stack.
    val levelUpNow = levelUp?.takeIf { openingGift == null && tutorialStep != TutorialStep.FINISHED && !cameraMode && !hideBars }
    // The question about notifications comes first of what follows the closing board.
    val inviteNow = notificationInviteDue && openingGift == null && !cameraMode && !hideBars && levelUpNow == null
    var shots by remember { mutableStateOf(0) }
    val toast = remember { GardenToastState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // The showcase's pictures have nothing but the garden in them, not even the system bars. And
    // they are taken on a display made wide for the moment, which the garden must fill: the
    // portrait lock is let go while they are taken, or the system would letterbox it.
    DisposableEffect(hideBars) {
        val activity = context.findActivity()
        val window = activity?.window
        val bars = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val locked = activity?.requestedOrientation
        if (hideBars) {
            bars?.hide(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            // Turned, the window comes back with its bars: hide them again once it has settled.
            window?.decorView?.postDelayed({ bars?.hide(WindowInsetsCompat.Type.systemBars()) }, 800)
        }
        onDispose {
            if (hideBars) {
                bars?.show(WindowInsetsCompat.Type.systemBars())
                if (locked != null) activity.requestedOrientation = locked
            }
        }
    }

    // Everything drawn inside the garden box below is also recorded into this layer, which is
    // what a shared screenshot is made from: the garden and the sky, none of the controls.
    val gardenLayer = rememberGraphicsLayer()

    // Catch up on time away whenever the app returns to the foreground, then keep ticking.
    // Music follows the same window: it plays only while the garden is in front.
    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.onForeground()
            try {
                while (true) {
                    viewModel.sync()
                    delay(SYNC_INTERVAL_MILLIS)
                }
            } finally {
                viewModel.onBackground()
            }
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { toast.show(context.getString(it)) }
    }
    LaunchedEffect(viewModel) {
        viewModel.seasonArrived.collect { season ->
            toast.show(context.getString(R.string.msg_season_arrived, seasonEmoji(season), context.getString(seasonLabel(season))))
        }
    }

    // The crops glint as the shower ends.
    val rainGlint = remember { Animatable(0f) }
    LaunchedEffect(rainGlints) {
        if (rainGlints == 0) return@LaunchedEffect
        rainGlint.snapTo(0f)
        rainGlint.animateTo(1f, tween(RAIN_GLINT_MILLIS))
        rainGlint.snapTo(0f)
    }

    // How the garden lies on screen, and where the panel over its foot begins: what floats up
    // from a cell stands by these (#fb1126 3).
    var gardenTransform by remember { mutableStateOf<IsometricTransform?>(null) }
    var bottomPanelTop by remember { mutableStateOf(0f) }
    val safeTop = WindowInsets.safeDrawing.getTop(density)
    var screenSize by remember { mutableStateOf(IntSize.Zero) }

    Box(modifier = Modifier.fillMaxSize().onSizeChanged { screenSize = it }) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    gardenLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(gardenLayer)
                }
        ) {
            // Sky, hills and meadow behind the garden. Inside the recorded box, so a shared
            // picture has them too.
            GardenBackdrop(weather, Modifier.fillMaxSize(), season = season, hourOfDay = clockHour)
            // The reach of the selected building's effect, if it has one and is finished.
            val aura = remember(selectedObject) {
                selectedObject?.takeUnless { it.isWorking }
                    ?.let { building -> StructureEffect.forObjectId(building.objectId)?.cellsInReach(building.gridX, building.gridY) }
                    ?: emptySet()
            }
            // The garden comes in softly once it has been read, so the default lawn is never seen
            // for a moment before the saved one; until then there is only the sky.
            val gardenAlpha by animateFloatAsState(if (gardenReady) 1f else 0f, tween(GARDEN_FADE_IN_MILLIS), label = "gardenIn")
            val perchesShown by PerchPreview.shown.collectAsStateWithLifecycle()
            val edgeSnow by viewModel.edgeSnow.collectAsStateWithLifecycle()
            if (gardenReady) GardenCanvas(
                onTransformChanged = { gardenTransform = it },
                gridObjects = gridObjects,
                // In camera mode the garden is only looked at: no selection, no grid, and taps
                // do nothing, though it can still be dragged and pinched into place.
                selectedTile = if (cameraMode) null else selectedTile,
                onTileTapped = { tile -> if (!cameraMode) viewModel.onTileTapped(tile) },
                // While a cell is being looked for, taps read the ground only.
                editing = placingSlot != null || hoeActive || movingObject != null,
                // While the garden can grow, a bubble over the cottage says so (not in a photograph).
                atlas = atlas,
                terrain = terrain,
                gardenMap = gardenMap,
                weather = weather,
                // The grid lines show in edit mode only; the rest of the time the garden is just looked at.
                showGrid = editMode && !cameraMode,
                auraCells = if (cameraMode) emptySet() else aura,
                hintCells = if (cameraMode) emptySet() else hintCells,
                closedCells = closedCells,
                bridgeCells = if (placingSlot != null || movingObject != null) bridgeCells else emptySet(),
                rainGlint = { showcase?.rainGlint ?: rainGlint.value },
                brokenCells = brokenGround,
                // The visitors stay in camera mode: they belong in a picture of the garden.
                visitors = visitors,
                showPerches = perchesShown,
                onVisitorTapped = viewModel::onVisitorTapped,
                onZoomChanged = if (BuildConfig.DEBUG) ({ debugZoom = it }) else null,
                // The showcase's view (debug builds only), taken up afresh whenever it changes.
                savedView = showcase?.view,
                paused = showInventory || showShop,
                season = season,
                // Morning, evening and night by the device's clock, lanterns lit after dark.
                hourOfDay = clockHour,
                lightByTimeOfDay = true,
                clockOffset = clockOffset,
                pulledIds = pulledIds,
                edgeSnow = edgeSnow,
                // Buildings turn see-through while a cell is being looked for (placing, moving,
                // the hoe), or when the selected cell is behind one of them.
                fadedObjectIds = remember(gridObjects, selectedTile, placingSlot, hoeActive, movingObject, cameraMode) {
                    if (cameraMode) {
                        emptySet()
                    } else {
                        Occlusion.fadedBuildings(
                            gridObjects,
                            selectedTile?.let { GridCell(it.x, it.y) },
                            editing = placingSlot != null || hoeActive || movingObject != null,
                        )
                    }
                },
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = gardenAlpha },
            )
            // Inside the recorded box, so a shared picture shows the rain too.
            if (weather == WeatherType.RAINY || blessedRainFalling) {
                RainOverlay(Modifier.fillMaxSize(), style = if (blessedRainFalling) RainStyle.BLESSED else RainStyle.RAIN)
            } else if (weather == WeatherType.SNOWY) {
                SnowOverlay(Modifier.fillMaxSize())
            }
        }

        if (hideUi) {
            // Nothing but the garden.
        } else if (cameraMode) {
            CameraOverlay(
                shots = shots,
                onShutter = {
                    scope.launch {
                        // The picture is the garden box as it is drawn, cut to the viewfinder:
                        // the frame, the dimming and the buttons are not part of that box.
                        val image = gardenLayer.toImageBitmap().asAndroidBitmap()
                        val frame = with(density) {
                            CameraFrame.rect(
                                image.width.toFloat(), image.height.toFloat(),
                                CAMERA_MARGIN.toPx(), CAMERA_RESERVED_BOTTOM.toPx(),
                            )
                        }
                        shots++
                        val shared = shareGardenImage(context, cropToFrame(image, frame))
                        if (!shared) toast.show(context.getString(R.string.share_failed))
                    }
                },
                onClose = { cameraMode = false },
            )
            GardenToastHost(
                state = toast,
                modifier = Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 24.dp, start = 24.dp, end = 24.dp),
            )
        } else {
            // Keyed on the profile having arrived, so that the level gauge starts from the saved
            // level rather than greeting every visit with a level-up from Lv.1.
            key(profile != null, practising) { TopStatusBar(
                coins = profile?.coins ?: 0L,
                playerLevel = profile?.playerLevel ?: 1,
                currentXp = profile?.currentXp ?: 0L,
                weather = weather,
                season = season,
                phase = seasonPhase,
                modifier = Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 8.dp).alpha(if (sideOnly) 0f else 1f),
                // Never both at once: one bubble closes as the other opens.
                onWeatherTap = { showLevel = false; showWeather = true },
                onLevelTap = { showWeather = false; showLevel = true },
            ) }

            Column(
                modifier = Modifier.align(Alignment.TopEnd).safeDrawingPadding().padding(top = SIDE_COLUMN_TOP, end = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // A cloud whose look says whether a rain can be called. Put away during the first
                // steps, and handed over after them.
                RevealedFeature(
                    visible = tutorialStep?.reveals(GardenFeature.BLESSED_RAIN),
                    introducing = tutorialStep?.introducing == GardenFeature.BLESSED_RAIN,
                ) {
                    RainCloud(
                        state = rainCloud.look(introducing = tutorialStep?.introducing == GardenFeature.BLESSED_RAIN),
                        tint = remember(clockHour, season) { SceneTint.at(clockHour, season) },
                        onClick = {
                            val rest = rainCloud.restMessage ?: viewModel.adStillComing()
                            if (rest == null) confirmRain = true else viewModel.showMessage(rest)
                        },
                    )
                }
                RevealedFeature(
                    visible = tutorialStep?.reveals(GardenFeature.COLLECTION),
                    introducing = tutorialStep?.introducing == GardenFeature.COLLECTION,
                ) {
                    Box {
                        SideButton("📖", stringResource(R.string.collection_title)) { showCollection = true }
                        // Pages waiting to be filled in.
                        if (collectionReady > 0) {
                            CountBadge(collectionReady, Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp))
                        }
                    }
                }
                // Edit mode: the grid, and arranging the garden's layout. Lit while it is on. Put
                // away during the first steps, and handed over first after them.
                RevealedFeature(
                    visible = tutorialStep?.reveals(GardenFeature.EDIT_MODE),
                    introducing = tutorialStep?.introducing == GardenFeature.EDIT_MODE,
                ) {
                    SideButton("✏️", stringResource(R.string.edit_mode_button), selected = editMode, onClick = viewModel::toggleEditMode)
                }
                RevealedFeature(
                    visible = tutorialStep?.reveals(GardenFeature.CAMERA),
                    introducing = tutorialStep?.introducing == GardenFeature.CAMERA,
                ) {
                    SideButton("📷", stringResource(R.string.camera_button)) {
                        // Whatever was in hand is put down, so that nothing of it is in the picture.
                        viewModel.enterCameraMode()
                        cameraMode = true
                    }
                }
                RevealedFeature(
                    visible = tutorialStep?.reveals(GardenFeature.POST),
                    introducing = tutorialStep?.introducing == GardenFeature.POST,
                ) {
                    Box {
                        SideButton("📮", stringResource(R.string.post_button)) { showPost = true }
                        // Letters not read yet.
                        val unread = letters.count { !it.read }
                        if (unread > 0) {
                            CountBadge(unread, Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp))
                        }
                    }
                }
                // The day's gift, once the first steps and the handing over are done. It stays after
                // today's has been had; the mark is there only while it is still to be.
                if (tutorialStep == TutorialStep.DONE) {
                    DailyGiftButton(claimable = dailyGift?.claimable == true) { showDailyGift = true }
                }
                SideButton("⚙️", stringResource(R.string.settings_title)) { showSettings = true }
                // Neither is in the showcase's pictures: the store's screenshots show the buttons a player has.
                if (BuildConfig.DEBUG && !sideOnly && showcase == null) {
                    SideButton("🛠", stringResource(R.string.debug_menu_title)) { showDebugMenu = true }
                    if (debugZoom > 0f) DebugZoomReadout(debugZoom)
                }
            }

            FloatingEffectsHost(
                effects = effects,
                onFinished = viewModel::onEffectFinished,
                modifier = Modifier.matchParentSize(),
                anchor = { effect -> gardenTransform?.let { overSource(effect, it, atlas) } },
                // Below the top bar, above whatever lies over the foot of the screen.
                area = {
                    with(density) {
                        val margin = 8.dp.toPx()
                        val bottom = if (bottomPanelTop > 0f) bottomPanelTop else screenSize.height.toFloat()
                        Rect(margin, safeTop + 72.dp.toPx(), screenSize.width - margin, bottom - margin)
                    }
                },
            )


            // Short messages, laid over the garden below the buttons at the top. They take no room
            // in the layout, so nothing shifts when one comes or goes.
            GardenToastHost(
                state = toast,
                modifier = Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 130.dp, start = 24.dp, end = 24.dp),
            )

            // The tool bar sits at the bottom and never moves. Whatever belongs to the current mode
            // (the selected thing's panel, or the banner of the tool in hand) is laid over the garden
            // just above it: one swaps for another by fading, in place, and none of them pushes
            // anything else about.
            var barHeightPx by remember { mutableStateOf(0) }
            val barHeight = with(LocalDensity.current) { barHeightPx.toDp() }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .alpha(if (sideOnly) 0f else 1f)
                    .safeDrawingPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    // After the paddings: the top of the panels themselves.
                    .onGloballyPositioned { bottomPanelTop = it.positionInRoot().y },
                contentAlignment = Alignment.BottomCenter,
            ) {
                val placing = placingSlot
                val target = selectedObject
                // The panels fade away rather than vanish, so they keep showing the last thing they
                // held while they leave.
                var lastPlacing by remember { mutableStateOf<InventorySlot?>(null) }
                var lastTarget by remember { mutableStateOf<GridObject?>(null) }
                if (placing != null) lastPlacing = placing
                if (target != null) lastTarget = target

                QuickActionBar(
                    modifier = Modifier.onSizeChanged { barHeightPx = it.height },
                    hoeActive = hoeActive,
                    // Lit while something from the bag is in hand; tapping it again puts that down.
                    bagActive = placing != null,
                    onToggleHoe = viewModel::toggleHoe,
                    canCare = placing == null && !hoeActive && target != null && (
                        target.isSoil || (target.isPlant && PlantSpecies.forObjectId(target.objectId).ground.usesSoil)
                        ),
                    fertilizerCost = if (tutorialStep == TutorialStep.FEED_SEEDLING) 0 else Soil.fertilizerCost(profile?.playerLevel ?: 1),
                    onFertilize = viewModel::fertilizeSelected,
                    onFertilizeResting = { viewModel.showMessage(R.string.msg_fertilize_pick) },
                    onOpenInventory = { if (viewModel.onBagTapped()) showInventory = true },
                    // Nothing stays picked across the walk: the garden may grow while in the workshop.
                    onOpenShop = {
                        viewModel.clearSelection()
                        showShop = true
                    },
                    // During the first steps only the tool the step asks for can be tapped; in edit
                    // mode only the shop (#50). A tool in hand can always be put down again.
                    allows = { tool ->
                        (tutorialStep?.allows(tool) ?: true) && (!editMode || GardenLayout.toolAllowedInEditMode(tool)) ||
                            (tool == TutorialTool.HOE && hoeActive) || (tool == TutorialTool.BAG && placing != null)
                    },
                )
                Box(
                    modifier = Modifier.fillMaxWidth().padding(bottom = barHeight + 8.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    val moving = movingObject
                    var lastMoving by remember { mutableStateOf<GridObject?>(null) }
                    if (moving != null) lastMoving = moving
                    AnimatedVisibility(
                        visible = moving != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        lastMoving?.let {
                            ToolBanner(
                                stringResource(R.string.move_banner, objectDisplayName(it.objectId)),
                                onCancel = viewModel::cancelMoving,
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = hoeActive,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        // No "stop" here: the hoe's own button puts it down again (#50).
                        ToolBanner(stringResource(R.string.hoe_banner))
                    }
                    AnimatedVisibility(
                        visible = placing != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        lastPlacing?.let {
                            PlacingBanner(it, flipped = placingFlipped, onFlip = viewModel::togglePlacingFlip)
                        }
                    }
                    AnimatedVisibility(
                        visible = placing == null && !hoeActive && moving == null && target != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        lastTarget?.let {
                            ObjectStatusDialog(
                                gridObject = it,
                                onWater = viewModel::waterSelected,
                                onHarvest = viewModel::harvestSelected,
                                onRemove = { confirmRemove = true },
                                onRevive = viewModel::reviveSelected,
                                onMove = viewModel::startMovingSelected,
                                onDismiss = viewModel::clearSelection,
                                onFlip = viewModel::flipSelected,
                                // FB1114b2: as a building turns, from its own panel; in the editor from what grows in it too.
                                canTurnDoor = (editMode || it.isGreenhouse) && GreenhouseDoor.canTurnAt(it.gridX, it.gridY, gridObjects),
                                onTurnDoor = viewModel::turnGreenhouseDoor,
                                onMoveCrop = viewModel::startMovingCropOnSelected,
                                holdsCrop = it.isGreenhouse && gridObjects.any { o -> o.isPlant && o.gridX == it.gridX && o.gridY == it.gridY },
                                onPaint = { paintingBuilding = true },
                                modifier = Modifier.fillMaxWidth(),
                                surroundings = remember(it, gridObjects) { PlantSurroundings.of(it, gridObjects) },
                                editing = editMode,
                                // During the first steps the panel keeps to what the step is about.
                                guiding = tutorialStep?.isGuiding == true && tutorialStep != TutorialStep.HARVEST,
                                soil = remember(it, gridObjects) { if (it.isSoil) it else Soil.under(it, gridObjects) },
                                endsAtHarvest = remember(it, gridObjects, season) {
                                    HarvestPlantUseCase.endsAtHarvest(it, season, Soil.under(it, gridObjects)?.isGreenhouse == true)
                                },
                                onTurnBackGround = {
                                    val under = Soil.under(it, gridObjects)
                                    if (under != null && Soil.takesPlantBack(under, it)) confirmTurnBack = true else viewModel.turnBackGroundSelected()
                                },
                                sprinkled = remember(it, gridObjects) { it.isPlant && Sprinkler.waters(it, gridObjects) },
                                onToggleSprinkler = viewModel::toggleSprinklerSelected,
                                clockOffset = clockOffset,
                            )
                        }
                    }
                    // Edit mode has no banner of its own (#49): the lit pencil and the grid say it is
                    // on, and the pencil ends it.
                    // The first steps say what to do next, only while nothing else is showing here.
                    val hint = tutorialHint(tutorialStep, gridObjects)
                    var lastHint by remember { mutableStateOf(hint) }
                    if (hint != null) lastHint = hint
                    AnimatedVisibility(
                        visible = hint != null && !editMode && placing == null && moving == null && target == null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        lastHint?.let { TutorialHint(it, Modifier.padding(bottom = if (hoeActive) 44.dp else 0.dp)) }
                    }
                    // A word of advice, once, the first time it is called for.
                    val tip = gardenTip
                    var lastTip by remember { mutableStateOf(tip) }
                    if (tip != null) lastTip = tip
                    AnimatedVisibility(
                        visible = tip != null && !editMode && placing == null && !hoeActive && moving == null && target == null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        lastTip?.let { shown -> GardenTipSign(shown, onClose = { viewModel.tipSeen(shown) }) }
                    }

                }
            }

            // A feature that has just been handed over: what it is and where it lives, beside the
            // button that lights up for it, clear of the buttons down the edge. Laid last, over the
            // panels above the tool bar. Gone at the player's tap, and the next one follows.
            val introducing = tutorialStep?.introducing?.takeIf { !inviteNow }
            if (introducing != null) {
                key(introducing) {
                    FeatureRevealCard(
                        feature = introducing,
                        onClose = { viewModel.acknowledgeTutorial(introducing.revealedAt) },
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
                    )
                }
            }
        }

        // The shops are a stage of their own: walking in, the garden gives way to the shop's room
        // (it keeps growing behind, held still). Walking out comes back to the garden as it was.
        AnimatedVisibility(
            visible = showShop,
            enter = fadeIn(tween(SHOP_SWITCH_MILLIS)) + slideInHorizontally(tween(SHOP_SWITCH_MILLIS)) { it / 8 },
            exit = fadeOut(tween(SHOP_SWITCH_MILLIS)) + slideOutHorizontally(tween(SHOP_SWITCH_MILLIS)) { it / 8 },
        ) {
            ShopStageScreen(onLeave = { showShop = false })
        }

        // The first steps can be left at any moment in the garden; the shop keeps to its one seed.
        if (tutorialStep?.isGuiding == true && !showShop) {
            SkipTutorialButton(
                onClick = {
                    showInventory = false
                    viewModel.leavePractice()
                },
                modifier = Modifier.align(Alignment.TopEnd).safeDrawingPadding().padding(top = 64.dp, end = 8.dp),
            )
        }
    }

    // With the seed in hand the shop has done its part in the first steps.
    LaunchedEffect(tutorialStep) {
        if (tutorialStep == TutorialStep.PLANT_SEED) {
            delay(SHOP_THANKS_MILLIS)
            showShop = false
        }
    }

    if (showInventory) {
        InventoryBottomSheet(
            slots = inventorySlots,
            sort = inventorySort,
            onSortChange = viewModel::setInventorySort,
            filter = inventoryFilter,
            onFilterChange = { inventoryFilter = it },
            season = season,
            notice = bagNotice?.let { stringResource(it) },
            onSlotSelected = { slotIndex ->
                bagNotice = viewModel.waitsInBag(slotIndex)
                if (bagNotice == null) {
                    viewModel.startPlacing(slotIndex)
                    showInventory = false
                }
            },
            onDismiss = {
                bagNotice = null
                showInventory = false
            },
        )
    }
    if (showSettings) {
        SettingsDialog(
            onDismiss = { showSettings = false },
            // Not while they are being played.
            onReplayTutorial = {
                showSettings = false
                confirmReplay = true
            }.takeIf { !practising },
        )
    }
    // Asked first (2026-11-08): the practice garden comes at once.
    if (confirmReplay) {
        ReplayTutorialDialog(
            onConfirm = {
                confirmReplay = false
                viewModel.replayTutorial()
            },
            onDismiss = { confirmReplay = false },
        )
    }
    if (showDailyGift) {
        dailyGift?.let { view ->
            DailyGiftDialog(
                view = view,
                onReceive = viewModel::receiveDailyGift,
                onDismiss = {
                    showDailyGift = false
                    viewModel.closeDailyGift()
                },
                onStampLanded = viewModel::dailyGiftStampLanded,
                onCoins = viewModel::dailyGiftCoins,
            )
        }
    }
    openingGift?.let { box ->
        GiftDialog(gift = Gift.inside(box), onReceive = viewModel::openGift, onDismiss = viewModel::closeGift)
    }
    if (tutorialStep == TutorialStep.WELCOME) {
        WelcomeDialog(onClose = viewModel::welcomed)
    }
    if (tutorialStep == TutorialStep.GROW && !bringingOn) {
        PracticeGrowDialog(onClose = viewModel::bringOnPlant)
    }
    // The coins and the experience fly first, then the word of thanks.
    var thanksDue by remember { mutableStateOf(false) }
    LaunchedEffect(tutorialStep) {
        thanksDue = false
        if (tutorialStep == TutorialStep.PRACTICE_DONE) {
            delay(HARVEST_SHOW_MILLIS)
            thanksDue = true
        }
    }
    if (thanksDue) {
        PracticeDoneDialog(onClose = viewModel::leavePractice)
    }
    // The first steps are over: a board that stays until the player goes on.
    if (tutorialStep == TutorialStep.FINISHED && !cameraMode) {
        TutorialDoneDialog(onClose = { viewModel.acknowledgeTutorial(TutorialStep.FINISHED) })
    }
    if (levelUpNow != null) {
        LevelUpDialog(notice = levelUpNow, onOk = viewModel::acknowledgeLevelUp)
    }
    // Once, after the first steps: the garden's own question, and on a yes the device's.
    val requestNotificationPermission = rememberNotificationPermissionRequest { }
    if (inviteNow) {
        NotificationInviteDialog(
            onAccept = {
                viewModel.acceptNotifications()
                if (NotificationAccess.needsDeviceQuestion(Build.VERSION.SDK_INT, context.hasNotificationPermission())) requestNotificationPermission()
            },
            onLater = {
                viewModel.declineNotifications()
                toast.show(context.getString(R.string.notification_invite_later_note))
            },
        )
    }
    if (confirmRain) {
        RewardConfirmDialog(
            message = stringResource(R.string.reward_rain_confirm),
            confirmLabel = stringResource(R.string.reward_rain_confirm_ok),
            onConfirm = {
                confirmRain = false
                context.findActivity()?.let(viewModel::claimBlessedRain)
            },
            onDismiss = { confirmRain = false },
        )
    }
    // Nothing leaves the garden on a single tap: the choice is made here first.
    val removing = selectedObject
    if (confirmRemove && removing != null) {
        RemoveConfirmDialog(
            gridObject = removing,
            onStore = {
                confirmRemove = false
                viewModel.storeSelected()
            },
            onDiscard = {
                confirmRemove = false
                viewModel.removeSelected()
            },
            onDismiss = { confirmRemove = false },
        )
    }
    if (confirmTurnBack && removing != null) {
        TurnBackConfirmDialog(
            plant = removing,
            onConfirm = {
                confirmTurnBack = false
                viewModel.turnBackGroundSelected()
            },
            onDismiss = { confirmTurnBack = false },
        )
    }
    if (paintingBuilding && removing != null) {
        PaintDialog(building = removing, onPaint = viewModel::paintSelected, onDismiss = { paintingBuilding = false })
    }
    // If the selection goes away under the dialog, the question goes with it.
    LaunchedEffect(removing == null) {
        if (removing == null) {
            confirmRemove = false
            confirmTurnBack = false
            paintingBuilding = false
        }
    }
    if (showCollection) {
        CollectionDialog(onDismiss = { showCollection = false })
    }
    // The constant on this side too: without it R8 keeps the whole dialog in the release.
    if (BuildConfig.DEBUG && showDebugMenu) {
        val debugTimeOfDay by viewModel.debugTimeOfDay.collectAsStateWithLifecycle()
        val creatureCall by viewModel.creatureCall.collectAsStateWithLifecycle()
        val bookAllRegistered by BookPreview.allRegistered.collectAsStateWithLifecycle()
        val outlook by viewModel.outlook.collectAsStateWithLifecycle()
        DebugMenuDialog(
            onSkipTime = viewModel::debugSkipTime,
            onCycleWeather = viewModel::debugCycleWeather,
            onSnowLying = viewModel::debugSnowLying,
            onNextGiftDay = viewModel::debugNextGiftDay,
            onSixStamps = viewModel::debugSixStamps,
            onBoost = viewModel::debugBoost,
            onNextSeason = viewModel::debugNextSeason,
            onCycleTimeOfDay = viewModel::debugCycleTimeOfDay,
            timeOfDayShown = debugTimeOfDay,
            outlook = outlook,
            zoomScale = debugZoom.takeIf { it > 0f },
            creatureCall = creatureCall,
            onCreatureCall = viewModel::debugCallCreatures,
            bookAllRegistered = bookAllRegistered,
            onBookAllRegistered = BookPreview::set,
            perchesShown = PerchPreview.shown.collectAsStateWithLifecycle().value,
            onPerchesShown = PerchPreview::set,
            audio = viewModel.audioForDebug,
            onAskForReview = { context.findActivity()?.let(viewModel::debugAskForReview) },
            onDismiss = { showDebugMenu = false },
        )
    }
    if (showWeather) {
        val outlook by viewModel.outlook.collectAsStateWithLifecycle()
        val forecastReadable by viewModel.forecastReadable.collectAsStateWithLifecycle()
        outlook?.let { WeatherDialog(outlook = it, readable = forecastReadable, onDismiss = { showWeather = false }) }
    }
    if (showLevel) {
        LevelDialog(LevelInfo.of(profile?.playerLevel ?: 1, profile?.currentXp ?: 0L), onDismiss = { showLevel = false })
    }
    if (showPost) {
        PostDialog(letters = letters, onRead = viewModel::markLetterRead, onDismiss = { showPost = false })
    }

    // After a happy moment the store's own review sheet, only on the plain garden with nothing else
    // open, and a little after the toast and the show have finished. Anything that opens meanwhile
    // starts the wait over.
    val gardenAlone = !showShop && !showInventory && !showSettings && !showCollection && !showPost && !showDailyGift && !showWeather && !showLevel &&
        !showDebugMenu && !confirmRain && !confirmRemove && !confirmTurnBack && !cameraMode && !hideBars && !editMode &&
        selectedObject == null && openingGift == null && levelUpNow == null && !inviteNow && gardenTip == null
    LaunchedEffect(reviewDue, gardenAlone) {
        if (reviewDue && gardenAlone) {
            delay(REVIEW_PAUSE_MILLIS)
            context.findActivity()?.let(viewModel::askForReview)
        }
    }
}

/** How long the shop stays once it has given the first seed: long enough to see it happen. */
private const val SHOP_THANKS_MILLIS = 1_200L

/** How long the crops glint for after a blessed rain. */
private const val RAIN_GLINT_MILLIS = 1_200

/** How long the first harvest's coins and experience have the screen to themselves. */
private const val HARVEST_SHOW_MILLIS = 1_800L

/** The longest a toast stands, and 2.5 seconds after it. */
private const val REVIEW_PAUSE_MILLIS = GardenToastState.MAX_MILLIS + 2_500L

/**
 * A control that is put away during the first steps. It comes in with a small pop when it is
 * handed over, and while it is being introduced it glows and wears a "NEW" tag. [visible] is
 * null while that is not known yet; once it is, a control that is simply there from the start
 * shows at once, without the pop.
 */
@Composable
private fun RevealedFeature(
    visible: Boolean?,
    introducing: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (visible == null) return
    val state = remember { MutableTransitionState(visible) }
    state.targetState = visible
    AnimatedVisibility(
        visibleState = state,
        enter = fadeIn() + scaleIn(initialScale = 0.6f),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.revealGlow(introducing)) { content() }
            if (introducing) RevealBadge(Modifier.align(Alignment.TopStart).offset(x = (-10).dp, y = (-10).dp))
        }
    }
}

/**
 * A small red disc with a number in it. The number is centred on the disc itself: the font's
 * extra top padding is left out, which otherwise pushes it below the middle.
 */
@Composable
private fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(18.dp).background(MaterialTheme.colorScheme.error, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontSize = 11.sp,
                lineHeight = 11.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
            ),
        )
    }
}

/** The day's gift's button, with the post's mark of one while there is one to have. */
@Composable
internal fun DailyGiftButton(claimable: Boolean, onClick: () -> Unit) {
    Box {
        SideButton("🎁", stringResource(R.string.daily_gift_button), onClick = onClick)
        if (claimable) {
            CountBadge(1, Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp).testTag(DAILY_GIFT_BADGE_TAG))
        }
    }
}

/** Test tag of the mark on the day's gift's button. */
const val DAILY_GIFT_BADGE_TAG = "daily_gift_badge"

/** How far below the safe area's top the column of buttons down the right edge begins. */
internal val SIDE_COLUMN_TOP = 112.dp

private const val SHORT_SCREEN_DP = 700

/** One of the small round buttons down the right-hand edge. */
@Composable
internal fun SideButton(emoji: String, label: String, selected: Boolean = false, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    // A short screen has room for the whole column above the tool bar only with each button at a
    // finger's size and no taller.
    val short = LocalConfiguration.current.screenHeightDp < SHORT_SCREEN_DP
    TextButton(
        onClick = withTick(onClick),
        interactionSource = interactionSource,
        contentPadding = if (short) PaddingValues(horizontal = 12.dp, vertical = 6.dp) else ButtonDefaults.TextButtonContentPadding,
        modifier = Modifier
            .pressScale(interactionSource)
            .background(if (selected) GardenColors.WoodLight else Color.Transparent, RoundedCornerShape(16.dp))
            .semantics {
                contentDescription = label
                this.selected = selected
            },
    ) { Text(emoji, fontSize = 22.sp) }
}

/** Shown while an inventory item is waiting to be placed on a tile. */
@Composable
private fun PlacingBanner(slot: InventorySlot, flipped: Boolean, onFlip: () -> Unit) {
    val item = GardenItem.fromItemId(slot.itemId)
    val name = item?.let { itemDisplayName(it) } ?: slot.itemId
    // A building that can face either way is turned here, before it goes down. A bridge finds its own way.
    val canFlip = item != null && item != GardenItem.STRUCT_BRIDGE && GridObject.canFaceEitherWay(item.objectId)
    val facing = stringResource(if (flipped) R.string.facing_flipped else R.string.facing_normal)
    val flipDescription = stringResource(R.string.placing_flip_description, facing)
    // No "stop" here: the bag's button puts the thing in hand down again (#50).
    val banner = if (item == GardenItem.STRUCT_BRIDGE) R.string.placing_banner_bridge else R.string.placing_banner
    ToolBanner(stringResource(banner, name, slot.amount)) {
        if (canFlip) {
            TextButton(onClick = onFlip, modifier = Modifier.semantics { contentDescription = flipDescription }) {
                Text(stringResource(R.string.placing_flip), fontWeight = if (flipped) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

/**
 * Says what the next tap on a tile will do, and anything else that goes with it ([extra]). A tool
 * in hand is put down with its own button in the tool bar, so only moving (which has none) gets
 * a way out here ([onCancel]).
 */
@Composable
private fun ToolBanner(text: String, onCancel: (() -> Unit)? = null, extra: @Composable () -> Unit = {}) {
    Surface(shape = RoundedCornerShape(20.dp), tonalElevation = 3.dp, shadowElevation = 6.dp) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f, fill = false),
            )
            extra()
            if (onCancel != null) TextButton(onClick = onCancel) { Text(stringResource(R.string.placing_cancel)) }
        }
    }
}

/**
 * Where a label about a thing stands (#fb1126 3: a harvest's sum, a building's news): just over
 * it, as tall as its picture was. Null for an effect of no thing, which stays in the middle of
 * the screen.
 */
private fun overSource(effect: GardenEffect, transform: IsometricTransform, atlas: SpriteAtlas): Offset? {
    val thing = effect.source ?: return null
    val footprint = thing.footprint
    val base = transform.worldToScreen(thing.gridX + footprint.width / 2f, thing.gridY + footprint.height / 2f, thing.heightLevel.toFloat())
    val scale = transform.tileWidth / atlas.manifest.tileWidth
    val tall = atlas[TileSetDefinition.assetIdFor(thing)]?.let { it.anchorY * it.drawnHeight(scale) } ?: (transform.tileWidth * 0.5f)
    return base - Offset(0f, tall)
}
