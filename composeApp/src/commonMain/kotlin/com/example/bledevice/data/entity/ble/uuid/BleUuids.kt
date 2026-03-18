package com.example.bledevice.data.entity.ble.uuid

import kotlin.uuid.Uuid
import com.juul.kable.characteristicOf
import kotlin.uuid.ExperimentalUuidApi
@OptIn(ExperimentalUuidApi::class)
object BleUuids {
    val service = Uuid.parse("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")

    val rxCharacteristic = characteristicOf(
        service = service,
        characteristic = Uuid.parse("6E400002-B5A3-F393-E0A9-E50E24DCCA9E")
    )

    val txCharacteristic = characteristicOf(
        service = service,
        characteristic = Uuid.parse("6E400003-B5A3-F393-E0A9-E50E24DCCA9E")
    )

    val cccd = Uuid.parse("00002902-0000-1000-8000-00805F9B34FB")
}