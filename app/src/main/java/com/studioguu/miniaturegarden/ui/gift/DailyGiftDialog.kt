package com.studioguu.miniaturegarden.ui.gift

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.domain.model.DailyGiftTable
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.usecase.DailyGiftClaim
import com.studioguu.miniaturegarden.ui.ItemIcon
import com.studioguu.miniaturegarden.ui.components.DialogAction
import com.studioguu.miniaturegarden.ui.components.popIn
import com.studioguu.miniaturegarden.ui.itemDisplayName
import com.studioguu.miniaturegarden.ui.onboarding.WoodBoard
import com.studioguu.miniaturegarden.ui.theme.GardenColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * What the day's gift's window shows.
 *
 * @property stamps the crops stamped on the card as it stands.
 * @property claimable whether today's gift is still to be had.
 * @property coins today's coins, while it is.
 * @property received what has just been handed over, while this window is open after it.
 * @property bagFull the seventh day's thing had nowhere to go.
 */
data class DailyGiftView(
    val stamps: List<String>,
    val claimable: Boolean,
    val coins: Long,
    val received: DailyGiftClaim.Received? = null,
    val bagFull: Boolean = false,
)

/** The timings of the stamp coming down, in millis. */
object StampMotion {
    const val FALL_MILLIS = 160
    const val SQUASH_MILLIS = 60
    const val SETTLE_MILLIS = 300
    const val RING_MILLIS = 360

    /** From the stamp at rest to the words that say what was received, and from those to the thing. */
    const val WORDS_PAUSE_MILLIS = 250L
    const val ITEM_PAUSE_MILLIS = 450L

    const val START_SCALE = 1.75f
    const val SQUASH_SCALE = 0.86f
    const val BOUNCE_SCALE = 1.07f

    /** The slant of the stamp in [slot], -9 to 9 degrees, always the same for a slot. */
    fun tiltOf(slot: Int): Float = TILTS[slot.mod(TILTS.size)]

    private val TILTS = listOf(-7f, 5f, -3f, 8f, -9f, 4f, -5f)

    /** Whether the device has its animations switched off. */
    fun still(context: Context): Boolean =
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}

/**
 * The day's gift on the gift box's wooden board: today's contents, the card of seven stamps and
 * the buttons. The gift is saved by [onReceive] before anything here moves, so closing part way
 * through loses nothing.
 *
 * @param onStampLanded the stamp has just touched the card: its tap is heard.
 * @param onCoins the coins are told of: theirs is heard.
 */
@Composable
fun DailyGiftDialog(
    view: DailyGiftView,
    onReceive: () -> Unit,
    onDismiss: () -> Unit,
    onStampLanded: () -> Unit = {},
    onCoins: () -> Unit = {},
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val received = view.received
    val still = remember { StampMotion.still(context) }
    // Played once: a window made again (the theme changing, say) shows the result as it is.
    var played by rememberSaveable { mutableStateOf(false) }
    var words by remember { mutableStateOf(played) }
    var thing by remember { mutableStateOf(played) }
    val scale = remember { Animatable(if (played) 1f else StampMotion.START_SCALE) }
    val fall = remember { Animatable(if (played) 1f else 0f) }
    val ring = remember { Animatable(if (played) 1f else 0f) }
    var landed by remember { mutableStateOf(played) }
    val tapSound by rememberUpdatedState(onStampLanded)
    val coinSound by rememberUpdatedState(onCoins)

    LaunchedEffect(received) {
        if (received == null || played) return@LaunchedEffect
        if (still) {
            landed = true
            fall.snapTo(1f)
            scale.snapTo(1f)
            ring.snapTo(1f)
        } else {
            launch { fall.animateTo(1f, tween(StampMotion.FALL_MILLIS, easing = FastOutLinearInEasing)) }
            scale.animateTo(StampMotion.SQUASH_SCALE, tween(StampMotion.FALL_MILLIS, easing = FastOutLinearInEasing))
            landed = true
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            tapSound()
            launch { ring.animateTo(1f, tween(StampMotion.RING_MILLIS)) }
            scale.animateTo(StampMotion.BOUNCE_SCALE, tween(StampMotion.SETTLE_MILLIS / 2))
            scale.animateTo(1f, tween(StampMotion.SETTLE_MILLIS / 2))
            delay(StampMotion.WORDS_PAUSE_MILLIS)
        }
        words = true
        coinSound()
        if (received.item != null && !still) delay(StampMotion.ITEM_PAUSE_MILLIS)
        thing = true
        played = true
    }

    // Until the stamp has landed, the card is as it was.
    val falling = received?.let { it.day - 1 }
    Dialog(onDismissRequest = onDismiss) {
        WoodBoard(
            title = "\uD83C\uDF81 " + stringResource(R.string.daily_gift_title),
            actions = if (view.claimable && received == null) {
                listOf(
                    DialogAction(stringResource(R.string.gift_later), onDismiss, testTag = DAILY_GIFT_LATER_TAG),
                    DialogAction(stringResource(R.string.gift_receive), onReceive, testTag = DAILY_GIFT_RECEIVE_TAG),
                )
            } else {
                listOf(DialogAction(stringResource(R.string.daily_gift_close), onDismiss, testTag = DAILY_GIFT_CLOSE_TAG))
            },
        ) {
            val head = when {
                received != null && words -> stringResource(R.string.daily_gift_received, received.coins)
                received != null -> coinsLine(received.day, received.coins)
                view.claimable -> coinsLine(view.stamps.size + 1, view.coins)
                else -> stringResource(R.string.daily_gift_tomorrow)
            }
            Text(
                text = head,
                color = GardenColors.Ink,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag(DAILY_GIFT_HEAD_TAG),
            )
            Text(
                text = stringResource(R.string.daily_gift_card_title),
                color = GardenColors.InkSoft,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
            )
            StampCard(
                stamps = view.stamps,
                falling = falling,
                landed = landed,
                scale = { scale.value },
                fall = { fall.value },
                ring = { ring.value },
            )
            val item = received?.item?.let { gift -> GardenItem.fromItemId(gift.itemId)?.let { it to gift.amount } }
            if (item != null) {
                // Its room is there from the start, so that the buttons do not move when it comes.
                Box(Modifier.heightIn(min = ITEM_ROOM), contentAlignment = Alignment.Center) {
                    if (thing) {
                        Row(
                            modifier = Modifier.popIn().testTag(DAILY_GIFT_ITEM_TAG),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ItemIcon(item.first, 28.sp)
                            Text(
                                stringResource(R.string.gift_item, itemDisplayName(item.first), item.second),
                                color = GardenColors.Ink,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            if (view.bagFull) {
                Text(stringResource(R.string.msg_inventory_full), color = GardenColors.Ink, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun coinsLine(day: Int, coins: Long): String = stringResource(
    if (day >= DailyGiftTable.CARD_SIZE) R.string.daily_gift_surprise else R.string.daily_gift_coins,
    coins,
)

/** Seven round places, four over three. [falling] is the one being stamped just now. */
@Composable
private fun StampCard(
    stamps: List<String>,
    falling: Int?,
    landed: Boolean,
    scale: () -> Float,
    fall: () -> Float,
    ring: () -> Float,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in (0 until DailyGiftTable.CARD_SIZE).chunked(TOP_ROW)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (slot in row) {
                    val moving = slot == falling
                    val item = stamps.getOrNull(slot)?.let(GardenItem::fromItemId)
                    StampSlot(
                        slot = slot,
                        item = item,
                        pressed = item != null && (!moving || landed),
                        moving = moving,
                        scale = scale,
                        fall = fall,
                        ring = ring,
                    )
                }
            }
        }
    }
}

@Composable
private fun StampSlot(
    slot: Int,
    item: GardenItem?,
    pressed: Boolean,
    moving: Boolean,
    scale: () -> Float,
    fall: () -> Float,
    ring: () -> Float,
) {
    val label = if (item != null) {
        stringResource(R.string.daily_gift_stamped, itemDisplayName(item))
    } else {
        stringResource(R.string.daily_gift_blank)
    }
    Box(
        Modifier.size(SLOT).testTag(dailyStampTag(slot, item != null)).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val line = 2.dp.toPx()
            val radius = size.minDimension / 2f - line
            if (pressed) {
                drawCircle(GardenColors.ParchmentDark, radius)
                drawCircle(GardenColors.Wood, radius, style = Stroke(line))
            } else {
                val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
                drawCircle(GardenColors.InkSoft.copy(alpha = 0.6f), radius, style = Stroke(line, pathEffect = dash))
            }
            if (moving) {
                // The shadow draws in under the stamp as it comes down.
                val near = fall()
                if (near > 0f && near < 1f) {
                    val wide = size.width * (1.1f - 0.4f * near)
                    drawOval(
                        GardenColors.WoodDark.copy(alpha = 0.3f * near),
                        Offset((size.width - wide) / 2f, size.height * 0.58f),
                        Size(wide, wide * 0.5f),
                    )
                }
                val out = ring()
                if (out > 0f && out < 1f) {
                    drawCircle(GardenColors.Gold.copy(alpha = 1f - out), radius * (1f + 0.5f * out), style = Stroke(3.dp.toPx()))
                }
            }
        }
        if (item != null) {
            ItemIcon(
                item,
                STAMP_SIZE,
                Modifier.graphicsLayer {
                    rotationZ = StampMotion.tiltOf(slot)
                    if (moving) {
                        scaleX = scale()
                        scaleY = scale()
                        translationY = -(1f - fall()) * STAMP_DROP.toPx()
                        alpha = if (fall() > 0f) 1f else 0f
                    }
                },
            )
        } else if (slot == DailyGiftTable.CARD_SIZE - 1) {
            Text("\uD83C\uDF81", fontSize = 22.sp, modifier = Modifier.alpha(0.35f))
        }
    }
}

private const val TOP_ROW = 4
private val SLOT = 52.dp
private val STAMP_SIZE = 28.sp
private val STAMP_DROP = 18.dp
private val ITEM_ROOM = 40.dp

const val DAILY_GIFT_LATER_TAG = "daily_gift_later"
const val DAILY_GIFT_RECEIVE_TAG = "daily_gift_receive"
const val DAILY_GIFT_CLOSE_TAG = "daily_gift_close"
const val DAILY_GIFT_HEAD_TAG = "daily_gift_head"
const val DAILY_GIFT_ITEM_TAG = "daily_gift_item"

/** Test tag of the card's [slot], by whether it holds a stamp. */
fun dailyStampTag(slot: Int, stamped: Boolean): String = "daily_stamp_${slot}_${if (stamped) "on" else "off"}"
