package com.itjima.reminder.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.itjima.reminder.ItjimaApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val todoId = intent.getLongExtra(AlarmScheduler.EXTRA_TODO_ID, -1L)
        if (todoId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = (context.applicationContext as ItjimaApplication).todoRepository
                when (intent.action) {
                    NotificationHelper.ACTION_DONE -> repository.setDone(todoId, true)
                    NotificationHelper.ACTION_SNOOZE -> repository.snooze(todoId, SnoozeOption.MIN_10)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
