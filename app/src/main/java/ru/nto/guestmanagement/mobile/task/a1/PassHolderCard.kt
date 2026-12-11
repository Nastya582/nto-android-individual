package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter
import java.util.Locale

private val calendarDay = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
private val clockTime = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val firstDay = calendarDay.format(pass.validFrom)
    val lastDay = calendarDay.format(pass.validTo)
    val startTime = clockTime.format(pass.validFrom)
    val endTime = clockTime.format(pass.validTo)
    val period = if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
        stringResource(R.string.pass_valid_same_day, firstDay, startTime, endTime)
    } else {
        stringResource(R.string.pass_valid_range, "$firstDay $startTime", "$lastDay $endTime")
    }
    val entries = pass.maxEntries
    val limit = if (entries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        String.format(Locale.ROOT, stringResource(entryQuantityResource(entries)), entries)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = pass.visitor.fullName,
                    modifier = Modifier.testTag(TestIds.PASS_HOLDER),
                    style = MaterialTheme.typography.headlineSmall,
                )
                val organization = pass.visitor.organization
                if (!organization.isNullOrBlank()) {
                    Text(organization, Modifier.testTag(TestIds.PASS_ORGANIZATION))
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(period, Modifier.testTag(TestIds.PASS_VALID_PERIOD))
                    Text(limit, Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT))
                }
            }
        }
    }
}

private fun entryQuantityResource(count: Int): Int {
    if (count % 100 in 11..14) return R.string.pass_entries_limit_many
    return when (count % 10) {
        1 -> R.string.pass_entries_limit_one
        in 2..4 -> R.string.pass_entries_limit_few
        else -> R.string.pass_entries_limit_many
    }
}
