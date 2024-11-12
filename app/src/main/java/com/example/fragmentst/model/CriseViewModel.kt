package com.example.fragmentst.model

import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fragmentst.db.Crise
import com.example.fragmentst.repository.CriseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CriseViewModel(application: Application, private val repository: CriseRepository) :  AndroidViewModel(application) {

    private val _itemList = MutableLiveData<List<Crise>>()
    val itemList: LiveData<List<Crise>> get() = _itemList

    fun setItems(newList: List<Crise>){
        _itemList.value = newList
    }

    // Function to insert data
    fun insertData(crise: Crise) {
        //viewModelScope.launch(Dispatchers.IO) {
            viewModelScope.launch(Dispatchers.IO) {
                // Retrieve userId from SharedPreferences
                val sharedPreferences = getApplication<Application>().getSharedPreferences("user_prefs", MODE_PRIVATE)
                val userId = sharedPreferences.getInt("idUtilizador", -1)

                // Log the retrieved userId for verification
                Log.d("Crise", "Inserting crisis for user with idUtilizador: $userId")

                if (userId != -1) {
                    // Set the userId in the crisis data before inserting
                    crise.idUtilizador = userId
                    repository.insertData(crise)
                } else {
                    Log.e("Crise", "Failed to retrieve user ID from SharedPreferences")
                }
            }
           // repository.insertData(crise)
        //}
    }


    fun getAllCrises(): LiveData<List<Crise>> {
        return repository.getAllCrises()
    }

    suspend fun getCriseById(id: Int): Crise? {
        return repository.getCriseById(id)
    }

    fun getCrisesByUtilizadorId(idUtilizador: Int): LiveData<List<Crise>> {
        return repository.getCrisesByUtilizadorId(idUtilizador)
    }

    fun deleteCrisesByUtilizadorId(idUtilizador: Int) {
        viewModelScope.launch {
            repository.deleteCrisesByUtilizadorId(idUtilizador)
        }
    }
}