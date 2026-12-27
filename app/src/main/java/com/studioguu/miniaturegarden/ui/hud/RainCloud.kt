package com.studioguu.miniaturegarden.ui.hud

import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.data.ads.AdAvailability
import com.studioguu.miniaturegarden.ui.components.pressScale
import com.studioguu.miniaturegarden.ui.components.withTick
import com.studioguu.miniaturegarden.ui.effects.drawCloud
import kotlin.math.PI
import kotlin.math.sin

/**
 * What the cloud among the buttons shows. It says by its look whether a rain can be called:
 * no words and no numbers, nothing to hurry the player.
 *
 * @property calling a rain can be called: a tap asks whether to, the rest answer with [restMessage].
 * @property rain how much of a rain cloud it is, 0 a plain white cloud and 1 the darkest.
 */
enum class RainCloudState(val calling: Boolean, val rain: Float, @param:StringRes val restMessage: Int?) {
    READY(true, 0.75f, null),

    /** Something in the garden is thirsty: a little darker, with a little more rain. */
    PARCHED(true, 1f, null),

    USED_TODAY(false, 0f, R.string.msg_rain_used),
    NOTHING_GROWING(false, 0f, R.string.msg_no_growing_plants),
    NO_AD(false, 0f, R.string.msg_reward_unavailable);

    /** How it looks: while it is being [introducing]d it is the rain cloud the words speak of, whatever it can do. */
    fun look(introducing: Boolean): RainCloudState = if (introducing && !calling) READY else this

    companion object {
        fun of(rainsLeft: Int, growing: Boolean, thirsty: Boolean, ads: AdAvailability): RainCloudState = when {
            rainsLeft <= 0 -> USED_TODAY
            !growing -> NOTHING_GROWING
            ads == AdAvailability.UNAVAILABLE -> NO_AD
            thirsty -> PARCHED
            else -> READY
        }
    }
}

/** How the cloud moves and rains. Pure, so that it can be looked at without a screen. */
object RainCloudLook {
    /** How far it drifts up and down, in dp, and how long that takes. */
    const val BOB_DP = 1f
    const val BOB_MILLIS = 5_600L

    /** How long each drop's round is, and the share of it it spends falling: the rest it is not there. */
    const val DROP_MILLIS = 3_400L
    const val DROP_SHARE = 0.34f

    /** How far the cloud has drifted at [millis], -1 to 1. */
    fun bobAt(millis: Long): Float = sin(2.0 * PI * millis / BOB_MILLIS).toFloat()

    /** A drop falling at [fall] of the way down, at [across] of the cloud's width, [alpha] solid. */
    data class Drop(val across: Float, val fall: Float, val alpha: Float)

    /** Where the drops start across the cloud, and when, as shares of a round. */
    private val DROPS = listOf(0.34f to 0.0f, 0.62f to 0.37f, 0.48f to 0.71f, 0.27f to 0.52f, 0.72f to 0.18f)

    /** The drops in the air at [millis]: three from a cloud of [rain] up to 0.75, five from a darker one, none from a white one. */
    fun dropsAt(millis: Long, rain: Float): List<Drop> {
        if (rain <= 0.05f) return emptyList()
        val count = if (rain > 0.9f) DROPS.size else 3
        return DROPS.take(count).mapNotNull { (across, start) ->
            val round = (millis.toFloat() / DROP_MILLIS + start) % 1f
            if (round > DROP_SHARE) return@mapNotNull null
            val fall = round / DROP_SHARE
            Drop(across, fall, (1f - fall) * rain.coerceAtMost(1f))
        }
    }

    /** The thin streaks under the cloud: where across it, and how long, as shares of the cloud's height. */
    val STREAKS = listOf(0.32f to 0.16f, 0.45f to 0.22f, 0.58f to 0.18f, 0.7f to 0.14f)

    private val WHITE = Color(0xFFF4F5F6)

    /** The rain cloud's two blues: dark enough to stand out against an evening's orange sky. */
    private val READY_BLUE = Color(0xFF56718D)
    private val PARCHED_BLUE = Color(0xFF425872)
    private val STREAK = Color(0xFF4696D7)

    /** The thin white edge round each streak and drop. */
    val rainEdge: Color = Color.White.copy(alpha = 0.9f)

    /** How much of a rain cloud it is at [rain] on the way from white to the ready one, 0 to 1. */
    private fun cloudiness(rain: Float): Float = (rain / RainCloudState.READY.rain).coerceIn(0f, 1f)

    /** The cloud's colour at [rain], under the light of the time of day ([tint]). */
    fun colourOf(rain: Float, tint: Color): Color {
        val ready = RainCloudState.READY.rain
        val own = if (rain <= ready) {
            lerp(WHITE, READY_BLUE, cloudiness(rain))
        } else {
            lerp(READY_BLUE, PARCHED_BLUE, ((rain - ready) / (RainCloudState.PARCHED.rain - ready)).coerceIn(0f, 1f))
        }
        return lit(own, tint, WHITE_LIGHT + (RAIN_LIGHT - WHITE_LIGHT) * cloudiness(rain))
    }

    /**
     * What sets it off from whatever lies behind it, being no bigger than a button now: a faint
     * shadow round a white cloud, and a clear white edge round a dark one.
     */
    fun rimColour(rain: Float): Color = lerp(Color.Black.copy(alpha = 0.16f), Color.White.copy(alpha = 0.95f), cloudiness(rain))

    /** The rain's colour, under a little of the same light. */
    fun rainColour(tint: Color): Color = lit(STREAK, tint, RAIN_LIGHT)

    /** How much of the scene's light a white cloud takes: not all, or at night it is lost in the sky. */
    private const val WHITE_LIGHT = 0.7f

    /** A rain cloud and its rain take only a little, so that the evening's orange does not wash their blue into the sky. */
    private const val RAIN_LIGHT = 0.25f

    /** The screen's buttons are not under the scene's light: the cloud, being a cloud, takes it itself. */
    private fun lit(colour: Color, tint: Color, share: Float): Color = lerp(colour, tint.copy(alpha = 1f), tint.alpha * share)
}

/** The size of the picture, in sp like the emoji of the buttons round it, which it keeps up with. */
private val CLOUD_SIZE = 30.sp

/** What a button of the column takes up round its emoji: a Material text button's sizes. */
private val BUTTON_MIN_WIDTH = 58.dp
private val BUTTON_MIN_HEIGHT = 48.dp

/** Test tag of the rain cloud. */
const val RAIN_CLOUD_TAG = "rain_cloud"

/**
 * The cloud that calls the rain, at the head of the buttons down the right-hand edge and of a
 * size with them. It changes colour slowly, as a cloud would, and rains and drifts a little.
 *
 * @param tint the light of the time of day over the scene.
 */
@Composable
fun RainCloud(state: RainCloudState, tint: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val rain by animateFloatAsState(state.rain, tween(CLOUD_CHANGE_MILLIS), label = "rain")
    val time by rememberInfiniteTransition(label = "cloud").animateFloat(
        initialValue = 0f,
        targetValue = CLOCK_ROUND_MILLIS.toFloat(),
        animationSpec = infiniteRepeatable(tween(CLOCK_ROUND_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "clock",
    )
    val press = remember { MutableInteractionSource() }
    val name = stringResource(R.string.reward_rain_button)
    Box(
        modifier
            .defaultMinSize(BUTTON_MIN_WIDTH, BUTTON_MIN_HEIGHT)
            .pressScale(press)
            .clickable(interactionSource = press, indication = null, role = Role.Button, onClick = withTick(onClick))
            .semantics { contentDescription = name }
            .testTag(RAIN_CLOUD_TAG)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(with(LocalDensity.current) { CLOUD_SIZE.toDp() })) {
            val millis = time.toLong()
            val centre = Offset(size.width / 2f, size.height * 0.42f + RainCloudLook.bobAt(millis) * RainCloudLook.BOB_DP.dp.toPx())
            val rainColour = RainCloudLook.rainColour(tint)
            val foot = centre.y + size.height * 0.2f
            val thin = STREAK_WIDTH.toPx()
            val edge = RAIN_EDGE.toPx()
            val white = RainCloudLook.rainEdge
            // Each line over a wider white one, which edges it.
            fun rainLine(from: Offset, to: Offset, width: Float, alpha: Float) {
                drawLine(white.copy(alpha = white.alpha * alpha), from, to, width + 2 * edge, StrokeCap.Round)
                drawLine(rainColour.copy(alpha = alpha), from, to, width, StrokeCap.Round)
            }
            for ((across, length) in RainCloudLook.STREAKS) {
                val x = size.width * across
                rainLine(Offset(x, foot), Offset(x - 2f, foot + size.height * length), thin, 0.85f * rain)
            }
            for (drop in RainCloudLook.dropsAt(millis, rain)) {
                val y = foot + size.height * (0.1f + 0.3f * drop.fall)
                val x = size.width * drop.across
                rainLine(Offset(x, y), Offset(x - 1f, y + 2.5.dp.toPx()), thin * 1.3f, drop.alpha)
            }
            val radius = size.width * 0.29f
            drawCloud(centre, radius * 1.13f, RainCloudLook.rimColour(rain))
            drawCloud(centre, radius, RainCloudLook.colourOf(rain, tint).copy(alpha = 0.96f))
        }
    }
}

private val STREAK_WIDTH = 1.5.dp
private val RAIN_EDGE = 0.6.dp

private const val CLOUD_CHANGE_MILLIS = 900

/** A whole number of bobs and of drops' rounds, for the clock to come round without a jump. */
private val CLOCK_ROUND_MILLIS = (RainCloudLook.BOB_MILLIS * RainCloudLook.DROP_MILLIS / 200L).toInt()
