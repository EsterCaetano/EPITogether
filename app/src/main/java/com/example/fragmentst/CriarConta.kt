package com.example.fragmentst

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.fragmentst.databinding.FragmentCriarContaBinding
import com.example.fragmentst.network.ApiClient
import com.example.fragmentst.repository.UtilizadorRepository
import com.example.fragmentst.model.UtilizadorViewModel
import com.example.fragmentst.model.UtilizadorViewModelFactory
import kotlinx.coroutines.launch
import java.util.*
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.Dispatchers


class CriarConta : Fragment() {

    private lateinit var binding: FragmentCriarContaBinding
    private lateinit var utilizadorViewModel: UtilizadorViewModel

    private var spGenero: String = ""
    private var tipoUtilizador: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCriarContaBinding.inflate(inflater, container, false)

        // Set up gender spinner
        val generoSpinner: Spinner = binding.spGenero
        val generoItems = listOf("Masculino", "Feminino", "Outro")
        val generoAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, generoItems)
        generoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        generoSpinner.adapter = generoAdapter

        generoSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View, position: Int, id: Long
            ) {
                spGenero = generoItems[position] // Update selected gender value
                Log.d("CriarConta", "Selected gender: $spGenero")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Default behavior if no item is selected (optional)
            }
        }

        // Set up user type spinner
        val utilizadorSpinner: Spinner = binding.spTipoUtilizador
        val utilizadorItems = listOf("Prof de saúde", "Adolescente", "Prof. de Educação", "Pais")
        val utilizadorAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, utilizadorItems)
        utilizadorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        utilizadorSpinner.adapter = utilizadorAdapter

        utilizadorSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View, position: Int, id: Long
            ) {
                tipoUtilizador = utilizadorItems[position] // Update selected user type value
                Log.d("CriarConta", "Selected user type: $tipoUtilizador")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Default behavior if no item is selected (optional)
            }
        }

        // Set up birth date picker
        val tvDataNascimento = binding.tvDataNascimento // TextView to show the selected date
        val calendar = Calendar.getInstance()
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            // Format and display the selected date: "$dayOfMonth/${month + 1}/$year"; String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            val selectedDate = "$year-${month + 1}-$dayOfMonth"
            tvDataNascimento.text = selectedDate
            Log.d("CriarConta", "Selected birth date: $selectedDate")
        }

        tvDataNascimento.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Initialize the ApiService and ViewModel
        val apiService = ApiClient.apiService
        val repository = UtilizadorRepository(requireActivity().application, apiService)
        val factory = UtilizadorViewModelFactory(requireActivity().application, repository)
        utilizadorViewModel = ViewModelProvider(this, factory)[UtilizadorViewModel::class.java]

        // Handle registration button click
        binding.registarButton.setOnClickListener {
            val name = binding.etNome.text.toString()
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val birthDate = tvDataNascimento.text.toString() // Get birth date from TextView
            val tel = binding.etTelefone.text.toString()
            val address = binding.etEndereco.text.toString()
            val gender = spGenero  // The selected gender value
            val userType = tipoUtilizador  // The selected user type value

            Log.d("Registration", "Name: $name")
            Log.d("Registration", "Email: $email")
            Log.d("Registration", "Password: $password")
            Log.d("Registration", "Birth Date: $birthDate")
            Log.d("Registration", "Gender: $gender")
            Log.d("Registration", "User Type: $userType")
            Log.d("Registration", "Phone: $tel")
            Log.d("Registration", "Address: $address")


            // Check if required fields are filled
            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty() &&
                birthDate.isNotEmpty() && tel.isNotEmpty() && address.isNotEmpty() &&
                gender.isNotEmpty() && userType.isNotEmpty()) {

                utilizadorViewModel.registerUser(
                    name, email, password, birthDate, gender, userType, tel, address,
                    onSuccess = { response ->
                        lifecycleScope.launch(Dispatchers.Main) {
                            val dialogBuilder = AlertDialog.Builder(requireContext())
                                .setTitle("Conta Registrada")
                                .setMessage("Conta registrada com sucesso!")
                                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                            dialogBuilder.create().show()

                            // Navigate to login screen
                            findNavController().navigate(R.id.action_criarConta_to_login)
                        }
                    },

// Inside your onFailure callback
                    onFailure = { errorMessage ->
                        lifecycleScope.launch(Dispatchers.Main) {
                            val dialogBuilder = AlertDialog.Builder(requireContext())
                                .setTitle("Erro")
                                .setMessage(errorMessage)
                                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                            dialogBuilder.create().show()
                        }
                    }
                )
            } else {
                Toast.makeText(requireContext(), "Por favor, preencha todos os campos.", Toast.LENGTH_SHORT).show()
            }
        }

        return binding.root
    }
}
