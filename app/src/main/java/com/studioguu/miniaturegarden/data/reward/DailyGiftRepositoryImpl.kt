package com.studioguu.miniaturegarden.data.reward

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.studioguu.miniaturegarden.domain.model.DailyGiftCard
import com.studioguu.miniaturegarden.domain.repository.DailyGiftRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * The stamp card, in the rewards' DataStore under keys of its own: the day's reward counts, which
 * are dropped on a new day ([RewardLimitRepositoryImpl]), do not touch them.
 */
@Singleton
class DailyGiftRepositoryImpl @Inject constructor(
    @param:Named(RewardLimitRepositoryImpl.DATA_STORE_NAME) private val dataStore: DataStore<Preferences>,
) : DailyGiftRepository {

    override val card: Flow<DailyGiftCard> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map(::read)

    override suspend fun update(change: (DailyGiftCard) -> DailyGiftCard): DailyGiftCard {
        var before = DailyGiftCard()
        dataStore.edit { prefs ->
            before = read(prefs)
            val after = change(before)
            if (after != before) {
                prefs[LAST_DAY] = after.lastDay
                prefs[STAMPS] = after.stamps.joinToString(SEPARATOR)
            }
        }
        return before
    }

    private fun read(prefs: Preferences) = DailyGiftCard(
        lastDay = prefs[LAST_DAY] ?: 0L,
        stamps = prefs[STAMPS].orEmpty().split(SEPARATOR).filter { it.isNotEmpty() },
    )

    private companion object {
        val LAST_DAY = longPreferencesKey("gift_last_day")
        val STAMPS = stringPreferencesKey("gift_stamps")
        const val SEPARATOR = ","
    }
}
