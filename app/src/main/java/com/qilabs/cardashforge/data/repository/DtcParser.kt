package com.qilabs.cardashforge.data.repository

import com.qilabs.cardashforge.domain.model.DtcCode

object DtcParser {

    private val DTC_DATABASE = mapOf(
        "P0300" to "Random/Multiple Cylinder Misfire Detected",
        "P0301" to "Cylinder 1 Misfire Detected",
        "P0302" to "Cylinder 2 Misfire Detected",
        "P0303" to "Cylinder 3 Misfire Detected",
        "P0304" to "Cylinder 4 Misfire Detected",
        "P0171" to "System Too Lean (Bank 1)",
        "P0172" to "System Too Rich (Bank 1)",
        "P0420" to "Catalyst System Efficiency Below Threshold (Bank 1)",
        "P0128" to "Coolant Thermostat Temperature Below Regulating Temp",
        "P0113" to "Intake Air Temperature Sensor 1 Circuit High",
        "P0130" to "O2 Sensor Circuit Malfunction (Bank 1 Sensor 1)",
        "P0442" to "Evaporative Emission System Leak Detected (Small Leak)",
        "P0455" to "Evaporative Emission System Leak Detected (Gross Leak)",
        "P0500" to "Vehicle Speed Sensor Malfunction",
        "P0700" to "Transmission Control System Malfunction"
    )

    fun parseResponse(rawResponse: String): List<DtcCode> {
        val dtcs = mutableListOf<DtcCode>()
        val cleaned = rawResponse.replace("\r", "").replace("\n", "").replace(">", "").trim()
        val marker = "43"
        if (!cleaned.contains(marker)) return dtcs

        val payload = cleaned.substringAfter(marker).replace(" ", "")
        // Pairs of hex bytes represent each DTC code (e.g. 0300 -> P0300)
        var i = 0
        while (i + 3 < payload.length) {
            val byte1Hex = payload.substring(i, i + 2).toIntOrNull(16) ?: break
            val byte2Hex = payload.substring(i + 2, i + 4).toIntOrNull(16) ?: break
            if (byte1Hex == 0 && byte2Hex == 0) break

            val dtcString = formatDtc(byte1Hex, byte2Hex)
            val desc = DTC_DATABASE[dtcString] ?: "Standard OBD2 Trouble Code"
            dtcs.add(DtcCode(dtcString, desc))
            i += 4
        }
        return dtcs
    }

    private fun formatDtc(b1: Int, b2: Int): String {
        val typeChar = when ((b1 and 0xC0) shr 6) {
            0 -> 'P' // Powertrain
            1 -> 'C' // Chassis
            2 -> 'B' // Body
            else -> 'U' // Network
        }
        val digit2 = (b1 and 0x30) shr 4
        val digit3 = (b1 and 0x0F).toString(16).uppercase()
        val digit4 = (b2 and 0xF0 shr 4).toString(16).uppercase()
        val digit5 = (b2 and 0x0F).toString(16).uppercase()
        return "$typeChar$digit2$digit3$digit4$digit5"
    }
}
