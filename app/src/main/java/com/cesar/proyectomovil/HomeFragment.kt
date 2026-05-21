package com.cesar.proyectomovil

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.cesar.proyectomovil.databinding.FragmentHomeBinding
import com.cesar.proyectomovil.utils.SessionManager

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        binding.tvWelcomeHome.text = "Hola,\n${sessionManager.getUserName() ?: "Paciente"}"

        // Configuración de los clics en las tarjetas
        binding.cardAgendar.setOnClickListener {
            findNavController().navigate(R.id.action_HomeFragment_to_AgendarCitaFragment)
        }

        binding.cardVerCitas.setOnClickListener {
            findNavController().navigate(R.id.action_HomeFragment_to_PatientDashboardFragment)
        }

        binding.cardHistorial.setOnClickListener {
            findNavController().navigate(R.id.action_HomeFragment_to_HistorialFragment)
        }

        binding.cardLogout.setOnClickListener {
            sessionManager.logout()
            findNavController().navigate(R.id.action_HomeFragment_to_LoginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
