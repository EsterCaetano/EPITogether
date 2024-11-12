package com.example.fragmentst.repository

import android.app.Application
import com.example.fragmentst.db.EpiTogetherDB
import com.example.fragmentst.db.Utilizador
import com.example.fragmentst.db.dao.UtilizadorDao
import com.example.fragmentst.network.ApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import com.example.fragmentst.network.response.RegisterUserResponse
import com.example.fragmentst.network.response.LoginResponse  // You'll need to define this response model
import okhttp3.ResponseBody


class UtilizadorRepository(application: Application, private val apiService: ApiService) {

    private val utilizadorDao: UtilizadorDao = EpiTogetherDB(application).utilizadoorDao()

    // Function to insert data into the local database
    suspend fun insertData(utilizador: Utilizador) {
        utilizadorDao.insert(utilizador)
    }

    // Function to get all users from the local database
    fun getAllUtilizadores(): Flow<List<Utilizador>> {
        return utilizadorDao.getAllUtilizadores()
    }

    // Function to get a user by ID from the local database
    suspend fun getUtilizadorById(id: Int): Utilizador? {
        return utilizadorDao.getUtilizadorById(id)
    }

    // Function to register a new user in the remote database (via API)
    suspend fun registerUserRemote(
        name: String,
        email: String,
        password: String,
        birthdate: String,
        gender: String,
        userType: String,
        contact: String,
        address: String
    ): Response<RegisterUserResponse> {//TODO mudar <Void> para <RegisterUserResponse>
        return apiService.registerUser(
            name,
            email,
            password,
            birthdate,
            gender,
            userType,
            contact,
            address
        )
    }

    suspend fun loginUser(nome: String, palavraPasse: String): Response<LoginResponse> {
        return apiService.loginUser(nome, palavraPasse)
    }

}
