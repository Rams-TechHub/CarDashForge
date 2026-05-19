package com.qilabs.cardashforge.ui.util

fun Int.toDisplaySpeed(imperial: Boolean): String =
    if (imperial) "${(this * 0.621371).toInt()} mph" else "$this km/h"

fun Int.toDisplayTemp(imperial: Boolean): String =
    if (imperial) "${(this * 9.0 / 5 + 32).toInt()} °F" else "$this °C"
