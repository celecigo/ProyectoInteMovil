package com.cesar.proyectomovil

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cesar.proyectomovil.adapters.CitasAdapter
import com.cesar.proyectomovil.api.RetrofitClient
import com.cesar.proyectomovil.databinding.FragmentPatientDashboardBinding
import com.cesar.proyectomovil.utils.SessionManager
import kotlinx.coroutines.launch

class PatientDashboardFragment : Fragment() {

    private var _binding: FragmentPatientDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: CitasAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPatientDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        loadCitas()
    }

    private fun setupRecyclerView() {
        adapter = CitasAdapter(emptyList(), isPatient = true, showDelete = true) { citaId ->
            eliminarCita(citaId)
        }
        binding.rvCitas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCitas.adapter = adapter
    }

    private fun loadCitas() {
        val token = sessionManager.fetchAuthToken() ?: return
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMisCitas("Bearer $token")
                if (response.isSuccessful) {
                    val allCitas = response.body() ?: emptyList()
                    // Mostramos todas las citas devueltas por el servidor
                    adapter.updateData(allCitas)
                    
                    if (allCitas.isEmpty()) {
                        Toast.makeText(requireContext(), "No tienes citas agendadas", Toast.LENGTH_SHORT).show()
                    }
                } else if (response.code() == 401) {
                    handleAuthError()
                } else {
                    Toast.makeText(requireContext(), "Error del servidor: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun eliminarCita(id: Int) {
        val token = sessionManager.fetchAuthToken() ?: return
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.eliminarCita("Bearer $token", id)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Cita cancelada", Toast.LENGTH_SHORT).show()
                    loadCitas()
                } else {
                    Toast.makeText(requireContext(), "No se pudo cancelar la cita", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error al cancelar: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun handleAuthError() {
        Toast.makeText(requireContext(), "Sesión expirada", Toast.LENGTH_SHORT).show()
        sessionManager.logout()
        findNavController().navigate(R.id.LoginFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
