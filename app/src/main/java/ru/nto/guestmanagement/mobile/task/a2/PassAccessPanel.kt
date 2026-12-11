package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.TestIds
import ru.nto.guestmanagement.mobile.ui.statusColor

@Composable
@NonSkippableComposable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    val current = calculatePassStatus(data.pass, data.scans, timeProvider.now())
    val appearance = StatusAppearance.forStatus(current)
    val color = colorResource(appearance.color)
    OutlinedCard(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(appearance.label),
                modifier = Modifier.testTag(TestIds.PASS_STATUS).statusColor(color),
                color = color,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            if (current == PassStatus.ACTIVE) {
                PassQr(data.pass.qrCode)
            } else {
                Text(
                    text = stringResource(R.string.qr_unavailable),
                    modifier = Modifier.testTag(TestIds.PASS_QR_HIDDEN),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private data class StatusAppearance(val label: Int, val color: Int) {
    companion object {
        fun forStatus(status: PassStatus): StatusAppearance = when (status) {
            PassStatus.ACTIVE -> StatusAppearance(R.string.pass_status_active, R.color.status_active)
            PassStatus.NOT_STARTED -> StatusAppearance(R.string.pass_status_not_started, R.color.status_not_started)
            PassStatus.EXPIRED -> StatusAppearance(R.string.pass_status_expired, R.color.status_expired)
            PassStatus.EXHAUSTED -> StatusAppearance(R.string.pass_status_exhausted, R.color.status_exhausted)
            PassStatus.BLOCKED -> StatusAppearance(R.string.pass_status_blocked, R.color.status_blocked)
        }
    }
}
