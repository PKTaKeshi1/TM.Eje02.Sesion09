package com.ejemplo.eje02sesion09

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

/**
 * Ejercicio 2 – Lab 09 Tecnologías Móviles
 * MainActivity para Firebase Cloud Messaging en KOTLIN
 *
 * Funciones:
 *  - Solicitar permiso de notificaciones (Android 13+)
 *  - Obtener y mostrar el FCM Token del dispositivo
 *  - Suscribirse / desuscribirse a un topic
 *  - Recibir notificaciones push desde la consola de Firebase
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity_FCM"
        private const val TOPIC = "noticias_epis"   // Topic de ejemplo
    }

    // ─── Vistas ─────────────────────────────────────────────────────────────
    private lateinit var tvToken: TextView
    private lateinit var tvEstado: TextView
    private lateinit var btnObtenerToken: Button
    private lateinit var btnSuscribir: Button
    private lateinit var btnDesuscribir: Button
    private lateinit var btnCopiarToken: Button

    // ─── Permiso notificaciones (Android 13+) ────────────────────────────────
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            tvEstado.text = "✅ Permiso de notificaciones concedido"
        } else {
            tvEstado.text = "⚠️ Permiso denegado – las notificaciones no se mostrarán"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Enlazar vistas
        tvToken         = findViewById(R.id.tvToken)
        tvEstado        = findViewById(R.id.tvEstado)
        btnObtenerToken = findViewById(R.id.btnObtenerToken)
        btnSuscribir    = findViewById(R.id.btnSuscribir)
        btnDesuscribir  = findViewById(R.id.btnDesuscribir)
        btnCopiarToken  = findViewById(R.id.btnCopiarToken)

        // Pedir permiso de notificaciones (Android 13+)
        pedirPermisoNotificaciones()

        // Obtener token al arrancar
        obtenerToken()

        // ── Listeners ────────────────────────────────────────────────────────
        btnObtenerToken.setOnClickListener { obtenerToken() }

        btnSuscribir.setOnClickListener {
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC)
                .addOnCompleteListener { task ->
                    val msg = if (task.isSuccessful)
                        "✅ Suscrito al topic: $TOPIC"
                    else
                        "❌ Error al suscribirse"
                    tvEstado.text = msg
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }
        }

        btnDesuscribir.setOnClickListener {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(TOPIC)
                .addOnCompleteListener { task ->
                    val msg = if (task.isSuccessful)
                        "✅ Desuscrito del topic: $TOPIC"
                    else
                        "❌ Error al desuscribirse"
                    tvEstado.text = msg
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }
        }

        btnCopiarToken.setOnClickListener {
            val tokenText = tvToken.text.toString()
            if (tokenText.isNotEmpty() && tokenText != "Obteniendo token…") {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("FCM Token", tokenText))
                Toast.makeText(this, "Token copiado al portapapeles", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ─── Obtener token FCM ───────────────────────────────────────────────────
    private fun obtenerToken() {
        tvToken.text = "Obteniendo token…"
        tvEstado.text = "Cargando…"

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.e(TAG, "Error al obtener token", task.exception)
                tvEstado.text = "❌ Error: ${task.exception?.message}"
                return@addOnCompleteListener
            }
            val token = task.result
            Log.d(TAG, "FCM Token: $token")
            tvToken.text = token
            tvEstado.text = "✅ Token obtenido correctamente"

            // También guardar en prefs
            getSharedPreferences("FCM_PREFS", Context.MODE_PRIVATE)
                .edit().putString("fcm_token", token).apply()
        }
    }

    // ─── Permiso Android 13+ ────────────────────────────────────────────────
    private fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}