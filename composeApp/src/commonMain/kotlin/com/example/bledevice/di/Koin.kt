package com.example.bledevice.di

import com.example.bledevice.BleStateChecker.BluetoothStateChecker
import com.example.bledevice.permissions.PermissionViewModel
import dev.icerock.moko.permissions.PermissionsController
import org.koin.core.Koin
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.includes
import org.koin.dsl.module

val vmModule = module {
    viewModel { (controller: PermissionsController, bluetoothStateChecker: BluetoothStateChecker) ->
        PermissionViewModel(controller,bluetoothStateChecker)
    }
}


fun initKoin(config: KoinAppDeclaration? = null): KoinApplication{
    return startKoin {
        config?.invoke(this)
        modules(
            vmModule
        )
    }
}