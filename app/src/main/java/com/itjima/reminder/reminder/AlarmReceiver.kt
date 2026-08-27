package com.itjima.reminder.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.itjima.reminder.ItjimaApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val todoId = intent.getLongExtra(AlarmScheduler.EXTRA_TODO_ID, -1L)
        val kind = intent.getStringExtra(AlarmScheduler.EXTRA_KIND)?.let { ReminderKind.valueOf(it) }
        if (todoId == -1L || kind == null) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as ItjimaApplication
                val todo = app.database.todoDao().getById(todoId)
                if (todo != null && !todo.isDone) {
                    NotificationHelper.show(context, todo, kind)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
