package com.sgu.fleetline.ui.booking.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.sgu.fleetline.data.model.QuoteDto
import com.sgu.fleetline.data.model.QuoteLineDto
import com.sgu.fleetline.data.repo.FleetlineRepository
import com.sgu.fleetline.ui.theme.Dimens
import com.sgu.fleetline.ui.theme.FleetlineTheme
import com.sgu.fleetline.ui.theme.FleetlineType

/**
 * Itemised price summary for the review-booking step.
 *
 * Prefers the server quote (line items plus the total due). When the API did not
 * return a quote for the selected period, falls back to the car's base day rate
 * and refundable deposit so the review never shows an empty price area.
 */
@Composable
fun PriceSummaryCard(
    quote: QuoteDto?,
    periodLabel: String,
    dailyPrice: Long? = null,
    depositAmount: Long? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusCard))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Dimens.space16),
    ) {
        Text(
            text = "Price summary",
            style = FleetlineType.TitleCard,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.space4))
        Text(
            text = periodLabel,
            style = FleetlineType.BodySupporting,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (quote != null) {
            val lines = quote.lines.ifEmpty { fallbackQuoteLines(quote) }
            lines.forEach { line ->
                Spacer(Modifier.height(Dimens.space12))
                PriceRow(
                    label = line.label,
                    amount = line.amount,
                    supporting = if (line.refundable) "Refunded after return" else null,
                )
            }

            Spacer(Modifier.height(Dimens.space12))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(Dimens.space12))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total due",
                    style = FleetlineType.TitleCompact,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = FleetlineRepository.formatIdr(quote.totalDue),
                    style = FleetlineType.TitleCard,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (quote.depositAmount > 0L) {
                Spacer(Modifier.height(Dimens.space4))
                Text(
                    text = "Includes a refundable deposit of " +
                        "${FleetlineRepository.formatIdr(quote.depositAmount)}.",
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            val rate = dailyPrice ?: 0L
            if (rate > 0L) {
                Spacer(Modifier.height(Dimens.space12))
                PriceRow(
                    label = "Rental price",
                    amount = rate,
                    supporting = null,
                    valueSuffix = " / day",
                )
            }
            val deposit = depositAmount ?: 0L
            if (deposit > 0L) {
                Spacer(Modifier.height(Dimens.space12))
                PriceRow(
                    label = "Refundable deposit",
                    amount = deposit,
                    supporting = "Refunded after return",
                )
            }
        }
    }
}

@Composable
private fun PriceRow(
    label: String,
    amount: Long,
    supporting: String?,
    valueSuffix: String = "",
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = FleetlineType.BodyDefault,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (supporting != null) {
                Text(
                    text = supporting,
                    style = FleetlineType.BodySupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = FleetlineRepository.formatIdr(amount) + valueSuffix,
            style = FleetlineType.BodyDefault,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Rebuilds the line items when the API quote omits its own list. */
private fun fallbackQuoteLines(quote: QuoteDto): List<QuoteLineDto> = buildList {
    add(
        QuoteLineDto(
            id = "rental",
            label = "Rental (${quote.days} days)",
            amount = quote.rentalAmount,
        ),
    )
    if (quote.driverFee > 0L) {
        add(
            QuoteLineDto(
                id = "driver_fee",
                label = "Driver (${quote.days} days)",
                amount = quote.driverFee,
            ),
        )
    }
    if (quote.depositAmount > 0L) {
        add(
            QuoteLineDto(
                id = "deposit",
                label = "Refundable deposit",
                amount = quote.depositAmount,
                refundable = true,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FB)
@Composable
private fun PriceSummaryCardPreview() {
    FleetlineTheme {
        PriceSummaryCard(
            quote = QuoteDto(
                days = 2,
                withDriver = true,
                dailyPrice = 100_000,
                rentalAmount = 200_000,
                driverFee = 500_000,
                depositAmount = 10_000_000,
                rentalTotal = 700_000,
                totalDue = 10_700_000,
                lines = listOf(
                    QuoteLineDto(id = "rental", label = "Rental (2 days)", amount = 200_000),
                    QuoteLineDto(id = "driver_fee", label = "Driver (2 days)", amount = 500_000),
                    QuoteLineDto(
                        id = "deposit",
                        label = "Refundable deposit",
                        amount = 10_000_000,
                        refundable = true,
                    ),
                ),
            ),
            periodLabel = "12 Dec 2026 – 14 Dec 2026 · 2 days",
            modifier = Modifier.padding(Dimens.space20),
        )
    }
}
