package com.example.fragmentst.model

import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fragmentst.db.Utilizador
import com.example.fragmentst.network.ApiClient.apiService
import com.example.fragmentst.network.response.LoginResponse
import com.example.fragmentst.repository.UtilizadorRepository
import com.example.fragmentst.network.response.RegisterUserResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.Response

class UtilizadorViewModel(app: Application, private var repository: UtilizadorRepository) : AndroidViewModel(app) {

    // Flow to get all users from the local database
    val utilizadorListFlow = repository.getAllUtilizadores()

    // Function to insert data into the local database
    fun insertData(utilizador: Utilizador) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertData(utilizador)
        }
    }

    // Function to get a user by id from the local database
    suspend fun getUtilizadorById(id: Int): Utilizador? {
        return repository.getUtilizadorById(id)
    }

    // Function to register a user remotely and save it locally
    fun registerUser(
        name: String,
        email: String,
        password: String,
        birthday: String,
        gender: String,
        userType: String,
        contact: String,
        address: String,
        onSuccess: (RegisterUserResponse) -> Unit, //TODO mudar <Void> para <RegisterUserResponse>
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            Log.d("ApiService", "Registering user with birthday: $birthday")
            // Call the remote API to register the user
            val response: Response<RegisterUserResponse> = repository.registerUserRemote( //TODO mudar <Void> para <RegisterUserResponse>
                name, email, password, birthday, gender, userType, contact, address
            )

            if (response.isSuccessful) {
                // If remote registration is successful, insert the user locally
                val remoteUser = response.body()
                remoteUser?.let {
                    val utilizador = Utilizador(
                        nome = name,
                        email = email,
                        password = password,
                        tipoDeUtilizador = userType,
                        dataDeNascimento = birthday,
                        genero = gender,
                        telefone = contact,
                        endereco = address
                    )
                    // Save the user in the local database
                    insertData(utilizador)

                    // Call the success handler
                    onSuccess(it) //TODO descomentar quanto tiver alterado para RegisterUserResponse.
                }
            } else {
                // If remote registration fails, call the failure handler
                onFailure("Falha no registo remoto: ${response.message()}")
            }
        }
    }

    fun loginUser(
        nome: String,
        palavraPasse: String,
        onSuccess: (LoginResponse) -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = repository.loginUser(nome, palavraPasse)
                if (response.isSuccessful && response.body()?.success == true) {
                    // Pass the response to the success callback

                    val userId = response.body()?.userId // Assuming LoginResponse has a 'user' object with an 'id'

                    // Save user ID to SharedPreferences
                    userId?.let {
                        val sharedPreferences = getApplication<Application>().getSharedPreferences("user_prefs", MODE_PRIVATE)
                        sharedPreferences.edit().putInt("idUtilizador", it).apply()
                        //Log.d("UtilizadorViewModel", "User ID saved in SharedPreferences: $it")
                    }

                    onSuccess(response.body()!!)
                } else {
                    // Call failure callback with error message
                    onFailure(response.body()?.message ?: "Login failed")
                }
            } catch (e: Exception) {
                // Handle exceptions by calling failure callback
                onFailure("Error: ${e.localizedMessage}")
            }
        }
    }

}
