package com.cesar.proyectomovil

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cesar.proyectomovil.adapters.CitasAdapter
import com.cesar.proyectomovil.api.RetrofitClient
import com.cesar.proyectomovil.databinding.FragmentHistorialBinding
import com.cesar.proyectomovil.utils.SessionManager
import kotlinx.coroutines.launch

class HistorialFragment : Fragment() {

    private var _binding: FragmentHistorialBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: CitasAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistorialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        loadHistorial()
    }

    private fun setupRecyclerView() {
        // En el historial no se permite eliminar, por eso showDelete = false
        adapter = CitasAdapter(emptyList(), isPatient = true, showDelete = false) { }
        binding.rvHistorial.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistorial.adapter = adapter
    }

    private fun loadHistorial() {
        val token = sessionManager.fetchAuthToken() ?: return
        binding.progressBarHistorial.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMisCitas("Bearer $token")
                if (response.isSuccessful) {
                    val allCitas = response.body() ?: emptyList()
                    // Filtramos para mostrar solo las citas con estado 'finalizado'
                    val historial = allCitas.filter { it.estado?.lowercase() == "finalizado" }
                    
                    adapter.updateData(historial)
                    
                    if (historial.isEmpty()) {
                        binding.tvEmptyHistorial.visibility = View.VISIBLE
                    } else {
                        binding.tvEmptyHistorial.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error al cargar historial", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBarHistorial.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
