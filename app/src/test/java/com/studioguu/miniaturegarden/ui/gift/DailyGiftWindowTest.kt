package com.studioguu.miniaturegarden.ui.gift

import com.studioguu.miniaturegarden.domain.model.GardenProgress
import com.studioguu.miniaturegarden.domain.model.TutorialStep
import com.studioguu.miniaturegarden.domain.model.UserProfile
import com.studioguu.miniaturegarden.domain.usecase.ClaimDailyGiftUseCase
import com.studioguu.miniaturegarden.domain.usecase.FakeDailyGifts
import com.studioguu.miniaturegarden.domain.usecase.FakeGardenRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What "receive" leaves behind for the day's gift's window. */
class DailyGiftWindowTest {

    @Test
    fun `closed before the save is done, the gift is had and nothing is left to play`() = runBlocking {
        val repo = FakeGardenRepository().apply {
            profile = UserProfile(coins = 100L)
            progress = GardenProgress(tutorialStep = TutorialStep.DONE)
        }
        val gifts = FakeDailyGifts()
        val claim = ClaimDailyGiftUseCase(repo, gifts)
        val saving = CompletableDeferred<Unit>()
        var today = 20_000L
        val window = DailyGiftWindow(gifts.card, flowOf(1), flowOf(Unit), { today }) {
            saving.await()
            claim(today)
        }

        val receiving = launch(start = CoroutineStart.UNDISPATCHED) { window.receive() }
        window.close()
        saving.complete(Unit)
        receiving.join()

        assertEquals(120L, repo.profile!!.coins)
        val after = window.view.first()
        assertNull(after.received)
        assertTrue(!after.claimable)
        assertEquals(1, after.stamps.size)
        // The next morning's mark is there without the window being opened.
        today++
        assertTrue(window.view.first().claimable)
    }
}
