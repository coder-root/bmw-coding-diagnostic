package com.punhanaghayev.bimmerpro.core.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhysicalUdsParserTest {

    @Test
    fun `rejects 1-byte shifted garbage and out-of-range real F10 payloads`() {
        // Previously 1-byte 0x78 became 0x7800 / 10 = 3072.0 bar
        val hpfp1Byte = byteArrayOf(0x58.toByte(), 0x66.toByte(), 0x78.toByte())
        assertEquals(240.0, PhysicalUdsParser.parsePhysicalPidValue("hpfp_actual", hpfp1Byte, 0x5866)!!, 0.1)

        // Previously 0x78 0x00 = 3072.0 bar -> now rejected by sanity range (0..450 bar)
        val hpfpCorrupt2Byte = byteArrayOf(0x58.toByte(), 0x66.toByte(), 0x78.toByte(), 0x00.toByte())
        assertNull(PhysicalUdsParser.parsePhysicalPidValue("hpfp_actual", hpfpCorrupt2Byte, 0x5866))

        // Previously 0x8A 0x94 = -3006.0 deg -> now rejected by sanity range (-25..25 deg)
        val timingCorrupt = byteArrayOf(0x58.toByte(), 0x6A.toByte(), 0x8A.toByte(), 0x94.toByte())
        assertNull(PhysicalUdsParser.parsePhysicalPidValue("timing_corr_4", timingCorrupt, 0x586A))

        // Previously 0xF4 0x00 = 62.464 Lambda -> now rejected by sanity range (0.5..2.0)
        val lambdaCorrupt = byteArrayOf(0x58.toByte(), 0x63.toByte(), 0xF4.toByte(), 0x00.toByte())
        assertNull(PhysicalUdsParser.parsePhysicalPidValue("lambda_afr", lambdaCorrupt, 0x5863))

        // Previously 0x00 -> -40.0 C trans_temp -> now rejected (-20..160 C)
        val transZero = byteArrayOf(0x43.toByte(), 0x20.toByte(), 0x00.toByte())
        assertNull(PhysicalUdsParser.parsePhysicalPidValue("trans_temp", transZero, 0x4320))
    }

    @Test
    fun `rejects mismatched DID echo`() {
        val payload = byteArrayOf(0x58.toByte(), 0x05.toByte(), 0x69.toByte()) // 105 - 40 = 65C oil_temp
        assertEquals(65.0, PhysicalUdsParser.parsePhysicalPidValue("oil_temp", payload, 0x5805)!!, 0.1)
        assertNull(PhysicalUdsParser.parsePhysicalPidValue("coolant", payload, 0xF405))
    }

    @Test
    fun `parses SAE J1979 OBD-II Mode 01 fallback payloads`() {
        // RPM: 0x0C, 0x0C 0x80 -> 3200 / 4 = 800 rpm
        assertEquals(800.0, PhysicalUdsParser.parseObdMode01Response("rpm", byteArrayOf(0x0C, 0x0C, 0x80.toByte()))!!, 0.1)
        // Coolant: 0x41 0x05 0x82 -> 130 - 40 = 90 C
        assertEquals(90.0, PhysicalUdsParser.parseObdMode01Response("coolant", byteArrayOf(0x41, 0x05, 0x82.toByte()))!!, 0.1)
        // IAT: 0x0F 0x4B -> 75 - 40 = 35 C
        assertEquals(35.0, PhysicalUdsParser.parseObdMode01Response("iat", byteArrayOf(0x0F, 0x4B))!!, 0.1)
        // Lambda: 0x24 0x80 0x00 -> (32768 * 2) / 65536 = 1.00
        assertEquals(1.0, PhysicalUdsParser.parseObdMode01Response("lambda_afr", byteArrayOf(0x24, 0x80.toByte(), 0x00))!!, 0.01)
    }
}
