package com.example.bledevice

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform