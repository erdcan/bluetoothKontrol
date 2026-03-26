package com.arduino.bluetooth.viewmodel

import androidx.lifecycle.ViewModel
import com.arduino.bluetooth.bluetooth.BluetoothManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ControlViewModel : ViewModel() {

    private val bluetoothManager = BluetoothManager.getInstance()

    val connectionState = bluetoothManager.connectionState
    val receivedData = bluetoothManager.receivedData

    private val _ledStates = MutableStateFlow(BooleanArray(4) { false })
    val ledStates: StateFlow<BooleanArray> = _ledStates

    private val _motorSpeed = MutableStateFlow(0)
    val motorSpeed: StateFlow<Int> = _motorSpeed

    private val _logMessages = MutableStateFlow<List<String>>(emptyList())
    val logMessages: StateFlow<List<String>> = _logMessages

    // Yön komutları
    fun moveForward() = sendAndLog("F", "İleri")
    fun moveBackward() = sendAndLog("B", "Geri")
    fun moveLeft() = sendAndLog("L", "Sol")
    fun moveRight() = sendAndLog("R", "Sağ")
    fun stopMotors() = sendAndLog("S", "Dur")

    // LED kontrolü
    fun toggleLed(index: Int) {
        val current = _ledStates.value.clone()
        current[index] = !current[index]
        _ledStates.value = current
        val command = if (current[index]) "L${index + 1}ON" else "L${index + 1}OFF"
        sendAndLog(command, "LED ${index + 1} ${if (current[index]) "Açık" else "Kapalı"}")
    }

    fun setAllLedsOn() {
        _ledStates.value = BooleanArray(4) { true }
        sendAndLog("ALLON", "Tüm LED'ler Açık")
    }

    fun setAllLedsOff() {
        _ledStates.value = BooleanArray(4) { false }
        sendAndLog("ALLOFF", "Tüm LED'ler Kapalı")
    }

    // Motor hızı
    fun setMotorSpeed(speed: Int) {
        _motorSpeed.value = speed
        sendAndLog("V$speed", "Hız: $speed")
    }

    // Özel komut gönder
    fun sendCustomCommand(command: String) {
        if (command.isNotBlank()) {
            sendAndLog(command.trim(), "Özel: ${command.trim()}")
        }
    }

    fun disconnect() {
        bluetoothManager.disconnect()
        addLog("Bağlantı kesildi")
    }

    private fun sendAndLog(command: String, description: String) {
        val success = bluetoothManager.sendCommand(command)
        val statusIcon = if (success) "✓" else "✗"
        addLog("$statusIcon $description ($command)")
    }

    private fun addLog(message: String) {
        val current = _logMessages.value.toMutableList()
        current.add(0, message)
        if (current.size > 50) current.removeLastOrNull()
        _logMessages.value = current
    }
}
