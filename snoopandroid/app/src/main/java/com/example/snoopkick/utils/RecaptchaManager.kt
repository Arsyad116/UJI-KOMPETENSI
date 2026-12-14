package com.example.snoopkick.utils

import android.app.Application
import com.example.snoopkick.BuildConfig
import com.google.android.recaptcha.Recaptcha
import com.google.android.recaptcha.RecaptchaAction
import com.google.android.recaptcha.RecaptchaClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeout

object RecaptchaManager {
    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var clientInitialization: Deferred<RecaptchaClient>? = null

    fun initialize(application: Application) {
        synchronized(lock) {
            if (clientInitialization != null) return

            val siteKey = BuildConfig.RECAPTCHA_SITE_KEY.trim()
            clientInitialization = scope.async {
                require(siteKey.isNotEmpty()) {
                    "Atur SNOOPKICK_RECAPTCHA_SITE_KEY pada konfigurasi build Android."
                }
                Recaptcha.fetchClient(application, siteKey)
            }
        }
    }

    suspend fun execute(action: String): String {
        val initialization = synchronized(lock) {
            clientInitialization
        } ?: throw IllegalStateException("Klien CAPTCHA belum diinisialisasi.")

        val client = try {
            withTimeout(CLIENT_INITIALIZATION_TIMEOUT_MS) {
                initialization.await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException(
                "CAPTCHA tidak dapat diinisialisasi: ${e.message ?: "kesalahan tidak diketahui"}",
                e
            )
        }

        return client.execute(
            RecaptchaAction.custom(action),
            timeout = TOKEN_TIMEOUT_MS
        ).getOrElse { throw it }
            .also { token ->
                if (token.isBlank()) {
                    throw IllegalStateException("CAPTCHA menghasilkan token kosong.")
                }
            }
    }

    private const val CLIENT_INITIALIZATION_TIMEOUT_MS = 20_000L
    private const val TOKEN_TIMEOUT_MS = 10_000L
}
