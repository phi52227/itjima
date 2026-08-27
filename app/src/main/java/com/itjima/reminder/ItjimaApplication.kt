package com.itjima.reminder

import android.app.Application
import com.itjima.reminder.data.AppDatabase
import com.itjima.reminder.data.SettingsStore
import com.itjima.reminder.data.TodoRepository
import com.itjima.reminder.reminder.AlarmScheduler
import com.itjima.reminder.reminder.NotificationHelper

class ItjimaApplication : Application() {

    lateinit var database: AppDatabase
        private set
    lateinit var settingsStore: SettingsStore
        private set
    lateinit var alarmScheduler: AlarmScheduler
        private set
    lateinit var todoRepository: TodoRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        database = AppDatabase.build(this)
        settingsStore = SettingsStore(this)
        alarmScheduler = AlarmScheduler(this, settingsStore)
        todoRepository = TodoRepository(this, database.todoDao(), alarmScheduler)
    }
}
