package com.studioguu.miniaturegarden.ui.gift

import android.app.Application
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.studioguu.miniaturegarden.domain.model.GiftItem
import com.studioguu.miniaturegarden.domain.usecase.DailyGiftClaim
import com.studioguu.miniaturegarden.ui.DAILY_GIFT_BADGE_TAG
import com.studioguu.miniaturegarden.ui.DailyGiftButton
import com.studioguu.miniaturegarden.ui.theme.GardenTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The day's gift's window, before and after, and its button. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h640dp")
class DailyGiftDialogTest {

    @get:Rule
    val compose = createComposeRule()

    private val six = listOf("seed_mint", "seed_tulip", "seed_rose", "seed_carrot", "seed_nanohana", "seed_lavender")

    private var received = 0
    private var closed = 0
    private var taps = 0
    private var coins = 0
    private var view by mutableStateOf(DailyGiftView(six.take(2), claimable = true, coins = 20L))

    private fun show() = compose.setContent {
        GardenTheme { DailyGiftDialog(view, { received++ }, { closed++ }, { taps++ }, { coins++ }) }
    }

    private fun gone(tag: String) = compose.onNodeWithTag(tag).assertDoesNotExist()

    @Test
    fun `before receiving, today's coins, the card, and two buttons`() {
        show()
        compose.onNodeWithText("🎁 今日のおくりもの").assertIsDisplayed()
        compose.onNodeWithText("🪙 20").assertIsDisplayed()
        compose.onNodeWithText("旬あつめカード").assertIsDisplayed()
        compose.onNodeWithTag(dailyStampTag(0, true)).assertIsDisplayed()
        compose.onNodeWithTag(dailyStampTag(1, true)).assertIsDisplayed()
        for (slot in 2..6) compose.onNodeWithTag(dailyStampTag(slot, false)).assertIsDisplayed()
        // Four over three.
        assertEquals(compose.onNodeWithTag(dailyStampTag(3, false)).getBoundsInRoot().top, compose.onNodeWithTag(dailyStampTag(0, true)).getBoundsInRoot().top)
        assertTrue(compose.onNodeWithTag(dailyStampTag(4, false)).getBoundsInRoot().top > compose.onNodeWithTag(dailyStampTag(0, true)).getBoundsInRoot().top)
        compose.onNodeWithTag(DAILY_GIFT_LATER_TAG).performClick()
        compose.onNodeWithTag(DAILY_GIFT_RECEIVE_TAG).performClick()
        assertEquals(1 to 1, closed to received)
        gone(DAILY_GIFT_CLOSE_TAG)
    }

    @Test
    fun `the seventh day keeps its thing hidden, then shows it after the stamp`() {
        view = DailyGiftView(six, claimable = true, coins = 45L)
        show()
        compose.onNodeWithText("🪙 45 とお楽しみ").assertIsDisplayed()
        gone(DAILY_GIFT_ITEM_TAG)

        view = DailyGiftView(six + "seed_strawberry", false, 20L, DailyGiftClaim.Received(7, 45L, GiftItem("seed_mint", 3)))
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(3_000)
        compose.onNodeWithText("🪙 45 を受け取りました").assertIsDisplayed()
        compose.onNodeWithTag(DAILY_GIFT_ITEM_TAG).assertIsDisplayed()
        compose.onNodeWithTag(dailyStampTag(6, true)).assertIsDisplayed()
        assertEquals(1 to 1, taps to coins)
        compose.onNodeWithTag(DAILY_GIFT_CLOSE_TAG).assertIsDisplayed()
        gone(DAILY_GIFT_RECEIVE_TAG)
    }

    @Test
    fun `with animations off the result is simply there`() {
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        show()
        view = DailyGiftView(six.take(3), false, 20L, DailyGiftClaim.Received(3, 20L, null))
        compose.waitForIdle()
        compose.onNodeWithText("🪙 20 を受け取りました").assertExists()
        assertEquals("no stamp is heard coming down", 0, taps)
        assertEquals(1, coins)
    }

    @Test
    fun `opened again the same day, the card and a word about tomorrow`() {
        view = DailyGiftView(six, claimable = false, coins = 45L)
        show()
        compose.onNodeWithText("また明日、おくりものが届きます").assertIsDisplayed()
        compose.onNodeWithText("とじる").performClick()
        gone(DAILY_GIFT_RECEIVE_TAG)
        gone(DAILY_GIFT_LATER_TAG)
        assertEquals(1, closed)
    }

    @Test
    fun `the button stays when today's has been had, and only its mark goes`() {
        var claimable by mutableStateOf(true)
        var taps = 0
        compose.setContent { GardenTheme { DailyGiftButton(claimable) { taps++ } } }
        compose.onNodeWithTag(DAILY_GIFT_BADGE_TAG, useUnmergedTree = true).assertExists()
        claimable = false
        compose.onNodeWithTag(DAILY_GIFT_BADGE_TAG, useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithContentDescription("今日のおくりもの").performClick()
        assertEquals(1, taps)
    }
}
