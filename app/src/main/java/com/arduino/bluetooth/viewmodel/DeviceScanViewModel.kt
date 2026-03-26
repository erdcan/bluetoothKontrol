package com.arduino.bluetooth.viewmodel

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arduino.bluetooth.bluetooth.BluetoothManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DeviceScanViewModel : ViewModel() {

    private val bluetoothManager = BluetoothManager.getInstance()

    private val _pairedDevices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val pairedDevices: StateFlow<List<BluetoothDevice>> = _pairedDevices

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting

    private val _connectionResult = MutableStateFlow<Boolean?>(null)
    val connectionResult: StateFlow<Boolean?> = _connectionResult

    val connectionState = bluetoothManager.connectionState

    fun loadPairedDevices(adapter: BluetoothAdapter) {
        try {
            val devices = adapter.bondedDevices?.toList() ?: emptyList()
            _pairedDevices.value = devices
        } catch (e: SecurityException) {
            _pairedDevices.value = emptyList()
        }
    }

    fun connectToDevice(device: BluetoothDevice) {
        viewModelScope.launch {
            _isConnecting.value = true
            val result = bluetoothManager.connect(device)
            _isConnecting.value = false
            _connectionResult.value = result
        }
    }

    fun resetConnectionResult() {
        _connectionResult.value = null
    }
}
