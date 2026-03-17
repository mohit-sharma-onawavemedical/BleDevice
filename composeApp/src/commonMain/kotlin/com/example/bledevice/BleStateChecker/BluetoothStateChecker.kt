package com.example.bledevice.BleStateChecker

import androidx.compose.runtime.Composable

interface BluetoothStateChecker {
    fun isBluetoothEnabled(): Boolean
    fun requestEnableBluetooth()
}

@Composable
expect fun rememberBluetoothStateChecker(): BluetoothStateChecker