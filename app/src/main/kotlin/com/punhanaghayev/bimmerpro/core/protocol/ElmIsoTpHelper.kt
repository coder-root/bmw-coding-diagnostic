package com.punhanaghayev.bimmerpro.core.protocol

/**
 * Shared ELM327 / STN2255 AT response parser & ISO 15765-2 multi-frame helper
 * used by Wi-Fi STN, BLE GATT, and Classic Bluetooth SPP OBD adapters.
 */
object ElmIsoTpHelper {

    fun parseVoltage(raw: String): Double? {
        val match = Regex("(\\d{1,2}\\.\\d{1,2})").find(raw) ?: return null
        return match.groupValues[1].toDoubleOrNull()
    }

    fun isFirstFrameResponse(raw: String): Boolean {
        val frames = extractRawCanFrames(raw)
        val first = frames.firstOrNull() ?: return false
        return first.isNotEmpty() && ((first[0].toInt() and 0xF0) ushr 4) == 1
    }

    fun parseUdsResponse(raw: String): ByteArray {
        val lines = raw.replace(">", "").split(Regex("[\r\n]+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
        if (lines.any { it.contains("NO DATA", ignoreCase = true) || it.contains("ERROR", ignoreCase = true) }) {
            return byteArrayOf(0x7F, 0x22, 0x31)
        }

        val allFrames = extractRawCanFrames(raw)
        if (allFrames.isEmpty()) return byteArrayOf(0x7F, 0x22, 0x31)

        // Filter out intermediate NRC 0x78 (Response Pending) frames if a subsequent frame arrived
        val finalFrames = if (allFrames.size > 1) {
            val filtered = allFrames.filterNot { f ->
                (f.size >= 4 && (f[0].toInt() and 0xFF) <= 0x07 && (f[1].toInt() and 0xFF) == 0x7F && (f[3].toInt() and 0xFF) == 0x78) ||
                    (f.size >= 3 && (f[0].toInt() and 0xFF) == 0x7F && (f[2].toInt() and 0xFF) == 0x78)
            }
            filtered.ifEmpty { allFrames }
        } else {
            allFrames
        }

        return if (finalFrames.size > 1) {
            IsoTpCodec.reassemble(finalFrames)
        } else {
            val single = finalFrames.first()
            val pci = (single[0].toInt() and 0xF0) ushr 4
            val sfLen = single[0].toInt() and 0x0F
            if (pci == 0 && sfLen in 1 until single.size) {
                single.copyOfRange(1, 1 + sfLen)
            } else {
                single
            }
        }
    }

    private fun extractRawCanFrames(raw: String): List<ByteArray> {
        val lines = raw.replace(">", "").split(Regex("[\r\n]+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        return lines.mapNotNull { line ->
            // Ignore non-hex status lines (OK, SEARCHING..., BUS INIT, STOPPED, etc.)
            if (line.contains("SEARCHING", ignoreCase = true) ||
                line.contains("STOPPED", ignoreCase = true) ||
                line.equals("OK", ignoreCase = true)
            ) return@mapNotNull null

            val rawTokens = line.split(Regex("\\s+")).filter { it.isNotBlank() }
            val (hasCanIdHeader, bytes) = if (rawTokens.size == 1) {
                // Compact ATS0 mode (no spaces), e.g.:
                // BMW Extended CAN with ATH1: "610F1065003003201F4" (3-char CAN ID "610" + even hex payload)
                // Standard OBD-II with ATH1:  "7E804410C1AF8"       (3-char CAN ID "7E8" + even hex payload)
                // Or 29-bit header (8 chars) / no header (even length)
                val compact = rawTokens[0].uppercase()
                if (!compact.all { it.isDigit() || it in 'A'..'F' } || compact.length < 4) {
                    return@mapNotNull null
                }
                val (hasHdr, payloadHex) = when {
                    // 11-bit CAN ID (3 hex chars) makes total length ODD (e.g. 3 + 16 = 19, 3 + 10 = 13)
                    compact.length % 2 == 1 && compact.length >= 5 -> true to compact.substring(3)
                    // 29-bit extended CAN ID (8 hex chars) starting with 18DA.. or 18DB..
                    compact.length >= 12 && (compact.startsWith("18DA") || compact.startsWith("18DB")) -> true to compact.substring(8)
                    else -> false to compact
                }
                if (payloadHex.length < 2 || payloadHex.length % 2 != 0) return@mapNotNull null
                hasHdr to payloadHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            } else {
                // Space-separated ATS1 mode, e.g. "610 F1 06 50 03 00 32 01 F4"
                val hasHdr = rawTokens.firstOrNull()?.let {
                    it.length == 3 && it.all { c -> c.isDigit() || c.uppercaseChar() in 'A'..'F' }
                } == true
                val byteTokens = (if (hasHdr) rawTokens.drop(1) else rawTokens)
                    .filter { it.length == 2 && it.all { c -> c.isDigit() || c.uppercaseChar() in 'A'..'F' } }
                if (byteTokens.isEmpty()) return@mapNotNull null
                hasHdr to byteTokens.map { it.toInt(16).toByte() }.toByteArray()
            }

            when {
                // BMW Extended Addressing: target tester byte 0xF1 or 0xF4 precedes ISO-TP PCI byte
                hasCanIdHeader && bytes.size > 2 && ((bytes[0].toInt() and 0xFF) == 0xF4 || (bytes[0].toInt() and 0xFF) == 0xF1) ->
                    bytes.copyOfRange(1, bytes.size)
                bytes.size > 3 && (bytes[0].toInt() and 0xFF) == 0x06 && (bytes[1].toInt() and 0xFF) == 0xF1 ->
                    bytes.copyOfRange(2, bytes.size)
                bytes.size > 2 && ((bytes[0].toInt() and 0xF0) ushr 4) == 6 &&
                    (bytes[1].toInt() and 0xFF) == 0xF4 ->
                    bytes.copyOfRange(2, bytes.size)
                else -> bytes
            }
        }
    }
}
