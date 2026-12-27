package com.studioguu.miniaturegarden.domain.repository

import com.studioguu.miniaturegarden.domain.model.DailyGiftCard
import kotlinx.coroutines.flow.Flow

/** Keeps the day's gift's stamp card. It belongs to the player, not to a garden: a new garden keeps it. */
interface DailyGiftRepository {

    val card: Flow<DailyGiftCard>

    /** Changes the card in one go, so that two claims cannot both see it unclaimed. @return the card as it was. */
    suspend fun update(change: (DailyGiftCard) -> DailyGiftCard): DailyGiftCard
}
