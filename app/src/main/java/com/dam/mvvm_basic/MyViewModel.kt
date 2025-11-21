package com.dam.mvvm_basic

import androidx.compose.runtime.mutableStateOf
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MyViewModel(): ViewModel() {

    // etiqueta para logcat
    private val TAG_LOG = "miDebug"

    private var CALiveData = MutableLiveData<String>()
    val ValCALiveData : LiveData<String> get() = CALiveData
    var EstAux = EstadosAuxiliares.AUX1.txt

    // estados del juego
    // usamos LiveData para que la IU se actualice
    // patron de diseño observer
    val estadoLiveData: MutableLiveData<Estados?> = MutableLiveData(Estados.INICIO)

    // este va a ser nuestra lista para la secuencia random
    // usamos mutable, ya que la queremos modificar
    var _numbers = mutableStateOf(0)

    init {
        CALiveData.value = Datos.numeroCA
    }

    // inicializamos variables cuando instanciamos
    init {
        // estado inicial
        Log.d(TAG_LOG, "Inicializamos ViewModel - Estado: ${estadoLiveData.value}")
    }

    /**
     * crear entero random
     */
    fun crearRandom() {
        // cambiamos estado, por lo tanto la IU se actualiza
        estadoLiveData.value = Estados.GENERANDO
        _numbers.value = (0..3).random()
        Log.d(TAG_LOG, "creamos random ${_numbers.value} - Estado: ${estadoLiveData.value}")
        actualizarNumero(_numbers.value)
    }

    fun actualizarNumero(numero: Int) {
        Log.d(TAG_LOG, "actualizamos numero en Datos - Estado: ${estadoLiveData.value}")
        Datos.numero = numero
        // cambiamos estado, por lo tanto la IU se actualiza
        estadoLiveData.value = Estados.ADIVINANDO
    }

    /**
     * comprobar si el boton pulsado es el correcto
     * @param ordinal: Int numero de boton pulsado
     * @return Boolean si coincide TRUE, si no FALSE
     */
    fun comprobar(ordinal: Int): Boolean {

        // mientras comprobamos, lanzamos estados auxiliares en paralelo
        estadosAuxiliares()

        Log.d(TAG_LOG, "comprobamos - Estado: ${estadoLiveData.value}")
        return if (ordinal == Datos.numero) {
            Log.d(TAG_LOG, "es correcto")
            estadoLiveData.value = Estados.INICIO
            Log.d(TAG_LOG, "GANAMOS - Estado: ${estadoLiveData.value}")
            true
        } else {
            Log.d(TAG_LOG, "no es correcto")
            estadoLiveData.value = Estados.ADIVINANDO
            Log.d(TAG_LOG, "otro intento - Estado: ${estadoLiveData.value}")
            false
        }
    }

    fun comprobarCuenta(cuentaAtras: String){
        if(cuentaAtras == ""){
            EstAux = EstadosAuxiliares.AUX6.txt
            Log.d(TAG_LOG, "Error")
            estadoLiveData.value = Estados.INICIO
        }

    }

    /**
     * Corutina que lanza estados auxiliares
     */
    fun estadosAuxiliares() {
        viewModelScope.launch {
            EstAux = EstadosAuxiliares.AUX1.txt
            setCuentaAtras(EstAux)
            Log.d(TAG_LOG, EstAux)
            delay(1000)

            EstAux = EstadosAuxiliares.AUX2.txt
            setCuentaAtras(EstAux)
            Log.d(TAG_LOG, EstAux)
            delay(1000)

            EstAux = EstadosAuxiliares.AUX3.txt
            setCuentaAtras(EstAux)
            Log.d(TAG_LOG, EstAux)
            delay(1000)

            EstAux = EstadosAuxiliares.AUX4.txt
            setCuentaAtras(EstAux)
            Log.d(TAG_LOG, EstAux)
            delay(1000)

            EstAux = EstadosAuxiliares.AUX5.txt
            comprobarCuenta(EstAux)
            setCuentaAtras(EstAux)
            Log.d(TAG_LOG, EstAux)
            delay(1000)

            EstAux = EstadosAuxiliares.AUX6.txt
            comprobarCuenta(EstAux)
            setCuentaAtras(EstAux)
            Log.d(TAG_LOG, EstAux)
            delay(1000)
        }
    }

    fun setCuentaAtras(cuentaAux: String) {
        Datos.numeroCA = cuentaAux
        CALiveData.value = Datos.numeroCA
    }

    fun getCuertaAtras(): String {
        return Datos.numeroCA
    }
}