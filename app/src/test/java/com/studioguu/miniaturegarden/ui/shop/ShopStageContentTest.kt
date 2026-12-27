package com.studioguu.miniaturegarden.ui.shop

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.domain.model.ExpansionCheck
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.model.LevelTable
import com.studioguu.miniaturegarden.domain.model.PlayerStats
import com.studioguu.miniaturegarden.domain.model.Season
import com.studioguu.miniaturegarden.ui.theme.GardenTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The shop as a stage: walking between shops, taking things off the shelf, buying at the counter. */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp")
class ShopStageContentTest {

    @get:Rule
    val compose = createComposeRule()

    private fun text(id: Int, vararg args: Any): String = RuntimeEnvironment.getApplication().getString(id, *args)

    private val stats = PlayerStats(6, LevelTable.xpForLevel(6))

    /** A small shop the test can walk around in; returns what the player did. */
    private class Visit {
        var stage by mutableStateOf(ShopStage.ENTRANCE)
        var inHand by mutableStateOf<GardenItem?>(null)
        var message by mutableStateOf<ShopMessage?>(null)
        val bought = mutableListOf<GardenItem>()
        var left = false
        var rested = false
        var waitedFor: ExpansionCheck? = null
        var offer: ExpansionOffer? = null
        var purseTaps = 0
    }

    private fun open(visit: Visit, coins: Long = 500, ownsSymbol: Boolean = false, held: Map<GardenItem, Int> = emptyMap(), guiding: Boolean = false) {
        compose.setContent {
            val stock = ShopShelves.stock(visit.stage, Season.SPRING, stats, coins, ownsSymbol, held)
            GardenTheme {
                ShopStageContent(
                    stage = visit.stage,
                    shelves = ShopShelves.shelves(stock),
                    coins = coins,
                    season = Season.SPRING,
                    inHand = visit.inHand?.let { item -> stock.firstOrNull { it.item == item } },
                    message = visit.message,
                    bonusLabel = "bonus",
                    bonusEnabled = false,
                    onGoTo = { visit.stage = it; visit.inHand = null },
                    onInspect = { visit.inHand = it },
                    onPutBack = { visit.inHand = null },
                    onBuy = { visit.bought += it },
                    onBonus = {},
                    onBonusResting = { visit.rested = true },
                    expansion = visit.offer,
                    onExpandResting = { visit.waitedFor = it },
                    onLeave = { visit.left = true },
                    guiding = guiding,
                    onCoinTap = { visit.purseTaps++ },
                )
            }
        }
    }

    @Test
    fun `the way in is the seed shop, with its things on the shelves and their prices`() {
        open(Visit())
        compose.onNodeWithTag(SHOP_STAGE_TAG).assertExists()
        compose.onNode(hasText(text(R.string.shop_stage_seeds))).assertExists()
        compose.onNodeWithTag(shelfTag(GardenItem.SEED_TULIP)).performScrollTo().assertExists()
        assertTrue(compose.onAllNodesWithText("🪙 ${GardenItem.SEED_TULIP.price}", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        // No card until something is picked up.
        compose.onNodeWithTag(ITEM_CARD_TAG).assertDoesNotExist()
    }

    @Test
    fun `tapping a thing on the shelf brings its card up, and buying it goes through the counter`() {
        val visit = Visit()
        open(visit)
        compose.onNodeWithTag(shelfTag(GardenItem.SEED_TULIP)).performScrollTo().performClick()
        assertEquals(GardenItem.SEED_TULIP, visit.inHand)
        compose.onNodeWithTag(ITEM_CARD_TAG).assertExists()
        compose.onNodeWithText(text(R.string.shop_buy, GardenItem.SEED_TULIP.price)).performClick()
        assertEquals(listOf(GardenItem.SEED_TULIP), visit.bought)
        // Put back, the card goes again.
        compose.onNodeWithText(text(R.string.shop_put_back)).performClick()
        compose.waitForIdle()
        assertEquals(null, visit.inHand)
        compose.onNodeWithTag(ITEM_CARD_TAG).assertDoesNotExist()
    }

    @Test
    fun `the purse at the top right offers the coin bonus`() {
        val visit = Visit()
        open(visit)
        compose.onNodeWithTag(COIN_PILL_TAG).performClick()
        assertEquals(1, visit.purseTaps)
    }

    @Test
    fun `during the first steps the purse does nothing`() {
        val visit = Visit()
        open(visit, guiding = true)
        compose.onNodeWithTag(COIN_PILL_TAG).performClick()
        assertEquals(0, visit.purseTaps)
    }

    @Test
    fun `the signboards walk to the other shops`() {
        val visit = Visit()
        open(visit)
        compose.onNodeWithText(text(R.string.shop_stage_workshop)).performClick()
        assertEquals(ShopStage.WORKSHOP, visit.stage)
        compose.waitForIdle()
        compose.onNodeWithTag(shelfTag(GardenItem.STRUCT_FENCE)).performScrollTo().assertExists()
        compose.onNodeWithTag(shelfTag(GardenItem.SEED_TULIP)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.shop_stage_sundries)).performClick()
        assertEquals(ShopStage.SUNDRIES, visit.stage)
    }

    @Test
    fun `short of the level, the board for growing the garden says so when tapped`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP; offer = ExpansionOffer(ExpansionCheck.NEEDS_LEVEL, level = 8, price = 3000) }
        open(visit)
        compose.onNodeWithTag(EXPANSION_BOARD_TAG).performClick()
        assertEquals(ExpansionCheck.NEEDS_LEVEL, visit.waitedFor)
        // What lies under the tap is hidden from a screen reader: the tap says its name.
        compose.onNodeWithContentDescription(text(R.string.expand_button)).assertExists()
    }

    @Test
    fun `short of the coins, it says that, and tapped on its pale button too`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP; offer = ExpansionOffer(ExpansionCheck.NEEDS_COINS, level = 8, price = 3000) }
        open(visit)
        compose.onNodeWithText(text(R.string.expand_price, 3000)).performClick()
        assertEquals(ExpansionCheck.NEEDS_COINS, visit.waitedFor)
    }

    @Test
    fun `grown as far as it goes, the board stays, says so, and answers a tap`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP; offer = ExpansionOffer(ExpansionCheck.AT_MAX_SIZE) }
        open(visit)
        assertEquals("✔ めいっぱい", text(R.string.expand_max))
        compose.onNodeWithTag(EXPANSION_BOARD_TAG).performClick()
        assertEquals(ExpansionCheck.AT_MAX_SIZE, visit.waitedFor)
    }

    @Test
    fun `a card of what cannot be paid for says so by its button, and only then`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP; inHand = GardenItem.STRUCT_WELL }
        open(visit, coins = 10)
        compose.onNodeWithText(text(R.string.msg_shelf_short)).assertExists()
    }

    @Test
    fun `a card of what can be paid for has no such word`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP; inHand = GardenItem.STRUCT_WELL }
        open(visit, coins = 5_000)
        compose.onNodeWithText(text(R.string.msg_shelf_short)).assertDoesNotExist()
    }

    @Test
    fun `ready, the board's button does its work and nothing lies over it`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP; offer = ExpansionOffer(ExpansionCheck.READY, level = 8, price = 300) }
        open(visit)
        compose.onNodeWithTag(EXPANSION_BOARD_TAG).performClick()
        assertEquals(null, visit.waitedFor)
    }

    @Test
    fun `the bonus's words count nothing`() {
        assertEquals("💰 臨時ボーナスを受け取る", text(R.string.reward_bonus_button))
    }

    @Test
    fun `a bonus that cannot be had is a board that still answers a tap`() {
        val visit = Visit()
        open(visit)
        compose.onNodeWithTag(BONUS_RESTING_TAG).performClick()
        assertTrue(visit.rested)
    }

    @Test
    fun `the fence on the shelf says how many of all the fences are in the bag`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP }
        open(visit, held = mapOf(GardenItem.STRUCT_FENCE to 2, GardenItem.STRUCT_FENCE_WHITE to 3))
        compose.onNodeWithTag(heldTag(GardenItem.STRUCT_FENCE), useUnmergedTree = true).performScrollTo().assertTextEquals(text(R.string.shop_held, 5))
    }

    @Test
    fun `the cottage that is already the player's has a card without a buy button`() {
        val visit = Visit().apply { stage = ShopStage.WORKSHOP; inHand = GardenItem.STRUCT_COTTAGE }
        open(visit, ownsSymbol = true)
        compose.onNodeWithTag(ITEM_CARD_TAG).assertExists()
        compose.onNodeWithText(text(R.string.shop_buy, GardenItem.STRUCT_COTTAGE.price)).assertDoesNotExist()
        assertTrue(visit.bought.isEmpty())
    }

    @Test
    fun `how many are in the bag shows on the shelf and on the card`() {
        val visit = Visit()
        open(visit, held = mapOf(GardenItem.SEED_TULIP to 3))
        compose.onNodeWithTag(heldTag(GardenItem.SEED_TULIP), useUnmergedTree = true).performScrollTo().assertTextEquals(text(R.string.shop_held, 3))
        compose.onNodeWithTag(heldTag(GardenItem.SEED_MINT), useUnmergedTree = true).performScrollTo().assertTextEquals(text(R.string.shop_held, 0))
        compose.onNodeWithTag(shelfTag(GardenItem.SEED_TULIP)).performScrollTo().performClick()
        compose.onNodeWithTag(CARD_HELD_TAG, useUnmergedTree = true).assertTextEquals(text(R.string.shop_held, 3))
    }

    @Test
    fun `a word said at the counter does not move the card or its buttons`() {
        val visit = Visit().apply { inHand = GardenItem.SEED_TULIP }
        open(visit)
        val buy = text(R.string.shop_buy, GardenItem.SEED_TULIP.price)
        val cardBefore = compose.onNodeWithTag(ITEM_CARD_TAG).getBoundsInRoot()
        val buyBefore = compose.onNodeWithText(buy).getBoundsInRoot()
        visit.message = ShopMessage(text(R.string.shop_bought, "チューリップの種"), good = true)
        compose.waitForIdle()
        compose.onNodeWithText(text(R.string.shop_bought, "チューリップの種")).assertExists()
        assertEquals(cardBefore, compose.onNodeWithTag(ITEM_CARD_TAG).getBoundsInRoot())
        assertEquals(buyBefore, compose.onNodeWithText(buy).getBoundsInRoot())
    }

    @Test
    fun `back to the garden leaves the shop`() {
        val visit = Visit()
        open(visit)
        compose.onNodeWithText(text(R.string.shop_leave)).performClick()
        assertTrue(visit.left)
    }

    @Test
    fun `a touch on the shop's bare parts does not reach the garden under it`() {
        var gardenTaps = 0
        val visit = Visit()
        compose.setContent {
            GardenTheme {
                Box(Modifier.fillMaxSize()) {
                    // The garden's own screen (the level readout and the like), laid under the shop.
                    Box(Modifier.fillMaxSize().testTag("garden_under").clickable { gardenTaps++ })
                    ShopStageContent(
                        stage = visit.stage,
                        shelves = emptyList(),
                        coins = 0,
                        season = Season.SPRING,
                        inHand = null,
                        message = null,
                        bonusLabel = "bonus",
                        bonusEnabled = false,
                        onGoTo = {},
                        onInspect = {},
                        onPutBack = {},
                        onBuy = {},
                        onBonus = {},
                        onLeave = { visit.left = true },
                    )
                }
            }
        }
        // The strip beside "back to the garden", between it and the purse, at the top.
        compose.onNodeWithTag(SHOP_STAGE_TAG).performTouchInput { click(Offset(width / 2f, 40f)) }
        compose.waitForIdle()
        assertEquals(0, gardenTaps)
        // The shop's own buttons still work.
        compose.onNodeWithText(text(R.string.shop_leave)).performClick()
        assertTrue(visit.left)
        assertEquals(0, gardenTaps)
    }
}
