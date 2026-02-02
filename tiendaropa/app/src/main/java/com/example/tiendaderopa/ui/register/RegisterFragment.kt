package com.example.tiendaderopa.ui.register

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.tiendaderopa.R
import com.example.tiendaderopa.ServiceLocator
import com.example.tiendaderopa.data.model.User
import com.example.tiendaderopa.databinding.FragmentRegisterBinding
import com.example.tiendaderopa.utils.Validation
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val TAG = "RegisterFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRegister.setOnClickListener {
            val rut = binding.etRut.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (rut.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Todos los campos son requeridos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Validation.isValidRut(rut)) {
                Toast.makeText(context, "RUT inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val newUser = User(rut = rut, username = username, password = password)
                    val apiRepository = ServiceLocator.provideApiRepository()
                    
                    // Try to create user in API first
                    Log.d(TAG, "Attempting to create user in API: $rut")
                    val response = apiRepository.createUser(newUser)
                    
                    if (response.isSuccessful && response.body() != null) {
                        val createdUser = response.body()!!
                        Log.d(TAG, "✅ User created in API: ${createdUser.rut}")
                        
                        // Save to local database as well (for offline access)
                        val userDao = ServiceLocator.getUserDao(requireContext())
                        userDao.insert(createdUser)
                        
                        Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
                    } else if (response.code() == 409) {
                        // User already exists
                        Toast.makeText(context, "El RUT ya está registrado", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.e(TAG, "❌ API error: ${response.code()} - ${response.message()}")
                        Toast.makeText(context, "Error del servidor: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Error al registrar: ${e.message}", e)
                    Toast.makeText(context, "Error de conexión: Verifique que la API esté activa", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
