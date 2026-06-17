package com.prodapt.tacticsarena.model

/** Where a unit currently lives. */
enum class Zone { BENCH, BOARD }

/** Board is the player's half: BOARD_ROWS rows x BOARD_COLS columns. */
const val BOARD_ROWS = 4
const val BOARD_COLS = 7
const val BENCH_SIZE = 9

/**
 * An instance of a champion the player owns. Immutable — state changes produce
 * a copy, which keeps Compose snapshots simple and predictable.
 */
data class OwnedUnit(
    val uid: Long,
    val template: ChampionTemplate,
    val star: Int = 1,
    val zone: Zone = Zone.BENCH,
    val slot: Int = 0,   // bench index when zone == BENCH
    val row: Int = 0,    // board row when zone == BOARD
    val col: Int = 0,    // board col when zone == BOARD
    val items: List<String> = emptyList() // equipped item ids (max Items.MAX_PER_UNIT)
) {
    /** Multiplier applied to HP and AD per star level (1 / 1.8 / 3.24). */
    val starMultiplier: Float
        get() = when (star) {
            1 -> 1f
            2 -> 1.8f
            else -> 3.24f
        }

    /** Number of base copies this unit represents (1 / 3 / 9). */
    val copies: Int get() = when (star) { 1 -> 1; 2 -> 3; else -> 9 }

    /** Gold returned when selling. 1-cost refunds full; higher costs lose a little. */
    val sellValue: Int
        get() {
            val raw = template.cost * copies
            return if (template.cost == 1) raw else raw - (copies - 1)
        }
}
