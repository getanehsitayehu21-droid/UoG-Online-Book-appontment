package com.example.uogappointment.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.uogappointment.R

class NotificationService(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "appointment_channel",
                "Appointment Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showAppointmentPendingNotification() {
        val notification = NotificationCompat.Builder(context, "appointment_channel")
            .setContentTitle("Appointment Status")
            .setContentText("Your appointment is pending")
            .setSmallIcon(R.drawable.logo) 
            .build()

        notificationManager.notify(1, notification)
    }
}