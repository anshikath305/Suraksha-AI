package com.surakshaai.services

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.surakshaai.data.TrustedDeviceDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.util.UUID

class BluetoothRelayManager(
    private val context: Context,
    private val trustedDeviceDao: TrustedDeviceDao
) {
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager.adapter
    private val sppUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private fun hasBluetoothPermission(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // No permission needed for older versions
        }
    }

    suspend fun relayMessage(message: String): Boolean = withContext(Dispatchers.IO) {
        val adapter = adapter ?: return@withContext false
        if (!adapter.isEnabled) return@withContext false
        if (!hasBluetoothPermission()) return@withContext false

        val paired = try {
            adapter.bondedDevices ?: emptySet()
        } catch (e: SecurityException) {
            emptySet<BluetoothDevice>()
        }
        val trusted = trustedDeviceDao.streamDevices().firstOrNull().orEmpty()
        val targets = if (trusted.isNotEmpty()) {
            paired.filter { device -> trusted.any { it.macAddress == device.address && it.autoRelayEnabled } }
        } else {
            paired
        }

        var delivered = false
        targets.forEach { device ->
            delivered = delivered or sendToDevice(device, message)
        }
        delivered
    }

    @SuppressLint("MissingPermission")
    private fun sendToDevice(device: BluetoothDevice, payload: String): Boolean {
        if (!hasBluetoothPermission()) return false
        return try {
            val socket = device.createRfcommSocketToServiceRecord(sppUuid)
            socket.connect()
            val output: OutputStream = socket.outputStream
            output.write(payload.toByteArray())
            output.flush()
            socket.close()
            true
        } catch (e: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}

