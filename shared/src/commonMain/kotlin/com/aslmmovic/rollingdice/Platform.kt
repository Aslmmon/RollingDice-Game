package com.aslmmovic.rollingdice

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform