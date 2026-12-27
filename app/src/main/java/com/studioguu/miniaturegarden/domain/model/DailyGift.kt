package com.studioguu.miniaturegarden.domain.model

import kotlin.random.Random

/**
 * The day's gift: every number of it, and what the seventh stamp's thing is drawn from, is kept
 * here so that it can be changed in one place.
 */
object DailyGiftTable {
    /** Stamps on one card. */
    const val CARD_SIZE = 7

    /** The coins of the first six days, whatever the level. */
    const val DAY_COINS = 20L

    /** The seventh day adds this much a level to [DAY_COINS]. */
    const val SEVENTH_COINS_PER_LEVEL = 5L

    /** The dearest thing that can come as a gift. */
    const val MAX_PRICE = 200

    /** One kind of thing: first a group is drawn by [weight], then one of its [items], all alike. */
    data class Group(val weight: Int, val amount: Int, val items: List<GardenItem>)

    val GROUPS: List<Group> = listOf(
        Group(weight = 3, amount = 3, items = GardenItem.entries.filter { it.category == ItemCategory.SEED }),
        Group(weight = 2, amount = 3, items = GardenItem.FENCE_KINDS),
        Group(
            weight = 2,
            amount = 3,
            items = listOf(
                GardenItem.TILE_RIVER, GardenItem.GROUND_GRASS, GardenItem.GROUND_PEBBLE, GardenItem.FLOOR_COBBLESTONE,
                GardenItem.GROUND_FLOWERS, GardenItem.GROUND_MOSS, GardenItem.FLOOR_WOOD,
            ),
        ),
        Group(weight = 1, amount = 1, items = GardenItem.ROCK_KINDS),
        Group(weight = 1, amount = 1, items = listOf(GardenItem.DECO_SCARECROW)),
    )

    /** The coins of the [day]th stamp of a card (1 to [CARD_SIZE]) for a player at [level]. */
    fun coins(day: Int, level: Int): Long =
        if (day >= CARD_SIZE) DAY_COINS + SEVENTH_COINS_PER_LEVEL * level else DAY_COINS

    /** Whether [item] may come as a gift to this player in [season]. Only a seed goes by the season. */
    fun allows(item: GardenItem, stats: PlayerStats, season: Season): Boolean =
        item.inShop && item.price <= MAX_PRICE && item.isUnlockedFor(stats) &&
            (item.category != ItemCategory.SEED || item.isInSeason(season))

    /**
     * The seventh stamp's thing, or null when nothing allowed [fits] in the bag. A group with
     * nothing to give is left out of the draw.
     */
    fun draw(stats: PlayerStats, season: Season, random: Random, fits: (itemId: String, amount: Int) -> Boolean): GiftItem? {
        val open = GROUPS.map { group -> group.copy(items = group.items.filter { allows(it, stats, season) && fits(it.itemId, group.amount) }) }
            .filter { it.items.isNotEmpty() }
        if (open.isEmpty()) return null
        var at = random.nextInt(open.sumOf { it.weight })
        val group = open.first { at -= it.weight; at < 0 }
        return GiftItem(group.items[random.nextInt(group.items.size)].itemId, group.amount)
    }

    /**
     * The crop whose picture is stamped: one of [season]'s (those of all year included, open yet or
     * not) that is not on the card already.
     */
    fun drawStamp(season: Season, onCard: List<String>, random: Random): String {
        val crops = GardenItem.entries.filter { it.category == ItemCategory.SEED && it.inShop && it.isInSeason(season) }
        val fresh = crops.filter { it.itemId !in onCard }.ifEmpty { crops }
        return fresh[random.nextInt(fresh.size)].itemId
    }
}

/**
 * The stamp card as kept. It goes by the gifts received, not by the calendar: a day away neither
 * takes a stamp back nor is made up later.
 *
 * @property lastDay the last day ([GameDay]) a gift was received; 0 before the first.
 * @property stamps the crop stamped by each gift of this card ([GardenItem.itemId]), oldest first.
 */
data class DailyGiftCard(val lastDay: Long = 0L, val stamps: List<String> = emptyList()) {
    /** Whether [today]'s gift is still to be had. A day earlier than the last one never is. */
    fun claimable(today: Long): Boolean = today > lastDay

    /** The stamps to show on [today]: a full card stays until the next gift's day, then a new one starts. */
    fun stampsOn(today: Long): List<String> =
        if (stamps.size >= DailyGiftTable.CARD_SIZE && claimable(today)) emptyList() else stamps

    /** [today]'s gift received, with [stamp] on the card; only when [claimable]. */
    fun stamped(today: Long, stamp: String): DailyGiftCard = DailyGiftCard(today, stampsOn(today) + stamp)

    /** A last day later than today (a clock put forward and back) becomes today: the next day's gift comes as usual. */
    fun settled(today: Long): DailyGiftCard = if (lastDay > today) copy(lastDay = today) else this
}
