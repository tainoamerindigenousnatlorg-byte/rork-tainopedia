package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

fun BigDecimal.money(): String = NumberFormat.getCurrencyInstance(Locale.US).format(this)

@Composable
fun MembershipCategory.priceText(): String = when (kind) {
    MembershipKind.FREE -> stringResource(R.string.kind_free)
    MembershipKind.COMPLIMENTARY -> stringResource(R.string.kind_complimentary)
    MembershipKind.LIFETIME -> stringResource(R.string.price_lifetime, price.money())
    MembershipKind.PAID -> when (basis) {
        PriceBasis.PER_MONTH -> stringResource(R.string.price_month, price.money())
        PriceBasis.PER_YEAR -> stringResource(R.string.price_year, price.money())
        PriceBasis.WHOLE_TERM -> price.money()
    }
}

private val MembershipKind.label: Int
    get() = when (this) {
        MembershipKind.PAID -> R.string.kind_paid
        MembershipKind.LIFETIME -> R.string.kind_lifetime
        MembershipKind.FREE -> R.string.kind_free
        MembershipKind.COMPLIMENTARY -> R.string.kind_complimentary
    }
private val PriceBasis.label: Int
    get() = when (this) {
        PriceBasis.WHOLE_TERM -> R.string.basis_term
        PriceBasis.PER_MONTH -> R.string.basis_month
        PriceBasis.PER_YEAR -> R.string.basis_year
    }

private val priceShape = Regex("\\d*([.,]\\d{0,2})?")

@Composable
fun CalculatorScreen(categoryId: String?) {
    val app = LocalApp.current
    val space = app.catalog.communities.firstOrNull { it.categories.any { c -> c.id == categoryId } }
    val category = space?.categories?.firstOrNull { it.id == categoryId }
    var kind by rememberSaveable { mutableStateOf(category?.kind ?: MembershipKind.PAID) }
    var price by rememberSaveable { mutableStateOf(category?.price?.takeIf { it.signum() > 0 }?.toPlainString() ?: "100.00") }
    var basis by rememberSaveable { mutableStateOf(category?.basis ?: PriceBasis.PER_YEAR) }
    var duration by rememberSaveable { mutableStateOf("1") }
    var unit by rememberSaveable { mutableStateOf(if (category?.basis == PriceBasis.PER_MONTH) DurationUnit.MONTHS else DurationUnit.YEARS) }
    var renewal by rememberSaveable { mutableStateOf(false) }
    val quote = MembershipPricing.quote(kind, price.replace(',', '.').toBigDecimalOrNull(), basis, duration.toBigIntegerOrNull(), unit)
    val paying = kind == MembershipKind.PAID || kind == MembershipKind.LIFETIME

    Page(stringResource(R.string.calculator), if (space != null && category != null) "${space.name.text()} · ${category.name.text()}" else stringResource(R.string.calculator_subtitle), showBack = true) {
        item { ChipRow(MembershipKind.entries, kind, { stringResource(it.label) }) { kind = it; if (it == MembershipKind.LIFETIME) renewal = false } }
        if (kind != MembershipKind.LIFETIME) item { Segmented(listOf(false, true), renewal, { stringResource(if (it) R.string.payment_renewal else R.string.payment_initial) }) { renewal = it } }
        if (paying) item {
            FormField(stringResource(R.string.org_price), price, { if (priceShape.matches(it)) price = it }, keyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        if (kind == MembershipKind.PAID) item { ChipRow(PriceBasis.entries, basis, { stringResource(it.label) }) { basis = it } }
        if (kind != MembershipKind.LIFETIME) {
            item { FormField(stringResource(R.string.duration), duration, { if (it.all { c -> c in '0'..'9' }) duration = it }, keyboard = KeyboardOptions(keyboardType = KeyboardType.Number)) }
            item { Segmented(DurationUnit.entries, unit, { stringResource(if (it == DurationUnit.MONTHS) R.string.months else R.string.years) }) { unit = it } }
        }
        item {
            Card(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.payment_summary), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
                    if (quote == null) Text(stringResource(R.string.calculator_incomplete), style = MaterialTheme.typography.bodyMedium)
                    else {
                        MoneyLine(stringResource(R.string.line_membership), quote.base)
                        MoneyLine(stringResource(R.string.line_fee), quote.platformFee)
                        HorizontalDivider(color = Brand.Hairline)
                        MoneyLine(stringResource(if (renewal) R.string.line_total_renewal else R.string.line_total), quote.total, strong = true)
                    }
                }
            }
        }
        item { Text(stringResource(if (paying) (if (kind == MembershipKind.LIFETIME) R.string.fee_note_lifetime else R.string.fee_note) else R.string.fee_note_free), style = MaterialTheme.typography.bodyMedium, color = Brand.InkSoft) }
        item { Notice(stringResource(R.string.calculator_demo)) }
    }
}

@Composable
fun MoneyLine(label: String, amount: BigDecimal, strong: Boolean = false) {
    val style = if (strong) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), style = style)
        Text(amount.money(), Modifier.weight(1f, fill = false), style = style)
    }
}
