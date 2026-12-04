package com.andesaventura.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import com.andesaventura.app.databinding.ActivityRegistroBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/** Registro de usuario: crea la cuenta en Firebase Auth y guarda su perfil en Firestore. */
class RegistroActivity : BaseActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBordesLogin(binding.root)

        binding.btnRegistrar.setOnClickListener { registrar() }
        binding.btnIrLogin.setOnClickListener { finish() }
    }

    private fun registrar() {
        val nombre = binding.etNombre.text.toString().trim()
        val correo = binding.etCorreo.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()
        val clave = binding.etPassword.text.toString()
        val confirmar = binding.etConfirmar.text.toString()

        binding.tilNombre.error = if (nombre.length < 3) "Ingrese su nombre completo" else null
        binding.tilCorreo.error = if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) "Correo no válido" else null
        binding.tilTelefono.error = if (!telefono.matches(Regex("9\\d{8}"))) "Celular de 9 dígitos que empiece en 9" else null
        binding.tilPassword.error = if (clave.length < 6) "Mínimo 6 caracteres" else null
        binding.tilConfirmar.error = if (confirmar != clave) "Las contraseñas no coinciden" else null

        val valido = listOf(binding.tilNombre, binding.tilCorreo, binding.tilTelefono, binding.tilPassword, binding.tilConfirmar)
            .all { it.error == null }
        if (!valido) return

        binding.btnRegistrar.isEnabled = false
        auth.createUserWithEmailAndPassword(correo, clave)
            .addOnSuccessListener { resultado ->
                val usuario = resultado.user ?: return@addOnSuccessListener
                usuario.updateProfile(userProfileChangeRequest { displayName = nombre })
                val perfil = hashMapOf(
                    "uid" to usuario.uid,
                    "nombre" to nombre,
                    "correo" to correo,
                    "telefono" to telefono,
                    "fechaRegistro" to FieldValue.serverTimestamp()
                )
                db.collection("usuarios").document(usuario.uid).set(perfil)
                    .addOnCompleteListener {
                        Toast.makeText(this, "Cuenta creada. ¡Bienvenido, $nombre!", Toast.LENGTH_LONG).show()
                        startActivity(
                            Intent(this, MainActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        )
                        finish()
                    }
            }
            .addOnFailureListener {
                binding.btnRegistrar.isEnabled = true
                Toast.makeText(this, "No se pudo registrar: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
            }
    }
}
