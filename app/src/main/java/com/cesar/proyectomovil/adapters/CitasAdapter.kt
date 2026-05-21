package com.cesar.proyectomovil.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cesar.proyectomovil.databinding.ItemCitaBinding
import com.cesar.proyectomovil.models.Cita

class CitasAdapter(
    private var citas: List<Cita>,
    private val isPatient: Boolean,
    private val showDelete: Boolean = true,
    private val onDeleteClick: (Int) -> Unit = {}
) : RecyclerView.Adapter<CitasAdapter.CitaViewHolder>() {

    inner class CitaViewHolder(val binding: ItemCitaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val binding = ItemCitaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CitaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        val cita = citas[position]
        with(holder.binding) {
            // Usamos el operador elvis (?:) para poner un texto por defecto si el campo es nulo
            tvEspecialidad.text = cita.especialidad ?: "Consulta General"
            tvDoctorPaciente.text = "Nombre: ${cita.nombreCompleto ?: "No asignado"}"
            
            // Corregido: Evita mostrar "null" visualmente
            tvFecha.text = "Fecha: ${cita.fecha ?: "No disponible"}"
            tvHora.text = "Hora: ${cita.hora ?: "No disponible"}"
            
            tvEstado.text = "Estado: ${cita.estado ?: "Pendiente"}"

            btnEliminar.visibility = if (isPatient && showDelete) View.VISIBLE else View.GONE

            btnEliminar.setOnClickListener {
                cita.id?.let { id -> onDeleteClick(id) }
            }
        }
    }

    override fun getItemCount(): Int = citas.size

    fun updateData(newCitas: List<Cita>) {
        this.citas = newCitas
        notifyDataSetChanged()
    }
}
