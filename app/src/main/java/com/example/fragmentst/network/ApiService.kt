package com.example.fragmentst.network

import com.example.fragmentst.network.response.LoginResponse
import com.example.fragmentst.network.response.RegisterUserResponse
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Field

interface ApiService {

    @FormUrlEncoded
    @POST("registarutilizador")
    suspend fun registerUser(
        @Field("nome") name: String,
        @Field("email") email: String,
        @Field("palavra_passe") password: String,
        @Field("data_nascimento") birthday: String,
        @Field("genero") gender: String,
        @Field("tipo_utilizador") userType: String,
        @Field("contacto") contact: String,
        @Field("endereco") address: String
    ): Response<RegisterUserResponse> // You can change this to a more specific response type if needed
    //TODO mudar <Void> para <RegisterUserResponse>

    // New login user API
    @FormUrlEncoded
    @POST("login")
    suspend fun loginUser(
        @Field("nome") name: String,
        @Field("palavra_passe") password: String
    ): Response<LoginResponse>
}
