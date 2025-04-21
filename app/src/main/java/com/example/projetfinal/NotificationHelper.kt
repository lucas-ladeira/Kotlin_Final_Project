package com.example.projetfinal

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Classe d'aide pour la gestion des notifications.
 */
class NotificationHelper(private val context: Context) {
    // Constantes pour l'identification de la notification et du canal
    companion object {
        const val CHANNEL_ID = "alerts_channel"
        const val NOTIFICATION_ID = 1
    }

    // Création du canal de notification
    init {
        createNotificationChannel()
    }

    // Création du canal de notification
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Sensor alerts"
            val descriptionText =
                "Notifications when temperature exceeds task thresholds"
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    // Affichage d'une notification pour une température trop élevée ou trop basse
    @SuppressLint("MissingPermission")
    fun showTemperatureAlert(crop: Crop, isTooHigh: Boolean) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val message = if (isTooHigh) {
            context.getString(R.string.temp_too_high) + " ${crop.name} (Max: ${crop.maxTemperature}°C)"
        } else {
            context.getString(R.string.temp_too_low) + " ${crop.name} (Min: ${crop.minTemperature}°C)"
        }

        // Construction de la notification
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo)
            .setContentTitle("Temperature alert")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        with(NotificationManagerCompat.from(context)) {
            notify(crop.id, builder.build())
        }
    }

    // Affichage d'une notification pour unehumidité trop élevée ou trop basse
    @SuppressLint("MissingPermission")
    fun showHumidityAlert(crop: Crop, isTooHigh: Boolean) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val message = if (isTooHigh) {
            context.getString(R.string.humidity_too_high) + " ${crop.name} (Max: ${crop.maxHumidity}%)"
        } else {
            context.getString(R.string.humidity_too_low) + " ${crop.name} (Min: ${crop.minHumidity}%)"
        }

        // Construction de la notification
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo)
            .setContentTitle("Temperature alert")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        with(NotificationManagerCompat.from(context)) {
            notify(crop.id, builder.build())
        }
    }
}