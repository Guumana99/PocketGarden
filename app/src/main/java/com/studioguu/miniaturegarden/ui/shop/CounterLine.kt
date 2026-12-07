package com.studioguu.miniaturegarden.ui.shop

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** How long what was said at the counter stays before it fades. */
const val COUNTER_MESSAGE_MILLIS = 4_000L

/**
 * The line at the counter: a [notice] or a purchase's [feedback], one of the two at most. Whatever
 * is said takes the place of what was there, stays long enough to be read and then goes by itself.
 */
class CounterLine(private val scope: CoroutineScope) {
    private val _notice = MutableStateFlow<ShopNotice?>(null)
    val notice: StateFlow<ShopNotice?> = _notice.asStateFlow()

    private val _feedback = MutableStateFlow<PurchaseFeedback?>(null)
    val feedback: StateFlow<PurchaseFeedback?> = _feedback.asStateFlow()

    private var fading: Job? = null

    fun say(notice: ShopNotice) {
        clear()
        _notice.value = notice
        fadeLater()
    }

    fun say(feedback: PurchaseFeedback) {
        clear()
        _feedback.value = feedback
        fadeLater()
    }

    /** Takes the line down at once. */
    fun clear() {
        // The wait of what was said before must not cut the next one short, the same words or not.
        fading?.cancel()
        _notice.value = null
        _feedback.value = null
    }

    private fun fadeLater() {
        fading = scope.launch {
            delay(COUNTER_MESSAGE_MILLIS)
            _notice.value = null
            _feedback.value = null
        }
    }
}
