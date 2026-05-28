package com.example.roomio

import android.app.Application

class RoomioApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CloudinaryConfig.init(this)
        NotificationHelper.createChannel(this)
    }
}
