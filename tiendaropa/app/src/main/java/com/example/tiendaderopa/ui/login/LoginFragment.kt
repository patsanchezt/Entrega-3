package com.example.tiendaderopa.ui.login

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
import com.example.tiendaderopa.api.dto.LoginRequest
import com.example.tiendaderopa.databinding.FragmentLoginBinding
import com.example.tiendaderopa.utils.SessionManager
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private val TAG = "LoginFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        binding.btnLogin.setOnClickListener {
            val rut = binding.etRut.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (rut.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Ingrese RUT y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val apiRepository = ServiceLocator.provideApiRepository()
                    
                    // Try API login first
                    Log.d(TAG, "Attempting API login for: $rut")
                    val response = apiRepository.login(rut, password)
                    
                    if (response.isSuccessful && response.body() != null) {
                        val user = response.body()!!
                        Log.d(TAG, "✅ API login successful: ${user.username}")
                        
                        // Save/update user in local database
                        val userDao = ServiceLocator.getUserDao(requireContext())
                        val existingUser = userDao.getUserByRut(rut)
                        if (existingUser == null) {
                            userDao.insert(user)
                        } else {
                            userDao.update(user)
                        }
                        
                        sessionManager.saveUserRut(user.rut)
                        Toast.makeText(context, "Bienvenido ${user.username}", Toast.LENGTH_SHORT).show()
                        
                        // Invalidate options menu to show login-specific buttons
                        activity?.invalidateOptionsMenu()
                        
                        if (user.isManager) {
                            findNavController().navigate(R.id.action_loginFragment_to_managerFragment)
                        } else {
                            findNavController().navigate(R.id.action_loginFragment_to_catalogFragment)
                        }
                    } else {
                        Log.w(TAG, "⚠️ API login failed, trying local database")
                        // Fallback to local database
                        loginWithLocalDatabase(rut, password)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ API error: ${e.message}", e)
                    Toast.makeText(context, "Error de conexión, usando modo offline...", Toast.LENGTH_SHORT).show()
                    // Fallback to local database
                    loginWithLocalDatabase(rut, password)
                }
            }
        }
    }
    
    private suspend fun loginWithLocalDatabase(rut: String, password: String) {
        try {
            val userDao = ServiceLocator.getUserDao(requireContext())
            val user = userDao.login(rut, password)

            if (user != null) {
                sessionManager.saveUserRut(user.rut)
                Toast.makeText(context, "Bienvenido ${user.username} (modo offline)", Toast.LENGTH_SHORT).show()
                
                // Invalidate options menu to show login-specific buttons
                activity?.invalidateOptionsMenu()
                
                if (user.isManager) {
                    findNavController().navigate(R.id.action_loginFragment_to_managerFragment)
                } else {
                    findNavController().navigate(R.id.action_loginFragment_to_catalogFragment)
                }
            } else {
                Toast.makeText(context, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error al iniciar sesión: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
