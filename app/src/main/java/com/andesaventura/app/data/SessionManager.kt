package com.andesaventura.app.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth

/**
 * Sesión del usuario con Firebase Authentication.
 * Firebase guarda la sesión en el dispositivo, así que se mantiene iniciada al reabrir la app.
 */
class SessionManager(@Suppress("UNUSED_PARAMETER") context: Context) {
    private val auth = FirebaseAuth.getInstance()

    val usuario: String? get() = auth.currentUser?.let { it.displayName?.ifBlank { null } ?: it.email }
    val correo: String? get() = auth.currentUser?.email
    val haySesion: Boolean get() = auth.currentUser != null

    fun cerrar() = auth.signOut()
}
