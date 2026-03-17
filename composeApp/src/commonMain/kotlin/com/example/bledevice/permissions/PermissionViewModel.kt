package com.example.bledevice.permissions

import dev.icerock.moko.permissions.bluetooth.BLUETOOTH_LE
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bledevice.BleStateChecker.BluetoothStateChecker
import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.PermissionsController
import kotlinx.coroutines.launch

class PermissionViewModel(
    val permissionsController: PermissionsController,
    val bluetoothStateChecker: BluetoothStateChecker
) : ViewModel() {

    private val _isBluetoothEnabled = mutableStateOf(false)
    val isBluetoothEnabled: State<Boolean> = _isBluetoothEnabled

    private val _bluetoothMessage = mutableStateOf("Unknown")
    val bluetoothMessage: State<String> = _bluetoothMessage

    private val _showBluetoothDialog = mutableStateOf(false)
    val showBluetoothDialog: State<Boolean> = _showBluetoothDialog

    private val _isPermissionGranted = mutableStateOf(false)
    val isPermissionGranted: State<Boolean> = _isPermissionGranted

    private val _permissionMessage = mutableStateOf("Pending")
    val permissionMessage: State<String> = _permissionMessage

    init {
        refreshBluetoothState()
        refreshPermissionState()
    }

    fun onConnectClick() {
        val enabled = bluetoothStateChecker.isBluetoothEnabled()
        _isBluetoothEnabled.value = enabled
        _bluetoothMessage.value = if (enabled) {
            "Bluetooth is enabled"
        } else {
            "Bluetooth is disabled"
        }
        _showBluetoothDialog.value = !enabled
    }

    fun dismissBluetoothDialog() {
        _showBluetoothDialog.value = false
    }

    fun enableBluetooth() {
        bluetoothStateChecker.requestEnableBluetooth()
    }

    fun refreshBluetoothState() {
        val enabled = bluetoothStateChecker.isBluetoothEnabled()
        _isBluetoothEnabled.value = enabled
        _bluetoothMessage.value = if (enabled) {
            "Bluetooth is enabled"
        } else {
            "Bluetooth is disabled"
        }
    }

    fun onPermissionClick() {
        viewModelScope.launch {
            try {
                permissionsController.providePermission(Permission.BLUETOOTH_LE)
                _isPermissionGranted.value = true
                _permissionMessage.value = "Granted"
            } catch (e: DeniedAlwaysException) {
                _isPermissionGranted.value = false
                _permissionMessage.value = "Denied permanently"
                permissionsController.openAppSettings()
            } catch (e: DeniedException) {
                _isPermissionGranted.value = false
                _permissionMessage.value = "Denied"
            }
        }
    }

    fun refreshPermissionState() {
        viewModelScope.launch {
            val state = permissionsController.getPermissionState(Permission.BLUETOOTH_LE)

            when (state) {
                PermissionState.Granted -> {
                    _isPermissionGranted.value = true
                    _permissionMessage.value = "Granted"
                }
                PermissionState.NotDetermined -> {
                    _isPermissionGranted.value = false
                    _permissionMessage.value = "Not requested"
                }
                PermissionState.Denied -> {
                    _isPermissionGranted.value = false
                    _permissionMessage.value = "Denied"
                }
                PermissionState.DeniedAlways -> {
                    _isPermissionGranted.value = false
                    _permissionMessage.value = "Denied permanently"
                }

                else -> {

                }
            }
        }
    }
}