package com.example.data.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

// Claves contractuales de Firebase App Check para debug y release
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Configura Firebase App Check antes de inicializar la interfaz o realizar peticiones a Gemini.
 * En compilación Debug persiste de forma síncrona el token recibido en el Intent.
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        // 1. Garantizar que FirebaseApp esté inicializado
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            // 2. Modo Debug: leer token de depuración desde los extras del Intent
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Se utiliza commit() síncrono para evitar condiciones de carrera antes de instalar el proveedor
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "Secreto de depuración de App Check guardado correctamente.")
            } else {
                Log.w(TAG, "No se encontró token de depuración en los extras del Intent.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory instalado.")
        } else {
            // 3. Modo Release: buscar recaptcha_site_key de forma segura
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory instalado.")
                } else {
                    Log.e(TAG, "El recurso recaptcha_site_key está vacío.")
                }
            } else {
                Log.e(TAG, "No se encontró el recurso recaptcha_site_key en el paquete.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Error al inicializar Firebase App Check", e)
    }
}
