package com.arduino.bluetooth.ui

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.arduino.bluetooth.bluetooth.BluetoothManager as BtManager
import com.arduino.bluetooth.databinding.ActivityDeviceScanBinding
import com.arduino.bluetooth.ui.adapter.DeviceAdapter
import com.arduino.bluetooth.viewmodel.DeviceScanViewModel
import kotlinx.coroutines.launch

class DeviceScanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDeviceScanBinding
    private val viewModel: DeviceScanViewModel by viewModels()
    private lateinit var deviceAdapter: DeviceAdapter
    private var bluetoothAdapter: BluetoothAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeviceScanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val manager = getSystemService(BLUETOOTH_SERVICE) as? BluetoothManager
        bluetoothAdapter = manager?.adapter

        setupRecyclerView()
        observeViewModel()

        binding.btnRefresh.setOnClickListener {
            bluetoothAdapter?.let { viewModel.loadPairedDevices(it) }
        }

        bluetoothAdapter?.let { viewModel.loadPairedDevices(it) }
    }

    private fun setupRecyclerView() {
        deviceAdapter = DeviceAdapter { device ->
            viewModel.connectToDevice(device)
        }
        binding.rvDevices.apply {
            adapter = deviceAdapter
            layoutManager = LinearLayoutManager(this@DeviceScanActivity)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.pairedDevices.collect { devices ->
                deviceAdapter.submitList(devices)
                binding.tvNoDevices.visibility = if (devices.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.isConnecting.collect { connecting ->
                binding.progressBar.visibility = if (connecting) View.VISIBLE else View.GONE
                binding.btnRefresh.isEnabled = !connecting
            }
        }

        lifecycleScope.launch {
            viewModel.connectionResult.collect { result ->
                result ?: return@collect
                if (result) {
                    Toast.makeText(this@DeviceScanActivity, "Bağlandı!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@DeviceScanActivity, ControlActivity::class.java))
                    viewModel.resetConnectionResult()
                } else {
                    Toast.makeText(
                        this@DeviceScanActivity,
                        "Bağlantı başarısız. Cihazın açık olduğundan emin olun.",
                        Toast.LENGTH_LONG
                    ).show()
                    viewModel.resetConnectionResult()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
