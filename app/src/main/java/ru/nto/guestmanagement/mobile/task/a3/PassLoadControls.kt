package ru.nto.guestmanagement.mobile.task.a3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassScreenState
import ru.nto.guestmanagement.mobile.ui.TestIds

@Composable
fun PassLoadControls(
    state: PassScreenState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (state == PassScreenState.InitialLoading || state is PassScreenState.Content && state.isRefreshing) {
            LinearProgressIndicator(Modifier.fillMaxWidth().testTag(TestIds.PASS_LOADING))
        }
        when (state) {
            PassScreenState.InitialLoading -> Unit
            is PassScreenState.InitialError -> {
                Text(
                    text = state.message,
                    modifier = Modifier.testTag(TestIds.PASS_ERROR),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                )
                FilledTonalButton(onClick = onRetry, modifier = Modifier.testTag(TestIds.PASS_RETRY)) {
                    Text(stringResource(R.string.action_retry))
                }
            }
            is PassScreenState.Content -> {
                if (!state.isRefreshing && state.isOffline) {
                    Text(stringResource(R.string.offline), Modifier.testTag(TestIds.PASS_OFFLINE))
                }
                TextButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag(TestIds.PASS_REFRESH),
                    enabled = !state.isRefreshing,
                ) {
                    Text(stringResource(R.string.action_refresh))
                }
            }
        }
    }
}
