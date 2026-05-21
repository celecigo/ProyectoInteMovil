package com.cesar.proyectomovil

import android.app.DatePickerDialog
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
import com.cesar.proyectomovil.databinding.FragmentRegisterBinding
import com.cesar.proyectomovil.models.RegistroRequest
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.*

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupEpsSpinner()
        setupDatePicker()

        binding.btnBackToLogin.setOnClickListener { findNavController().navigateUp() }
        binding.btnRegFinalize.setOnClickListener { validarYRegistrar() }
    }

    private fun setupEpsSpinner() {
        val epsList = listOf("Seleccione EPS", "Sura", "Sanitas", "Compensar", "Coomeva", "Nueva EPS")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, epsList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spRegEps.adapter = adapter
    }

    private fun setupDatePicker() {
        binding.etRegFechaNacimiento.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, day ->
                val date = String.format("%04d-%02d-%02d", year, month + 1, day)
                binding.etRegFechaNacimiento.setText(date)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun validarYRegistrar() {
        val doc = binding.etRegDocumento.text.toString()
        val nom = binding.etRegNombre.text.toString()
        val ape = binding.etRegApellido.text.toString()
        val mail = binding.etRegEmail.text.toString()
        val pass = binding.etRegPassword.text.toString()
        val dir = binding.etRegDireccion.text.toString()
        val fecha = binding.etRegFechaNacimiento.text.toString()
        val epsPos = binding.spRegEps.selectedItemPosition

        if (doc.isEmpty() || nom.isEmpty() || ape.isEmpty() || mail.isEmpty() || pass.isEmpty() || dir.isEmpty() || fecha.isEmpty() || epsPos == 0) {
            Toast.makeText(requireContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        binding.regProgressBar.visibility = View.VISIBLE
        binding.btnRegFinalize.isEnabled = false

        lifecycleScope.launch {
            try {
                // CORRECCIÓN: Se pasa epsPos como String usando .toString()
                val request = RegistroRequest(
                    documento = doc,
                    nombre = nom,
                    apellido = ape,
                    correo = mail,
                    contrasena = pass,
                    direccion = dir,
                    fecha_nacimiento = fecha,
                    nit_eps = epsPos.toString(), 
                    tipo = "paciente"
                )
                
                val response = RetrofitClient.instance.registro(request)
                
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Registro Exitoso", Toast.LENGTH_LONG).show()
                    findNavController().navigateUp()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMsg = try {
                        JSONObject(errorBody!!).getString("error")
                    } catch (e: Exception) {
                        "Error en los datos enviados"
                    }
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de red", Toast.LENGTH_SHORT).show()
            } finally {
                binding.regProgressBar.visibility = View.GONE
                binding.btnRegFinalize.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
