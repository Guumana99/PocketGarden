package com.studioguu.miniaturegarden.ui.shop

import android.app.Application
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.studioguu.miniaturegarden.R
import com.studioguu.miniaturegarden.domain.model.BagOffer
import com.studioguu.miniaturegarden.domain.model.ExpansionCheck
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.model.LevelTable
import com.studioguu.miniaturegarden.domain.model.PlayerStats
import com.studioguu.miniaturegarden.domain.model.Season
import com.studioguu.miniaturegarden.ui.theme.GardenTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** More room in the bag, standing on the workshop's shelf among the buildings. */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp")
class BagShelfTest {

    @get:Rule
    val compose = createComposeRule()

    private fun text(id: Int, vararg args: Any): String = RuntimeEnvironment.getApplication().getString(id, *args)

    private var inspected = 0
    private var bought = 0

    private fun shelves(level: Int) = ShopShelves.shelves(
        ShopShelves.stock(ShopStage.WORKSHOP, Season.SPRING, PlayerStats(level, LevelTable.xpForLevel(level)), 10_000, ownsSymbol = false),
    )

    private fun open(offer: BagOffer, stage: ShopStage = ShopStage.WORKSHOP, inHand: Boolean = false) {
        compose.setContent {
            GardenTheme {
                ShopStageContent(
                    stage = stage,
                    shelves = shelves(20),
                    coins = 10_000,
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
                    onLeave = {},
                    bag = offer,
                    bagInHand = inHand,
                    onInspectBag = { inspected++ },
                    onBuyBag = { bought++ },
                )
            }
        }
    }

    private fun says(words: String) {
        compose.onNodeWithTag(BAG_SHELF_TAG).performScrollTo().assert(hasText(words, substring = true))
    }

    @Test
    fun `it stands among the things by the level it opens at, and the greenhouse moves one along`() {
        val plain = shelves(20).flatten().map { it.item }
        val rows = ShopShelves.withBag(shelves(20))
        val order = rows.flatten().map { it?.item }
        val at = order.indexOf(null)
        assertEquals(plain, order.filterNotNull())
        assert(plain.take(at).all { it.openingRank <= 6 })
        assert(plain.drop(at).all { it.openingRank > 6 })
        assertEquals(3, rows.size)
        assertEquals(GardenItem.FLOOR_GREENHOUSE, rows[2][1]?.item)
    }

    private fun cardSays(words: String) {
        compose.onNode(hasText(words) and hasAnyAncestor(hasTestTag(ITEM_CARD_TAG))).assertIsDisplayed()
    }

    private fun buyButton(price: Int) = compose.onNode(hasText(text(R.string.shop_buy, price)))

    @Test
    fun `for sale it shows its name, price and how many are left, and a tap takes it off the shelf`() {
        open(BagOffer(ExpansionCheck.READY, price = 1200, remaining = 5))
        says(text(R.string.bag_shelf_name))
        says("🪙 1200")
        says(text(R.string.bag_board_remaining, 5))
        compose.onNodeWithTag(BAG_SHELF_TAG).assertIsDisplayed().performClick()
        assertEquals(1, inspected)
        assertEquals(0, bought)
    }

    @Test
    fun `its card says what it is and how many are left, and buys`() {
        open(BagOffer(ExpansionCheck.READY, price = 2000, remaining = 4), inHand = true)
        cardSays(text(R.string.bag_shelf_name))
        cardSays(text(R.string.bag_board_remaining, 4))
        cardSays(text(R.string.bag_card_text, 8))
        cardSays(text(R.string.shop_put_back))
        buyButton(2000).performClick()
        assertEquals(1, bought)
    }

    @Test
    fun `short of coins, the card says so and the button still answers`() {
        open(BagOffer(ExpansionCheck.NEEDS_COINS, price = 1200, remaining = 5), inHand = true)
        cardSays(text(R.string.msg_shelf_short))
        buyButton(1200).performClick()
        assertEquals(1, bought)
    }

    @Test
    fun `all bought, the card says no more and has no button to buy`() {
        open(BagOffer(ExpansionCheck.AT_MAX_SIZE), inHand = true)
        cardSays(text(R.string.bag_card_max))
        cardSays(text(R.string.bag_shelf_max))
        cardSays(text(R.string.bag_board_remaining, 0))
        compose.onNode(hasText("で買う", substring = true)).assertDoesNotExist()
    }

    @Test
    fun `before its level the card names the level, like any locked thing`() {
        open(BagOffer(ExpansionCheck.NEEDS_LEVEL, price = 1200, remaining = 5), inHand = true)
        cardSays(text(R.string.shop_locked, 6))
        compose.onNode(hasText("で買う", substring = true)).assertDoesNotExist()
    }

    @Test
    fun `no other shop has it`() {
        open(BagOffer(ExpansionCheck.READY, price = 1200, remaining = 5), stage = ShopStage.SUNDRIES)
        compose.onNodeWithTag(BAG_SHELF_TAG).assertDoesNotExist()
    }
}
