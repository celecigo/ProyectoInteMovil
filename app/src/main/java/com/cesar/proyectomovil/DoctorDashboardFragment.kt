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
import com.cesar.proyectomovil.databinding.FragmentDoctorDashboardBinding
import com.cesar.proyectomovil.utils.SessionManager
import kotlinx.coroutines.launch

class DoctorDashboardFragment : Fragment() {

    private var _binding: FragmentDoctorDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: CitasAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDoctorDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        binding.tvWelcomeDoctor.text = "Bienvenido, Dr. ${sessionManager.getUserName() ?: ""}"

        setupRecyclerView()
        loadCitas()

        binding.btnLogoutDoctor.setOnClickListener {
            sessionManager.logout()
            findNavController().navigate(R.id.action_DoctorDashboardFragment_to_LoginFragment)
        }
    }

    private fun setupRecyclerView() {
        adapter = CitasAdapter(emptyList(), isPatient = false, showDelete = false)
        binding.rvCitasDoctor.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCitasDoctor.adapter = adapter
    }

    private fun loadCitas() {
        val token = sessionManager.fetchAuthToken() ?: return
        binding.progressBarDoctor.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMisCitas("Bearer $token")
                if (response.isSuccessful) {
                    val allCitas = response.body() ?: emptyList()
                    adapter.updateData(allCitas)
                    
                    if (allCitas.isEmpty()) {
                        Toast.makeText(requireContext(), "No hay citas programadas", Toast.LENGTH_SHORT).show()
                    }
                } else if (response.code() == 401) {
                    handleAuthError()
                } else {
                    Toast.makeText(requireContext(), "Error al obtener citas", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBarDoctor.visibility = View.GONE
            }
        }
    }

    private fun handleAuthError() {
        Toast.makeText(requireContext(), "Sesión expirada", Toast.LENGTH_SHORT).show()
        sessionManager.logout()
        findNavController().navigate(R.id.action_DoctorDashboardFragment_to_LoginFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
