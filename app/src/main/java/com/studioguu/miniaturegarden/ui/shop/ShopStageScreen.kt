package com.studioguu.miniaturegarden.ui.shop

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.data.ads.AdAvailability
import com.studioguu.miniaturegarden.domain.model.CollectionEntry
import com.studioguu.miniaturegarden.domain.model.BagExpansion
import com.studioguu.miniaturegarden.domain.model.BagOffer
import com.studioguu.miniaturegarden.domain.model.ExpansionCheck
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.model.ItemCategory
import com.studioguu.miniaturegarden.domain.model.Season
import com.studioguu.miniaturegarden.domain.model.StructureEffect
import com.studioguu.miniaturegarden.domain.model.UnlockCondition
import com.studioguu.miniaturegarden.domain.usecase.ActionResult
import com.studioguu.miniaturegarden.ui.ItemIcon
import com.studioguu.miniaturegarden.ui.actionResultMessage
import com.studioguu.miniaturegarden.ui.collection.asProse
import com.studioguu.miniaturegarden.ui.collection.flavorText
import com.studioguu.miniaturegarden.ui.components.AnswersWhenResting
import com.studioguu.miniaturegarden.ui.components.CarvedButton
import com.studioguu.miniaturegarden.ui.components.DialogAction
import com.studioguu.miniaturegarden.ui.components.GardenToastHost
import com.studioguu.miniaturegarden.ui.components.GardenToastState
import com.studioguu.miniaturegarden.ui.components.ParchmentDialog
import com.studioguu.miniaturegarden.ui.components.RewardConfirmDialog
import com.studioguu.miniaturegarden.ui.components.WoodButton
import com.studioguu.miniaturegarden.ui.components.findActivity
import com.studioguu.miniaturegarden.ui.components.pressScale
import com.studioguu.miniaturegarden.ui.components.withTick
import com.studioguu.miniaturegarden.ui.debug.ShowcaseControls
import com.studioguu.miniaturegarden.ui.debug.adsOr
import com.studioguu.miniaturegarden.ui.hud.ExpandConfirmDialog
import com.studioguu.miniaturegarden.ui.itemDisplayName
import com.studioguu.miniaturegarden.ui.seasonEmoji
import com.studioguu.miniaturegarden.ui.seasonLabel
import com.studioguu.miniaturegarden.ui.theme.GardenColors

/**
 * The shops, as a place rather than a list: the player walks in from the garden and stands in
 * the shop. Its things stand on wooden shelves; tapping one takes it off the shelf, and its card
 * comes up on the counter with what it is, what it costs, and "buy". The three shops down the
 * lane ([ShopStage]) are reached by the signboards along the top; "back to the garden" leaves.
 *
 * Also the place to claim the day's coin bonus, at the counter.
 */
@Composable
fun ShopStageScreen(
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShopViewModel = hiltViewModel(),
) {
    val stage by viewModel.stage.collectAsStateWithLifecycle()
    val shelves by viewModel.shelves.collectAsStateWithLifecycle()
    val inspecting by viewModel.inspecting.collectAsStateWithLifecycle()
    val coins by viewModel.coins.collectAsStateWithLifecycle()
    val season by viewModel.season.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val realNotice by viewModel.notice.collectAsStateWithLifecycle()
    val bonusRemaining by viewModel.bonusRemaining.collectAsStateWithLifecycle()
    val realAds by viewModel.ads.collectAsStateWithLifecycle()
    val showcase by ShowcaseControls.showcase.collectAsStateWithLifecycle()
    val ads = showcase.adsOr(realAds)
    val notice = showcase?.bonusCoins?.let { ShopNotice(R.string.msg_bonus_done, it, good = true) } ?: realNotice
    val expansion by viewModel.expansion.collectAsStateWithLifecycle()
    val guiding by viewModel.guiding.collectAsStateWithLifecycle()
    val rockKinds by viewModel.rockKinds.collectAsStateWithLifecycle()
    val fenceKinds by viewModel.fenceKinds.collectAsStateWithLifecycle()
    // The first steps go straight to the shelf they are about.
    LaunchedEffect(guiding) { if (guiding) viewModel.goTo(ShopStage.SEEDS) }
    // However the shop was left, the next visit starts at its door.
    DisposableEffect(Unit) { onDispose(viewModel::leave) }
    var confirmBonus by rememberSaveable { mutableStateOf(false) }
    var confirmExpand by rememberSaveable { mutableStateOf(false) }
    val bag by viewModel.bag.collectAsStateWithLifecycle()
    val bagInHand by viewModel.inspectingBag.collectAsStateWithLifecycle()
    /** The thing on the shelf whose kinds are being chosen from. */
    var choosingKind by rememberSaveable { mutableStateOf<GardenItem?>(null) }
    /** Price of the item the player could not afford, while that dialog is open. */
    var shortFor by rememberSaveable { mutableStateOf<Int?>(null) }
    val activity = LocalContext.current.findActivity()
    // Only an ad that has stopped coming changes the board: not the moment the next one takes.
    val bonusAvailable = bonusRemaining > 0 && ads != AdAvailability.UNAVAILABLE && activity != null
    val leave = {
        viewModel.leave()
        onLeave()
    }
    // Back first puts down what is in hand, then walks out of the shop.
    BackHandler { if (inspecting != null || bagInHand) viewModel.putBack() else leave() }

    val toast = remember { GardenToastState() }
    val bonusRest = stringResource(if (bonusRemaining <= 0) R.string.msg_bonus_used else R.string.msg_reward_unavailable)
    val adComing = stringResource(R.string.msg_reward_loading)
    // One message at a time: a plaque takes the counter's line down, and the line takes the plaque down.
    val say = { text: String ->
        viewModel.clearFeedback()
        toast.replace(text)
    }
    LaunchedEffect(notice, feedback) { if (notice != null || feedback != null) toast.clear() }
    val offerBonus = { if (ads == AdAvailability.READY) confirmBonus = true else say(adComing) }
    val expandForLevel = stringResource(R.string.msg_expand_level)
    val expandForCoins = stringResource(R.string.msg_expand_coins)
    val atMax = stringResource(R.string.msg_garden_at_max_size)

    val message = notice?.let { ShopMessage(it.text(), it.good) } ?: feedback?.let { purchase ->
        val failure = actionResultMessage(purchase.result)
        ShopMessage(
            text = if (failure == null) stringResource(R.string.shop_bought, itemDisplayName(purchase.item)) else stringResource(failure),
            good = purchase.result == ActionResult.SUCCESS,
        )
    }
    val inHand = inspecting?.let { item -> (shelves.flatten() + rockKinds + fenceKinds).firstOrNull { it.item == item } }

    ShopStageContent(
        stage = stage,
        shelves = shelves,
        coins = coins,
        season = season,
        inHand = inHand,
        message = message,
        bonusLabel = when {
            bonusRemaining <= 0 -> stringResource(R.string.reward_bonus_used)
            !bonusAvailable -> stringResource(R.string.reward_bonus_waiting)
            else -> stringResource(R.string.reward_bonus_button)
        },
        bonusEnabled = bonusAvailable,
        guiding = guiding,
        expansion = expansion,
        bag = bag,
        bagInHand = bagInHand,
        onInspectBag = viewModel::inspectBag,
        // Bought straight from the card, like anything else; short of coins, the same dialog.
        onBuyBag = { if (coins >= bag.price) viewModel.enlargeBag() else shortFor = bag.price },
        onExpand = { confirmExpand = true },
        onExpandResting = { check ->
            say(
                when (check) {
                    ExpansionCheck.NEEDS_LEVEL -> expandForLevel
                    ExpansionCheck.AT_MAX_SIZE -> atMax
                    else -> expandForCoins
                },
            )
        },
        onGoTo = viewModel::goTo,
        onInspect = { item ->
            if (GardenItem.kindsUnder(item) != null) choosingKind = item else viewModel.inspect(item)
        },
        onPutBack = viewModel::putBack,
        // The first steps' seed is free, whatever is in the purse.
        onBuy = { item -> if (guiding || coins >= item.price) viewModel.buy(item) else shortFor = item.price },
        onBonus = offerBonus,
        onBonusResting = { say(bonusRest) },
        // The purse at the top right offers the same bonus, through the same confirmation (#fb-1113 11).
        onCoinTap = { if (bonusAvailable) offerBonus() else say(bonusRest) },
        onLeave = leave,
        modifier = modifier,
    )
    // Over the counter, by the board it answers.
    GardenToastHost(state = toast, modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.BottomCenter).safeDrawingPadding().padding(bottom = 96.dp, start = 24.dp, end = 24.dp))

    choosingKind?.let { shelved ->
        KindsDialog(
            title = kindsName(shelved),
            kinds = if (shelved == GardenItem.FENCE_KINDS.first()) fenceKinds else rockKinds,
            onChoose = { item ->
                choosingKind = null
                viewModel.inspect(item)
            },
            onDismiss = { choosingKind = null },
        )
    }

    shortFor?.let { price ->
        ParchmentDialog(
            onDismissRequest = { shortFor = null },
            title = stringResource(R.string.msg_not_enough_coins),
            // The bonus is only offered while it can be had.
            actions = listOfNotNull(
                DialogAction(stringResource(R.string.action_close), { shortFor = null }),
                DialogAction(
                    stringResource(R.string.reward_bonus_short),
                    {
                        shortFor = null
                        offerBonus()
                    },
                ).takeIf { bonusAvailable },
            ),
        ) {
            Text(stringResource(R.string.shop_short_by, price - coins), color = GardenColors.Ink)
        }
    }

    if (confirmBonus) {
        RewardConfirmDialog(
            message = stringResource(R.string.reward_bonus_confirm),
            confirmLabel = stringResource(R.string.reward_bonus_confirm_ok),
            onConfirm = {
                confirmBonus = false
                activity?.let(viewModel::claimBonus)
            },
            onDismiss = { confirmBonus = false },
        )
    }

    if (confirmExpand && expansion.check == ExpansionCheck.READY) {
        ExpandConfirmDialog(
            price = expansion.price,
            onConfirm = {
                confirmExpand = false
                viewModel.expand()
            },
            onDismiss = { confirmExpand = false },
        )
    }
}

/** What the one thing on the shelf that stands for several kinds is called there. */
@Composable
private fun kindsName(shelved: GardenItem): String =
    stringResource(if (shelved == GardenItem.FENCE_KINDS.first()) R.string.shop_fences else R.string.shop_rocks)

/** The kinds to choose from: those not open yet are shadows, with the level that opens them. */
@Composable
private fun KindsDialog(title: String, kinds: List<ShelfItem>, onChoose: (GardenItem) -> Unit, onDismiss: () -> Unit) {
    ParchmentDialog(
        onDismissRequest = onDismiss,
        title = title,
        actions = listOf(DialogAction(stringResource(R.string.action_close), onDismiss)),
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (kind in kinds) KindRow(kind, onChoose)
        }
    }
}

@Composable
private fun KindRow(kind: ShelfItem, onChoose: (GardenItem) -> Unit) {
    val locked = kind.tag == ShelfTag.LOCKED
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, enabled = !locked, role = Role.Button, onClick = withTick { onChoose(kind.item) })
            .testTag(rockKindTag(kind.item))
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ItemIcon(
            kind.item,
            36.sp,
            modifier = if (locked) {
                Modifier
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(GardenColors.WoodDark, blendMode = BlendMode.SrcIn)
                    }
            } else {
                Modifier
            },
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (locked) stringResource(R.string.collection_unknown) else itemDisplayName(kind.item),
                style = MaterialTheme.typography.titleSmall,
                color = GardenColors.Ink,
            )
            Text(
                text = if (locked) stringResource(R.string.shop_rocks_locked, kind.item.unlockLevel) else "🪙 ${kind.item.price}",
                style = MaterialTheme.typography.labelMedium,
                color = GardenColors.InkSoft,
            )
        }
        Text(
            text = stringResource(R.string.shop_held, kind.held),
            style = MaterialTheme.typography.labelMedium,
            color = GardenColors.InkSoft,
            maxLines = 1,
            modifier = Modifier.testTag(kindHeldTag(kind.item)),
        )
    }
}

/** Test tag of a kind in the list. */
fun rockKindTag(item: GardenItem): String = "rock_${item.itemId}"

/** Test tag of how many of a kind are in the bag, in the list. */
fun kindHeldTag(item: GardenItem): String = "kind_held_${item.itemId}"

/** A line said at the counter: what was bought, or why not. [good] decides its colour. */
data class ShopMessage(val text: String, val good: Boolean)

/**
 * The shop stage itself, drawn from its state alone, so that it can be shown and tested
 * without the view model.
 *
 * @param inHand the thing taken off the shelf, with its card up; null while browsing.
 */
@Composable
fun ShopStageContent(
    stage: ShopStage,
    shelves: List<List<ShelfItem>>,
    coins: Long,
    season: Season,
    inHand: ShelfItem?,
    message: ShopMessage?,
    bonusLabel: String,
    bonusEnabled: Boolean,
    onGoTo: (ShopStage) -> Unit,
    onInspect: (GardenItem) -> Unit,
    onPutBack: () -> Unit,
    onBuy: (GardenItem) -> Unit,
    onBonus: () -> Unit,
    onBonusResting: () -> Unit = {},
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    guiding: Boolean = false,
    expansion: ExpansionOffer? = null,
    bag: BagOffer? = null,
    /** The bag's card is up. */
    bagInHand: Boolean = false,
    onInspectBag: () -> Unit = {},
    onBuyBag: () -> Unit = {},
    onExpand: () -> Unit = {},
    onExpandResting: (ExpansionCheck) -> Unit = {},
    /** The purse was tapped: the coin bonus is offered (never during the first steps). */
    onCoinTap: () -> Unit = {},
) {
    // The shop's own type size, one step up (ShopText); the dialogs it opens are windows of their
    // own, drawn at the game's.
    val device = LocalDensity.current
    val shopDensity = remember(device) { Density(device.density, ShopText.SCALE) }
    // FB1122b: the shelves' window itself ends at the top edge of the brown floor (the room's own
    // measure, ShopRoomShape.FLOOR_TOP of the stage's height; there is no band between wall and
    // floor), so nothing is drawn over the floor, and scrolled to the end the last shelf is wholly
    // above it. Measured on screen, not from a guess at
    // the window's size, so it holds for every shop, every number of shelves and every type size.
    var stageTop by remember { mutableStateOf(0f) }
    var stageHeight by remember { mutableStateOf(0f) }
    var shelvesTop by remember { mutableStateOf(0f) }
    val windowMax = if (stageHeight <= 0f) Dp.Unspecified
    else with(device) { (stageTop + stageHeight * ShopRoomShape.FLOOR_TOP - shelvesTop).coerceAtLeast(0f).toDp() }
    CompositionLocalProvider(LocalDensity provides shopDensity) {
        Box(
            modifier = modifier.fillMaxSize().testTag(SHOP_STAGE_TAG).onGloballyPositioned {
                stageTop = it.positionInRoot().y
                stageHeight = it.size.height.toFloat()
            }
                // FB1221: the shop is a stage of its own; a touch on its empty parts must not reach
                // the garden laid under it (the level dialog opened from the bare strip beside
                // "back to the garden"). The buttons, shelves and signboards above this take theirs first.
                .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
        ) {
            // The room: each shop has its own walls. The new room fades in quickly over the old one,
            // which stays as it is until it is covered, so nothing behind the shop shows through.
            AnimatedContent(targetState = stage, transitionSpec = { ShopFades.room() }, label = "room") { shown ->
                ShopRoom(shown, Modifier.fillMaxSize())
            }
            Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CarvedButton(text = stringResource(R.string.shop_leave), onClick = onLeave)
                    Spacer(Modifier.weight(1f))
                    CoinPill(coins, onClick = if (guiding) null else onCoinTap)
                }
                // During the first steps there is one shop, and nothing to walk to.
                if (!guiding) Signboards(stage, onGoTo, Modifier.fillMaxWidth().padding(top = 10.dp))
                Box(Modifier.weight(1f).fillMaxWidth().onGloballyPositioned { shelvesTop = it.positionInRoot().y }) {
                AnimatedContent(
                    targetState = stage,
                    // The old shelves go first, quickly, then the new ones come: never both at half.
                    transitionSpec = { ShopFades.shelves() },
                    modifier = Modifier.fillMaxWidth().then(if (windowMax.isSpecified) Modifier.height(windowMax) else Modifier.fillMaxHeight()),
                    label = "shelves",
                ) { shown ->
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 12.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        if (shown == ShopStage.SEEDS) {
                            ChalkNote(stringResource(if (guiding) R.string.tutorial_shop_note else R.string.shop_season_caption))
                        }
                        if (shown == ShopStage.WORKSHOP && expansion != null) {
                            ExpansionBoard(expansion, onExpand, onExpandResting)
                        }
                        // Shelves belong to the shop on show; while one fades out, the other's are not drawn twice.
                        if (shown == stage) {
                            val bagHere = bag.takeIf { shown == ShopStage.WORKSHOP }
                            for (shelf in if (bagHere != null) ShopShelves.withBag(shelves) else shelves) {
                                Shelf(shelf, inHand?.item, onInspect) { nameStyle, place ->
                                    bagHere?.let { BagThing(it, picked = bagInHand, nameStyle, place, onInspectBag) }
                                }
                            }
                        }
                    }
                }
                }
                if (!guiding) {
                    Counter(
                        message.takeIf { inHand == null && !bagInHand }, bonusLabel, bonusEnabled, onBonus, onBonusResting,
                        Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            // The card of the thing in hand rises onto the counter, over everything below the shelves.
            // A thing off the shelf (ShelfItem), or more room in the bag (BagOffer).
            val inCard: Any? = if (bagInHand && bag != null) bag else inHand
            var lastInCard by remember { mutableStateOf<Any?>(null) }
            if (inCard != null) lastInCard = inCard
            AnimatedVisibility(
                visible = inCard != null,
                enter = fadeIn() + slideInVertically { it / 3 },
                exit = fadeOut() + slideOutVertically { it / 3 },
                modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(12.dp),
            ) {
                when (val shown = lastInCard) {
                    is ShelfItem -> ItemCard(shown, message, onBuy, onPutBack)
                    is BagOffer -> BagCard(shown, message, onBuyBag, onPutBack)
                }
            }
        }
    }
}

/** Where the room's wall ends and the brown plank floor begins, as a share of the screen's height. */
internal object ShopRoomShape {
    const val FLOOR_TOP = 0.82f
}

/** Test tag of the stage's outermost box. */
const val SHOP_STAGE_TAG = "shop_stage"

/** What each shop is called on its signboard. */
@StringRes
fun shopName(stage: ShopStage): Int = when (stage) {
    ShopStage.SEEDS -> R.string.shop_stage_seeds
    ShopStage.WORKSHOP -> R.string.shop_stage_workshop
    ShopStage.SUNDRIES -> R.string.shop_stage_sundries
}

/** The picture on each shop's signboard. */
fun shopEmoji(stage: ShopStage): String = when (stage) {
    ShopStage.SEEDS -> "🌱"
    ShopStage.WORKSHOP -> "🔨"
    ShopStage.SUNDRIES -> "🪴"
}

/** The colours of a shop's room: wall from top to bottom. */
private data class RoomColors(val wallTop: Color, val wallBottom: Color)

private fun roomColors(stage: ShopStage): RoomColors = when (stage) {
    ShopStage.SEEDS -> RoomColors(Color(0xFFEFF3DC), Color(0xFFD9E6BC))
    ShopStage.WORKSHOP -> RoomColors(Color(0xFFF2E2C4), Color(0xFFDDBF93))
    ShopStage.SUNDRIES -> RoomColors(Color(0xFFEDEBF3), Color(0xFFD7D6E6))
}

/** The room drawn behind the shelves: wall and a plank floor. */
@Composable
private fun ShopRoom(stage: ShopStage, modifier: Modifier) {
    val colors = roomColors(stage)
    Box(
        modifier = modifier.drawBehind {
            drawRect(Brush.verticalGradient(listOf(colors.wallTop, colors.wallBottom)))
            // Faint wallpaper stripes.
            val stripe = size.width / 14f
            var x = stripe / 2f
            while (x < size.width) {
                drawRect(Color.White.copy(alpha = 0.18f), Offset(x, 0f), Size(stripe * 0.35f, size.height * ShopRoomShape.FLOOR_TOP))
                x += stripe
            }
            // The floor, straight below the wall.
            val floorTop = size.height * ShopRoomShape.FLOOR_TOP
            drawRect(Color.Black.copy(alpha = 0.12f), Offset(0f, floorTop), Size(size.width, 4f))
            drawRect(Brush.verticalGradient(listOf(GardenColors.WoodGrain, GardenColors.Wood)), Offset(0f, floorTop), Size(size.width, size.height - floorTop))
            var plank = floorTop + (size.height - floorTop) / 4f
            while (plank < size.height) {
                drawRect(GardenColors.WoodDark.copy(alpha = 0.25f), Offset(0f, plank), Size(size.width, 2f))
                plank += (size.height - floorTop) / 4f
            }
        },
    )
}

/** The three shops' signboards; the one the player stands in hangs brighter. */
@Composable
private fun Signboards(current: ShopStage, onGoTo: (ShopStage) -> Unit, modifier: Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (stage in ShopStage.entries) {
            val here = stage == current
            val interaction = remember { MutableInteractionSource() }
            val name = stringResource(shopName(stage))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .pressScale(interaction)
                    .background(if (here) GardenColors.WoodLight else GardenColors.Wood.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable(interactionSource = interaction, indication = null, role = Role.Tab, onClick = withTick { onGoTo(stage) })
                    .semantics { selected = here }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(shopEmoji(stage), fontSize = 20.sp)
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (here) FontWeight.Bold else FontWeight.Normal,
                    color = if (here) GardenColors.Ink else GardenColors.Cream,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CoinPill(coins: Long, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(50)
    Surface(
        shape = shape,
        color = GardenColors.Cream,
        shadowElevation = 2.dp,
        modifier = Modifier.testTag(COIN_PILL_TAG).then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
    ) {
        Text(
            text = stringResource(R.string.shop_coins, coins),
            style = MaterialTheme.typography.titleSmall,
            color = GardenColors.Ink,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

/** A small note pinned on the wall above the seed shelves. */
@Composable
private fun ChalkNote(text: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = GardenColors.Parchment.copy(alpha = 0.92f), shadowElevation = 1.dp) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = GardenColors.InkSoft,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

/**
 * The workshop's board for growing the garden. Before the level for it, it says at which level
 * (and nothing of how far off that is); with the level but not the coins, it shows the price on a
 * button that cannot be pressed (and nothing of how many are missing); with both, the button asks
 * first ([ExpandConfirmDialog]). The garden's size is never written on it. Unless it can be
 * grown now, a tap anywhere on it says why ([onResting]). Grown as far as it goes, the board stays
 * and says so, like a thing already owned on the shelf.
 */
@Composable
private fun ExpansionBoard(offer: ExpansionOffer, onExpand: () -> Unit, onResting: (ExpansionCheck) -> Unit) {
    val waiting = offer.check != ExpansionCheck.READY
    AnswersWhenResting(
        onTap = if (waiting) ({ onResting(offer.check) }) else null,
        label = stringResource(R.string.expand_button),
        modifier = Modifier.fillMaxWidth().testTag(EXPANSION_BOARD_TAG),
    ) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GardenColors.Parchment.copy(alpha = 0.95f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("🏡", fontSize = 26.sp)
            Text(
                text = stringResource(R.string.expand_button),
                style = MaterialTheme.typography.titleSmall,
                color = GardenColors.Ink,
                modifier = Modifier.weight(1f),
            )
            when (offer.check) {
                ExpansionCheck.NEEDS_LEVEL -> Text(
                    text = stringResource(R.string.expand_needs_level, offer.level),
                    style = MaterialTheme.typography.labelLarge,
                    color = GardenColors.InkSoft,
                )
                ExpansionCheck.AT_MAX_SIZE -> Text(
                    text = stringResource(R.string.expand_max),
                    style = MaterialTheme.typography.labelLarge,
                    color = GardenColors.InkSoft,
                )
                ExpansionCheck.NEEDS_COINS, ExpansionCheck.READY -> WoodButton(
                    text = stringResource(R.string.expand_price, offer.price),
                    onClick = onExpand,
                    enabled = offer.check == ExpansionCheck.READY,
                )
            }
        }
    }
    }
}

/** Test tag of more room in the bag, on the workshop's shelf. */
const val BAG_SHELF_TAG = "shop_bag"

/** Test tag of the workshop's board for growing the garden. */
const val EXPANSION_BOARD_TAG = "shop_expansion_board"

/** One wooden shelf with up to [ShopShelves.PER_SHELF] things standing on it; a null one is [bagThing]. */
@Composable
private fun Shelf(
    things: List<ShelfItem?>,
    inHand: GardenItem?,
    onInspect: (GardenItem) -> Unit,
    bagThing: @Composable (TextStyle, Modifier) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val nameStyle = shelfNameStyle(maxWidth / ShopShelves.PER_SHELF)
        // The plank, with its shadow on the wall below.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(14.dp)
                .drawBehind {
                    drawRect(Color.Black.copy(alpha = 0.12f), Offset(0f, size.height), Size(size.width, 8f))
                }
                .background(Brush.verticalGradient(listOf(GardenColors.WoodLight, GardenColors.Wood)), RoundedCornerShape(3.dp)),
        )
        // Each thing has a third of the shelf, so that its name can use all of it.
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            for (thing in things) {
                if (thing == null) bagThing(nameStyle, Modifier.weight(1f))
                else ShelfThing(thing, picked = thing.item == inHand, nameStyle, Modifier.weight(1f), onInspect)
            }
            // A short last shelf keeps its things where they would stand on a full one.
            repeat(ShopShelves.PER_SHELF - things.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** A thing on the shelf, with its tag hanging in front: the price, or why it is not for sale. */
@Composable
private fun ShelfThing(thing: ShelfItem, picked: Boolean, nameStyle: TextStyle, modifier: Modifier, onInspect: (GardenItem) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    // The one rock on the shelf stands for all the kinds of rock, and the one fence for the fences.
    val name = if (GardenItem.kindsUnder(thing.item) != null) kindsName(thing.item) else itemDisplayName(thing.item)
    Column(
        modifier = modifier
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = withTick { onInspect(thing.item) })
            .semantics { contentDescription = name }
            .testTag(shelfTag(thing.item)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Lifted off the shelf while its card is up; only an outline of where it stood is left.
        ItemIcon(
            thing.item,
            36.sp,
            modifier = Modifier.alpha(
                when {
                    picked -> 0.25f
                    thing.tag == ShelfTag.LOCKED -> LOCKED_ALPHA
                    else -> 1f
                }
            ),
        )
        Text(
            text = name,
            style = nameStyle,
            color = GardenColors.Ink,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            modifier = Modifier.alpha(if (thing.tag == ShelfTag.LOCKED) LOCKED_ALPHA else 1f),
        )
        PriceTag(thing)
    }
}

/**
 * How the names on the shelves are written: all at one size, the largest at which the longest name
 * in the shop ("スノードロップの球根") still fits on one line in a third of the shelf ([slot]), and
 * never larger than the theme's labelSmall. Device feedback 11/03: at 360dp wide with text at 1.3
 * times, "ラベンダーの苗" and "しいたけの原木" were cut short.
 */
@Composable
private fun shelfNameStyle(slot: Dp): TextStyle {
    val base = MaterialTheme.typography.labelSmall
    val names = shelfNames()
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(names, slot, density, base) {
        val room = with(density) { slot.toPx() }
        val widest = names.maxOf { measurer.measure(it, base, maxLines = 1, softWrap = false).size.width }
        if (widest <= room) base else base.copy(fontSize = base.fontSize * (room / widest * SHELF_NAME_FIT))
    }
}

/** Every name that can stand on a shelf, in any season. */
@Composable
private fun shelfNames(): List<String> =
    ItemCategory.entries.flatMap { GardenItem.shelf(it) }
        .map { if (GardenItem.kindsUnder(it) != null) kindsName(it) else itemDisplayName(it) }

/** A hair under the width measured, so that rounding never cuts the last character. */
private const val SHELF_NAME_FIT = 0.98f

/** The paper tag in front of a thing on the shelf: its price (or why it is not for sale), and how many are in the bag. */
@Composable
private fun PriceTag(thing: ShelfItem) {
    val kinds = GardenItem.kindsUnder(thing.item) != null
    val text = when (thing.tag) {
        ShelfTag.FOR_SALE, ShelfTag.SHORT_OF_COINS -> if (kinds) stringResource(R.string.shop_rocks_choose) else if (thing.free) stringResource(R.string.tutorial_shop_free) else "🪙 ${thing.item.price}"
        ShelfTag.LOCKED -> lockedText(thing.item)
        ShelfTag.OWNED -> stringResource(R.string.shop_owned)
    }
    PaperTag(text, faded = thing.tag == ShelfTag.SHORT_OF_COINS)
    ShelfNote(stringResource(R.string.shop_held, thing.heldOnShelf), Modifier.testTag(heldTag(thing.item)))
}

@Composable
private fun PaperTag(text: String, faded: Boolean) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = GardenColors.Cream,
        shadowElevation = 1.dp,
        modifier = Modifier.padding(top = 2.dp).alpha(if (faded) UNAFFORDABLE_ALPHA else 1f),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = GardenColors.InkSoft, modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp))
    }
}

/** The small line under a thing's tag. */
@Composable
private fun ShelfNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = GardenColors.InkSoft,
        maxLines = 1,
        modifier = modifier.padding(top = 1.dp),
    )
}

/**
 * More room in the bag (FB1125 4), standing on the workshop's shelf like the things around it: its
 * tag shows the price, the level it opens at, or that all the purchases are made, and under it how
 * many are left. A tap takes it off the shelf, with its card up ([BagCard]), like anything else.
 */
@Composable
private fun BagThing(offer: BagOffer, picked: Boolean, nameStyle: TextStyle, modifier: Modifier, onInspect: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val name = stringResource(R.string.bag_shelf_name)
    val locked = offer.check == ExpansionCheck.NEEDS_LEVEL
    val fade = Modifier.alpha(if (locked) LOCKED_ALPHA else 1f)
    Column(
        modifier = modifier
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = withTick { onInspect() })
            .semantics { contentDescription = name }
            .testTag(BAG_SHELF_TAG),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🎒", fontSize = 36.sp, modifier = Modifier.alpha(if (picked) 0.25f else if (locked) LOCKED_ALPHA else 1f))
        Text(
            text = name,
            style = nameStyle,
            color = GardenColors.Ink,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            modifier = fade,
        )
        PaperTag(
            text = when (offer.check) {
                ExpansionCheck.NEEDS_LEVEL -> stringResource(R.string.shop_locked, offer.level)
                ExpansionCheck.AT_MAX_SIZE -> stringResource(R.string.bag_shelf_max)
                ExpansionCheck.NEEDS_COINS, ExpansionCheck.READY -> "🪙 ${offer.price}"
            },
            faded = offer.check == ExpansionCheck.NEEDS_COINS,
        )
        // With none left the line stays, empty, so that the thing stands level with its neighbours.
        ShelfNote(if (offer.remaining > 0) stringResource(R.string.bag_board_remaining, offer.remaining) else "")
    }
}

@Composable
private fun lockedText(item: GardenItem): String = when (item.unlock) {
    // Short enough for the shelf's tag; the card says how many pages (shop_card_pages).
    is UnlockCondition.CollectionPages -> stringResource(R.string.shop_locked_pages)
    else -> stringResource(R.string.shop_locked, item.unlockLevel)
}

/** Test tag of the purse at the top right. */
const val COIN_PILL_TAG = "shop_coin_pill"

/** The counter along the bottom: the day's coin bonus, and what was last said at it. */
@Composable
private fun Counter(message: ShopMessage?, bonusLabel: String, bonusEnabled: Boolean, onBonus: () -> Unit, onResting: () -> Unit, modifier: Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MessageLine(message)
        // Resting, it is a carved board of the counter's own colours that still answers a tap.
        if (bonusEnabled) {
            WoodButton(text = bonusLabel, onClick = onBonus, modifier = Modifier.fillMaxWidth())
        } else {
            CarvedButton(text = bonusLabel, onClick = onResting, modifier = Modifier.fillMaxWidth().testTag(BONUS_RESTING_TAG))
        }
    }
}

/**
 * What was said at the counter, in a line whose room is always kept, said or not: a message
 * coming or going never moves the card or the buttons round it.
 */
@Composable
private fun MessageLine(message: ShopMessage?) {
    // It fades away rather than vanishes, so it keeps showing the last thing said while it leaves.
    var last by remember { mutableStateOf(message) }
    if (message != null) last = message
    Box(modifier = Modifier.fillMaxWidth().height(MESSAGE_LINE_HEIGHT).testTag(MESSAGE_LINE_TAG), contentAlignment = Alignment.CenterStart) {
        AnimatedVisibility(visible = message != null, enter = fadeIn(), exit = fadeOut(tween(MESSAGE_FADE_MILLIS))) {
            last?.let { said ->
                // On a paper tag, in dark ink: the line lies on wood at the counter and on parchment on a card.
                Surface(shape = RoundedCornerShape(6.dp), color = GardenColors.Cream, shadowElevation = 1.dp) {
                    Text(
                        text = said.text,
                        color = if (said.good) GardenColors.Ink else MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

private const val MESSAGE_FADE_MILLIS = 600

/** The height kept for the line of what was said, one line of body text on its tag. */
private val MESSAGE_LINE_HEIGHT = 32.dp

/** Test tag of the bonus's board while it cannot be had. */
const val BONUS_RESTING_TAG = "shop_bonus_resting"

/** Test tag of the line of what was said. */
const val MESSAGE_LINE_TAG = "shop_message_line"

/** Test tag of how many of a thing are in the bag, on the shelf. */
fun heldTag(item: GardenItem): String = "held_${item.itemId}"

/**
 * The card of the thing taken off the shelf: what it is, in the encyclopedia's words, when it
 * grows or what it does, and what it costs, with "buy" or why it cannot be bought yet.
 */
@Composable
private fun ItemCard(thing: ShelfItem, message: ShopMessage?, onBuy: (GardenItem) -> Unit, onPutBack: () -> Unit) {
    val item = thing.item
    // Short of coins, the card says so itself, just over the button it is about.
    val short = stringResource(R.string.msg_shelf_short)
    ShopCard(
        picture = { ItemIcon(item, 32.sp) },
        heading = {
            Text(itemDisplayName(item), style = MaterialTheme.typography.titleMedium, color = GardenColors.Ink)
            Text(
                text = stringResource(R.string.shop_held, thing.held),
                style = MaterialTheme.typography.labelMedium,
                color = GardenColors.InkSoft,
                modifier = Modifier.testTag(CARD_HELD_TAG),
            )
            if (item.isSymbol) {
                Text(stringResource(R.string.shop_only_one), style = MaterialTheme.typography.labelSmall, color = GardenColors.Leaf)
            }
        },
        words = {
            CollectionEntry.fromObjectId(item.objectId)?.let { entry -> CardProse(stringResource(flavorText(entry))) }
            ItemFacts(item)
        },
        status = message ?: ShopMessage(short, good = true).takeIf { thing.tag == ShelfTag.SHORT_OF_COINS },
        onPutBack = onPutBack,
    ) {
        when (thing.tag) {
            ShelfTag.LOCKED -> CardRest(lockedText(item))
            ShelfTag.OWNED -> CardRest(stringResource(R.string.shop_owned))
            // Stays tappable when the player is short: the tap then explains, and offers the bonus.
            ShelfTag.FOR_SALE, ShelfTag.SHORT_OF_COINS -> BuyButton(
                text = if (thing.free) stringResource(R.string.tutorial_shop_take) else stringResource(R.string.shop_buy, item.price),
                short = thing.tag == ShelfTag.SHORT_OF_COINS,
                onClick = { onBuy(item) },
            )
        }
    }
}

/**
 * The card of more room in the bag: the same card as a thing's, with how many purchases are left
 * where a thing says how many are held.
 */
@Composable
private fun BagCard(offer: BagOffer, message: ShopMessage?, onBuy: () -> Unit, onPutBack: () -> Unit) {
    val status = when (offer.check) {
        ExpansionCheck.NEEDS_COINS -> stringResource(R.string.msg_shelf_short)
        ExpansionCheck.AT_MAX_SIZE -> stringResource(R.string.bag_card_max)
        ExpansionCheck.NEEDS_LEVEL, ExpansionCheck.READY -> null
    }
    ShopCard(
        picture = { Text("🎒", fontSize = 32.sp) },
        heading = {
            Text(stringResource(R.string.bag_shelf_name), style = MaterialTheme.typography.titleMedium, color = GardenColors.Ink)
            Text(
                text = stringResource(R.string.bag_board_remaining, offer.remaining),
                style = MaterialTheme.typography.labelMedium,
                color = GardenColors.InkSoft,
                modifier = Modifier.testTag(CARD_HELD_TAG),
            )
        },
        words = { CardProse(stringResource(R.string.bag_card_text, BagExpansion.STEP)) },
        status = message ?: status?.let { ShopMessage(it, good = true) },
        onPutBack = onPutBack,
    ) {
        when (offer.check) {
            ExpansionCheck.NEEDS_LEVEL -> CardRest(stringResource(R.string.shop_locked, offer.level))
            ExpansionCheck.AT_MAX_SIZE -> CardRest(stringResource(R.string.bag_shelf_max))
            ExpansionCheck.NEEDS_COINS, ExpansionCheck.READY -> BuyButton(
                text = stringResource(R.string.shop_buy, offer.price),
                short = offer.check == ExpansionCheck.NEEDS_COINS,
                onClick = onBuy,
            )
        }
    }
}

/** The card on the counter: picture and [heading], the [words], what is said, and the buttons. */
@Composable
private fun ShopCard(
    picture: @Composable () -> Unit,
    heading: @Composable () -> Unit,
    words: @Composable () -> Unit,
    status: ShopMessage?,
    onPutBack: () -> Unit,
    action: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GardenColors.Parchment,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth().testTag(ITEM_CARD_TAG),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(56.dp).background(GardenColors.Cream, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) { picture() }
                Column(modifier = Modifier.weight(1f)) { heading() }
            }
            words()
            MessageLine(status)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CarvedButton(text = stringResource(R.string.shop_put_back), onClick = onPutBack)
                Spacer(Modifier.weight(1f))
                action()
            }
        }
    }
}

@Composable
private fun CardProse(text: String) {
    Text(asProse(text), style = MaterialTheme.typography.bodyMedium, color = GardenColors.InkSoft)
}

/** Where "buy" would be, why the thing is not for sale. */
@Composable
private fun CardRest(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = GardenColors.InkSoft)
}

@Composable
private fun BuyButton(text: String, short: Boolean, onClick: () -> Unit) {
    WoodButton(text = text, onClick = onClick, modifier = Modifier.alpha(if (short) UNAFFORDABLE_ALPHA else 1f))
}

/**
 * A line or two of what matters when choosing: what a building does, and how a thing that opens
 * with the encyclopedia is opened. (A seed's season is not repeated here: the shelf only holds
 * what is in season, #48.)
 */
@Composable
private fun ItemFacts(item: GardenItem) {
    val facts = buildList {
        (item.unlock as? UnlockCondition.CollectionPages)?.let { add(stringResource(R.string.shop_card_pages, it.pages)) }
        when (StructureEffect.forObjectId(item.objectId)) {
            StructureEffect.WELL -> add(stringResource(R.string.hint_well_effect))
            StructureEffect.HUT -> add(stringResource(R.string.hint_hut_effect))
            StructureEffect.WINDMILL -> add(stringResource(R.string.hint_windmill_effect))
            null -> Unit
        }
    }
    for (fact in facts) Text(fact, style = MaterialTheme.typography.bodySmall, color = GardenColors.Leaf)
}

/** Test tag of a thing on the shelf. */
fun shelfTag(item: GardenItem): String = "shelf_${item.itemId}"

/** Test tag of the card of the thing in hand. */
const val ITEM_CARD_TAG = "shop_item_card"

/** Test tag of how many of the thing in hand are in the bag, on its card. */
const val CARD_HELD_TAG = "shop_card_held"

private const val LOCKED_ALPHA = 0.45f
private const val UNAFFORDABLE_ALPHA = 0.55f

/**
 * How the shop changes from one room to another when a signboard is tapped. Quick, so that the
 * tap feels answered at once, and never two rooms at half strength: that let the room before
 * show through for a moment.
 */
object ShopFades {
    /** The new room fading in over the old one. */
    const val ROOM_IN_MILLIS = 140

    /** The old shelves fading out, before the new ones come in. */
    const val SHELVES_OUT_MILLIS = 70

    const val SHELVES_IN_MILLIS = 130

    /** The new room comes in on top; the old one stays whole underneath until it is covered. */
    fun room(): ContentTransform =
        (fadeIn(tween(ROOM_IN_MILLIS)) togetherWith fadeOut(tween(durationMillis = 1, delayMillis = ROOM_IN_MILLIS)))
            .apply { targetContentZIndex = 1f }

    /** One after the other: out, then in. */
    fun shelves(): ContentTransform =
        fadeIn(tween(SHELVES_IN_MILLIS, delayMillis = SHELVES_OUT_MILLIS)) togetherWith fadeOut(tween(SHELVES_OUT_MILLIS))
}
