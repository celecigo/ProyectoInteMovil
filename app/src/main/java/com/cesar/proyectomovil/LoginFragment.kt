package com.cesar.proyectomovil

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.cesar.proyectomovil.api.RetrofitClient
import com.cesar.proyectomovil.databinding.FragmentLoginBinding
import com.cesar.proyectomovil.models.LoginRequest
import com.cesar.proyectomovil.utils.SessionManager
import kotlinx.coroutines.launch
import org.json.JSONObject

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        if (sessionManager.fetchAuthToken() != null) {
            navigateToDashboard()
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                login(email, password)
            } else {
                Toast.makeText(requireContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_LoginFragment_to_RegisterFragment)
        }
    }

    private fun login(email: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                // CORREGIDO: Se usan 'correo' y 'contrasena' para coincidir con Models.kt
                // y con lo que espera tu servidor según la validación que compartiste.
                val request = LoginRequest(correo = email, contraseña = password)
                val response = RetrofitClient.instance.login(request)
                
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    
                    if (loginResponse.error != null) {
                        Toast.makeText(requireContext(), loginResponse.error, Toast.LENGTH_LONG).show()
                    } else if (loginResponse.token != null) {
                        sessionManager.saveAuthToken(loginResponse.token)
                        
                        // El servidor responde con un objeto 'user'
                        val name = loginResponse.user?.nombre ?: loginResponse.nombre ?: "Usuario"
                        val role = loginResponse.user?.tipo ?: "paciente"
                        
                        sessionManager.saveUserName(name)
                        sessionManager.saveUserRole(role)
                        
                        navigateToDashboard()
                    }
                } else {

                    val code = response.code()

                    val errorBody =
                        response.errorBody()?.string()

                    Toast.makeText(
                        requireContext(),
                        "HTTP $code\n$errorBody",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun navigateToDashboard() {
        val role = sessionManager.getUserRole()
        if (role == "doctor") {
            findNavController().navigate(R.id.action_LoginFragment_to_DoctorDashboardFragment)
        } else {
            findNavController().navigate(R.id.action_LoginFragment_to_HomeFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
