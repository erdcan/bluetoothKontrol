package com.arduino.bluetooth.ui.adapter

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arduino.bluetooth.databinding.ItemDeviceBinding

class DeviceAdapter(
    private val onDeviceClick: (BluetoothDevice) -> Unit
) : ListAdapter<BluetoothDevice, DeviceAdapter.DeviceViewHolder>(DeviceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val binding = ItemDeviceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DeviceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DeviceViewHolder(
        private val binding: ItemDeviceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("MissingPermission")
        fun bind(device: BluetoothDevice) {
            binding.tvDeviceName.text = device.name ?: "Bilinmeyen Cihaz"
            binding.tvDeviceAddress.text = device.address
            binding.tvDeviceType.text = when (device.type) {
                BluetoothDevice.DEVICE_TYPE_CLASSIC -> "Klasik BT"
                BluetoothDevice.DEVICE_TYPE_LE -> "BT LE"
                BluetoothDevice.DEVICE_TYPE_DUAL -> "Dual"
                else -> "Bilinmiyor"
            }
            binding.root.setOnClickListener { onDeviceClick(device) }
        }
    }

    private class DeviceDiffCallback : DiffUtil.ItemCallback<BluetoothDevice>() {
        override fun areItemsTheSame(oldItem: BluetoothDevice, newItem: BluetoothDevice) =
            oldItem.address == newItem.address

        override fun areContentsTheSame(oldItem: BluetoothDevice, newItem: BluetoothDevice) =
            oldItem.address == newItem.address
    }
}
