package app.rork.d609zls1lwp1q8x7tivy3.domain

import app.rork.d609zls1lwp1q8x7tivy3.data.Campaign
import app.rork.d609zls1lwp1q8x7tivy3.data.Slide
import java.math.BigDecimal
import java.time.LocalDate

object Advertising {
    val DAILY_RATE: BigDecimal = BigDecimal("10.00")
    const val BANNER_WIDTH = 1920
    const val BANNER_HEIGHT = 1080
    /** Demonstration value. Administrators will set this on the server. */
    const val SAMPLE_DAILY_SLOTS = 6

    fun total(days: Int): BigDecimal = DAILY_RATE * BigDecimal(days)

    /** Campaigns start and expire purely by their purchased dates, and only once approved. */
    fun activeOn(campaigns: List<Campaign>, date: LocalDate) = campaigns.filter { it.approved && date in it.dates }.sortedBy { it.id }

    fun slotsLeft(campaigns: List<Campaign>, date: LocalDate, slots: Int = SAMPLE_DAILY_SLOTS) = (slots - campaigns.count { date in it.dates }).coerceAtLeast(0)

    /** Every active campaign appears once per loop; [turn] moves the starting place so none always leads. */
    fun slides(cultural: List<Slide>, campaigns: List<Campaign>, date: LocalDate, turn: Int): List<Slide> {
        val active = activeOn(campaigns, date)
        if (active.isEmpty()) return cultural
        val shift = turn.mod(active.size)
        val ads = (active.drop(shift) + active.take(shift)).map { Slide(it.id, it.headline, it.line, it.art, it.destination, sponsored = true) }
        return cultural + ads
    }
}
