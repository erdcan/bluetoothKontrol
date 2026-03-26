package com.arduino.bluetooth.ui

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.arduino.bluetooth.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var bluetoothAdapter: BluetoothAdapter? = null

    private val enableBluetoothLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            openDeviceScan()
        } else {
            Toast.makeText(this, "Bluetooth gerekli!", Toast.LENGTH_SHORT).show()
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            checkAndEnableBluetooth()
        } else {
            Toast.makeText(this, "Bluetooth izinleri gerekli!", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val manager = getSystemService(BLUETOOTH_SERVICE) as? BluetoothManager
        bluetoothAdapter = manager?.adapter

        binding.btnScanDevices.setOnClickListener {
            requestPermissionsAndConnect()
        }

        binding.btnAbout.setOnClickListener {
            showAboutInfo()
        }

        if (bluetoothAdapter == null) {
            binding.tvBluetoothStatus.text = "Bu cihaz Bluetooth desteklemiyor"
            binding.btnScanDevices.isEnabled = false
        }
    }

    private fun requestPermissionsAndConnect() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                android.Manifest.permission.BLUETOOTH_SCAN,
                android.Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.BLUETOOTH,
                android.Manifest.permission.BLUETOOTH_ADMIN
            )
        }
        permissionLauncher.launch(permissions)
    }

    private fun checkAndEnableBluetooth() {
        if (bluetoothAdapter?.isEnabled == true) {
            openDeviceScan()
        } else {
            val enableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBluetoothLauncher.launch(enableIntent)
        }
    }

    private fun openDeviceScan() {
        startActivity(Intent(this, DeviceScanActivity::class.java))
    }

    private fun showAboutInfo() {
        Toast.makeText(
            this,
            "Arduino Bluetooth Kontrol v1.0\nHC-05/HC-06 modülleri desteklenir",
            Toast.LENGTH_LONG
        ).show()
    }
}
