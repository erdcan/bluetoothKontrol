package com.arduino.bluetooth.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.arduino.bluetooth.bluetooth.BluetoothManager
import com.arduino.bluetooth.databinding.ActivityControlBinding
import com.arduino.bluetooth.ui.adapter.LogAdapter
import com.arduino.bluetooth.viewmodel.ControlViewModel
import kotlinx.coroutines.launch

class ControlActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControlBinding
    private val viewModel: ControlViewModel by viewModels()
    private lateinit var logAdapter: LogAdapter

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityControlBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Arduino Kontrol"

        setupMotorButtons()
        setupLedButtons()
        setupSpeedControl()
        setupCustomCommand()
        setupLogRecycler()
        observeViewModel()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupMotorButtons() {
        // Basılı tutulunca hareket, bırakınca dur
        binding.btnForward.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> viewModel.moveForward()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> viewModel.stopMotors()
            }
            true
        }

        binding.btnBackward.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> viewModel.moveBackward()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> viewModel.stopMotors()
            }
            true
        }

        binding.btnLeft.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> viewModel.moveLeft()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> viewModel.stopMotors()
            }
            true
        }

        binding.btnRight.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> viewModel.moveRight()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> viewModel.stopMotors()
            }
            true
        }

        binding.btnStop.setOnClickListener {
            viewModel.stopMotors()
        }
    }

    private fun setupLedButtons() {
        binding.btnLed1.setOnClickListener { viewModel.toggleLed(0) }
        binding.btnLed2.setOnClickListener { viewModel.toggleLed(1) }
        binding.btnLed3.setOnClickListener { viewModel.toggleLed(2) }
        binding.btnLed4.setOnClickListener { viewModel.toggleLed(3) }
        binding.btnAllLedOn.setOnClickListener { viewModel.setAllLedsOn() }
        binding.btnAllLedOff.setOnClickListener { viewModel.setAllLedsOff() }
    }

    private fun setupSpeedControl() {
        binding.seekBarSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvSpeedValue.text = "$progress"
                if (fromUser) viewModel.setMotorSpeed(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        binding.seekBarSpeed.progress = 150
    }

    private fun setupCustomCommand() {
        binding.btnSendCommand.setOnClickListener {
            val cmd = binding.etCustomCommand.text.toString()
            viewModel.sendCustomCommand(cmd)
            binding.etCustomCommand.text?.clear()
        }
    }

    private fun setupLogRecycler() {
        logAdapter = LogAdapter()
        binding.rvLog.adapter = logAdapter
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.connectionState.collect { state ->
                val (text, color) = when (state) {
                    BluetoothManager.ConnectionState.Connected ->
                        "Bağlı" to getColor(android.R.color.holo_green_dark)
                    BluetoothManager.ConnectionState.Connecting ->
                        "Bağlanıyor..." to getColor(android.R.color.holo_orange_dark)
                    BluetoothManager.ConnectionState.Error -> {
                        Toast.makeText(this@ControlActivity, "Bağlantı kesildi!", Toast.LENGTH_SHORT).show()
                        "Bağlantı Hatası" to getColor(android.R.color.holo_red_dark)
                    }
                    BluetoothManager.ConnectionState.Disconnected ->
                        "Bağlı Değil" to getColor(android.R.color.holo_red_dark)
                }
                binding.tvConnectionStatus.text = text
                binding.tvConnectionStatus.setTextColor(color)
            }
        }

        lifecycleScope.launch {
            viewModel.ledStates.collect { states ->
                updateLedButtonStates(states)
            }
        }

        lifecycleScope.launch {
            viewModel.logMessages.collect { messages ->
                logAdapter.submitList(messages.toList())
                if (messages.isNotEmpty()) {
                    binding.rvLog.scrollToPosition(0)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.receivedData.collect { data ->
                if (data.isNotBlank()) {
                    binding.tvReceivedData.text = "Arduino: $data"
                }
            }
        }
    }

    private fun updateLedButtonStates(states: BooleanArray) {
        val buttons = listOf(binding.btnLed1, binding.btnLed2, binding.btnLed3, binding.btnLed4)
        buttons.forEachIndexed { index, button ->
            button.alpha = if (states[index]) 1.0f else 0.5f
            button.text = "LED ${index + 1}\n${if (states[index]) "AÇIK" else "KAPALI"}"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        showDisconnectDialog()
        return true
    }

    override fun onBackPressed() {
        showDisconnectDialog()
    }

    private fun showDisconnectDialog() {
        AlertDialog.Builder(this)
            .setTitle("Bağlantıyı Kes")
            .setMessage("Arduino bağlantısını kesmek istiyor musunuz?")
            .setPositiveButton("Evet") { _, _ ->
                viewModel.disconnect()
                finish()
            }
            .setNegativeButton("Hayır", null)
            .show()
    }
}
