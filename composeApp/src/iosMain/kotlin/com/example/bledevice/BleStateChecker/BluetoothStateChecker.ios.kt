package com.example.bledevice.BleStateChecker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBManagerStatePoweredOn
import platform.Foundation.NSLog

class IOSBluetoothStateChecker : BluetoothStateChecker {
    private val manager = CBCentralManager(delegate = null, queue = null)
    override fun isBluetoothEnabled(): Boolean {
        return manager.state == CBManagerStatePoweredOn
    }

    override fun requestEnableBluetooth() {
        // IOS can't enable bluetooth directly
        // Use must enable it from settings or control center
        NSLog("Ask user to enable bluetooth from settings/Control Center")
        println("User must enable Bluetooth manually from Control Center")
    }
}

@Composable
actual fun rememberBluetoothStateChecker(): BluetoothStateChecker {
    return remember { IOSBluetoothStateChecker() }
}

