package com.cesar.proyectomovil

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.cesar.proyectomovil.api.RetrofitClient
import com.cesar.proyectomovil.databinding.FragmentAgendarCitaBinding
import com.cesar.proyectomovil.models.AgendarCitaRequest
import com.cesar.proyectomovil.utils.SessionManager
import kotlinx.coroutines.launch
import java.util.*

class AgendarCitaFragment : Fragment() {

    private var _binding: FragmentAgendarCitaBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private var especialidadesList: List<String> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAgendarCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupSpinners()
        setupDateTimePickers()
        loadEspecialidades()

        binding.btnAgendar.setOnClickListener {
            agendarCita()
        }
    }

    private fun setupSpinners() {
        val tiposCita = arrayOf("Primera Vez", "Control", "Urgencias")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, tiposCita)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTipoCita.adapter = adapter
    }

    private fun setupDateTimePickers() {
        binding.etFecha.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val fecha = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                    binding.etFecha.setText(fecha)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etHora.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    val hora = String.format("%02d:%02d", hourOfDay, minute)
                    binding.etHora.setText(hora)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }
    }

    private fun loadEspecialidades() {
        val token = "Bearer ${sessionManager.fetchAuthToken()}"
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getEspecialidades(token)
                if (response.isSuccessful && response.body() != null) {
                    val especialidades = response.body()!!
                    especialidadesList = especialidades.map { it.nombre }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, especialidadesList)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    binding.spinnerEspecialidad.adapter = adapter
                } else {
                    Toast.makeText(requireContext(), "Error al cargar especialidades", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun agendarCita() {
        val tipoCita = binding.spinnerTipoCita.selectedItem.toString()
        val especialidad = binding.spinnerEspecialidad.selectedItem?.toString() ?: ""
        val fecha = binding.etFecha.text.toString()
        val hora = binding.etHora.text.toString()
        val nombre = binding.etNombre.text.toString()
        val documento = binding.etDocumento.text.toString()
        val telefono = binding.etTelefono.text.toString()
        val correo = binding.etCorreo.text.toString()
        val motivo = binding.etMotivo.text.toString()

        if (especialidad.isEmpty() || fecha.isEmpty() || hora.isEmpty() || nombre.isEmpty() || documento.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor completa los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val request = AgendarCitaRequest(
            tipoCita = tipoCita,
            especialidad = especialidad,
            fecha = fecha,
            hora = hora,
            nombreCompleto = nombre,
            documentoIdentidad = documento,
            telefono = telefono,
            correo = correo,
            motivo = motivo
        )

        val token = "Bearer ${sessionManager.fetchAuthToken()}"

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.agendarCita(token, request)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Cita agendada con éxito", Toast.LENGTH_LONG).show()
                    findNavController().popBackStack()
                } else {
                    Toast.makeText(requireContext(), "Error al agendar: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
