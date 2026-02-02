package com.example.tiendaderopa.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.tiendaderopa.R
import com.example.tiendaderopa.ServiceLocator
import com.example.tiendaderopa.databinding.FragmentHomeBinding
import com.example.tiendaderopa.utils.SessionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        binding.btnLogin.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_loginFragment)
        }

        binding.btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_registerFragment)
        }

        binding.btnCatalog.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_catalogFragment)
        }

        binding.btnManager.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_managerFragment)
        }

        // Check if user is logged in and adjust UI based on user type
        lifecycleScope.launch {
            val userRut = sessionManager.userRut.first()
            if (!userRut.isNullOrEmpty()) {
                // User is logged in, check if they are a manager
                val userDao = ServiceLocator.getUserDao(requireContext())
                val user = userDao.getUserByRut(userRut)
                
                if (user?.isManager == true) {
                    // Show only manager button
                    binding.tvWelcome.text = "Bienvenido, Gestor ${user.username}"
                    binding.btnLogin.visibility = View.GONE
                    binding.btnRegister.visibility = View.GONE
                    binding.btnCatalog.visibility = View.GONE
                    binding.btnManager.visibility = View.VISIBLE
                } else {
                    // Show only catalog button for logged-in regular users
                    binding.tvWelcome.text = "Bienvenido de nuevo, ${user?.username ?: userRut}"
                    binding.btnLogin.visibility = View.GONE
                    binding.btnRegister.visibility = View.GONE
                    binding.btnCatalog.visibility = View.VISIBLE
                    binding.btnManager.visibility = View.GONE
                }
            } else {
                // Not logged in, show all regular buttons
                binding.btnLogin.visibility = View.VISIBLE
                binding.btnRegister.visibility = View.VISIBLE
                binding.btnCatalog.visibility = View.VISIBLE
                binding.btnManager.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
