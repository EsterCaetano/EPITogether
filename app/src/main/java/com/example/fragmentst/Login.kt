package com.example.fragmentst

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.fragmentst.databinding.FragmentLoginBinding
import com.example.fragmentst.model.UtilizadorViewModel
import com.example.fragmentst.model.UtilizadorViewModelFactory
import com.example.fragmentst.repository.UtilizadorRepository
import kotlinx.coroutines.launch
import com.example.fragmentst.network.ApiClient

class Login : Fragment() {

    lateinit var binding: FragmentLoginBinding
    private lateinit var utilizadorViewModel: UtilizadorViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)

        // Initialize the ApiService directly from ApiClient
        val apiService = ApiClient.apiService

        // Initialize the repository and ViewModel
        val repository = UtilizadorRepository(requireActivity().application, apiService)
        val factory = UtilizadorViewModelFactory(requireActivity().application, repository)
        utilizadorViewModel = ViewModelProvider(this, factory)[UtilizadorViewModel::class.java]

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            // Call loginUser from ViewModel to perform remote login
            utilizadorViewModel.loginUser(username, password,
                onSuccess = { loginResponse ->
                    // Handle successful login response
                    val dialogBuilder = AlertDialog.Builder(requireContext())
                        .setTitle("Login")
                        .setMessage("Login successful!")
                        .setPositiveButton("OK") { dialog, _ ->
                            dialog.dismiss()
                            findNavController().navigate(R.id.action_login_to_inicio)
                        }
                    dialogBuilder.create().show()
                },
                onFailure = { errorMessage ->
                    // Show error message if login fails
                    val dialogBuilder = AlertDialog.Builder(requireContext())
                        .setTitle("Login")
                        .setMessage(errorMessage)
                        .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    dialogBuilder.create().show()
                }
            )
        }
    }
}
