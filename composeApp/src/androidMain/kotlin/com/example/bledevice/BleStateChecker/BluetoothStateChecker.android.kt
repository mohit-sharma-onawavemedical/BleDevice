package com.example.bledevice.BleStateChecker

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import androidx.annotation.RequiresPermission

class AndroidBluetoothStateChecker(
    private val activity: Activity
): BluetoothStateChecker {
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = activity.getSystemService(BluetoothManager::class.java)
        manager?.adapter
    }

    override fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun requestEnableBluetooth() {
        val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
        activity.startActivity(intent)
    }
}

@Composable
actual fun rememberBluetoothStateChecker(): BluetoothStateChecker {
    val context = LocalContext.current
    val activity = context as Activity
    return remember(activity) {
        AndroidBluetoothStateChecker(activity)
    }
}