package com.punhanaghayev.bimmerpro.core.protocol

import android.content.Context
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class UsbKdcanDeviceInfo(
    val deviceName: String,
    val vendorId: Int,
    val productId: Int,
    val productName: String,
    val chipFamily: String = UsbKdcanTransportAdapter.identifyChipFamily(vendorId)
)

/**
 * Android USB Host transport for BMW E-Series K+DCAN & USB OBD cables.
 * Supports FTDI (FT232R/H/231X), WCH (CH340/CH341A), SiLabs (CP2102/2105/2108), and Prolific (PL2303).
 */
class UsbKdcanTransportAdapter(
    private val context: Context,
    override val adapterType: AdapterType = AdapterType.USB_KDCAN
) : TransportAdapter {

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private var usbConnection: UsbDeviceConnection? = null
    private var inEndpoint: UsbEndpoint? = null
    private var outEndpoint: UsbEndpoint? = null
    private var activeVendorId: Int = 0

    override suspend fun connect() = withContext(Dispatchers.IO) {
        _connectionState.value = ConnectionState.Connecting("USB K+DCAN / OBD Cable")
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
            ?: error("USB Host servisi bulunamadı")

        val device = findSupportedKdcanDevice(usbManager)
            ?: throw IllegalStateException(
                "Takılı USB K+DCAN / OBD kablosu bulunamadı (FTDI, CH340, SiLabs CP210x, Prolific PL2303)."
            )

        if (!usbManager.hasPermission(device)) {
            throw IllegalStateException("USB cihaz erişim izni verilmedi: ${device.productName ?: device.deviceName}")
        }

        val usbInterface = device.getInterface(0)
        val conn = usbManager.openDevice(device)
            ?: throw IllegalStateException("USB cihaz açılamadı.")

        conn.claimInterface(usbInterface, true)

        for (i in 0 until usbInterface.endpointCount) {
            val ep = usbInterface.getEndpoint(i)
            if (ep.type == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                if (ep.direction == UsbConstants.USB_DIR_IN) inEndpoint = ep else outEndpoint = ep
            }
        }

        configureChipBaud115200(conn, device.vendorId)
        activeVendorId = device.vendorId
        usbConnection = conn
        val chipLabel = identifyChipFamily(device.vendorId)
        _connectionState.value = ConnectionState.Connected(
            adapterType,
            "USB [$chipLabel] ${device.productName ?: device.deviceName}"
        )
    }

    private fun configureChipBaud115200(conn: UsbDeviceConnection, vendorId: Int) {
        when (vendorId) {
            VENDOR_FTDI -> {
                conn.controlTransfer(0x40, 0x00, 0x0000, 0, null, 0, 500) // Reset
                conn.controlTransfer(0x40, 0x03, 0x001A, 0, null, 0, 500) // 115200 baud
                conn.controlTransfer(0x40, 0x04, 0x0008, 0, null, 0, 500) // 8N1
            }
            VENDOR_SILABS_CP210X -> {
                // CP2102 / CP2105 / CP2108: IFC_ENABLE + SET_BAUDRATE (115200 LE) + SET_LINE_CTL (8N1)
                conn.controlTransfer(0x41, 0x00, 0x0001, 0, null, 0, 500)
                val baudLe = byteArrayOf(0x00, 0xC2.toByte(), 0x01, 0x00) // 115200
                conn.controlTransfer(0x41, 0x1E, 0x0000, 0, baudLe, baudLe.size, 500)
                conn.controlTransfer(0x41, 0x03, 0x0800, 0, null, 0, 500)
            }
            VENDOR_PROLIFIC_PL2303 -> {
                // PL2303 CDC SET_LINE_CODING: 115200 baud, 1 stop bit, no parity, 8 data bits
                val lineCoding = byteArrayOf(0x00, 0xC2.toByte(), 0x01, 0x00, 0x00, 0x00, 0x08)
                conn.controlTransfer(0x21, 0x20, 0x0000, 0, lineCoding, lineCoding.size, 500)
                conn.controlTransfer(0x21, 0x22, 0x0003, 0, null, 0, 500) // DTR + RTS
            }
            VENDOR_WCH_CH340 -> {
                // CH340 / CH341A serial init + 115200 baud divisor
                conn.controlTransfer(0x40, 0xA1, 0x0000, 0, null, 0, 500)
                conn.controlTransfer(0x40, 0x9A, 0x1312, 0xCC03, null, 0, 500)
                conn.controlTransfer(0x40, 0x9A, 0x0F2C, 0x0008, null, 0, 500)
            }
        }
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        runCatching { usbConnection?.close() }
        usbConnection = null
        inEndpoint = null
        outEndpoint = null
        activeVendorId = 0
        _connectionState.value = ConnectionState.Disconnected
    }

    override suspend fun transceive(frame: ByteArray): ByteArray = withContext(Dispatchers.IO) {
        val conn = usbConnection ?: error("USB K+DCAN bağlı değil")
        val outEp = outEndpoint ?: error("USB OUT endpoint yok")
        val inEp = inEndpoint ?: error("USB IN endpoint yok")

        val hsfz = HsfzFrame.decode(frame)
        val kwpPacket = encodeKwpFrame(hsfz.targetAddress, hsfz.payload)
        val sent = conn.bulkTransfer(outEp, kwpPacket, kwpPacket.size, 2000)
        if (sent < 0) error("USB K+DCAN gönderim hatası")

        val rxBuf = ByteArray(256)
        val read = conn.bulkTransfer(inEp, rxBuf, rxBuf.size, 2500)
        if (read <= 2) error("ECU cevap vermedi (USB K+DCAN timeout)")

        // Strip FTDI 2-byte modem status header only for FTDI chips
        val payloadStart = if (activeVendorId == VENDOR_FTDI && read > 4) 2 else 0
        val udsPayload = rxBuf.copyOfRange(payloadStart, read)

        HsfzFrame(
            controlWord = HsfzFrame.CONTROL_DIAGNOSTIC_DATA,
            sourceAddress = hsfz.targetAddress,
            targetAddress = HsfzFrame.TESTER_ADDRESS,
            payload = udsPayload
        ).encode()
    }

    companion object {
        const val VENDOR_FTDI = 0x0403
        const val VENDOR_WCH_CH340 = 0x1A86
        const val VENDOR_SILABS_CP210X = 0x10C4
        const val VENDOR_PROLIFIC_PL2303 = 0x067B

        val SUPPORTED_VENDORS = setOf(
            VENDOR_FTDI,
            VENDOR_WCH_CH340,
            VENDOR_SILABS_CP210X,
            VENDOR_PROLIFIC_PL2303
        )

        fun identifyChipFamily(vendorId: Int): String = when (vendorId) {
            VENDOR_FTDI -> "FTDI (FT232R/H)"
            VENDOR_WCH_CH340 -> "WCH (CH340/CH341A)"
            VENDOR_SILABS_CP210X -> "SiLabs (CP2102/2105/2108)"
            VENDOR_PROLIFIC_PL2303 -> "Prolific (PL2303)"
            else -> "USB Serial (0x%04X)".format(vendorId)
        }

        internal fun encodeKwpFrame(targetEcu: Int, udsPayload: ByteArray): ByteArray {
            val header = byteArrayOf(
                (0x80 or udsPayload.size).toByte(),
                targetEcu.toByte(),
                0xF1.toByte()
            )
            val body = header + udsPayload
            val checksum = body.sumOf { it.toInt() and 0xFF } and 0xFF
            return body + byteArrayOf(checksum.toByte())
        }

        fun scanUsbDevices(context: Context): List<UsbKdcanDeviceInfo> {
            val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager ?: return emptyList()
            return usbManager.deviceList.values.map { dev ->
                UsbKdcanDeviceInfo(
                    deviceName = dev.deviceName,
                    vendorId = dev.vendorId,
                    productId = dev.productId,
                    productName = dev.productName ?: identifyChipFamily(dev.vendorId),
                    chipFamily = identifyChipFamily(dev.vendorId)
                )
            }
        }

        private fun findSupportedKdcanDevice(usbManager: UsbManager): UsbDevice? =
            usbManager.deviceList.values.firstOrNull {
                it.vendorId in SUPPORTED_VENDORS
            } ?: usbManager.deviceList.values.firstOrNull()
    }
}
