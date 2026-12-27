package com.studioguu.miniaturegarden.domain.model

/**
 * [amount] of [itemId] put into these slots, each kind stacked onto its own or else into the first
 * free slot; null when not all of it fits.
 */
fun List<InventorySlot>.adding(itemId: String, amount: Int): List<InventorySlot>? {
    val slots = toMutableList()
    var left = amount
    while (left > 0) {
        val index = slots.indexOfFirst { !it.isEmpty && it.itemId == itemId && it.amount < InventorySlot.MAX_STACK }
            .takeIf { it >= 0 } ?: slots.indexOfFirst { it.isEmpty }
        if (index < 0) return null
        val slot = slots[index]
        val before = if (slot.isEmpty) 0 else slot.amount
        val taken = minOf(left, InventorySlot.MAX_STACK - before)
        slots[index] = InventorySlot(slot.slotIndex, itemId, before + taken, slots.nextAcquisition())
        left -= taken
    }
    return slots
}
