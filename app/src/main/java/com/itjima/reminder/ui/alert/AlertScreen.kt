package com.itjima.reminder.ui.alert

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.itjima.reminder.ItjimaApplication
import com.itjima.reminder.reminder.SnoozeOption
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AlertScreen(
    todoId: Long,
    onDone: () -> Unit,
) {
    val app = LocalContext.current.applicationContext as ItjimaApplication
    val viewModel: AlertViewModel = viewModel(
        factory = viewModelFactory {
            initializer { AlertViewModel(app.todoRepository, todoId) }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.notAvailable) {
        if (uiState.notAvailable) onDone()
    }

    if (uiState.isLoading || uiState.notAvailable) return

    Scaffold(
        topBar = {
            Row(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(4.dp)) {
                IconButton(onClick = onDone) {
                    Icon(Icons.Default.Close, contentDescription = "닫기")
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "잊지마 리마인드",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .size(86.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(38.dp),
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = uiState.title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Text(
                text = "했나요?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = formatDueInfo(uiState.dueAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = {
                    scope.launch {
                        viewModel.complete()
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(),
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("완료했어요")
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "다시 알림 미루기",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))

            fun onSnooze(option: SnoozeOption) {
                scope.launch {
                    viewModel.snooze(option)
                    onDone()
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                OutlinedButton(onClick = { onSnooze(SnoozeOption.MIN_5) }, modifier = Modifier.weight(1f)) {
                    Text("5분")
                }
                OutlinedButton(onClick = { onSnooze(SnoozeOption.MIN_10) }, modifier = Modifier.weight(1f)) {
                    Text("10분")
                }
            }
            Spacer(Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                OutlinedButton(onClick = { onSnooze(SnoozeOption.MIN_30) }, modifier = Modifier.weight(1f)) {
                    Text("30분")
                }
                OutlinedButton(onClick = { onSnooze(SnoozeOption.HOUR_1) }, modifier = Modifier.weight(1f)) {
                    Text("1시간")
                }
            }
            Spacer(Modifier.height(9.dp))
            OutlinedButton(
                onClick = { onSnooze(SnoozeOption.TOMORROW_MORNING) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("내일 아침")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

private fun formatDueInfo(dueAtMillis: Long?): String {
    if (dueAtMillis == null) return "마감 시각 없음"
    val due = dueAtMillis.toLocalDateTime()
    val now = LocalDateTime.now()
    val timeText = due.format(TIME_FORMATTER)
    return if (due.toLocalDate() == now.toLocalDate()) {
        "마감 오늘 $timeText"
    } else {
        "마감 ${due.monthValue}월 ${due.dayOfMonth}일 (${koreanWeekday(due.dayOfWeek)}) $timeText"
    }
}

private fun koreanWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> "월"
    DayOfWeek.TUESDAY -> "화"
    DayOfWeek.WEDNESDAY -> "수"
    DayOfWeek.THURSDAY -> "목"
    DayOfWeek.FRIDAY -> "금"
    DayOfWeek.SATURDAY -> "토"
    DayOfWeek.SUNDAY -> "일"
}

private fun Long.toLocalDateTime(): LocalDateTime =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()
