package com.studioguu.miniaturegarden.domain.usecase

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.studioguu.miniaturegarden.data.reward.DailyGiftRepositoryImpl
import com.studioguu.miniaturegarden.data.reward.RewardLimitRepositoryImpl
import com.studioguu.miniaturegarden.domain.model.DailyGiftCard
import com.studioguu.miniaturegarden.domain.model.DailyGiftTable
import com.studioguu.miniaturegarden.domain.model.GameDay
import com.studioguu.miniaturegarden.domain.model.GardenItem
import com.studioguu.miniaturegarden.domain.model.GardenMap
import com.studioguu.miniaturegarden.domain.model.GardenProgress
import com.studioguu.miniaturegarden.domain.model.InventorySlot
import com.studioguu.miniaturegarden.domain.model.ItemCategory
import com.studioguu.miniaturegarden.domain.model.PlayerStats
import com.studioguu.miniaturegarden.domain.model.RewardType
import com.studioguu.miniaturegarden.domain.model.Season
import com.studioguu.miniaturegarden.domain.model.TutorialStep
import com.studioguu.miniaturegarden.domain.model.UserProfile
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** The day's gift: once a day, the card's seven stamps and what comes with the seventh. */
class DailyGiftTest {

    private val repo = FakeGardenRepository().apply {
        profile = UserProfile(coins = 100L)
        progress = GardenProgress(tutorialStep = TutorialStep.DONE)
        repeat(4) { putSlot(InventorySlot(it)) }
    }
    private val gifts = FakeDailyGifts()
    private val claim = ClaimDailyGiftUseCase(repo, gifts)
    private val day = 20_000L

    private fun receive(today: Long, random: Random = Random(1)) = runBlocking { claim(today, random) }

    private fun sixStamped(season: Season = Season.SPRING) {
        repo.progress = repo.progress!!.copy(season = season)
        val stamps = ArrayList<String>()
        repeat(6) { stamps += DailyGiftTable.drawStamp(season, stamps, Random(it)) }
        gifts.card.value = DailyGiftCard(day - 1, stamps)
    }

    @Test
    fun `once a day, twenty coins through one save`() {
        assertEquals(DailyGiftClaim.Received(1, 20L, null), receive(day))
        assertEquals(120L, repo.profile!!.coins)
        assertEquals(DailyGiftClaim.AlreadyReceived, receive(day))
        assertEquals(120L, repo.profile!!.coins)
        assertEquals(1, repo.profileSaves)
        assertEquals(1, gifts.card.value.stamps.size)
    }

    @Test
    fun `two taps at once give one`() = runBlocking {
        val results = List(2) { async { claim(day) } }.awaitAll()
        assertEquals(1, results.count { it is DailyGiftClaim.Received })
        assertEquals(120L, repo.profile!!.coins)
    }

    @Test
    fun `the day turns at five in the morning`() {
        fun at(hour: Int, minute: Int, date: Int) =
            GameDay.of(LocalDateTime.of(2026, 12, date, hour, minute).toInstant(ZoneOffset.UTC).toEpochMilli(), ZoneOffset.UTC)
        val card = DailyGiftCard(lastDay = at(23, 0, 21))
        assertTrue(!card.claimable(at(4, 59, 22)))
        assertTrue(card.claimable(at(5, 0, 22)))
    }

    @Test
    fun `days away take nothing back and are not made up`() {
        receive(day)
        assertEquals(DailyGiftClaim.Received(2, 20L, null), receive(day + 30))
        assertEquals(DailyGiftClaim.AlreadyReceived, receive(day + 30))
        assertEquals(2, gifts.card.value.stamps.size)
    }

    @Test
    fun `a clock set back gives nothing twice`() {
        receive(day)
        assertEquals(DailyGiftClaim.AlreadyReceived, receive(day - 3))
        assertEquals(120L, repo.profile!!.coins)
    }

    @Test
    fun `a last day ahead of today becomes today, and the next day's gift comes`() {
        gifts.card.value = DailyGiftCard(lastDay = day + 100, stamps = listOf("seed_mint"))
        assertEquals(DailyGiftClaim.AlreadyReceived, receive(day))
        assertEquals(DailyGiftCard(day, listOf("seed_mint")), gifts.card.value)
        assertEquals(DailyGiftClaim.Received(2, 20L, null), receive(day + 1))
    }

    @Test
    fun `not during the first steps`() {
        repo.progress = GardenProgress(tutorialStep = TutorialStep.REVEAL_POST)
        assertEquals(DailyGiftClaim.AlreadyReceived, receive(day))
        assertEquals(100L, repo.profile!!.coins)
    }

    @Test
    fun `the seventh day's coins grow with the level, and a thing comes with them`() {
        for ((level, coins) in listOf(1 to 25L, 5 to 45L, 20 to 120L)) {
            assertEquals(coins, DailyGiftTable.coins(7, level))
            assertEquals(20L, DailyGiftTable.coins(6, level))
        }
        repo.profile = UserProfile(coins = 0L, playerLevel = 5)
        sixStamped()
        val got = receive(day) as DailyGiftClaim.Received
        assertEquals(7, got.day)
        assertEquals(45L, got.coins)
        assertEquals(45L, repo.profile!!.coins)
        val item = got.item!!
        assertEquals(item.amount, repo.slots.values.single { it.itemId == item.itemId }.amount)
    }

    @Test
    fun `the thing is on sale, open to the player, in season if a seed, and not dear`() {
        for (season in Season.entries) for (level in listOf(1, 5, 9, 20)) {
            val stats = PlayerStats(level, 0L)
            repeat(400) {
                val gift = DailyGiftTable.draw(stats, season, Random(it)) { _, _ -> true }!!
                val item = GardenItem.fromItemId(gift.itemId)!!
                assertTrue(item.inShop && item.price <= 200 && item.isUnlockedFor(stats))
                if (item.category == ItemCategory.SEED) assertTrue(item.isInSeason(season))
                assertEquals(if (item in GardenItem.ROCK_KINDS || item == GardenItem.DECO_SCARECROW) 1 else 3, gift.amount)
            }
        }
        // Every group comes up, and the scarecrow only once it is open.
        val drawn = (0 until 2000).map { DailyGiftTable.draw(PlayerStats(20, 0L, collectionPages = 99), Season.SPRING, Random(it)) { _, _ -> true }!!.itemId }.toSet()
        assertTrue("deco_scarecrow" in drawn && "floor_wood" in drawn && "deco_rock" in drawn && "struct_fence_bamboo" in drawn)
    }

    @Test
    fun `with no room the seventh day changes nothing, and can be had once there is`() {
        sixStamped()
        repeat(4) { repo.putSlot(InventorySlot(it, "deco_bench", InventorySlot.MAX_STACK)) }
        val card = gifts.card.value
        assertEquals(DailyGiftClaim.BagFull, receive(day))
        assertEquals(card, gifts.card.value)
        assertEquals(100L, repo.profile!!.coins)
        assertEquals(0, repo.profileSaves)

        repo.putSlot(InventorySlot(0))
        assertNotNull((receive(day) as DailyGiftClaim.Received).item)
    }

    @Test
    fun `a thing with nowhere to go is left out of the draw`() {
        sixStamped()
        repeat(3) { repo.putSlot(InventorySlot(it, "deco_bench", InventorySlot.MAX_STACK)) }
        repo.putSlot(InventorySlot(3, "ground_grass", 96))
        assertEquals("ground_grass", (receive(day) as DailyGiftClaim.Received).item!!.itemId)
        assertNull(DailyGiftTable.draw(PlayerStats(1, 0L), Season.SPRING, Random(1)) { _, _ -> false })
    }

    @Test
    fun `no crop is stamped twice on a card, in any season`() {
        for (season in Season.entries) repeat(100) { seed ->
            val random = Random(seed)
            val stamps = ArrayList<String>()
            repeat(7) { stamps += DailyGiftTable.drawStamp(season, stamps, random) }
            assertEquals(7, stamps.toSet().size)
            assertTrue(stamps.all { GardenItem.fromItemId(it)!!.isInSeason(season) })
        }
    }

    @Test
    fun `stamps stay as they were when the season changes, and the eighth gift starts a new card`() {
        var today = day
        repeat(3) { receive(today++) }
        val spring = gifts.card.value.stamps
        repo.progress = repo.progress!!.copy(season = Season.SUMMER)
        repeat(4) { receive(today++) }
        val full = gifts.card.value
        assertEquals(spring, full.stamps.take(3))
        assertEquals(7, full.stamps.toSet().size)
        // Shown full all the day it was filled, empty from the next.
        assertEquals(full.stamps, full.stampsOn(today - 1))
        assertEquals(emptyList<String>(), full.stampsOn(today))
        assertEquals(DailyGiftClaim.Received(1, 20L, null), receive(today))
        assertEquals(1, gifts.card.value.stamps.size)
    }

    @Test
    fun `the day the first steps end counts as received, and a replay changes nothing`() = runBlocking {
        val now = 1_800_000_000_000L
        val today = GameDay.of(now, ZoneOffset.UTC)
        val leave = LeavePracticeUseCase(repo, FakePractice(), PlaceGiftUseCase(repo, GardenMap.DEFAULT), FakeRewardLimits(), gifts)
        leave.zone = ZoneOffset.UTC
        repo.progress = GardenProgress.NEW_GARDEN
        leave(now, 0L)
        assertTrue(!gifts.card.value.claimable(today))
        assertTrue(gifts.card.value.claimable(today + 1))
        assertEquals(emptyList<String>(), gifts.card.value.stamps)

        val before = DailyGiftCard(today - 2, listOf("seed_mint"))
        gifts.card.value = before
        repo.progress = GardenProgress(tutorialStep = TutorialStep.DONE)
        leave(now, 0L)
        assertEquals(before, gifts.card.value)
        // And someone who came from 1.0.0, with no record, has one from the day of the update.
        assertTrue(DailyGiftCard().claimable(today))
    }

    @get:Rule
    val folder = TemporaryFolder()
    private val job = Job()

    @After
    fun close() = runBlocking { job.cancelAndJoin() }

    @Test
    fun `the card is kept, and a new day's reward counts leave it alone`() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { File(folder.root, "rewards.preferences_pb") }
        val kept = DailyGiftRepositoryImpl(store)
        val limits = RewardLimitRepositoryImpl(store)
        kept.update { it.stamped(day, "seed_mint").stamped(day + 1, "seed_tulip") }
        limits.tryConsume(RewardType.COIN_BONUS, day)
        limits.tryConsume(RewardType.COIN_BONUS, day + 5)
        assertEquals(DailyGiftCard(day + 1, listOf("seed_mint", "seed_tulip")), kept.card.first())
    }
}
