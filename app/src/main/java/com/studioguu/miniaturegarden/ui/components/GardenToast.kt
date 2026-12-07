package com.studioguu.miniaturegarden.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studioguu.miniaturegarden.ui.theme.GardenColors
import com.studioguu.miniaturegarden.ui.theme.filledLines
import kotlinx.coroutines.delay

/** How long a toast of the given length stays up: a base time, plus reading time per character. */
fun toastMillis(text: String): Long =
    (GardenToastState.BASE_MILLIS + text.length * GardenToastState.MILLIS_PER_CHARACTER)
        .coerceAtMost(GardenToastState.MAX_MILLIS)

/**
 * The one short message the garden is currently showing, if any, and those waiting their turn.
 * Several messages from one moment (a few pages ready at once, a creature met as a job is done)
 * are shown one after another, never on top of each other or cutting each other off (#59). The
 * same words are never shown twice in a row: a message already on show or waiting is merged into
 * that one. The queue is short, so that it does not lag behind the play: past [MAX_WAITING], the
 * oldest waiting message gives way.
 */
@Stable
class GardenToastState {
    /** The message on show and a number that changes with every message, even a repeated one. */
    var current by mutableStateOf<Pair<Long, String>?>(null)
        private set
    private val waiting = mutableStateListOf<String>()
    private var nextId = 0L

    /** Messages waiting for the one on show to go. */
    val waitingCount: Int get() = waiting.size

    fun show(text: String) {
        if (current?.second == text || text in waiting) return
        if (current == null && waiting.isEmpty()) {
            current = nextId++ to text
            return
        }
        waiting += text
        while (waiting.size > MAX_WAITING) waiting.removeAt(0)
    }

    /** Puts [text] up at once, in place of the message on show and of any waiting (the shop's way). */
    fun replace(text: String) {
        waiting.clear()
        current = nextId++ to text
    }

    /** Takes every message down. */
    fun clear() {
        waiting.clear()
        current = null
    }

    /** Takes the message with this id down, unless a newer one has replaced it already. */
    fun dismiss(id: Long) {
        if (current?.first == id) current = null
    }

    /** Puts up the next waiting message, once the last one has gone. */
    fun showNext() {
        if (current != null || waiting.isEmpty()) return
        current = nextId++ to waiting.removeAt(0)
    }

    companion object {
        /** Long enough to be read at a glance, short messages included (#49: 1.6 s was too quick). */
        const val BASE_MILLIS = 2_400L
        const val MILLIS_PER_CHARACTER = 55L
        const val MAX_MILLIS = 5_000L

        /** How many messages may wait behind the one on show. */
        const val MAX_WAITING = 2

        /** The pause between one message fading and the next popping in, so that each is seen as its own. */
        const val GAP_MILLIS = 320L
    }
}

/**
 * Shows [state]'s message as a soft, rounded plaque of pale wood that pops in, stays a moment and
 * fades. It is laid over the garden where it is put and takes no room in any layout, so nothing
 * moves when a message comes or goes, and it lets touches through.
 */
@Composable
fun GardenToastHost(state: GardenToastState, modifier: Modifier = Modifier) {
    val current = state.current
    // Keeps the words while the plaque fades away.
    var last by remember { mutableStateOf("") }
    if (current != null) last = current.second
    LaunchedEffect(current?.first) {
        val shown = current ?: return@LaunchedEffect
        delay(toastMillis(shown.second))
        state.dismiss(shown.first)
    }
    // Once the last message has faded, the next one in line comes up after a breath.
    LaunchedEffect(current == null, state.waitingCount) {
        if (current != null || state.waitingCount == 0) return@LaunchedEffect
        delay(GardenToastState.GAP_MILLIS)
        state.showNext()
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = current != null,
            enter = fadeIn() + scaleIn(initialScale = 0.8f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
        ) {
            val shape = RoundedCornerShape(50)
            Text(
                text = last,
                color = GardenColors.Ink,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.filledLines(),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .shadow(elevation = 10.dp, shape = shape, ambientColor = GardenColors.WoodDark, spotColor = GardenColors.WoodDark)
                    // Pale wood, a little see-through, lighter along the top like a planed board.
                    .background(
                        Brush.verticalGradient(
                            listOf(GardenColors.Cream.copy(alpha = 0.95f), GardenColors.ParchmentDark.copy(alpha = 0.92f))
                        ),
                        shape,
                    )
                    .border(1.5.dp, GardenColors.WoodLight, shape)
                    .padding(horizontal = 22.dp, vertical = 11.dp),
            )
        }
    }
}
