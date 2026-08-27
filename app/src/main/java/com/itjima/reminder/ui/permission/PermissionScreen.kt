package com.itjima.reminder.ui.permission

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.itjima.reminder.ItjimaApplication

enum class PermissionContext { ONBOARDING, SETTINGS }

@Composable
fun PermissionScreen(
    context: PermissionContext,
    onDone: () -> Unit,
) {
    val androidContext = LocalContext.current
    val app = androidContext.applicationContext as ItjimaApplication
    val viewModel: PermissionViewModel = viewModel(
        factory = viewModelFactory {
            initializer { PermissionViewModel(app.settingsStore) }
        },
    )

    var notificationsEnabled by remember {
        mutableStateOf(PermissionUtils.areNotificationsEnabled(androidContext))
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = PermissionUtils.areNotificationsEnabled(androidContext)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun closeOnboardingThenLeave() {
        if (context == PermissionContext.ONBOARDING) {
            viewModel.onOnboardingClosed()
        }
        onDone()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        notificationsEnabled = PermissionUtils.areNotificationsEnabled(androidContext)
        if (context == PermissionContext.ONBOARDING) {
            closeOnboardingThenLeave()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        if (context == PermissionContext.SETTINGS) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDone) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로")
                }
                Text(
                    text = "권한 · 배터리 설정",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        } else {
            Spacer(Modifier.height(32.dp))
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.CenterHorizontally),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "알림을 켜주세요",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "'잊지마'는 적어둔 할 일을 제때 다시 띄워주는 앱이에요. " +
                    "알림이 꺼져 있으면 아무것도 알려드릴 수 없어요.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(24.dp))
        }

        PermissionCard(
            icon = Icons.Default.Notifications,
            title = "알림 권한",
            badgeText = if (notificationsEnabled) "허용됨" else "필수",
            description = if (notificationsEnabled) {
                "알림이 정상적으로 켜져 있어요. 문제가 있다면 시스템 설정에서 다시 확인할 수 있어요."
            } else {
                "마감 시각과 확인 리마인드를 보내드리려면 알림 권한이 필요해요."
            },
            buttonText = if (notificationsEnabled) "시스템 설정에서 확인" else "허용하기",
            filledButton = !notificationsEnabled,
            onButtonClick = {
                if (notificationsEnabled) {
                    androidContext.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, androidContext.packageName),
                    )
                } else {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
        )

        Spacer(Modifier.height(16.dp))

        PermissionCard(
            icon = Icons.Default.BatteryChargingFull,
            title = "배터리 최적화 예외",
            badgeText = "권장",
            description = "절전 기능 때문에 알림이 늦게 올 수 있어요. 예외로 설정하면 정확한 시각에 알려드려요.",
            buttonText = "설정 열기",
            filledButton = context == PermissionContext.SETTINGS,
            onButtonClick = {
                try {
                    androidContext.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS))
                } catch (e: ActivityNotFoundException) {
                    // 이 화면은 안내일 뿐이라 설정 화면이 없어도 앱 동작에는 지장이 없습니다.
                }
            },
        )

        if (context == PermissionContext.ONBOARDING) {
            Spacer(Modifier.weight(1f, fill = false))
            Spacer(Modifier.height(24.dp))
            TextButton(
                onClick = { closeOnboardingThenLeave() },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("나중에 하기")
            }
            Spacer(Modifier.height(8.dp))
        } else {
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    badgeText: String,
    description: String,
    buttonText: String,
    filledButton: Boolean,
    onButtonClick: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            if (filledButton) {
                Button(onClick = onButtonClick, modifier = Modifier.fillMaxWidth()) {
                    Text(buttonText)
                }
            } else {
                FilledTonalButton(onClick = onButtonClick, modifier = Modifier.fillMaxWidth()) {
                    Text(buttonText)
                }
            }
        }
    }
}
