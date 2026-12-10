package com.andesaventura.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.recyclerview.widget.RecyclerView
import com.andesaventura.app.R
import com.andesaventura.app.databinding.ItemPaqueteDestacadoBinding
import com.andesaventura.app.model.Paquete
import java.util.Locale

/** Tarjeta horizontal de un paquete destacado en la pantalla de inicio. */
class PaqueteDestacadoAdapter(
    private val paquetes: List<Paquete>,
    private val onClick: (Paquete) -> Unit
) : RecyclerView.Adapter<PaqueteDestacadoAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPaqueteDestacadoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPaqueteDestacadoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val paquete = paquetes[position]
        with(holder.binding) {
            ivImagen.setImageResource(imagenDe(paquete))
            tvNombre.text = paquete.nombre
            tvDestino.text = paquete.destino
            tvDuracion.text = paquete.duracion
            tvPrecio.text = String.format(Locale.US, "S/ %.2f", paquete.precio)
            root.setOnClickListener { onClick(paquete) }
        }
    }

    override fun getItemCount() = paquetes.size

    companion object {
        /** Imagen de cada paquete. Para usar una foto real, guárdala en res/drawable con el mismo nombre. */
        @DrawableRes
        fun imagenDe(paquete: Paquete): Int = when (paquete.id) {
            1 -> R.drawable.img_camino_inca
            2 -> R.drawable.img_montana_colores
            3 -> R.drawable.img_canon_colca
            4 -> R.drawable.img_huacachina
            5 -> R.drawable.img_laguna_69
            6 -> R.drawable.img_lunahuana
            else -> R.drawable.ic_terrain
        }
    }
}