package com.example.fragmentst.repository

import android.app.Application
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import com.example.fragmentst.db.Crise
import com.example.fragmentst.db.EpiTogetherDB
import com.example.fragmentst.db.dao.CriseDao

class CriseRepository(app: Application) {

    private val criseDao : CriseDao = EpiTogetherDB(app).criseDao()


    // Function to insert data
    suspend fun insertData(crise: Crise) {
        //Log.d("Crise1", "Inserting crisis for user with idUtilizador: ${crise.idUtilizador}") //TODO remove

        criseDao.insert(crise)
    }

    fun getAllCrises(): LiveData<List<Crise>> {
        return criseDao.getAllCrises()
    }

    suspend fun getCriseById(id: Int): Crise? {
        return criseDao.getCriseById(id)
    }

    fun getCrisesByUtilizadorId(idUtilizador: Int): LiveData<List<Crise>> {
        return liveData {
            // Retrieve the list of crises for a specific user from the UtilizadorDao.
            val result = criseDao.getCrisesByUtilizadorId(idUtilizador)
            emit(result)  // Sends the result to LiveData
        }
    }

    suspend fun deleteCrisesByUtilizadorId(idUtilizador: Int) {
        criseDao.deleteCrisesByUtilizadorId(idUtilizador)
    }
}
