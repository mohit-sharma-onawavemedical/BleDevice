package com.example.bledevice.screens.connection


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ConnectToBtScreen(
    viewModel: ConnectToBtViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "BLE UART Test",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(text = "Connected: ${uiState.isConnected}")
        Text(text = "Device Name: ${uiState.deviceName}")
        Text(text = "Device Address: ${uiState.deviceAddress}")

        if (uiState.isConnecting) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator()
                Text("Scanning and connecting...")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.connect() },
                enabled = !uiState.isConnecting && !uiState.isConnected,
                modifier = Modifier.weight(1f)
            ) {
                Text("Scan + Connect")
            }

            Button(
                onClick = { viewModel.disconnect() },
                enabled = uiState.isConnected,
                modifier = Modifier.weight(1f)
            ) {
                Text("Disconnect")
            }
        }

        OutlinedTextField(
            value = uiState.messageToSend,
            onValueChange = viewModel::onMessageChanged,
            label = { Text("Message to send") },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.isConnected
        )

        Button(
            onClick = { viewModel.sendMessage() },
            enabled = uiState.isConnected && uiState.messageToSend.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Received Data",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = uiState.receivedText.ifBlank { "No data received yet" }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Logs",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = if (uiState.logText.isBlank()) "No logs yet" else uiState.logText
        )

        uiState.error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Error: $it",
                color = MaterialTheme.colorScheme.error
            )
            TextButton(onClick = {}) {
                Text("Fix the error and try again")
            }
        }
    }
}

