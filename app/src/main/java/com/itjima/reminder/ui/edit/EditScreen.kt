package com.itjima.reminder.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.itjima.reminder.ItjimaApplication
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MAX_TITLE_LENGTH = 50

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    todoId: Long,
    onDone: () -> Unit,
) {
    val app = LocalContext.current.applicationContext as ItjimaApplication
    val viewModel: EditViewModel = viewModel(
        factory = viewModelFactory {
            initializer { EditViewModel(app.todoRepository, todoId) }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var title by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }
    var dueAtMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var dueAtError by rememberSaveable { mutableStateOf(false) }
    var initialized by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading && !initialized) {
            title = TextFieldValue(uiState.title)
            dueAtMillis = uiState.dueAt
            initialized = true
        }
    }

    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var pendingDate by remember { mutableStateOf<LocalDate?>(null) }

    fun attemptSave() {
        val trimmed = title.text.trim()
        if (trimmed.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar("할 일 제목을 입력해주세요.") }
            return
        }
        if (dueAtError) {
            val nowText = LocalDateTime.now().format(TIME_FORMATTER)
            scope.launch {
                snackbarHostState.showSnackbar("현재 시각($nowText) 이후로 다시 선택해주세요.")
            }
            return
        }
        scope.launch {
            viewModel.save(trimmed, dueAtMillis)
            onDone()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "할 일 추가" else "할 일 수정") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Default.Close, contentDescription = "닫기")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { attemptSave() },
                        enabled = title.text.isNotBlank(),
                    ) {
                        Text("저장")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) { Snackbar(it) } },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("할 일", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = title,
                onValueChange = { value ->
                    if (value.text.length <= MAX_TITLE_LENGTH) title = value
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("무엇을 해야 하나요?") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                supportingText = {
                    Text(
                        text = "${title.text.length} / $MAX_TITLE_LENGTH",
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )

            Text("마감 시각 (선택)", style = MaterialTheme.typography.labelLarge)
            val currentDueAt = dueAtMillis
            if (currentDueAt == null) {
                OutlinedButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Text(" 마감 시각 추가")
                }
            } else {
                AssistChip(
                    onClick = { showDatePicker = true },
                    label = { Text(formatDueChipText(currentDueAt)) },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                dueAtMillis = null
                                dueAtError = false
                            },
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "마감 시각 제거")
                        }
                    },
                    colors = if (dueAtError) {
                        AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            labelColor = MaterialTheme.colorScheme.error,
                            leadingIconContentColor = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        AssistChipDefaults.assistChipColors()
                    },
                )
                if (dueAtError) {
                    Text(
                        text = "지난 시각은 마감으로 정할 수 없어요.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (!viewModel.isNew) {
                Text(
                    text = "스누즈는 이 화면에 없어요. 알림을 직접 눌렀을 때 뜨는 \"리마인드 확인\" 화면에서 처리해요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = "마감 시각을 비워두면 저장 후 30분 · 1시간 · 3시간 뒤에 \"했는지\" 확인 알림이 와요. " +
                        "마지막으로 다음 날 아침 9시에 한 번 더 알려드려요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (!viewModel.isNew) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Text("이 할 일 삭제", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val todayEpochDay = LocalDate.now().toEpochDay()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueAtMillis ?: System.currentTimeMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val epochDay = utcTimeMillis / 86_400_000L
                    return epochDay >= todayEpochDay
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            pendingDate = Instant.ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            showDatePicker = false
                            showTimePicker = true
                        }
                    },
                ) {
                    Text("다음")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("취소") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val date = pendingDate ?: LocalDate.now()
        val existing = dueAtMillis?.toLocalDateTime()
        val initialHour = existing?.hour ?: LocalDateTime.now().hour
        val initialMinute = existing?.minute ?: 0
        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("시간 선택 · ${date.monthValue}월 ${date.dayOfMonth}일 (${koreanWeekday(date.dayOfWeek)})") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = LocalDateTime.of(
                            date,
                            LocalTime.of(timePickerState.hour, timePickerState.minute),
                        )
                        val pickedMillis = picked.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        dueAtMillis = pickedMillis
                        dueAtError = pickedMillis < System.currentTimeMillis()
                        showTimePicker = false
                    },
                ) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTimePicker = false
                        showDatePicker = true
                    },
                ) {
                    Text("이전")
                }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("이 할 일을 삭제할까요?") },
            text = { Text("삭제하면 예약된 알림도 함께 취소되고, 되돌릴 수 없어요.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        scope.launch {
                            viewModel.delete()
                            onDone()
                        }
                    },
                ) {
                    Text("삭제", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("취소") }
            },
        )
    }
}

private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

private fun formatDueChipText(dueAtMillis: Long): String {
    val due = dueAtMillis.toLocalDateTime()
    val now = LocalDateTime.now()
    val datePart = if (due.toLocalDate() == now.toLocalDate()) {
        "오늘"
    } else {
        "${due.monthValue}월 ${due.dayOfMonth}일"
    }
    return "$datePart (${koreanWeekday(due.dayOfWeek)}) ${due.format(TIME_FORMATTER)}"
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
