package com.andesaventura.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import com.andesaventura.app.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

/** Inicio de sesión con Firebase Authentication (correo y contraseña). */
class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBordesLogin(binding.root)

        binding.btnIngresar.setOnClickListener { validarIngreso() }
        binding.btnIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

    private fun validarIngreso() {
        val correo = binding.etCorreo.text.toString().trim()
        val clave = binding.etPassword.text.toString()
        binding.tilCorreo.error = null
        binding.tilPassword.error = null

        when {
            correo.isEmpty() -> binding.tilCorreo.error = "Ingrese su correo"
            !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> binding.tilCorreo.error = "Correo no válido"
            clave.length < 6 -> binding.tilPassword.error = "Mínimo 6 caracteres"
            else -> iniciarSesion(correo, clave)
        }
    }

    private fun iniciarSesion(correo: String, clave: String) {
        binding.btnIngresar.isEnabled = false
        auth.signInWithEmailAndPassword(correo, clave)
            .addOnSuccessListener {
                startActivity(
                    Intent(this, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
                finish()
            }
            .addOnFailureListener {
                binding.btnIngresar.isEnabled = true
                binding.tilPassword.error = "Usuario o contraseña incorrectos"
                Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show()
            }
    }
}
