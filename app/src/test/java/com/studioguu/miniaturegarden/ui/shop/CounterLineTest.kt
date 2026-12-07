package com.studioguu.miniaturegarden.ui.shop

import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.usecase.ActionResult
import com.studioguu.miniaturegarden.ui.components.GardenToastState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** What is said in the shop goes by itself, and only the newest is said. */
@OptIn(ExperimentalCoroutinesApi::class)
class CounterLineTest {
    private val enlarged = ShopNotice(R.string.msg_bag_enlarged, good = true)
    private val bought = PurchaseFeedback(GardenItem.STRUCT_WELL, ActionResult.SUCCESS)

    @Test
    fun `a notice and a purchase both fade by themselves`() = runTest {
        val line = CounterLine(this)
        line.say(enlarged)
        advanceTimeBy(COUNTER_MESSAGE_MILLIS)
        assertEquals(enlarged, line.notice.value)
        runCurrent()
        assertNull(line.notice.value)

        line.say(bought)
        advanceTimeBy(COUNTER_MESSAGE_MILLIS + 1)
        assertNull(line.feedback.value)
    }

    @Test
    fun `only the newest stands, and the one before does not cut it short`() = runTest {
        val line = CounterLine(this)
        line.say(enlarged)
        advanceTimeBy(3_000)
        line.say(bought)
        assertNull(line.notice.value)
        assertEquals(bought, line.feedback.value)
        advanceTimeBy(3_000)
        assertEquals(bought, line.feedback.value)
        line.say(enlarged)
        assertNull(line.feedback.value)
        advanceTimeBy(3_000)
        line.say(enlarged)
        advanceTimeBy(3_000)
        assertEquals(enlarged, line.notice.value)
        line.clear()
        assertNull(line.notice.value)
    }

    @Test
    fun `in the shop a toast takes the place of the one before and of those waiting`() {
        val toast = GardenToastState()
        toast.show("one")
        toast.show("two")
        toast.replace("three")
        assertEquals("three", toast.current?.second)
        assertEquals(0, toast.waitingCount)
        toast.clear()
        assertNull(toast.current)
    }
}
