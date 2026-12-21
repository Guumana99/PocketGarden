package com.studioguu.miniaturegarden.data.asset

import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The wheat's seedling field (plant_wheat_stage1): every plant's foot stands inside the bed. */
class WheatSeedlingsTest {
    private val tools: File = listOf(File("../tools"), File("tools")).first { it.isDirectory }
    private val picture = TestPng.read(File(tools, "raw_assets/plant_wheat_stage1.png"))

    /** Feet as tools/prepare_drawable_art.seat_seedlings wrote them: [x, y] in the picture's pixels. */
    private val feet: List<Pair<Double, Double>> =
        Regex("""\[\s*([\d.]+)\s*,\s*([\d.]+)\s*\]""").findAll(File(tools, "wheat_stage1_feet.json").readText())
            .map { it.groupValues[1].toDouble() to it.groupValues[2].toDouble() }.toList()

    @Test
    fun `every seedling's foot stands in the bed's diamond at the scale it is drawn`() {
        assertEquals(62, feet.size)
        // The picture is 720 px a tile before it is drawn at SHRINKS' share of its size, so the
        // bed (one tile, a diamond 2 wide to 1 deep) is this wide in the picture's pixels.
        val bedWidth = SOURCE_TILE / CropScale.SHRINKS.getValue("plant_wheat")
        val w = picture.width
        // As field_anchor stands the field: on a point a quarter of its width above the front foot.
        val front = feet.maxOf { it.second }
        val centreX = w / 2.0
        val centreY = front - w / 4.0
        for ((x, y) in feet) {
            val inside = abs(x - centreX) / (bedWidth / 2) + abs(y - centreY) / (bedWidth / 4)
            assertTrue("foot ($x, $y) is outside the bed: $inside", inside <= 1.0)
        }
    }

    @Test
    fun `the feet are on the picture's plants`() {
        for ((x, y) in feet) {
            val near = (-3..3).any { dy -> (-3..3).any { dx ->
                val px = (x.toInt() + dx).coerceIn(0, picture.width - 1)
                val py = (y.toInt() + dy).coerceIn(0, picture.height - 1)
                picture.alpha(px, py) > 16
            } }
            assertTrue("no plant at ($x, $y)", near)
        }
        assertEquals(picture.height - 1.0, feet.maxOf { it.second }, 1.0)
    }

    private companion object {
        const val SOURCE_TILE = 720.0
    }
}
