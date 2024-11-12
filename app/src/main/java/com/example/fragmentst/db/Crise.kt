package com.example.fragmentst.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "crise",
        foreignKeys = [ForeignKey(entity = Utilizador::class, parentColumns = ["idUtilizador"],
            childColumns = ["idUtilizador"], onDelete = ForeignKey.CASCADE)])

data class Crise(

    var idUtilizador: Int,  //TODO mudar para val, assim como no Utilizador.kt (chaves são únicas, não mudam.).
                            // TODO Aqui o var é necessário para preservar a chave estrangeira do utilizador ao fazer o login (CriseViewModel.kt - linha 37)
    val data: String?,
    val hora: String?,
    val duracao: String?,
    val ciclo: String?,
    val tipoDeMovimento: String?,
    val localDemovimento: String?,
    val corDaPele: String?,
    val respiracao: String?,
    val estadoDeConsciencia: String?,
    val outrasManifestacoes: String?,
    val possiveisCausas: String? = null,
    val localDaCrise: String?,
    val atividadePraticada: String?,
    val observacoes: String? = null ){

    @PrimaryKey(autoGenerate = true)
    var  idCrise: Int = 0
}

