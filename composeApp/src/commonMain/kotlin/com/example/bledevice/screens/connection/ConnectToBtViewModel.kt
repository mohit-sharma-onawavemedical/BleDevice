// This file contains the ViewModel for managing Bluetooth Low Energy (BLE) connections in the app.
// It uses the Kable library for BLE operations and follows Android's ViewModel pattern for lifecycle management.
// The ViewModel handles scanning, connecting, sending/receiving data, and disconnecting from BLE devices.

package com.example.bledevice.screens.connection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bledevice.data.entity.ble.uuid.BleUuids
import com.juul.kable.Scanner
import com.juul.kable.Advertisement
import com.juul.kable.Peripheral
import com.juul.kable.logs.Logging
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlin.uuid.ExperimentalUuidApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Data class representing the UI state for the BLE connection screen.
// This holds all the mutable state that the UI can observe and react to.
// Using StateFlow allows the UI to automatically update when state changes.
data class ConnectToBtUiState(
    val isConnecting: Boolean = false, // True while attempting to connect to a device
    val isConnected: Boolean = false, // True when successfully connected to a device
    val deviceName: String = "", // Name of the connected device (from advertisement)
    val deviceAddress: String = "", // Unique identifier (MAC address) of the device
    val receivedText: String = "", // Accumulated text received from the device via notifications
    val logText: String = "", // Log of connection events and messages for debugging
    val messageToSend: String = "hello device", // Default message to send to the device
    val error: String? = null // Error message if something goes wrong, null if no error
)

// BLE UART Client class that encapsulates BLE operations.
// UART stands for Universal Asynchronous Receiver/Transmitter, commonly used for serial communication over BLE.
// This class handles scanning for devices, connecting, reading notifications, and writing data.
@OptIn(ExperimentalUuidApi::class)
class BleUartClient {

    private var peripheral: Peripheral? = null // Holds the connected BLE peripheral (device)

    // Scans for BLE devices advertising the specific service UUID and connects to the first one found.
    // Uses Kable's Scanner with filters to only find devices with our service UUID.
    // Returns the advertisement of the connected device.
    suspend fun scanAndConnect(): Advertisement {
        // Create a scanner that filters for devices with our BLE service UUID
        val advertisement = Scanner {
            filters {
                match {
                    services = listOf(BleUuids.service) // Only devices advertising this service
                }
            }
        }.advertisements.first() // Take the first matching advertisement

        // Create a Peripheral instance from the advertisement
        val newPeripheral = Peripheral(advertisement) {
            logging {
                level = Logging.Level.Data // Enable detailed logging for debugging
            }
        }

        newPeripheral.connect() // Establish the connection
        peripheral = newPeripheral // Store the connected peripheral

        return advertisement
    }

    // Checks if a peripheral is currently connected
    fun isConnected(): Boolean = peripheral != null

    // Returns a Flow of ByteArray notifications from the TX characteristic.
    // In BLE UART, TX typically means data transmitted from the device to the central (phone).
    // This allows observing incoming data as a reactive stream.
    fun notifications(): Flow<ByteArray> {
        val p = requireNotNull(peripheral) { "Peripheral is not connected" }
        return p.observe(BleUuids.txCharacteristic) // Observe changes on the TX characteristic
    }

    // Writes data to the RX characteristic on the connected peripheral.
    // In BLE UART, RX typically means data received by the device from the central.
    suspend fun write(data: ByteArray) {
        val p = requireNotNull(peripheral) { "Peripheral is not connected" }
        p.write(BleUuids.rxCharacteristic, data) // Write the byte array to the RX characteristic
    }

    // Disconnects from the current peripheral and cleans up
    suspend fun disconnect() {
        peripheral?.disconnect() // Disconnect if connected
        peripheral = null // Clear the reference
    }
}

// ViewModel class that manages the BLE connection logic and UI state.
// Extends Android's ViewModel to survive configuration changes.
// Uses coroutines for asynchronous BLE operations to avoid blocking the UI thread.
@OptIn(ExperimentalUuidApi::class)
class ConnectToBtViewModel : ViewModel() {

    private val bleClient = BleUartClient() // Instance of our BLE client

    // MutableStateFlow for internal state updates, exposed as immutable StateFlow to UI
    private val _uiState = MutableStateFlow(ConnectToBtUiState())
    val uiState: StateFlow<ConnectToBtUiState> = _uiState.asStateFlow()

    private var notificationJob: Job? = null // Job for collecting notifications, can be cancelled

    // Updates the message to send when user types in the UI
    fun onMessageChanged(value: String) {
        _uiState.value = _uiState.value.copy(messageToSend = value)
    }

    // Initiates the connection process: scanning and connecting to a BLE device
    fun connect() {
        viewModelScope.launch { // Launch in ViewModel scope to auto-cancel on ViewModel destruction
            try {
                // Update state to show connecting
                _uiState.value = _uiState.value.copy(
                    isConnecting = true,
                    error = null,
                    logText = _uiState.value.logText + "\nScanning..."
                )

                val advertisement: Advertisement = bleClient.scanAndConnect() // Scan and connect

                // Update state with connection success
                _uiState.value = _uiState.value.copy(
                    isConnecting = false,
                    isConnected = true,
                    deviceName = advertisement.name ?: "Unknown device",
                    deviceAddress = advertisement.identifier.toString(),
                    logText = _uiState.value.logText + "\nConnected to ${advertisement.name ?: "Unknown device"}"
                )

                startObservingNotifications() // Start listening for incoming data
            } catch (e: Exception) {
                // Update state with connection failure
                _uiState.value = _uiState.value.copy(
                    isConnecting = false,
                    isConnected = false,
                    error = e.message ?: "Unknown error",
                    logText = _uiState.value.logText + "\nConnect failed: ${e.message}"
                )
            }
        }
    }

    // Starts a coroutine to collect notifications from the device
    private fun startObservingNotifications() {
        notificationJob?.cancel() // Cancel any existing job
        notificationJob = viewModelScope.launch {
            try {
                bleClient.notifications().collect { bytes -> // Collect incoming byte arrays
                    val text = bytes.decodeToString() // Convert bytes to string (assuming UTF-8)
                    _uiState.value = _uiState.value.copy(
                        receivedText = _uiState.value.receivedText + text, // Append to received text
                        logText = _uiState.value.logText + "\nReceived: $text" // Log the receipt
                    )
                }
            } catch (e: Exception) {
                // Handle notification errors
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Notification error",
                    logText = _uiState.value.logText + "\nNotification error: ${e.message}"
                )
            }
        }
    }

    // Sends the current message to the connected device
    fun sendMessage() {
        viewModelScope.launch {
            try {
                val message = _uiState.value.messageToSend
                bleClient.write(message.encodeToByteArray()) // Encode string to bytes and write

                // Log the sent message
                _uiState.value = _uiState.value.copy(
                    logText = _uiState.value.logText + "\nSent: $message"
                )
            } catch (e: Exception) {
                // Handle send errors
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Send failed",
                    logText = _uiState.value.logText + "\nSend failed: ${e.message}"
                )
            }
        }
    }

    // Disconnects from the device and resets the state
    fun disconnect() {
        viewModelScope.launch {
            try {
                notificationJob?.cancel() // Stop observing notifications
                bleClient.disconnect() // Disconnect the peripheral
                // Reset state to initial, keeping only the log
                _uiState.value = ConnectToBtUiState(
                    logText = _uiState.value.logText + "\nDisconnected"
                )
            } catch (e: Exception) {
                // Handle disconnect errors
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Disconnect failed",
                    logText = _uiState.value.logText + "\nDisconnect failed: ${e.message}"
                )
            }
        }
    }

    // Called when ViewModel is cleared (e.g., when activity/fragment is destroyed)
    override fun onCleared() {
        notificationJob?.cancel() // Ensure notification job is cancelled
        super.onCleared()
    }
}