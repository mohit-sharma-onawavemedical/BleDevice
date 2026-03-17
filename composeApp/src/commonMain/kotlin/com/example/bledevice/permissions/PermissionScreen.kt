package com.example.bledevice.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bledevice.BleStateChecker.rememberBluetoothStateChecker
import dev.icerock.moko.permissions.compose.BindEffect
import dev.icerock.moko.permissions.compose.rememberPermissionsControllerFactory
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PermissionScreen(
    viewModel: PermissionViewModel
) {
    LaunchedEffect(Unit) {
        viewModel.refreshBluetoothState()
        viewModel.refreshPermissionState()
    }

    if (viewModel.showBluetoothDialog.value) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissBluetoothDialog() },
            title = { Text("Bluetooth is disabled") },
            text = {
                Text("Please enable Bluetooth from Control Center or Settings to continue.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissBluetoothDialog()
                        viewModel.enableBluetooth()
                    }
                ) {
                    Text("Enable Bluetooth")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissBluetoothDialog() }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Ask for BLE permission")

        Button(
            onClick = viewModel::onPermissionClick,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Request permission")
        }

        Text(
            text = "Permission state: ${viewModel.permissionMessage.value}",
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = "Is permission granted: ${viewModel.isPermissionGranted.value}",
            modifier = Modifier.padding(top = 8.dp)
        )

        Button(
            onClick = viewModel::onConnectClick,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Connect")
        }

        Text(
            text = "Bluetooth state: ${viewModel.bluetoothMessage.value}",
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = "Is Bluetooth enabled: ${viewModel.isBluetoothEnabled.value}",
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun PermissionRoute() {
    val factory = rememberPermissionsControllerFactory()
    val checker = rememberBluetoothStateChecker()

    val controller = remember(factory) {
        factory.createPermissionsController()
    }

    val viewModel: PermissionViewModel = koinViewModel {
        parametersOf(controller, checker)
    }

    BindEffect(controller)

    PermissionScreen(viewModel)
}
