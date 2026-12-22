package com.studioguu.miniaturegarden.ui

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studioguu.miniaturegarden.BuildConfig
import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.data.ads.AdAvailability
import com.studioguu.miniaturegarden.data.ads.AdSlot
import com.studioguu.miniaturegarden.data.ads.RewardedAdManager
import com.studioguu.miniaturegarden.data.ads.RewardedAdResult
import com.studioguu.miniaturegarden.data.asset.AssetRepository
import com.studioguu.miniaturegarden.data.asset.SpriteAtlas
import com.studioguu.miniaturegarden.data.asset.TerrainTextures
import com.studioguu.miniaturegarden.data.audio.AudioManager
import com.studioguu.miniaturegarden.data.audio.BgmTrack
import com.studioguu.miniaturegarden.data.audio.SoundEffect
import com.studioguu.miniaturegarden.data.review.StoreReviewManager
import com.studioguu.miniaturegarden.domain.model.CollectionEntry
import com.studioguu.miniaturegarden.domain.model.CollectionProgress
import com.studioguu.miniaturegarden.domain.model.CollectionTrigger
import com.studioguu.miniaturegarden.domain.model.Creature
import com.studioguu.miniaturegarden.domain.model.CreatureVisit
import com.studioguu.miniaturegarden.domain.model.CreatureCall
import com.studioguu.miniaturegarden.domain.model.CreatureCalls
import com.studioguu.miniaturegarden.domain.model.CreatureVisits
import com.studioguu.miniaturegarden.domain.model.Footprint
import com.studioguu.miniaturegarden.domain.model.BridgeFit
import com.studioguu.miniaturegarden.domain.model.GardenGrid
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.model.GardenTip
import com.studioguu.miniaturegarden.domain.model.StoreReviewRule
import com.studioguu.miniaturegarden.domain.model.TutorialTool
import com.studioguu.miniaturegarden.domain.model.GardenMap
import com.studioguu.miniaturegarden.domain.model.GardenProgress
import com.studioguu.miniaturegarden.domain.model.GridCell
import com.studioguu.miniaturegarden.domain.model.GridObject
import com.studioguu.miniaturegarden.domain.model.InventoryOrder
import com.studioguu.miniaturegarden.domain.model.Soil
import com.studioguu.miniaturegarden.domain.model.InventorySlot
import com.studioguu.miniaturegarden.domain.model.Letter
import com.studioguu.miniaturegarden.domain.model.InventorySort
import com.studioguu.miniaturegarden.domain.model.LevelTable
import com.studioguu.miniaturegarden.domain.model.LevelUpNotice
import com.studioguu.miniaturegarden.domain.model.NatureNotes
import com.studioguu.miniaturegarden.domain.model.PaintColour
import com.studioguu.miniaturegarden.domain.model.PaintPart
import com.studioguu.miniaturegarden.domain.model.PlantSpecies
import com.studioguu.miniaturegarden.domain.model.PlantStatus
import com.studioguu.miniaturegarden.domain.model.RewardType
import com.studioguu.miniaturegarden.domain.model.Season
import com.studioguu.miniaturegarden.domain.model.TutorialGuide
import com.studioguu.miniaturegarden.domain.model.TutorialStep
import com.studioguu.miniaturegarden.domain.model.UserProfile
import com.studioguu.miniaturegarden.domain.model.VisitRule
import com.studioguu.miniaturegarden.domain.model.GameDay
import com.studioguu.miniaturegarden.ui.gift.DailyGiftView
import com.studioguu.miniaturegarden.domain.usecase.DailyGiftClaim
import com.studioguu.miniaturegarden.domain.usecase.ClaimDailyGiftUseCase
import com.studioguu.miniaturegarden.domain.repository.DailyGiftRepository
import com.studioguu.miniaturegarden.domain.model.DailyGiftTable
import com.studioguu.miniaturegarden.domain.model.DailyGiftCard
import com.studioguu.miniaturegarden.domain.model.SeasonClock
import com.studioguu.miniaturegarden.domain.model.SeasonPhase
import com.studioguu.miniaturegarden.domain.model.NotificationAccess
import com.studioguu.miniaturegarden.domain.model.TimeOfDay
import com.studioguu.miniaturegarden.domain.model.WeatherDiary
import com.studioguu.miniaturegarden.domain.model.WeatherForecast
import com.studioguu.miniaturegarden.domain.model.WeatherOutlook
import com.studioguu.miniaturegarden.domain.model.WeatherType
import com.studioguu.miniaturegarden.domain.model.WorkKind
import com.studioguu.miniaturegarden.domain.repository.GardenRepository
import com.studioguu.miniaturegarden.domain.repository.PracticeMode
import com.studioguu.miniaturegarden.domain.repository.RewardLimitRepository
import com.studioguu.miniaturegarden.domain.repository.SettingsRepository
import com.studioguu.miniaturegarden.domain.usecase.ActionResult
import com.studioguu.miniaturegarden.domain.usecase.bridgeRefusal
import com.studioguu.miniaturegarden.domain.usecase.GardenLayout
import com.studioguu.miniaturegarden.domain.usecase.LayoutAction
import com.studioguu.miniaturegarden.domain.usecase.LayoutCheck
import com.studioguu.miniaturegarden.domain.usecase.AdvanceSeasonUseCase
import com.studioguu.miniaturegarden.domain.usecase.KeepWeatherUseCase
import com.studioguu.miniaturegarden.domain.repository.GameClock
import com.studioguu.miniaturegarden.domain.usecase.PostLettersUseCase
import com.studioguu.miniaturegarden.domain.usecase.ReadLettersUseCase
import com.studioguu.miniaturegarden.domain.usecase.CareForPlantUseCase
import com.studioguu.miniaturegarden.domain.usecase.CompleteWorkUseCase
import com.studioguu.miniaturegarden.domain.usecase.NoteResult
import com.studioguu.miniaturegarden.domain.usecase.RecordNatureNoteUseCase
import com.studioguu.miniaturegarden.domain.usecase.ScheduleGardenNotificationsUseCase
import com.studioguu.miniaturegarden.domain.usecase.FlipObjectUseCase
import com.studioguu.miniaturegarden.domain.usecase.TurnGreenhouseDoorUseCase
import com.studioguu.miniaturegarden.domain.usecase.PaintBuildingUseCase
import com.studioguu.miniaturegarden.domain.usecase.FollowTutorialUseCase
import com.studioguu.miniaturegarden.domain.usecase.GrantRewardUseCase
import com.studioguu.miniaturegarden.domain.usecase.HarvestPlantUseCase
import com.studioguu.miniaturegarden.domain.usecase.HoeUseCase
import com.studioguu.miniaturegarden.domain.usecase.RetiredCropsUseCase
import com.studioguu.miniaturegarden.domain.usecase.ToggleSprinklerUseCase
import com.studioguu.miniaturegarden.domain.usecase.MoveObjectUseCase
import com.studioguu.miniaturegarden.domain.usecase.LeavePracticeUseCase
import com.studioguu.miniaturegarden.domain.usecase.SetDownForCalledCreaturesUseCase
import com.studioguu.miniaturegarden.domain.usecase.OpenGiftUseCase
import com.studioguu.miniaturegarden.domain.usecase.RewardResult
import com.studioguu.miniaturegarden.domain.usecase.PlaceItemUseCase
import com.studioguu.miniaturegarden.domain.usecase.RemoveObjectUseCase
import com.studioguu.miniaturegarden.domain.usecase.SkipTimeUseCase
import com.studioguu.miniaturegarden.domain.usecase.StartRemovalUseCase
import com.studioguu.miniaturegarden.domain.usecase.StoreObjectUseCase
import com.studioguu.miniaturegarden.domain.usecase.SyncGardenUseCase
import com.studioguu.miniaturegarden.domain.usecase.UnveilBuildingUseCase
import com.studioguu.miniaturegarden.ui.components.everyMinute
import com.studioguu.miniaturegarden.ui.components.todayEpochDay
import com.studioguu.miniaturegarden.ui.debug.ShowcaseControls
import com.studioguu.miniaturegarden.ui.effects.GardenEffect
import com.studioguu.miniaturegarden.ui.effects.plusEffect
import com.studioguu.miniaturegarden.ui.debug.adsOr
import com.studioguu.miniaturegarden.ui.hud.RainCloudState
import com.studioguu.miniaturegarden.ui.render.EdgeSnow
import com.studioguu.miniaturegarden.ui.render.TileCoord
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import java.time.LocalTime
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@HiltViewModel
class GardenViewModel @Inject constructor(
    private val gardenRepository: GardenRepository,
    private val assetRepository: AssetRepository,
    private val syncGarden: SyncGardenUseCase,
    private val careForPlant: CareForPlantUseCase,
    private val placeItem: PlaceItemUseCase,
    private val harvestPlant: HarvestPlantUseCase,
    private val startRemoval: StartRemovalUseCase,
    private val removeObject: RemoveObjectUseCase,
    private val completeWork: CompleteWorkUseCase,
    private val moveObject: MoveObjectUseCase,
    private val flipObject: FlipObjectUseCase,
    private val turnDoor: TurnGreenhouseDoorUseCase,
    private val paintBuilding: PaintBuildingUseCase,
    private val unveilBuilding: UnveilBuildingUseCase,
    private val skipTime: SkipTimeUseCase,
    private val hoe: HoeUseCase,
    private val retiredCrops: RetiredCropsUseCase,
    private val toggleSprinkler: ToggleSprinklerUseCase,
    private val openGiftBox: OpenGiftUseCase,
    private val followTutorial: FollowTutorialUseCase,
    private val leaveTutorial: LeavePracticeUseCase,
    private val setDownForCalledCreatures: SetDownForCalledCreaturesUseCase,
    private val practice: PracticeMode,
    private val storeReview: StoreReviewManager,
    private val audio: AudioManager,
    private val scheduleNotifications: ScheduleGardenNotificationsUseCase,
    private val recordNatureNote: RecordNatureNoteUseCase,
    private val advanceSeason: AdvanceSeasonUseCase,
    private val keepWeather: KeepWeatherUseCase,
    private val clock: GameClock,
    private val postLetters: PostLettersUseCase,
    private val readLetters: ReadLettersUseCase,
    private val settingsRepository: SettingsRepository,
    private val grantReward: GrantRewardUseCase,
    private val rewardedAds: RewardedAdManager,
    rewardLimits: RewardLimitRepository,
    private val dailyGifts: DailyGiftRepository,
    private val claimDailyGift: ClaimDailyGiftUseCase,
) : ViewModel() {

    /** What stands in the garden as stored; null until it has been read. */
    private val storedObjects: StateFlow<List<GridObject>?> = gardenRepository.observeGridObjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val gridObjects: StateFlow<List<GridObject>> = storedObjects.map { it.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val profile: StateFlow<UserProfile?> = gardenRepository.observeUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val progress = gardenRepository.observeProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** The garden's terrain: lawn, as large as the garden has grown. */
    val gardenMap: StateFlow<GardenMap> = progress.map { it?.gardenSize ?: GridObject.GRID_SIZE }
        .distinctUntilChanged()
        .map { GardenMap.allGrass(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GardenMap.DEFAULT)

    /**
     * The player's first steps; [TutorialStep.DONE] in free play. Null until the garden has been
     * read, so that nothing is shown (or hidden) by a guess in the meantime.
     */
    val tutorialStep: StateFlow<TutorialStep?> = progress.map { it?.tutorialStep }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** The garden's season, or the showcase's ([ShowcaseControls], debug builds only). */
    val season: StateFlow<Season> = combine(progress, ShowcaseControls.showcase) { saved, showcase ->
        showcase?.season ?: saved?.season ?: Season.SPRING
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Season.SPRING)

    /** Ticks at the turn of every minute: for what changes with the time of day, or the day. */
    private val minutes: Flow<Unit> = everyMinute()

    /** What came of the last "receive", and the card as it was then; null once its window is closed. */
    private val dailyGiftResult = MutableStateFlow<Pair<DailyGiftClaim, List<String>>?>(null)

    /** While a claim is being saved the window keeps still: the card changes before the claim is back. */
    private var claimingDailyGift = false

    /**
     * The day's gift as its window shows it, and whether the button carries its mark: looked at
     * every minute, so that it comes back at 5 in the morning with the app left open. Null until read.
     */
    val dailyGift: StateFlow<DailyGiftView?> = combine(dailyGifts.card, profile, dailyGiftResult, minutes) { card, profile, result, _ ->
        if (claimingDailyGift) return@combine null
        val today = GameDay.of(clock.now())
        val received = result?.first as? DailyGiftClaim.Received
        val stamps = if (received != null) result.second else card.stampsOn(today)
        DailyGiftView(
            stamps = stamps,
            claimable = received == null && card.claimable(today),
            coins = DailyGiftTable.coins(stamps.size + 1, profile?.playerLevel ?: 1),
            received = received,
            bagFull = result?.first == DailyGiftClaim.BagFull,
        )
    }.filterNotNull().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** "Receive": saved at once, and the window then shows it coming. */
    fun receiveDailyGift() {
        if (claimingDailyGift) return
        claimingDailyGift = true
        viewModelScope.launch {
            try {
                initJob.join()
                val claim = actionMutex.withLock { claimDailyGift(GameDay.of(clock.now())) }
                val stamps = dailyGifts.card.first().stamps
                claimingDailyGift = false
                dailyGiftResult.value = claim to stamps
                if (claim == DailyGiftClaim.BagFull) audio.play(SoundEffect.ERROR)
            } finally {
                claimingDailyGift = false
            }
        }
    }

    fun closeDailyGift() {
        dailyGiftResult.value = null
    }

    fun dailyGiftStampLanded() = audio.play(SoundEffect.TAP)

    fun dailyGiftCoins() = audio.play(SoundEffect.COIN)

    /** A last day later than today (a clock put forward and back) is put right. */
    private fun watchDailyGiftDay() {
        viewModelScope.launch {
            minutes.collect { dailyGifts.update { it.settled(GameDay.of(clock.now())) } }
        }
    }

    /** Debug menu: today's gift can be had again. */
    fun debugNextGiftDay() {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            val today = GameDay.of(clock.now())
            // A full card gives way to a new one by itself.
            dailyGifts.update { it.copy(lastDay = today - 1) }
        }
    }

    /** Debug menu: six stamps on the card and today's gift to be had: the seventh day. */
    fun debugSixStamps() {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            initJob.join()
            val season = gardenRepository.getProgress()?.season ?: Season.SPRING
            val stamps = ArrayList<String>()
            repeat(DailyGiftTable.CARD_SIZE - 1) { stamps += DailyGiftTable.drawStamp(season, stamps, Random.Default) }
            dailyGifts.update { DailyGiftCard(GameDay.of(clock.now()) - 1, stamps) }
        }
    }

    /** Which third of its season the garden is in ([SeasonPhase]), on the game's clock. */
    val seasonPhase: StateFlow<SeasonPhase> = combine(progress, minutes) { saved, _ ->
        saved?.seasonStartedAt?.takeIf { it > 0L }?.let { SeasonClock.phaseAt(it, clock.now()) } ?: SeasonPhase.EARLY
    }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SeasonPhase.EARLY)

    /** The debug menu's time of day, shown in place of the clock's; null for the clock's own. */
    private val _debugTimeOfDay = MutableStateFlow<TimeOfDay?>(null)
    val debugTimeOfDay: StateFlow<TimeOfDay?> = _debugTimeOfDay.asStateFlow()

    /**
     * The hour the garden is lit for (local time, 0 until 24, minutes as a fraction): the
     * device's own clock, wherever the player is, the morning through the first play
     * ([TutorialStep.shownTimeOfDay]), or an hour well inside the debug menu's time of day.
     */
    val clockHour: StateFlow<Float> = combine(minutes, _debugTimeOfDay, season, ShowcaseControls.showcase, tutorialStep) { _, debug, season, showcase, step ->
        (showcase?.timeOfDay ?: debug ?: step?.shownTimeOfDay)?.typicalHour(season) ?: showcase?.clockHour ?: localHour()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localHour())

    /** Morning, day, evening or night, for how the garden looks and who visits it; nothing else goes by it. */
    val timeOfDay: StateFlow<TimeOfDay> = combine(clockHour, season) { hour, season -> TimeOfDay.at(hour, season) }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TimeOfDay.at(localHour(), Season.SPRING))

    /**
     * Strikes the hoe has given each cell that has not changed to the next ground yet
     * ([Soil.HOE_STRIKES]). Kept while the app is open only: a cell left half done stays half done
     * while the player is at something else, and starts over after a restart.
     */
    private val hoeStrikes = MutableStateFlow<Map<GridCell, Int>>(emptyMap())

    /**
     * The cells the hoe has struck once: the garden draws the next ground coming through in
     * patches, over the ground they are still.
     */
    val brokenGround: StateFlow<Set<GridCell>> = hoeStrikes.map { it.keys }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** The post, newest first: every letter that has come, read or not. */
    val letters: StateFlow<List<Letter>> = gardenRepository.observeLetters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** The player has opened one letter's page: that one has been read. */
    fun markLetterRead(letterId: String) {
        viewModelScope.launch { readLetters.markRead(letterId) }
    }

    /** Debug menu: the players' levels, to tune by ear (null in release builds). */
    val audioForDebug: AudioManager? get() = audio.takeIf { BuildConfig.DEBUG }

    /** Debug menu: the rest of this season goes by at once, and the next one comes. */
    fun debugNextSeason() {
        viewModelScope.launch {
            initJob.join()
            val arrived = actionMutex.withLock { advanceSeason.skipSeason(clock.now()) }
            arrived?.let(::announceSeason)
        }
    }

    /** A season has come while the player is here: said in passing; the letter is in the post. */
    private fun announceSeason(season: Season) {
        audio.play(SoundEffect.LEVEL_UP)
        _seasonArrived.trySend(season)
    }

    private val _seasonArrived = Channel<Season>(Channel.BUFFERED)

    /** Seasons that have just come, for the screen to say so. */
    val seasonArrived: Flow<Season> = _seasonArrived.receiveAsFlow()

    /** The cells the current first step points at with a sparkle. */
    val hintCells: StateFlow<Set<GridCell>> = combine(tutorialStep, gridObjects) { step, objects ->
        if (step == null) emptySet() else TutorialGuide.hintCells(step, objects)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** Whether the garden on show is the practice garden of the first steps. */
    val practising: StateFlow<Boolean> = practice.practising

    private val _bringingOn = MutableStateFlow(false)

    /** The first steps' plant is being grown on, before the player's eyes. */
    val bringingOn: StateFlow<Boolean> = _bringingOn.asStateFlow()

    private val _openingGiftId = MutableStateFlow<String?>(null)

    /** Non-null while a gift box's popup is open: the box it is about. */
    val openingGift: StateFlow<GridObject?> = combine(gridObjects, _openingGiftId) { objects, id ->
        objects.firstOrNull { it.instanceId == id && it.isGiftBox }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _weather = MutableStateFlow(WeatherType.SUNNY)
    val weather: StateFlow<WeatherType> = _weather.asStateFlow()

    private var debugWeather: WeatherType? = null

    /** The garden's weather, day by day, as kept ([KeepWeatherUseCase]); brought up to date at every sync. */
    private var diary: WeatherDiary = WeatherDiary.EMPTY

    private val _outlook = MutableStateFlow<WeatherOutlook?>(null)

    /**
     * Today's and tomorrow's weather, as they will really be. Tapping the weather on the status
     * bar shows today's; tomorrow's only while a weathervane stands ([forecastReadable]).
     */
    val outlook: StateFlow<WeatherOutlook?> = _outlook.asStateFlow()

    /** Whether tomorrow's weather can be read: a finished weathervane stands in the garden ([WeatherOutlook.isReadable]). */
    val forecastReadable: StateFlow<Boolean> = gridObjects.map(WeatherOutlook::isReadable)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _clockOffset = MutableStateFlow(0L)

    /**
     * How far the game's clock is ahead of the device's (negative: behind). Zero unless the
     * device's clock has been set: then the time left on a job is still shown in the game's time.
     */
    val clockOffset: StateFlow<Long> = _clockOffset.asStateFlow()

    /**
     * What the cloud at the top shows. Worked out afresh every minute as well, so that a cloud
     * rests for the day only until the day is over, with the app open or not.
     */
    val rainCloud: StateFlow<RainCloudState> = combine(rewardLimits.usage, gridObjects, rewardedAds.availability(AdSlot.RAIN), ShowcaseControls.showcase, minutes) { usage, objects, ads, showcase, _ ->
        showcase?.cloud ?: RainCloudState.of(
            rainsLeft = usage.remaining(RewardType.BLESSED_RAIN, todayEpochDay()),
            growing = objects.any(::rainHelps),
            thirsty = objects.any { it.isPlant && it.status == PlantStatus.THIRSTY },
            ads = showcase.adsOr(ads),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RainCloudState.NOTHING_GROWING)

    /** What to say instead of offering a rain while the next ad is still on its way; null if it is here. */
    fun adStillComing(): Int? =
        R.string.msg_reward_loading.takeIf { ShowcaseControls.showcase.value.adsOr(rewardedAds.availability(AdSlot.RAIN).value) == AdAvailability.LOADING }

    /** Whether a blessed rain would do anything for [plant]. */
    private fun rainHelps(plant: GridObject): Boolean =
        plant.isPlant && plant.status != PlantStatus.WITHERED && (plant.growthProgress < 1f || plant.moistureLevel < 1f)

    /**
     * What the book's badge counts: pages of the encyclopedia waiting for the player to fill them
     * in, and creatures newly met whose page in the nature notes has not been looked at yet.
     */
    val collectionReady: StateFlow<Int> = combine(gardenRepository.observeCollection(), gardenRepository.observeNatureNotes()) { pages, notes ->
        CollectionProgress(pages).ready + NatureNotes(notes).unopened
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _blessedRainFalling = MutableStateFlow(false)

    /** True for a few seconds after a blessed rain was granted, while its shower is shown. */
    val blessedRainFalling: StateFlow<Boolean> = _blessedRainFalling.asStateFlow()

    private val _rainGlints = MutableStateFlow(0)

    /** How many showers have ended: each sets the crops glinting. */
    val rainGlints: StateFlow<Int> = _rainGlints.asStateFlow()

    /**
     * Shows the ad and, only if it is watched to the end, lets the blessed rain fall. The plants
     * are sped up as soon as the reward is earned; the shower and the message wait until the ad
     * has closed, so the player sees them.
     */
    fun claimBlessedRain(activity: Activity) {
        var grant: Deferred<RewardResult>? = null
        // The showcase's clip of the rain (debug builds only) has no ad in it, nor the day's limit.
        val skipAd = ShowcaseControls.showcase.value?.skipAd == true
        val show: (Activity, () -> Unit, (RewardedAdResult) -> Unit) -> Unit = if (skipAd) {
            { _, earned, closed -> earned(); closed(RewardedAdResult.EARNED) }
        } else {
            { a, earned, closed -> rewardedAds.show(AdSlot.RAIN, a, onEarned = earned, onClosed = closed) }
        }
        show(
            activity,
            {
                grant = viewModelScope.async {
                    initJob.join()
                    actionMutex.withLock {
                        val now = clock.now()
                        // Not against the day's limit until the first steps are over.
                        val freePlay = (gardenRepository.getProgress()?.tutorialStep ?: TutorialStep.DONE) == TutorialStep.DONE
                        grantReward.blessedRain(now, currentWeather(now), todayEpochDay(), counted = freePlay && !skipAd)
                    }
                }
            },
            { result ->
                when (result) {
                    RewardedAdResult.EARNED -> viewModelScope.launch {
                        if (grant?.await() != RewardResult.GRANTED) {
                            _messages.send(R.string.msg_reward_limit)
                            return@launch
                        }
                        audio.play(SoundEffect.WATER)
                        _messages.send(R.string.msg_blessed_rain_done)
                        _blessedRainFalling.value = true
                        delay(BLESSED_RAIN_SHOWER_MILLIS)
                        _blessedRainFalling.value = false
                        _rainGlints.value++
                    }
                    RewardedAdResult.CANCELLED -> _messages.trySend(R.string.msg_reward_cancelled)
                    RewardedAdResult.UNAVAILABLE -> _messages.trySend(R.string.msg_reward_unavailable)
                }
            },
        )
    }

    fun showMessage(message: Int) {
        _messages.trySend(message)
    }

    private val _editMode = MutableStateFlow(false)

    private val _selectedTile = MutableStateFlow<TileCoord?>(null)
    val selectedTile: StateFlow<TileCoord?> = _selectedTile.asStateFlow()

    /** The object standing on the selected tile, if any. */
    val selectedObject: StateFlow<GridObject?> = combine(gridObjects, _selectedTile, _editMode) { objects, tile, _ ->
        objects.objectAt(tile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /**
     * The player's slots in order, limited to the capacity they have unlocked. Kept up to date
     * all along, so that the bag opens with its contents already there.
     */
    val inventorySlots: StateFlow<List<InventorySlot>> =
        combine(gardenRepository.observeInventory(), gardenRepository.observeUserProfile()) { slots, profile ->
            if (profile == null) slots else slots.filter { it.slotIndex < profile.inventoryCapacity }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** How the bag is sorted; kept in the settings, so it stays as the player left it. */
    val inventorySort: StateFlow<InventorySort> = settingsRepository.settings.map { it.inventorySort }
        .stateIn(viewModelScope, SharingStarted.Eagerly, InventorySort.DEFAULT)

    /** Whether a harvest closes the tile's action window (FB1125; off: it stays and shows the tile's new state). */
    private val closePanelOnHarvest: StateFlow<Boolean> = settingsRepository.settings.map { it.closePanelOnHarvest }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setInventorySort(sort: InventorySort) {
        if (sort == inventorySort.value) return
        viewModelScope.launch { settingsRepository.update { it.copy(inventorySort = sort) } }
    }

    private val _placingSlotIndex = MutableStateFlow<Int?>(null)

    private val _placingFlipped = MutableStateFlow(false)
    private val _bridgeCells = MutableStateFlow<Set<GridCell>>(emptySet())
    private var bridgeShownFor: TileCoord? = null

    /** The cells a bridge in hand would take at the last tap, shown before it goes down. */
    val bridgeCells: StateFlow<Set<GridCell>> = _bridgeCells.asStateFlow()


    /** Which way a building being placed will face; switched on the placing banner. */
    val placingFlipped: StateFlow<Boolean> = _placingFlipped.asStateFlow()

    /** Turns the building in hand to face the other way before it is put down. */
    fun togglePlacingFlip() {
        _placingFlipped.value = !_placingFlipped.value
    }

    /** Non-null while in placement mode: the inventory slot whose item the next tile tap places. */
    val placingSlot: StateFlow<InventorySlot?> =
        combine(gardenRepository.observeInventory(), _placingSlotIndex) { slots, index ->
            slots.firstOrNull { it.slotIndex == index && !it.isEmpty }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)


    /**
     * True in edit mode: the grid shows, and the garden is rearranged: things are moved, put back
     * or cleared away. Nothing is grown, tended or newly put down there (#50): the hoe, watering,
     * feeding, harvesting and the bag are put away. See [GardenLayout].
     */
    val editMode: StateFlow<Boolean> = _editMode.asStateFlow()

    /**
     * Turns edit mode on or off. Going in puts down the hoe and whatever was in hand from the bag
     * (those are the everyday garden's); coming out puts down what was on the move. The selection
     * stays as it is.
     */
    fun toggleEditMode() {
        val on = !_editMode.value
        _editMode.value = on
        if (on) {
            _hoeActive.value = false
            _placingSlotIndex.value = null
        } else {
            _movingId.value = null
        }
    }

    /** Says that edit mode keeps to rearranging, and whether it is on (so the caller stops). */
    private fun lockedByEditMode(): Boolean {
        if (_editMode.value) _messages.trySend(R.string.msg_edit_mode_tools)
        return _editMode.value
    }

    /** Tells the player why [check] stopped them, and whether it did. */
    private fun refused(check: LayoutCheck): Boolean {
        when (check) {
            LayoutCheck.OK -> return false
            LayoutCheck.NEEDS_EDIT_MODE -> _messages.trySend(R.string.msg_needs_edit_mode)
            LayoutCheck.IN_THE_GROUND, LayoutCheck.FIXED -> _messages.trySend(R.string.msg_not_movable)
        }
        return true
    }

    private val _hoeActive = MutableStateFlow(false)

    /** True while the hoe is the tool in hand: a tap on a tile then tills it. */
    val hoeActive: StateFlow<Boolean> = _hoeActive.asStateFlow()

    private val _movingId = MutableStateFlow<String?>(null)

    /** Non-null in move mode: the object that the next tap on a tile moves there. */
    val movingObject: StateFlow<GridObject?> = combine(gridObjects, _movingId) { objects, id ->
        objects.firstOrNull { it.instanceId == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** While a crop is being replanted, the cells it could not go to: the garden darkens them. */
    val closedCells: StateFlow<Set<GridCell>> = combine(movingObject, gridObjects, gardenMap, season) { moving, objects, map, season ->
        if (moving?.isPlant != true) {
            emptySet()
        } else {
            val open = MoveObjectUseCase.cellsFor(moving, objects, map, season)
            (0 until map.size).flatMap { y -> (0 until map.size).map { x -> GridCell(x, y) } }.filterTo(HashSet()) { it !in open }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** Empty until the atlas has loaded, and for good when no artwork is bundled. */
    private val _atlas = MutableStateFlow(SpriteAtlas.EMPTY)
    val atlas: StateFlow<SpriteAtlas> = _atlas.asStateFlow()

    private val _terrain = MutableStateFlow(TerrainTextures.EMPTY)
    val terrain: StateFlow<TerrainTextures> = _terrain.asStateFlow()

    private val _artLoaded = MutableStateFlow(false)

    /**
     * Whether everything the garden is drawn from has been read: what stands in it, its size and
     * season, and its artwork. Until then the screen shows the sky alone, never the default 9 x 9
     * lawn or the stand-in shapes for a moment before the saved garden replaces them.
     */
    val gardenReady: StateFlow<Boolean> = combine(storedObjects, progress, gardenMap, _artLoaded) { objects, saved, map, art ->
        isGardenReady(objects, saved, map, art)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _messages = Channel<Int>(Channel.BUFFERED)

    /** String resource ids of one-off messages (failed actions) to show the player. */
    val messages: Flow<Int> = _messages.receiveAsFlow()

    private val _effects = MutableStateFlow<List<GardenEffect>>(emptyList())

    /** Floating feedback currently playing (rewards, level-ups). */
    val effects: StateFlow<List<GardenEffect>> = _effects.asStateFlow()
    private var nextEffectId = 0L

    // Sync and player actions all read-modify-write the same rows; run them one at a time.
    private val actionMutex = Mutex()
    private val _initialized = MutableStateFlow(false)
    private val initialized: StateFlow<Boolean> = _initialized.asStateFlow()
    private val initJob = viewModelScope.launch {
        gardenRepository.ensureInitialized()
        diary = keepWeather(clock.now())
        // Crops taken out of the game leave the garden, their seeds paid back (#68).
        retiredCrops()
        hoe.tillUnderExistingPlants(clock.now())
        settingsRepository.update { it.onDay(GameDay.of(clock.now())) }
        // A garden that has not been through the first steps yet does them in a practice garden.
        if (gardenRepository.getProgress()?.tutorialStep?.isGuiding == true) practice.enter() else followTutorial()
        _initialized.value = true
    }

    init {
        viewModelScope.launch {
            coroutineScope {
                launch { _atlas.value = assetRepository.loadAtlas() }
                launch { _terrain.value = assetRepository.loadTerrainTextures() }
            }
            _artLoaded.value = true
        }
        audio.preload()
        watchForLevelUps()
        watchCollection()
        watchWork()
        watchVisitors()
        watchSeasonForMusic()
        watchFirstPlayWeather()
        watchDailyGiftDay()
        watchShowcaseWeather()
    }

    /** The showcase's weather (debug builds only) is shown as soon as it is set, and the day's once it is cleared. */
    private fun watchShowcaseWeather() {
        viewModelScope.launch {
            ShowcaseControls.showcase.map { it?.weather }.distinctUntilChanged().collect { currentWeather(clock.now()) }
        }
    }

    /** The garden's season as last read, for its music; null until the garden has been read. */
    private var musicSeason: Season? = null

    /** Whether the garden is on screen, so its music should be heard. */
    private var inForeground = false

    /**
     * Each season has its own tune. When the season turns while the player is here, the music
     * crossfades to the new one ([AudioManager.playBgm]); while away, the right tune is waiting
     * for [onForeground].
     */
    private fun watchSeasonForMusic() {
        viewModelScope.launch {
            gardenRepository.observeProgress().map { it?.season }.filterNotNull().distinctUntilChanged().collect { season ->
                musicSeason = season
                if (inForeground) audio.playBgm(BgmTrack.forSeason(season))
            }
        }
    }

    private val _levelUp = MutableStateFlow<LevelUpNotice?>(null)

    /** A level-up waiting on its board until the player taps OK; null when there is none. */
    val levelUp: StateFlow<LevelUpNotice?> = _levelUp.asStateFlow()

    private val _creatureCall = MutableStateFlow(CreatureCall())

    /** The debug menu's creatures, called to the garden whatever the table says. */
    val creatureCall: StateFlow<CreatureCall> = _creatureCall.asStateFlow()

    /**
     * Debug menu: asks for the store's review sheet now, past every rule and without noting it
     * as asked. Play shows a sheet only to an app installed from it, so on a debug build the
     * message says no more than whether a flow came back.
     */
    fun debugAskForReview(activity: Activity) {
        if (!BuildConfig.DEBUG) return
        storeReview.ask(activity) { got ->
            _messages.trySend(if (got) R.string.debug_review_requested else R.string.debug_review_failed)
        }
    }

    /** Debug menu: calls these creatures, setting down what the garden lacks for them. */
    fun debugCallCreatures(call: CreatureCall) {
        if (!BuildConfig.DEBUG) return
        _creatureCall.value = call.copy(since = System.currentTimeMillis())
        if (!call.calling) return
        viewModelScope.launch {
            initJob.join()
            actionMutex.withLock { setDownForCalledCreatures(call.creatures, clock.now()) }
        }
    }

    private val _visitors = MutableStateFlow<List<CreatureVisit>>(emptyList())

    /** Creatures staying in the garden this period, see [CreatureVisits]. */
    val visitors: StateFlow<List<CreatureVisit>> = _visitors.asStateFlow()

    /** Visits already written into the nature notes, as (period, rule): each is written once. */
    private val notedVisits = HashSet<Pair<Long, VisitRule>>()

    /** Creatures not met yet that have been announced since the app was opened: each is once. */
    private val announced = HashSet<Creature>()

    private val unmetVisitor = MutableStateFlow(false)

    /**
     * Works out who is visiting, at the start of every period and whenever the garden, its size
     * or the weather changes, and says so when a creature not met yet comes into view. It goes
     * into the nature notes when the player taps it ([onVisitorTapped]).
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun watchVisitors() {
        val periods = flow {
            while (true) {
                val now = System.currentTimeMillis()
                val period = CreatureVisits.periodOf(now)
                emit(period)
                delay(CreatureVisits.periodStart(period + 1) - now + 1)
            }
        }
        viewModelScope.launch {
            initJob.join()
            // Called creatures come round by the round, and only while they are called.
            val calls = _creatureCall.flatMapLatest { call ->
                flow {
                    while (call.calling) {
                        val now = System.currentTimeMillis()
                        val round = CreatureCalls.roundOf(now, call.since)
                        emit(call to round)
                        delay(CreatureCalls.roundStart(round + 1, call.since) - now + 1)
                    }
                    emit(call to 0L)
                }
            }
            combine(gridObjects, _weather, gardenMap, combine(season, timeOfDay, seasonPhase, ::Triple), combine(periods, ShowcaseControls.showcase, calls, ::Triple)) {
                    objects, weather, map, (season, time, phase), (period, showcase, call) ->
                Triple(Visiting(objects, weather, map, season, time, phase, period), showcase, call.first)
            }
                .collectLatest { (visiting, showcase, call) ->
                    val now = System.currentTimeMillis()
                    val leftAt = settingsRepository.settings.first().visitorsLeftAt
                    // Some come in greater numbers to a player further on (CreatureCrowds).
                    val level = gardenRepository.getUserProfile()?.playerLevel ?: 1
                    val visits = if (call.calling) {
                        CreatureCalls.visitsAt(now, call.creatures, visiting.objects, visiting.map, call.since, level, call.whiteRabbit)
                    } else {
                        CreatureVisits.visitorsAt(now, visiting.objects, visiting.weather, visiting.map, visiting.season, visiting.timeOfDay, visiting.phase, leftAt, level)
                    }
                        .filter { it.leavesAt > now }
                        .let { if (call.calling) it else showcase?.visitors(it, visiting.objects) ?: it }
                    _visitors.value = visits
                    coroutineScope {
                        for (visit in visits) {
                            launch {
                                delay((visit.arrivesAt - now).coerceAtLeast(0L))
                                // A called creature leaves the natural ones' comings and goings as they were.
                                if (!call.calling && visit.companion == 0) settingsRepository.update { it.copy(visitorsLeftAt = it.visitorsLeftAt + (visit.creature to visit.leavesAt)) }
                                announceVisit(visit)
                            }
                        }
                    }
                }
        }
    }

    private class Visiting(
        val objects: List<GridObject>,
        val weather: WeatherType,
        val map: GardenMap,
        val season: Season,
        val timeOfDay: TimeOfDay,
        val phase: SeasonPhase,
        val period: Long,
    )

    private suspend fun announceVisit(visit: CreatureVisit) {
        if (NatureNotes(gardenRepository.getNatureNotes()).hasMet(visit.creature)) return
        if (announced.add(visit.creature)) _messages.trySend(creatureMetMessage(visit.creature))
        unmetVisitor.value = true
        try {
            delay((visit.leavesAt - System.currentTimeMillis()).coerceAtLeast(0L))
        } finally {
            // Also when the garden changes: the visit is then worked out again.
            unmetVisitor.value = false
        }
    }

    /** The nature notes as they stand, for what a tap on a visitor means. */
    private val natureNotes: StateFlow<NatureNotes> = gardenRepository.observeNatureNotes().map(::NatureNotes)
        .stateIn(viewModelScope, SharingStarted.Eagerly, NatureNotes(emptyList()))

    /**
     * The player tapped near a visitor: that is when it goes into the nature notes.
     *
     * @return whether the tap went to the visitor. Only one with something new for the notes takes
     *   it: a creature stays a good while on a crop or a bench, and with every tap going to it
     *   (and nothing to show for it) the cells round it could not be selected (device feedback).
     */
    fun onVisitorTapped(visit: CreatureVisit): Boolean {
        val news = natureNotes.value.isNews(visit.rule, visit.variant)
        if (!notedVisits.add(CreatureVisits.periodOf(visit.arrivesAt) to visit.rule)) return false
        viewModelScope.launch {
            when (actionMutex.withLock { recordNatureNote(visit.rule, clock.now(), visit.variant) }) {
                NoteResult.NEW_CREATURE -> {
                    audio.play(SoundEffect.LEVEL_UP)
                    unmetVisitor.value = false
                    _messages.trySend(R.string.msg_nature_note_added)
                    happyMoment()
                }
                NoteResult.NEW_COMBINATION, NoteResult.NEW_LOOK -> _messages.trySend(R.string.msg_nature_note_added)
                NoteResult.SEEN_BEFORE -> Unit
            }
        }
        return news
    }

    /** The tip the garden calls for now; null when there is none, or it is not the time. */
    val gardenTip: StateFlow<GardenTip?> = combine(settingsRepository.settings, gridObjects, tutorialStep, collectionReady, unmetVisitor) {
            settings, objects, step, pages, visitor ->
        if (step == TutorialStep.DONE) GardenTip.due(settings.seenTips, objects, pages, visitor) else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun tipSeen(tip: GardenTip) {
        viewModelScope.launch { settingsRepository.update { it.copy(seenTips = it.seenTips + tip.name) } }
    }

    private val reviewMoment = MutableStateFlow(false)

    /** A happy moment has just passed and the store's review sheet may be asked for. */
    val reviewDue: StateFlow<Boolean> = combine(reviewMoment, gridObjects) { moment, objects ->
        moment && !StoreReviewRule.cropsInTrouble(objects)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** Something good has just happened: a building done, a new creature, a first harvest. */
    private fun happyMoment() {
        viewModelScope.launch {
            val level = profile.value?.playerLevel ?: return@launch
            val step = tutorialStep.value ?: return@launch
            if (!StoreReviewRule.canAsk(settingsRepository.settings.first(), level, step, clock.now())) return@launch
            reviewMoment.value = true
            // Only just after it: later on it would be out of the blue.
            delay(REVIEW_MOMENT_MILLIS)
            reviewMoment.value = false
        }
    }

    /** The screen has made sure this is a good time. Once asked, not again for a good while. */
    fun askForReview(activity: Activity) {
        reviewMoment.value = false
        viewModelScope.launch { settingsRepository.update { it.copy(reviewAskedAt = clock.now()) } }
        storeReview.ask(activity)
    }

    /**
     * The garden came to the foreground: start (or continue) the music of its season. Until the
     * garden has been read, whatever was playing (the title's tune) carries on, and gives way
     * to the season's as soon as it is known, rather than a guess starting first.
     */
    fun onForeground() {
        inForeground = true
        musicSeason?.let { audio.playBgm(BgmTrack.forSeason(it)) }
        audio.resumeBgm()
        // The player is here and sees the garden: nothing needs telling while they are.
        scheduleNotifications.cancel()
    }

    /**
     * The garden is leaving the foreground, and the process may be killed at any point after
     * this. Every action is already stored as it happens; this brings the plants and the
     * profile's clocks up to this very moment as well, so time away is measured from here.
     */
    fun onBackground() {
        inForeground = false
        audio.pauseBgm()
        sync()
        // What the garden will have to tell them while they are away. Worked out from what is
        // stored, which the sync above is bringing up to now; the plan runs the plants forward
        // from there either way.
        viewModelScope.launch {
            initJob.join()
            // Nothing in a practice garden is worth a notification.
            if (practice.practising.value) return@launch
            val weather: WeatherForecast = gardenForecast()
            withContext(Dispatchers.Default) { scheduleNotifications(clock.now(), weather) }
        }
    }

    /**
     * True when the one-time question about notifications is due ([NotificationAccess.shouldInvite]).
     */
    val notificationInviteDue: StateFlow<Boolean> = combine(settingsRepository.settings, tutorialStep, initialized) { settings, step, ready ->
        // Only once the garden is known to be past its first steps: a new garden's progress is
        // still missing for a moment while it is being made, and that is not "done".
        ready && NotificationAccess.shouldInvite(step, settings.notificationsEnabled, settings.notificationInviteShown)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /**
     * The player has read the closing board of the first steps, or the introduction of a feature
     * that was just handed over: the next one comes, or the garden is theirs.
     */
    fun acknowledgeTutorial(seen: TutorialStep) {
        // The selection's panel would stand in front of what is being introduced.
        _selectedTile.value = null
        viewModelScope.launch {
            initJob.join()
            val now = actionMutex.withLock { followTutorial.acknowledge(seen) }
            now.introducing?.let { audio.play(SoundEffect.LEVEL_UP) }
        }
    }

    /** The player said yes to the question about notifications. */
    fun acceptNotifications() {
        viewModelScope.launch { settingsRepository.update { it.copy(notificationInviteShown = true) } }
    }

    /** The player said "later": nothing is sent and the question is not put again. */
    fun declineNotifications() {
        viewModelScope.launch { settingsRepository.update { it.copy(notificationInviteShown = true, notificationsEnabled = false) } }
    }

    /** The player has read the welcome of the first steps. */
    fun welcomed() {
        viewModelScope.launch { actionMutex.withLock { followTutorial.welcomed() } }
    }

    /** Brings the first steps' plant on, stage by stage, there and then. */
    fun bringOnPlant() {
        if (_bringingOn.value) return
        _bringingOn.value = true
        viewModelScope.launch {
            for (growth in PRACTICE_GROWTH) {
                actionMutex.withLock { followTutorial.grow(growth) }
                audio.play(if (growth >= 1f) SoundEffect.LEVEL_UP else SoundEffect.PLANT)
                delay(PRACTICE_GROWTH_PAUSE_MILLIS)
            }
            _bringingOn.value = false
        }
    }

    /** Leaves the practice garden, at its end or skipping it; the saved one is there as it was. */
    fun leavePractice() {
        dropEverythingInHand()
        viewModelScope.launch {
            initJob.join()
            actionMutex.withLock {
                leaveTutorial(clock.now(), todayEpochDay())
                // The first free day was just made sunny: read it back before the steps let go of the weather.
                diary = keepWeather(clock.now())
            }
        }
    }

    /** Plays the first steps again, in a new practice garden. */
    fun replayTutorial() {
        dropEverythingInHand()
        viewModelScope.launch {
            initJob.join()
            actionMutex.withLock { practice.enter() }
        }
    }

    private fun dropEverythingInHand() {
        _selectedTile.value = null
        _hoeActive.value = false
        _placingSlotIndex.value = null
        _movingId.value = null
        _editMode.value = false
        hoeStrikes.value = emptyMap()
    }

    override fun onCleared() {
        // Off to the title: only the saved garden is left.
        practice.leave()
        audio.stopBgm()
    }

    /**
     * Posts the letter saying the garden can grow, the first time the level for a size is reached
     * ([com.studioguu.miniaturegarden.domain.model.PostOffice.gardenCanGrow]). Only the letter: nothing comes up on screen, and the
     * workshop is where the garden is grown from.
     */
    private suspend fun announceGrowthIfDue(now: Long) {
        postLetters.gardenCanGrowIfDue(now)
        // Advice that a level brings (fertilizer at Lv.3) comes the same way.
        postLetters.levelTipIfDue(now)
    }

    /** Advances every plant to the current time. Called on resume and on a timer while visible. */
    fun sync() {
        viewModelScope.launch {
            initJob.join()
            // A practice garden keeps to the steps; time and the post are the saved garden's.
            if (practice.practising.value) return@launch
            var arrived: Season? = null
            val finished = actionMutex.withLock {
                val now = clock.now()
                // Tomorrow's weather is decided a day ahead, and the days away are filled in.
                diary = keepWeather(now)
                // Jobs are only finished on a save that can be trusted; otherwise the sync has
                // just restarted them.
                (if (syncGarden(now, currentWeather(now)).isTrusted) completeWork(now) else emptyList())
                    // A plant harvested or cleared away under the first steps lets them go.
                    .also { followTutorial() }
                    // The year turns, and the post brings word of it.
                    .also { arrived = advanceSeason(now) }
                    // Now and then, a word of advice.
                    .also { postLetters.tipIfDue(now) }
                    // And word when the garden can grow (in case it was missed when it became so).
                    .also { announceGrowthIfDue(now) }
            }
            arrived?.let(::announceSeason)
            if (finished.isNotEmpty()) {
                // A building done is good news, not a purchase: the celebration's sound (#50).
                audio.play(if (finished.any { it.kind == WorkKind.READY }) SoundEffect.LEVEL_UP else SoundEffect.PLANT)
                // A finished building is not announced yet, only pointed out: it is the player's
                // tap that unveils it. What has been taken apart is done and is announced.
                if (finished.any { it.kind == WorkKind.READY }) _messages.trySend(R.string.msg_work_ready)
                finished.filter { it.kind != WorkKind.READY }
                    .forEach { done -> showEffect { GardenEffect.WorkDone(it, done.objectId, done.kind, source = done.site) } }
            }
        }
    }

    /**
     * Wakes up when the next building or demolition job is due and syncs, which finishes it.
     * Nothing is polled: whenever the garden changes, the wait is set again for the job that
     * will be done soonest, and with no jobs there is nothing to wait for.
     */
    private fun watchWork() {
        viewModelScope.launch {
            gridObjects.collectLatest { objects ->
                val nextDue = objects.filter { it.isWorking && it.workKind != WorkKind.READY }
                    .minOfOrNull { it.workEndsAt } ?: return@collectLatest
                delay((nextDue - clock.now()).coerceAtLeast(0L) + WORK_GRACE_MILLIS)
                sync()
            }
        }
    }

    /**
     * With the hoe in hand a tap on a tile tills it, and in placement mode it places the chosen
     * item there. Otherwise it selects the tile; tapping the selected tile again, or anywhere
     * off the grid, clears the selection.
     */
    fun onTileTapped(tile: TileCoord?) {
        val slotIndex = _placingSlotIndex.value
        val movingId = _movingId.value
        if (movingId != null) {
            if (tile != null) {
                val moving = gridObjects.value.firstOrNull { it.instanceId == movingId }
                val tapped = if (moving?.isBridge == true) (bridgeTap(tile, moving) ?: return) else tile
                // A bridge finds its own place from the river at the tap.
                val origin = if (moving?.isBridge == true) GridCell(tapped.x, tapped.y) else (moving?.footprint ?: Footprint.SINGLE).originFor(tile.x, tile.y, gardenMap.value.size)
                act(
                    onSuccess = {
                        _movingId.value = null
                        _selectedTile.value = tile
                        audio.play(SoundEffect.PLANT)
                    }
                ) { now, weather ->
                    if (moving?.isPlant == true) moveObject.replant(movingId, origin.x, origin.y, now, weather) else moveObject(movingId, origin.x, origin.y)
                }
            }
        } else if (slotIndex == null && !_hoeActive.value && gridObjects.value.objectAt(tile)?.isGiftBox == true) {
            // A gift box is not selected like other things: a tap opens it, in the everyday
            // garden (no edit mode, no grid).
            _editMode.value = false
            _selectedTile.value = null
            _openingGiftId.value = gridObjects.value.objectAt(tile)?.instanceId
        } else if (slotIndex == null && !_hoeActive.value && gridObjects.value.objectAt(tile)?.workKind == WorkKind.READY) {
            // A finished building under wraps: the tap unveils it.
            val site = gridObjects.value.objectAt(tile) ?: return
            act(
                onSuccess = {
                    _selectedTile.value = null
                    audio.play(SoundEffect.LEVEL_UP)
                    // Its experience comes now, not when the site went up (#50). The plaque says only
                    // that it is finished: no "+XP" on it or beside it.
                    showEffect { GardenEffect.WorkDone(it, site.objectId, WorkKind.BUILDING, source = site) }
                    happyMoment()
                }
            ) { now, _ -> unveilBuilding(site.instanceId, now) }
        } else if (_hoeActive.value) {
            if (tile != null) {
                act(
                    onSuccess = { audio.play(SoundEffect.PLANT) }
                ) { now, _ ->
                    val cell = GridCell(tile.x, tile.y)
                    val strikes = hoeStrikes.value[cell] ?: 0
                    hoe(tile.x, tile.y, now, strikes).also {
                        // Hard ground gives a little at each strike, and is remembered until it goes.
                        hoeStrikes.update { all -> if (it == ActionResult.HOE_STRUCK) all + (cell to strikes + 1) else all - cell }
                        // Under the first steps one cell is enough: with its ridges made, the hoe
                        // is put down, and the shop is next.
                        if (it == ActionResult.SUCCESS && followTutorial() == TutorialStep.BUY_SEED) _hoeActive.value = false
                    }
                }
            }
        } else if (slotIndex == null) {
            // Tapping what is already selected puts it down again, whichever of its cells (or
            // its roof, see TapTargets) the tap landed on.
            val objects = gridObjects.value
            val current = _selectedTile.value
            val sameThing = objects.objectAt(tile)?.let { it.instanceId == objects.objectAt(current)?.instanceId } == true
            _selectedTile.value = tile.takeIf { it != current && !sameThing }
        } else if (tile != null) {
            val item = placingSlot.value?.let { GardenItem.fromItemId(it.itemId) }
            val tapped = if (item == GardenItem.STRUCT_BRIDGE && !_editMode.value) (bridgeTap(tile, null) ?: return) else tile
            // Nothing new is put down in edit mode (#50); in case it was turned on since.
            if (_editMode.value) {
                _placingSlotIndex.value = null
                _messages.trySend(R.string.msg_edit_mode_tools)
                return
            }
            // A building larger than one cell is fitted round the tapped cell, inside the garden.
            // Not so a bridge, which finds its own place from the river at the tap.
            val footprint = item?.takeIf { it != GardenItem.STRUCT_BRIDGE }?.let { Footprint.forObjectId(it.objectId, _placingFlipped.value && GridObject.canFaceEitherWay(it.objectId)) } ?: Footprint.SINGLE
            val origin = footprint.originFor(tapped.x, tapped.y, gardenMap.value.size)
            act(
                onSuccess = {
                    audio.play(SoundEffect.PLANT)
                    if ((item?.buildSeconds ?: 0) > 0) _messages.trySend(R.string.work_started_building)
                }
            ) { now, _ ->
                placeItem(slotIndex, origin.x, origin.y, now, flipped = _placingFlipped.value).also {
                    val slotNowEmpty = gardenRepository.getInventory()
                        .none { it.slotIndex == slotIndex && !it.isEmpty }
                    if (slotNowEmpty) _placingSlotIndex.value = null
                    if (it == ActionResult.SUCCESS) followTutorial()
                }
            }
        }
    }

    /**
     * Whether a bridge in hand may go down at this tap. It is looked at first: a tap shows the cells
     * it would take ([bridgeCells]), or says why it cannot go there, and a tap on those cells puts
     * it down, as for the tap that showed them.
     *
     * @return the tap to put it down for, or null while it is only being shown.
     */
    private fun bridgeTap(tile: TileCoord, moving: GridObject?): TileCoord? {
        if (GridCell(tile.x, tile.y) in _bridgeCells.value) {
            _bridgeCells.value = emptySet()
            return bridgeShownFor
        }
        val garden = GardenGrid(gardenMap.value, gridObjects.value.filter { it.instanceId != moving?.instanceId })
        val choice = garden.bridgeFor(tile.x, tile.y, moving?.isFlipped == true)
        _bridgeCells.value = choice.cells.toSet()
        bridgeShownFor = tile
        when (val fit = choice.fit) {
            is BridgeFit.Refused -> actionResultMessage(bridgeRefusal(fit.why))?.let(_messages::trySend)
            is BridgeFit.Across -> _messages.trySend(R.string.msg_bridge_tap_again)
        }
        return null
    }

    /** Picks the hoe up, or puts it down again. Picking it up ends any placing and selection. */
    fun toggleHoe() {
        val active = !_hoeActive.value
        // Under the first steps the hoe is only handed out for the tilling step, and never in edit mode.
        if (active && (lockedByEditMode() || !allows(TutorialTool.HOE))) return
        if (active) {
            _selectedTile.value = null
            _placingSlotIndex.value = null
            _movingId.value = null
        }
        _hoeActive.value = active
    }

    /** Puts the hoe in hand or down, whichever it is now (the showcase's tilling clip). */
    fun holdHoe(active: Boolean) {
        if (active != _hoeActive.value) toggleHoe()
    }

    /** Enters move mode for the selected object: the next tap on a tile moves it there. */
    fun startMovingSelected() = withSelectedObject { obj ->
        when {
            refused(GardenLayout.check(LayoutAction.MOVE, obj, _editMode.value)) -> Unit
            obj.isWorking -> _messages.trySend(R.string.msg_busy)
            else -> {
                _hoeActive.value = false
                _placingSlotIndex.value = null
                _selectedTile.value = null
                _movingId.value = obj.instanceId
            }
        }
    }

    /**
     * FB1117: in edit mode, from the panel of a greenhouse with a crop in it: the crop is what is
     * moved (the greenhouse itself is turned by its own button).
     */
    fun startMovingCropOnSelected() = withSelectedObject { glass ->
        val crop = gridObjects.value.firstOrNull { it.isPlant && it.gridX == glass.gridX && it.gridY == glass.gridY } ?: return@withSelectedObject
        when {
            refused(GardenLayout.check(LayoutAction.MOVE, crop, _editMode.value)) -> Unit
            else -> {
                _hoeActive.value = false
                _placingSlotIndex.value = null
                _selectedTile.value = null
                _movingId.value = crop.instanceId
            }
        }
    }

    fun cancelMoving() {
        _bridgeCells.value = emptySet()
        _movingId.value = null
    }

    /** Puts down whatever is in hand or selected, ready for a photograph of the garden alone. */
    fun enterCameraMode() {
        _editMode.value = false
        _selectedTile.value = null
        _placingSlotIndex.value = null
        _movingId.value = null
        _hoeActive.value = false
    }

    /**
     * Whether [tool] can be picked up now: at the current first step ([TutorialStep.allows]), and
     * outside edit mode unless it is the shop ([GardenLayout.toolAllowedInEditMode]).
     */
    fun allows(tool: TutorialTool): Boolean =
        (tutorialStep.value?.allows(tool) ?: true) && (!_editMode.value || GardenLayout.toolAllowedInEditMode(tool))

    /**
     * The bag's button: opens the bag, or with something already in hand from it, puts that down
     * again (a tool is put down by tapping its button again, #50).
     *
     * @return true if the bag is to be opened.
     */
    fun onBagTapped(): Boolean {
        if (_placingSlotIndex.value != null) {
            cancelPlacing()
            return false
        }
        return !lockedByEditMode()
    }

    /**
     * The words for why what is in [slotIndex] stays in the bag for now, or null if it can be taken
     * out. A seed out of its season waits there; only under glass can it go in now.
     */
    fun waitsInBag(slotIndex: Int): Int? {
        val item = inventorySlots.value.firstOrNull { it.slotIndex == slotIndex }?.let { GardenItem.fromItemId(it.itemId) } ?: return null
        val season = progress.value?.season ?: return null
        return InventoryOrder.waitsFor(item, season, greenhouse = gridObjects.value.any { it.isGreenhouse })?.let(::plantInSeasonMessage)
    }

    fun startPlacing(slotIndex: Int) {
        // Things are put down in the everyday garden, not in edit mode (#50).
        if (lockedByEditMode()) return
        // Each thing taken out of the bag starts facing the usual way.
        _placingFlipped.value = false
        _bridgeCells.value = emptySet()
        _hoeActive.value = false
        _movingId.value = null
        _selectedTile.value = null
        _placingSlotIndex.value = slotIndex
    }

    fun cancelPlacing() {
        _bridgeCells.value = emptySet()
        _placingSlotIndex.value = null
    }

    fun clearSelection() {
        _selectedTile.value = null
    }

    fun waterSelected() = withSelectedObject { obj ->
        if (lockedByEditMode()) return@withSelectedObject
        act(
            onSuccess = { audio.play(SoundEffect.WATER) },
        ) { now, weather ->
            careForPlant.water(obj.instanceId, now, weather).also {
                // Under the first steps the panel goes, for the sign to say what comes next.
                if (it == ActionResult.SUCCESS && followTutorial.wateringDone()) clearSelection()
            }
        }
    }

    /** Opens the gift box whose popup is showing, and hands over what it holds. */
    fun openGift() {
        val boxId = _openingGiftId.value ?: return
        act(
            onSuccess = {
                _openingGiftId.value = null
                // A gift is received, not bought: a soft tap rather than the till's coins.
                audio.play(SoundEffect.TAP)
            }
        ) { _, _ -> openGiftBox(boxId) }
    }

    fun closeGift() {
        _openingGiftId.value = null
    }

    fun fertilizeSelected() = withSelectedObject { obj ->
        if (lockedByEditMode()) return@withSelectedObject
        act(
            onSuccess = { audio.play(SoundEffect.FERTILIZE) }
        ) { now, weather ->
            careForPlant.fertilize(obj.instanceId, now, weather).also {
                if (it == ActionResult.SUCCESS && followTutorial.fed()) clearSelection()
            }
        }
    }

    fun harvestSelected() = withSelectedObject { obj ->
        if (lockedByEditMode()) return@withSelectedObject
        // Past its season a crop that bears again gives its last: it crumbles into the soil, in silence.
        val underGlass = GardenGrid(gardenMap.value, gridObjects.value).isUnderGlass(obj.gridX, obj.gridY)
        if (HarvestPlantUseCase.endsAtHarvest(obj, progress.value?.season, underGlass)) markPulled(obj.instanceId)
        var coins = 0
        var bounty = false
        act(
            onSuccess = {
                // The window follows the tile: with the setting off it stays up, now showing what the tile holds.
                if (closePanelOnHarvest.value) clearSelection()
                audio.play(SoundEffect.HARVEST)
                showEffect { GardenEffect.Harvest(it, coins, bounty, source = obj) }
            }
        ) { now, weather ->
            harvestPlant(
                obj.instanceId, now, weather,
                onPaid = { reward, good ->
                    coins = reward.coins
                    bounty = good
                },
            ).also { if (it == ActionResult.SUCCESS) followTutorial() }
        }
    }

    fun removeSelected() = withSelectedObject { obj ->
        if (refused(GardenLayout.check(LayoutAction.DISCARD, obj, _editMode.value))) return@withSelectedObject
        // A plant pulled up crumbles into its bed as it goes, rather than lifting off like a harvest.
        if (obj.isPlant) markPulled(obj.instanceId)
        // A withered crop goes into its soil as compost; say so.
        val composts = RemoveObjectUseCase.leavesCompost(obj) &&
            GardenGrid(gardenMap.value, gridObjects.value).isTilled(obj.gridX, obj.gridY)
        val takesTime = takesTimeToRemove(obj)
        // As when it goes into the bag: the panel closes at once.
        clearSelection()
        act(
            onSuccess = {
                if (composts) _messages.trySend(R.string.msg_composted)
                if (takesTime) _messages.trySend(R.string.work_started_demolition)
            }
        ) { now, _ -> startRemoval(obj.instanceId, toBag = false, now) }
    }

    /** Turns the ground under the selected plant back a step (asked about first if the plant goes with it). */
    fun turnBackGroundSelected() = withSelectedObject { obj ->
        if (refused(GardenLayout.check(LayoutAction.DISCARD, obj, _editMode.value))) return@withSelectedObject
        val soil = Soil.under(obj, gridObjects.value)
        if (soil != null && Soil.takesPlantBack(soil, obj)) markPulled(obj.instanceId)
        act(
            onSuccess = {
                clearSelection()
                audio.play(SoundEffect.PLANT)
            }
        ) { _, _ -> removeObject.turnBackUnder(obj.instanceId) }
    }

    private val _pulled = MutableStateFlow<Set<String>>(emptySet())

    /** Plants just pulled up ([removeSelected]): the garden draws them crumbling as they go. */
    val pulled: StateFlow<Set<String>> = _pulled.asStateFlow()

    private fun markPulled(instanceId: String) {
        _pulled.update { it + instanceId }
        viewModelScope.launch {
            delay(PULLED_MEMORY_MILLIS)
            _pulled.update { it - instanceId }
        }
    }

    /** Whether removing [obj] starts a job instead of happening at once. */
    private fun takesTimeToRemove(obj: GridObject): Boolean =
        !obj.isWorking && (StoreObjectUseCase.itemFor(obj)?.demolishSeconds ?: 0) > 0

    /** Takes the selected object off the garden and puts it back into the inventory. */
    fun storeSelected() = withSelectedObject { obj ->
        if (refused(GardenLayout.check(LayoutAction.STORE, obj, _editMode.value))) return@withSelectedObject
        val takesTime = takesTimeToRemove(obj)
        // The panel closes as soon as it is chosen, not once the garden has been written: on a
        // slow device it stood for seconds over a thing already gone (2026-11-08).
        clearSelection()
        act(
            onSuccess = {
                audio.play(SoundEffect.PLANT)
                _messages.trySend(if (takesTime) R.string.work_started_demolition else R.string.msg_stored)
            }
        ) { now, _ -> startRemoval(obj.instanceId, toBag = true, now) }
    }

    /** Turns the selected building to face the other way, where it stands. */
    /** Switches the selected sprinkler on or off. */
    fun toggleSprinklerSelected() = withSelectedObject { obj ->
        act(onSuccess = { audio.play(if (obj.isOn) SoundEffect.TAP else SoundEffect.WATER) }) { now, weather ->
            toggleSprinkler(obj.instanceId, now, weather)
        }
    }

    fun flipSelected() = withSelectedObject { obj ->
        act(onSuccess = { audio.play(SoundEffect.PLANT) }) { _, _ -> flipObject(obj.instanceId) }
    }

    /** Turns the door of the greenhouse the selected thing stands in. */
    fun turnGreenhouseDoor() = withSelectedObject { obj ->
        act(onSuccess = { audio.play(SoundEffect.PLANT) }) { _, _ -> turnDoor(obj.gridX, obj.gridY) }
    }

    /** Paints [part] of the selected building [colour]. */
    fun paintSelected(part: PaintPart, colour: PaintColour) = withSelectedObject { obj ->
        act { _, _ -> paintBuilding(obj.instanceId, part, colour) }
    }

    /** Pays to bring the selected withered plant back. */
    fun reviveSelected() = withSelectedObject { obj ->
        if (lockedByEditMode()) return@withSelectedObject
        act(
            onSuccess = {
                audio.play(SoundEffect.WATER)
                _messages.trySend(R.string.msg_revived)
            }
        ) { now, weather -> careForPlant.revive(obj.instanceId, now, weather) }
    }

    /** Debug menu: pretend [millis] passed for everything in the garden. */
    fun debugSkipTime(millis: Long) = act(onSuccess = ::sync) { now, weather -> skipTime(millis, now, weather) }

    /** Debug menu: 500 more coins and the experience for the next level. */
    fun debugBoost() {
        viewModelScope.launch {
            initJob.join()
            actionMutex.withLock {
                gardenRepository.runInTransaction {
                    val profile = gardenRepository.getUserProfile() ?: return@runInTransaction
                    val toNext = (LevelTable.xpForLevel(profile.playerLevel + 1) - profile.currentXp).coerceAtLeast(0L)
                    gardenRepository.saveUserProfile(profile.copy(coins = profile.coins + 500).gainXp(toNext.toInt()))
                }
            }
        }
    }

    /**
     * How much snow lies along the roofs and the fences ([EdgeSnow.depthAt]): it builds up while it
     * snows and goes once it stops, looked at again every minute and whenever the weather changes.
     */
    val edgeSnow: StateFlow<Float> = combine(minutes, weather, ShowcaseControls.showcase) { _, _, showcase ->
        if (showcase?.snowLying == true) 1f else EdgeSnow.depthAt(gardenForecast(), clock.now())
    }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0f)

    /**
     * Debug menu: snow, lying as thick as it gets, in place of the day's own weather until restart:
     * a forecast of snow all along has snowed for as long as it takes ([EdgeSnow.SETTLE_MILLIS]).
     */
    fun debugSnowLying() {
        if (!BuildConfig.DEBUG) return
        debugWeather = WeatherType.SNOWY
        currentWeather(clock.now())
    }

    /** Debug menu: switch to the next kind of weather, in place of the day's own, until restart. */
    fun debugCycleWeather() {
        val next = WeatherType.entries[(weather.value.ordinal + 1) % WeatherType.entries.size]
        debugWeather = next
        currentWeather(clock.now())
    }

    /**
     * Debug menu: shows the garden at the next time of day (morning, day, evening, night), and
     * after the night goes back to the clock's own. Only the look and the visitors change.
     */
    fun debugCycleTimeOfDay() {
        _debugTimeOfDay.update { shown ->
            val from = shown ?: timeOfDay.value
            if (shown == TimeOfDay.NIGHT) null else TimeOfDay.entries[(from.ordinal + 1) % TimeOfDay.entries.size]
        }
    }

    fun onEffectFinished(id: Long) {
        _effects.update { list -> list.filterNot { it.id == id } }
    }

    private fun showEffect(create: (id: Long) -> GardenEffect) {
        _effects.update { it.plusEffect(create(nextEffectId++)) }
    }

    /**
     * Raises the level-up board whenever the stored level rises above the one last seen. Levels
     * gained while the board is still up join it ([LevelUpNotice.after]).
     */
    private fun watchForLevelUps() {
        viewModelScope.launch {
            // Going into a practice garden and out of it is no change of level, and neither is
            // anything that happens there.
            practice.practising.collectLatest { practising ->
                var lastLevel: Int? = null
                gardenRepository.observeUserProfile().collect { profile ->
                val level = profile?.playerLevel ?: return@collect
                lastLevel?.let { previous ->
                    if (level > previous && !practising) {
                        audio.play(SoundEffect.LEVEL_UP)
                        _levelUp.update { LevelUpNotice.after(it, previous, level) }
                        // The shop's news also comes by post, to be read again later.
                        postLetters.newStock(previous, level, clock.now())
                        // The level for the garden's next size may have come with it.
                        actionMutex.withLock { announceGrowthIfDue(clock.now()) }
                    }
                }
                lastLevel = level
                }
            }
        }
    }

    /** The player tapped OK on the level-up board. */
    fun acknowledgeLevelUp() {
        _levelUp.value = null
    }

    /**
     * Watches the encyclopedia. A page made ready is told by the red dot on the book's button
     * alone; filling it in, and the coins for that, happen in the book, at the player's tap.
     */
    private fun watchCollection() {
        viewModelScope.launch {
            practice.practising.collectLatest { practising ->
                var known: Set<String>? = null
                gardenRepository.observeCollection().collect { records ->
                val now = records.mapTo(HashSet()) { it.entryId }
                val before = known
                known = now
                // The first emission is what was already there, not news; a practice garden has none.
                if (before == null || practising) return@collect

                val found = CollectionEntry.entries.filter { it.objectId in now && it.objectId !in before }
                if (found.isNotEmpty()) {
                    // The first harvest of a crop is one of the good moments.
                    if (found.any { it.trigger == CollectionTrigger.HARVEST }) happyMoment()
                } else if (CollectionEntry.entries.any { entry -> entry.objectId in before && newColour(entry, before, now) }) {
                    // A colour not grown before, of a crop whose page was already there (#59).
                    _messages.trySend(R.string.msg_new_bloom_colour)
                }
                }
            }
        }
    }

    private fun newColour(entry: CollectionEntry, before: Set<String>, now: Set<String>): Boolean =
        PlantSpecies.fromObjectId(entry.objectId)?.bloomColours.orEmpty()
            .map { CollectionEntry.colourRecordId(entry.objectId, it) }
            .any { it in now && it !in before }

    private fun withSelectedObject(block: (GridObject) -> Unit) {
        val obj = gridObjects.value.objectAt(_selectedTile.value)
        if (obj == null) _messages.trySend(R.string.msg_select_plant) else block(obj)
    }

    private fun act(
        onSuccess: () -> Unit = {},
        block: suspend (now: Long, weather: WeatherForecast) -> ActionResult,
    ) {
        viewModelScope.launch {
            initJob.join()
            val result = actionMutex.withLock {
                val now = clock.now()
                block(now, currentWeather(now))
            }
            when (result) {
                ActionResult.SUCCESS -> onSuccess()
                // Hard ground giving a little is not a mistake: no sound and no words, the earth
                // coming through in patches says it.
                ActionResult.HOE_STRUCK, ActionResult.ALREADY_TILLED -> Unit
                else -> audio.play(SoundEffect.ERROR)
            }
            actionResultMessage(result)?.let { _messages.send(it) }
        }
    }

    /**
     * The weather to bring plants up to [now] with: day by day as it really was, so that time
     * away is weighed correctly, or the debug menu's choice throughout. Also refreshes the
     * weather shown on screen.
     */
    private fun currentWeather(now: Long): WeatherForecast {
        val forecast = gardenForecast()
        _weather.value = forecast.at(now)
        // Tomorrow as it will be lived: the same forecast, at the start of tomorrow.
        _outlook.value = WeatherOutlook(forecast.at(now), forecast.at(GameDay.startOf(GameDay.of(now) + 1)))
        _clockOffset.value = now - System.currentTimeMillis()
        return forecast
    }

    /** The showcase's or the debug menu's weather, else the garden's own: sunny through its first play, then day by day. */
    private fun gardenForecast(): WeatherForecast =
        ShowcaseControls.showcase.value?.weather ?: debugWeather ?: WeatherForecast.forGarden(progress.value?.tutorialStep, diary)

    /**
     * Keeps the weather shown in step with the first play: a new game shows sunshine from its
     * first frame, and the day's own weather once the first steps are over.
     */
    private fun watchFirstPlayWeather() {
        viewModelScope.launch {
            tutorialStep.filterNotNull().map { it.isFirstPlay }.distinctUntilChanged().collect {
                currentWeather(clock.now())
            }
        }
    }

    /** The object covering [tile]; for a structure that is any cell of its footprint. */
    private fun List<GridObject>.objectAt(tile: TileCoord?): GridObject? {
        if (tile == null) return null
        val found = GardenGrid(gardenMap.value, this).objectAt(tile.x, tile.y)
        // FB1117: in edit mode a tap anywhere in a greenhouse picks the greenhouse, crop or no crop,
        // so that its door can be turned; the crops are tended outside edit mode.
        if (_editMode.value && found?.isPlant == true) {
            firstOrNull { it.isGreenhouse && !it.isWorking && it.gridX == found.gridX && it.gridY == found.gridY }?.let { return it }
        }
        return found
    }

    private companion object {
        /** How long a pulled plant is remembered as pulled: long enough for the garden to see it go. */
        const val PULLED_MEMORY_MILLIS = 3_000L

        const val BLESSED_RAIN_SHOWER_MILLIS = 4_000L

        /** The device's local time as hours since midnight, minutes included as a fraction. */
        fun localHour(): Float = LocalTime.now().let { it.hour + it.minute / 60f }

        /** Waited past a job's end before syncing, so that the sync is sure to find it due. */
        const val WORK_GRACE_MILLIS = 60L
    }
}

/**
 * The garden can be shown once what stands in it ([objects]) and its progress ([saved]) have been
 * read, the lawn drawn ([map]) is already the saved garden's size, and the artwork has loaded
 * ([artLoaded]). Anything less would show the default garden, or stand-in shapes, for a moment.
 */
internal fun isGardenReady(objects: List<GridObject>?, saved: GardenProgress?, map: GardenMap, artLoaded: Boolean): Boolean =
    objects != null && saved != null && map.size == saved.gardenSize && artLoaded

/** How long after a happy moment the store's review sheet may still be asked for. */
private const val REVIEW_MOMENT_MILLIS = 60_000L

/** How far the first steps' plant comes at each stage of being brought on, and the pause after each. */
private val PRACTICE_GROWTH = listOf(0.5f, 1f)
private const val PRACTICE_GROWTH_PAUSE_MILLIS = 800L
