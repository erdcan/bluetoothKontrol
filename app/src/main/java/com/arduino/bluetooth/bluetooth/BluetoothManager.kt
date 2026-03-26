package com.arduino.bluetooth.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothManager {

    companion object {
        private const val TAG = "BluetoothManager"
        // Arduino HC-05/HC-06 için standart SPP UUID
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        @Volatile
        private var INSTANCE: BluetoothManager? = null

        fun getInstance(): BluetoothManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BluetoothManager().also { INSTANCE = it }
            }
        }
    }

    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var inputStream: InputStream? = null

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _receivedData = MutableStateFlow<String>("")
    val receivedData: StateFlow<String> = _receivedData

    private var receiveThread: Thread? = null

    enum class ConnectionState {
        Disconnected,
        Connecting,
        Connected,
        Error
    }

    suspend fun connect(device: BluetoothDevice): Boolean = withContext(Dispatchers.IO) {
        disconnect()
        _connectionState.value = ConnectionState.Connecting

        try {
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            bluetoothSocket = socket
            socket.connect()

            outputStream = socket.outputStream
            inputStream = socket.inputStream

            _connectionState.value = ConnectionState.Connected
            startReceiving()
            true
        } catch (e: IOException) {
            Log.e(TAG, "Bağlantı hatası: ${e.message}")
            _connectionState.value = ConnectionState.Error
            disconnect()
            false
        }
    }

    fun disconnect() {
        receiveThread?.interrupt()
        receiveThread = null

        try {
            outputStream?.close()
            inputStream?.close()
            bluetoothSocket?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Kapatma hatası: ${e.message}")
        } finally {
            outputStream = null
            inputStream = null
            bluetoothSocket = null
            _connectionState.value = ConnectionState.Disconnected
        }
    }

    fun sendCommand(command: String): Boolean {
        return try {
            outputStream?.write((command + "\n").toByteArray())
            outputStream?.flush()
            Log.d(TAG, "Komut gönderildi: $command")
            true
        } catch (e: IOException) {
            Log.e(TAG, "Gönderme hatası: ${e.message}")
            _connectionState.value = ConnectionState.Error
            false
        }
    }

    fun sendByte(byte: Int): Boolean {
        return try {
            outputStream?.write(byte)
            outputStream?.flush()
            true
        } catch (e: IOException) {
            Log.e(TAG, "Byte gönderme hatası: ${e.message}")
            _connectionState.value = ConnectionState.Error
            false
        }
    }

    private fun startReceiving() {
        receiveThread = Thread {
            val buffer = ByteArray(1024)
            while (!Thread.currentThread().isInterrupted) {
                try {
                    val bytes = inputStream?.read(buffer) ?: break
                    if (bytes > 0) {
                        val data = String(buffer, 0, bytes)
                        _receivedData.value = data
                        Log.d(TAG, "Veri alındı: $data")
                    }
                } catch (e: IOException) {
                    if (!Thread.currentThread().isInterrupted) {
                        Log.e(TAG, "Okuma hatası: ${e.message}")
                        _connectionState.value = ConnectionState.Error
                    }
                    break
                }
            }
        }
        receiveThread?.start()
    }

    fun isConnected(): Boolean = _connectionState.value == ConnectionState.Connected
}
