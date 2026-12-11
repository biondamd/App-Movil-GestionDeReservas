package com.andesaventura.app.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.andesaventura.app.adapter.ReservaAdapter
import com.andesaventura.app.data.ReservaRepository
import com.andesaventura.app.databinding.ActivityReservaDetalleBinding
import com.andesaventura.app.model.EstadoReserva
import com.andesaventura.app.model.Reserva
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ReservaDetalleActivity : BaseActivity() {

    private lateinit var binding: ActivityReservaDetalleBinding
    private var reservaId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReservaDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configurarToolbar(binding.toolbar, "Detalle de reserva")

        reservaId = intent.getIntExtra(EXTRA_RESERVA_ID, 0)
        val reserva = ReservaRepository.obtener(reservaId)
        if (reserva == null) {
            finish()
            return
        }
        mostrar(reserva)

        binding.btnCambiarEstado.setOnClickListener { elegirEstado() }
        binding.btnVerMapa.setOnClickListener {
            startActivity(
                Intent(this, MapaActivity::class.java)
                    .putExtra(EXTRA_TITULO, reserva.puntoEncuentro)
                    .putExtra(EXTRA_LATITUD, reserva.latitud)
                    .putExtra(EXTRA_LONGITUD, reserva.longitud)
            )
        }
        binding.btnLlamar.setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${reserva.telefono}")))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "No hay una app de teléfono disponible", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mostrar(reserva: Reserva) {
        binding.tvCodigo.text = "Reserva N° ${reserva.id}"
        binding.tvInicial.text = reserva.clienteNombre.trim().firstOrNull()?.uppercase() ?: "?"
        binding.tvCliente.text = reserva.clienteNombre
        binding.tvTelefono.text = reserva.telefono
        binding.tvDestino.text = reserva.destino
        binding.tvFecha.text = reserva.fechaViaje
        binding.tvPersonas.text =
            if (reserva.cantidadPersonas == 1) "1 persona" else "${reserva.cantidadPersonas} personas"
        binding.tvPuntoEncuentro.text = reserva.puntoEncuentro
        ReservaAdapter.pintarEstado(binding.chipEstado, reserva.estadoReserva)
    }

    private fun elegirEstado() {
        val estados = EstadoReserva.values()
        MaterialAlertDialogBuilder(this)
            .setTitle("Cambiar estado")
            .setItems(estados.map { it.name }.toTypedArray()) { _, i ->
                ReservaRepository.actualizarEstado(reservaId, estados[i])
                ReservaRepository.obtener(reservaId)?.let { mostrar(it) }
            }
            .show()
    }
}