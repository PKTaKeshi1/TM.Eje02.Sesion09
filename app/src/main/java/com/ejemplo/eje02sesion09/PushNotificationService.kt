package com.ejemplo.eje02sesion09

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Ejercicio 2 – Lab 09 Tecnologías Móviles
 * Servicio Firebase Cloud Messaging en KOTLIN
 *
 * Maneja:
 *  - onNewToken     → cuando se genera/renueva el token del dispositivo
 *  - onMessageReceived → cuando llega un mensaje push (app en primer o segundo plano)
 */
class PushNotificationService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "PushNotificationService"
        private const val CHANNEL_ID = "fcm_default_channel"
        private const val CHANNEL_NAME = "Notificaciones FCM"
    }

    // ─── Token renovado ──────────────────────────────────────────────────────
    /**
     * Se llama cuando se genera un nuevo token de registro FCM.
     * Aquí puedes enviarlo a tu servidor para enviar notificaciones directas.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "🔑 Nuevo FCM Token: $token")

        // Guardar token en SharedPreferences para mostrarlo en la UI
        val prefs = getSharedPreferences("FCM_PREFS", Context.MODE_PRIVATE)
        prefs.edit().putString("fcm_token", token).apply()

        // TODO: Enviar token a tu servidor backend si lo necesitas
        // sendTokenToServer(token)
    }

    // ─── Mensaje recibido ────────────────────────────────────────────────────
    /**
     * Se llama cuando la app está en PRIMER PLANO y llega un mensaje.
     * Cuando la app está en segundo plano, el sistema muestra la notificación
     * automáticamente sin pasar por aquí.
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "📩 Mensaje recibido de: ${remoteMessage.from}")

        // ── Mensaje de tipo Notificación ─────────────────────────────────────
        remoteMessage.notification?.let { notification ->
            val title = notification.title ?: "Nueva notificación"
            val body  = notification.body  ?: ""
            Log.d(TAG, "Notificación → Título: $title | Cuerpo: $body")
            mostrarNotificacion(title, body)
        }

        // ── Mensaje de tipo Data (payload personalizado) ─────────────────────
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Data payload: ${remoteMessage.data}")
            val title = remoteMessage.data["title"] ?: "Mensaje recibido"
            val body  = remoteMessage.data["body"]  ?: remoteMessage.data.toString()
            mostrarNotificacion(title, body)
        }
    }

    // ─── Mostrar notificación local ──────────────────────────────────────────
    private fun mostrarNotificacion(titulo: String, cuerpo: String) {
        // Intent al pulsar la notificación
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val sonido = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificacionBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(cuerpo)
            .setAutoCancel(true)
            .setSound(sonido)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Canal obligatorio en Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(System.currentTimeMillis().toInt(), notificacionBuilder.build())
    }
}