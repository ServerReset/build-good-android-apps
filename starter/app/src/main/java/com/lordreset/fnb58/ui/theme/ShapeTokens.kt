package com.lordreset.fnb58.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Every corner in the app, derived from ONE value, [Base] - the BLOO `BlooShape` pattern.
 *
 * Change [Base] and the whole app rescales its roundness proportionally: there is no
 * screen, component or shape that keeps a corner of its own. The steps are named by
 * role, not by size, so a component asks for the role it needs:
 *
 *  - concentric nesting: a card is [Large], a panel inside it [Standard], a tile
 *    inside that [Small] - each step one level in, so an inner corner never bulges
 *    against the surface around it (BLOO's nested corners).
 *  - [Pill] is a percentage, for stadium shapes (chips, buttons at rest).
 */
object StudioShape {
    /** The one corner value everything derives from. 16dp keeps BLOO's proportions. */
    val Base = 16.dp

    /** A hairline accent, a drag handle. */
    val Hairline = Base / 8

    /** The smallest visible round: inner badges, thumbnails. */
    val Tiny = Base / 2

    /** The accent scoop on an asymmetric tile (bottom-end). */
    val Scoop = Base * 5 / 8

    /** A tile inside a panel; the segmented control's chosen segment. */
    val Small = Base * 3 / 4

    /** The theme's small shape slot. */
    val SmallPlus = Base * 7 / 8

    /** A panel inside a card; the segmented control's track; a field. */
    val Standard = Base

    /** The theme's medium slot. */
    val Medium = Base * 5 / 4

    /** A card; a gallery section. */
    val Large = Base * 3 / 2

    /** A dialog. */
    val Dialog = Base * 7 / 4

    /** The theme's largeIncreased slot. */
    val Big = Base * 2

    /** A hero surface; the expressive extraLarge slot. */
    val Hero = Base * 9 / 4

    /** The expressive extraLargeIncreased slot. */
    val Huge = Base * 11 / 4

    /** The expressive extraExtraLarge slot; a rounded-square FAB. */
    val Max = Base * 7 / 2

    /** A text field or input well. */
    val Field = 30.dp

    /** A sheet or a large panel. */
    val Sheet = 40.dp

    /** A showcase hero block: the biggest rounded panel in a screen. */
    val Showcase = 52.dp

    /** A calendar cell or a day chip. */
    val Compact = 7.dp

    /** A nested card inside a card. */
    val Nested = 22.dp

    /** A glance panel on a glass sheet. */
    val Glance = 34.dp

    /** A navigation drawer or a rail. */
    val Drawer = 38.dp

    /** A ledger row or a tall tile. */
    val Ledger = 48.dp

    /** Stadium: a percentage, so chips and resting buttons stay pills at any size. */
    const val Pill = 50
}
