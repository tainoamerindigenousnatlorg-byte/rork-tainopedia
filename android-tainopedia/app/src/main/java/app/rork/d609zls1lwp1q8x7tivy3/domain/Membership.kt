package app.rork.d609zls1lwp1q8x7tivy3.domain

import app.rork.d609zls1lwp1q8x7tivy3.data.DurationUnit
import app.rork.d609zls1lwp1q8x7tivy3.data.MembershipKind
import app.rork.d609zls1lwp1q8x7tivy3.data.PriceBasis
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

data class MembershipQuote(val base: BigDecimal, val platformFee: BigDecimal) {
    val total: BigDecimal = base + platformFee
}

/**
 * The organization's price is never changed. TAINOPEDIA adds 5% on top, paid by the member, on the
 * first payment and on every renewal. Donations and advertising never pass through here.
 */
object MembershipPricing {
    val FEE_RATE: BigDecimal = BigDecimal("0.05")
    private val MONTHS_PER_YEAR = BigDecimal(12)

    /** Returns null when the inputs do not describe a membership yet. Duration has no upper limit. */
    fun quote(kind: MembershipKind, price: BigDecimal?, basis: PriceBasis, duration: BigInteger?, unit: DurationUnit): MembershipQuote? {
        val hasTerm = duration != null && duration.signum() > 0
        val base = when (kind) {
            MembershipKind.FREE, MembershipKind.COMPLIMENTARY -> if (hasTerm) BigDecimal.ZERO else return null
            MembershipKind.LIFETIME -> price ?: return null
            MembershipKind.PAID -> {
                if (price == null || !hasTerm) return null
                val length = BigDecimal(duration)
                when (basis) {
                    PriceBasis.WHOLE_TERM -> price
                    PriceBasis.PER_MONTH -> if (unit == DurationUnit.MONTHS) price * length else price * length * MONTHS_PER_YEAR
                    PriceBasis.PER_YEAR -> if (unit == DurationUnit.YEARS) price * length else (price * length).divide(MONTHS_PER_YEAR, 2, RoundingMode.HALF_UP)
                }
            }
        }.setScale(2, RoundingMode.HALF_UP)
        return MembershipQuote(base, (base * FEE_RATE).setScale(2, RoundingMode.HALF_UP))
    }
}
