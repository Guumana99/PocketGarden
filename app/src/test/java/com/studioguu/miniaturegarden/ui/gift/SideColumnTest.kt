package com.studioguu.miniaturegarden.ui.gift

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.studioguu.miniaturegarden.ui.DailyGiftButton
import com.studioguu.miniaturegarden.ui.SIDE_COLUMN_TOP
import com.studioguu.miniaturegarden.ui.SideButton
import com.studioguu.miniaturegarden.ui.hud.QuickActionBar
import com.studioguu.miniaturegarden.ui.hud.RainCloud
import com.studioguu.miniaturegarden.ui.hud.RainCloudState
import com.studioguu.miniaturegarden.ui.theme.GardenTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** On a small screen the column of buttons, the gift's among them, ends above the tool bar. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h640dp")
class SideColumnTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `its foot clears the tool bar at 360 by 640, with room for the system bars`() {
        compose.setContent {
            GardenTheme {
                // A status bar and a three-button navigation bar.
                Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 48.dp)) {
                    Column(
                        Modifier.align(Alignment.TopEnd).padding(top = SIDE_COLUMN_TOP, end = 4.dp).testTag("column"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top,
                    ) {
                        RainCloud(RainCloudState.READY, Color.Transparent, {})
                        for (name in listOf("📖", "✏️", "📷", "📮")) SideButton(name, name) {}
                        DailyGiftButton(claimable = true) {}
                        SideButton("⚙️", "settings") {}
                    }
                    Box(Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth().testTag("bar")) {
                        QuickActionBar(
                            hoeActive = false, bagActive = false, onToggleHoe = {}, canCare = false, fertilizerCost = 0,
                            onFertilize = {}, onFertilizeResting = {}, onOpenInventory = {}, onOpenShop = {}, allows = { true },
                        )
                    }
                }
            }
        }
        val column = compose.onNodeWithTag("column").getBoundsInRoot()
        val bar = compose.onNodeWithTag("bar").getBoundsInRoot()
        for (name in listOf("📖", "✏️", "📷", "📮", "今日のおくりもの", "settings")) {
            compose.onNodeWithContentDescription(name).assertHeightIsAtLeast(48.dp)
        }
        assertTrue("column ends at ${column.bottom}, bar begins at ${bar.top}", column.bottom <= bar.top)
    }
}
