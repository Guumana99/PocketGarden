package com.studioguu.miniaturegarden.domain.usecase

import com.studioguu.miniaturegarden.domain.model.BookUnlocks
import com.studioguu.miniaturegarden.domain.model.DailyGiftTable
import com.studioguu.miniaturegarden.domain.model.GiftItem
import com.studioguu.miniaturegarden.domain.model.TutorialStep
import com.studioguu.miniaturegarden.domain.model.adding
import com.studioguu.miniaturegarden.domain.repository.DailyGiftRepository
import com.studioguu.miniaturegarden.domain.repository.GardenRepository
import javax.inject.Inject
import kotlin.random.Random

/** What came of asking for the day's gift. */
sealed interface DailyGiftClaim {
    /** @property day which stamp of the card this was, 1 to [DailyGiftTable.CARD_SIZE]. */
    data class Received(val day: Int, val coins: Long, val item: GiftItem?) : DailyGiftClaim

    /** Today's has been had; nothing changed. */
    data object AlreadyReceived : DailyGiftClaim

    /** The seventh day's thing has nowhere to go; nothing changed, and it can be had later. */
    data object BagFull : DailyGiftClaim
}

/**
 * Hands over the day's gift: the stamp first (one go in its store, so a second tap finds it taken),
 * then the coins and, on the seventh day, the thing, through one signed save.
 */
class ClaimDailyGiftUseCase @Inject constructor(
    private val gardenRepository: GardenRepository,
    private val gifts: DailyGiftRepository,
) {
    suspend operator fun invoke(today: Long, random: Random = Random.Default): DailyGiftClaim =
        gardenRepository.runInTransaction {
            val progress = gardenRepository.getProgress()
            val profile = gardenRepository.getUserProfile()
            // Not during the first steps, nor in their practice garden.
            if (profile == null || progress?.tutorialStep != TutorialStep.DONE) return@runInTransaction DailyGiftClaim.AlreadyReceived
            val card = gifts.update { it.settled(today) }.settled(today)
            if (!card.claimable(today)) return@runInTransaction DailyGiftClaim.AlreadyReceived

            val onCard = card.stampsOn(today)
            val day = onCard.size + 1
            var item: GiftItem? = null
            val slots = gardenRepository.getInventory().filter { it.slotIndex < profile.inventoryCapacity }
            if (day >= DailyGiftTable.CARD_SIZE) {
                val pages = BookUnlocks.kinds(gardenRepository.getCollection(), gardenRepository.getNatureNotes())
                item = DailyGiftTable.draw(profile.stats.copy(collectionPages = pages), progress.season, random) { itemId, amount ->
                    slots.adding(itemId, amount) != null
                } ?: return@runInTransaction DailyGiftClaim.BagFull
            }

            val stamp = DailyGiftTable.drawStamp(progress.season, onCard, random)
            val before = gifts.update { if (it.claimable(today)) it.stamped(today, stamp) else it }
            if (!before.claimable(today)) return@runInTransaction DailyGiftClaim.AlreadyReceived

            val coins = DailyGiftTable.coins(day, profile.playerLevel)
            item?.let { gardenRepository.upsertInventorySlots(slots.adding(it.itemId, it.amount)!!) }
            gardenRepository.saveUserProfile(profile.copy(coins = profile.coins + coins))
            DailyGiftClaim.Received(day, coins, item)
        }
}
