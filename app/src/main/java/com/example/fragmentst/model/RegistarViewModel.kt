package com.example.fragmentst.model

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fragmentst.network.ApiClient
import com.example.fragmentst.network.response.RegisterUserResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response

class RegistarViewModel(application: Application) : AndroidViewModel(application) {

    // Function to register a user
    fun registarUser(
        name: String, email: String, userType: String, password: String,
        birthday: String, gender: String, contact: String, address: String
    ) {
        // Make the API call asynchronously using coroutines
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Perform the API call
                val response: Response<RegisterUserResponse> = ApiClient.apiService.registerUser( //TODO mudar <Void> para <RegisterUserResponse>
                    name, email, userType, password, birthday, gender, contact, address
                )

                // Post result back to the main thread
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        // Handle success
                        Toast.makeText(getApplication(), "Utilizador registado com sucesso!", Toast.LENGTH_LONG).show()
                    } else {
                        // Handle failure response
                        Toast.makeText(getApplication(), "Falha ao registar utilizador. Por favor, tente novamente.", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                // Handle network failure or any other exceptions
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), "Erro de ligação. Por favor, tente novamente mais tarde.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
