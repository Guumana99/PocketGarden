package com.studioguu.miniaturegarden.ui.gift

import com.studioguu.miniaturegarden.domain.model.DailyGiftCard
import com.studioguu.miniaturegarden.domain.model.DailyGiftTable
import com.studioguu.miniaturegarden.domain.usecase.DailyGiftClaim
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * What the day's gift's window and its button show, and what "receive" leaves behind for the
 * window. A result is kept only for the window it was asked from: one closed while the gift was
 * still being saved leaves nothing to be played at the next opening.
 *
 * @param ticks looks again at the day, for 5 in the morning with the app left open.
 * @param claim hands over today's gift and saves it.
 */
class DailyGiftWindow(
    private val cards: Flow<DailyGiftCard>,
    private val levels: Flow<Int>,
    private val ticks: Flow<Unit>,
    private val today: () -> Long,
    private val claim: suspend () -> DailyGiftClaim,
) {
    /** What came of the last "receive", and the card as it was then. */
    private val result = MutableStateFlow<Pair<DailyGiftClaim, List<String>>?>(null)

    /** While a claim is being saved the view keeps still: the card changes before the claim is back. */
    private val claiming = MutableStateFlow(false)

    /** How many times the window has been closed. */
    private var closings = 0

    val view: Flow<DailyGiftView> = combine(cards, levels, result, claiming, ticks) { card, level, result, claiming, _ ->
        if (claiming) return@combine null
        val day = today()
        val received = result?.first as? DailyGiftClaim.Received
        val stamps = if (received != null) result.second else card.stampsOn(day)
        DailyGiftView(
            stamps = stamps,
            claimable = received == null && card.claimable(day),
            coins = DailyGiftTable.coins(stamps.size + 1, level),
            received = received,
            bagFull = result?.first == DailyGiftClaim.BagFull,
        )
    }.filterNotNull()

    /** @return what came of it; null when one is already on its way. */
    suspend fun receive(): DailyGiftClaim? {
        if (claiming.value) return null
        claiming.value = true
        val askedFrom = closings
        try {
            val claimed = claim()
            val stamps = cards.first().stamps
            if (closings == askedFrom) result.value = claimed to stamps
            return claimed
        } finally {
            claiming.value = false
        }
    }

    fun close() {
        closings++
        result.value = null
    }
}
