package com.studioguu.miniaturegarden.domain.usecase

import com.studioguu.miniaturegarden.domain.model.DailyGiftCard
import com.studioguu.miniaturegarden.domain.repository.DailyGiftRepository
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeDailyGifts(start: DailyGiftCard = DailyGiftCard()) : DailyGiftRepository {
    override val card = MutableStateFlow(start)

    override suspend fun update(change: (DailyGiftCard) -> DailyGiftCard): DailyGiftCard {
        val before = card.value
        card.value = change(before)
        return before
    }
}
