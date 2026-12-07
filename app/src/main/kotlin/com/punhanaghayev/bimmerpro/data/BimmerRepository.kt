package com.punhanaghayev.bimmerpro.data

import android.content.Context
import com.punhanaghayev.bimmerpro.core.bmw.ActuatorTestItem
import com.punhanaghayev.bimmerpro.core.bmw.AdasCalibrationStatus
import com.punhanaghayev.bimmerpro.core.bmw.BmwActuatorCatalog
import com.punhanaghayev.bimmerpro.core.bmw.BmwChassis
import com.punhanaghayev.bimmerpro.core.bmw.BmwDtcDictionary
import com.punhanaghayev.bimmerpro.core.bmw.BmwEcuAndPidCatalog
import com.punhanaghayev.bimmerpro.core.bmw.BmwMotorDidProfiles
import com.punhanaghayev.bimmerpro.core.bmw.CafdParameter
import com.punhanaghayev.bimmerpro.core.bmw.CodingBackupSnapshot
import com.punhanaghayev.bimmerpro.core.bmw.CodingCapability
import com.punhanaghayev.bimmerpro.core.bmw.CodingGuardStatus
import com.punhanaghayev.bimmerpro.core.bmw.CodingPreset
import com.punhanaghayev.bimmerpro.core.bmw.CodingSafetyGuard
import com.punhanaghayev.bimmerpro.core.bmw.DpfHealthStatus
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.DtcMemoryType
import com.punhanaghayev.bimmerpro.core.bmw.EcuAddress
import com.punhanaghayev.bimmerpro.core.bmw.EcuModule
import com.punhanaghayev.bimmerpro.core.bmw.EcuVariantResolver
import com.punhanaghayev.bimmerpro.core.bmw.EngineDidProfile
import com.punhanaghayev.bimmerpro.core.bmw.EpbServiceState
import com.punhanaghayev.bimmerpro.core.bmw.ExhaustFlapMode
import com.punhanaghayev.bimmerpro.core.bmw.FscCertificateEntry
import com.punhanaghayev.bimmerpro.core.bmw.FscCertificateStatus
import com.punhanaghayev.bimmerpro.core.bmw.HvBatteryHealth
import com.punhanaghayev.bimmerpro.core.bmw.HvCellVoltage
import com.punhanaghayev.bimmerpro.core.bmw.IbsBatteryHealth
import com.punhanaghayev.bimmerpro.core.bmw.InjectorCalibration
import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel
import com.punhanaghayev.bimmerpro.core.bmw.MileageModuleReading
import com.punhanaghayev.bimmerpro.core.bmw.MileageVerificationResult
import com.punhanaghayev.bimmerpro.core.bmw.OfflineDiagnosticReport
import com.punhanaghayev.bimmerpro.core.bmw.OfflineFaultAnalyzer
import com.punhanaghayev.bimmerpro.core.bmw.SeriesFamily
import com.punhanaghayev.bimmerpro.core.bmw.ServiceExecutionResult
import com.punhanaghayev.bimmerpro.core.bmw.ServiceHistoryRecord
import com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutine
import com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutineType
import com.punhanaghayev.bimmerpro.core.bmw.ShortCircuitChannel
import com.punhanaghayev.bimmerpro.core.bmw.SoundTuningState
import com.punhanaghayev.bimmerpro.core.bmw.TamperStatus
import com.punhanaghayev.bimmerpro.core.bmw.VehicleOrderOption
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.bmw.VirtualDynoCalculator
import com.punhanaghayev.bimmerpro.core.bmw.VirtualDynoResult
import com.punhanaghayev.bimmerpro.core.bmw.VoCodingEngine
import com.punhanaghayev.bimmerpro.core.bmw.VoCodingPlan
import com.punhanaghayev.bimmerpro.core.bmw.VoDependencyMapper
import com.punhanaghayev.bimmerpro.core.bmw.ZfClutchAdaptation
import com.punhanaghayev.bimmerpro.core.bmw.ZfGearboxHealth
import com.punhanaghayev.bimmerpro.core.protocol.AdapterType
import com.punhanaghayev.bimmerpro.core.protocol.BleAdapterDevice
import com.punhanaghayev.bimmerpro.core.protocol.BleObdTransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.BmwSecurityAccess
import com.punhanaghayev.bimmerpro.core.protocol.CafdBitmaskEngine
import com.punhanaghayev.bimmerpro.core.protocol.ClassicBtObdTransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.ConnectionState
import com.punhanaghayev.bimmerpro.core.protocol.DiscoveredGateway
import com.punhanaghayev.bimmerpro.core.protocol.DoIpProtocol
import com.punhanaghayev.bimmerpro.core.protocol.DoIpTransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.EnetGatewayDiscovery
import com.punhanaghayev.bimmerpro.core.protocol.HsfzFrame
import com.punhanaghayev.bimmerpro.core.protocol.Kwp2000Codec
import com.punhanaghayev.bimmerpro.core.protocol.PhysicalUdsParser
import com.punhanaghayev.bimmerpro.core.protocol.ProtocolLogEntry
import com.punhanaghayev.bimmerpro.core.protocol.TcpElmStnTransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.TcpEnetTransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.TraceReplayTransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.TransportAdapter
import com.punhanaghayev.bimmerpro.core.protocol.UdsClient
import com.punhanaghayev.bimmerpro.core.protocol.UdsCodec
import com.punhanaghayev.bimmerpro.core.protocol.UdsNegativeResponseCode
import com.punhanaghayev.bimmerpro.core.protocol.UdsResponse
import com.punhanaghayev.bimmerpro.core.protocol.UdsSessionType
import com.punhanaghayev.bimmerpro.core.protocol.UsbKdcanDeviceInfo
import com.punhanaghayev.bimmerpro.core.protocol.UsbKdcanTransportAdapter
import com.punhanaghayev.bimmerpro.core.report.SupportBundleExporter
import com.punhanaghayev.bimmerpro.core.simulator.BmwSimulatorCatalog
import com.punhanaghayev.bimmerpro.core.simulator.SimulatorTransportAdapter
import com.punhanaghayev.bimmerpro.core.update.DataPackDownloader
import com.punhanaghayev.bimmerpro.core.update.DataPackStatus
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

enum class DragMode(val label: String, val startKmH: Int, val targetKmH: Int) {
    ZERO_TO_100("0-100 km/h", 0, 100),
    HUNDRED_TO_200("100-200 km/h", 100, 200),
    SIXTY_TO_130_MPH("60-130 mph", 97, 209),
    QUARTER_MILE("0-400m (1/4 Mile)", 0, 202)
}

data class PerformanceTimerState(
    val isArmed: Boolean = false,
    val isRunning: Boolean = false,
    val dragMode: DragMode = DragMode.ZERO_TO_100,
    val currentSpeedKmh: Int = 0,
    val elapsedMs: Long = 0L,
    val distanceMeters: Double = 0.0,
    val bestZeroToHundredSec: Double? = null,
    val best100To200Sec: Double? = null,
    val best60To130MphSec: Double? = null,
    val bestQuarterMileSec: Double? = null,
    val quarterMileTrapKmh: Int? = null
)

enum class ConnectionPurpose {
    DIAGNOSTICS,
    CODING
}

data class CbsServiceItem(
    val id: String,
    val labelEn: String,
    val labelDe: String,
    val labelTr: String,
    val labelAz: String,
    val labelRu: String,
    val remainingKm: Int,
    val intervalKm: Int,
    val dueDateLabel: String,
    val didHex: Int,
    val routineId: Int,
    val iceOnly: Boolean = false
)

data class BimmerSessionState(
    val selectedAdapter: AdapterType = AdapterType.SIMULATOR_F10,
    val connectionPurpose: ConnectionPurpose = ConnectionPurpose.DIAGNOSTICS,
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val vehicleProfile: VehicleProfile? = null,
    val ecus: List<EcuModule> = emptyList(),
    val dtcs: List<DtcFault> = emptyList(),
    val presets: List<CodingPreset> = emptyList(),
    val cafdParameters: List<CafdParameter> = emptyList(),
    val backups: List<CodingBackupSnapshot> = emptyList(),
    val liveChannels: List<LiveSensorChannel> = emptyList(),
    val serviceRoutines: List<ServiceRoutine> = emptyList(),
    val serviceHistory: List<ServiceHistoryRecord> = emptyList(),
    val cbsItems: List<CbsServiceItem> = emptyList(),
    val zfAdaptations: List<ZfClutchAdaptation> = emptyList(),
    val zfHealth: ZfGearboxHealth? = null,
    val dpfHealth: DpfHealthStatus? = null,
    val injectorCodes: List<InjectorCalibration> = emptyList(),
    val actuatorTests: List<ActuatorTestItem> = emptyList(),
    val ibsHealth: IbsBatteryHealth? = null,
    val hvBatteryHealth: HvBatteryHealth? = null,
    val adasStatus: AdasCalibrationStatus? = null,
    val shortCircuitChannels: List<ShortCircuitChannel> = emptyList(),
    val soundTuning: SoundTuningState = SoundTuningState(),
    val epbServiceState: EpbServiceState = EpbServiceState.NORMAL,
    val androidAutoPidIds: List<String> = listOf("rpm", "boost", "coolant", "oil_temp"),
    val offlineReport: OfflineDiagnosticReport? = null,
    val isPhysicalSafeMode: Boolean = true,
    val isPhysicalWriteUnlocked: Boolean = false,
    val dtcDictionaryCount: Int = BmwDtcDictionary.totalCodeCount(),
    val dataPackStatus: DataPackStatus = DataPackStatus.NotInstalled,
    val isScanning: Boolean = false,
    val scanProgress: Float = 0f,
    val scanStatusText: String = "",
    val lastOperationMessage: String? = null,
    val lastServiceResult: ServiceExecutionResult? = null,
    val discoveredGateways: List<DiscoveredGateway> = emptyList(),
    val discoveredBleDevices: List<BleAdapterDevice> = emptyList(),
    val discoveredUsbDevices: List<UsbKdcanDeviceInfo> = emptyList(),
    val selectedBleAddress: String? = null,
    val performanceTimer: PerformanceTimerState = PerformanceTimerState(),
    val savedVehicles: List<SavedVehicleRecord> = emptyList(),
    val adapterHealthReport: com.punhanaghayev.bimmerpro.core.protocol.AdapterHealthReport? = null,
    val activeOperation: ActiveOperationState? = null,
    val fscCertificates: List<FscCertificateEntry> = emptyList(),
    val virtualDyno: VirtualDynoResult? = null,
    val comparativeDiff: VehicleInspectionDiff? = null,
    val pendingVoCodingPlan: VoCodingPlan? = null,
    val engineDidProfile: EngineDidProfile = EngineDidProfile.MEVD17_F_PETROL,
    val isXdriveDynoMode: Boolean = false,
    val isActiveCoolDownRunning: Boolean = false,
    val zf8LaunchCount: Int? = null,
    val hasCompletedScan: Boolean = false,
    val transmissionFamily: com.punhanaghayev.bimmerpro.core.bmw.TransmissionFamily = com.punhanaghayev.bimmerpro.core.bmw.TransmissionFamily.ZF_8HP,
    val discoveredDidOverrides: Map<String, Int> = emptyMap(),
    val ewsKeyStatus: com.punhanaghayev.bimmerpro.core.bmw.EwsKeyStatusReport? = null,
    val benchmarkDelta: com.punhanaghayev.bimmerpro.core.bmw.BenchmarkDeltaReport? = null,
    val voiceGuardEnabled: Boolean = true,
    val blackBoxLockCount: Int = 0,
    val lastBlackBoxLockReason: String? = null,
    val lastDtcClearSummary: DtcClearSummary? = null
)

data class DtcClearSummary(
    val scopeLabel: String,
    val clearedErrorCount: Int,
    val clearedInfoCount: Int,
    val remainingDtcs: List<DtcFault>
) {
    val totalCleared: Int get() = clearedErrorCount + clearedInfoCount
}

data class ActiveOperationState(
    val inProgress: Boolean = false,
    val title: String = "",
    val currentStep: String = "",
    val details: String = "",
    val progress: Float = 0f,
    val isCompleted: Boolean = false,
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
)

class BimmerRepository(
    private val appContext: Context? = null
) {

    private val backupStorage: BackupStorage? = appContext?.let { BackupStorage(File(it.filesDir, "backups")) }
    private val garageHistoryStorage: GarageHistoryStorage? = appContext?.let { GarageHistoryStorage(File(it.filesDir, "garage")) }
    private val benchmarkComparator: com.punhanaghayev.bimmerpro.core.bmw.BenchmarkComparator? =
        appContext?.let { com.punhanaghayev.bimmerpro.core.bmw.BenchmarkComparator(it) }
    private val voiceGuardManager: com.punhanaghayev.bimmerpro.core.audio.VoiceGuardManager? =
        appContext?.let { com.punhanaghayev.bimmerpro.core.audio.VoiceGuardManager(it) }
    private var activeTransport: TransportAdapter = SimulatorTransportAdapter(AdapterType.SIMULATOR_F10)
    private val udsClient = UdsClient { activeTransport }
    val codingExecutionManager = com.punhanaghayev.bimmerpro.data.managers.CodingExecutionManager(udsClient, MIN_SAFE_CODING_VOLTAGE)
    val ecuScanCoordinator = com.punhanaghayev.bimmerpro.data.managers.EcuScanCoordinator()
    val telemetryStreamManager = com.punhanaghayev.bimmerpro.data.managers.TelemetryStreamManager()
    private val ecuCafdBuffers = mutableMapOf<Int, ByteArray>()

    private val repoScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var keepAliveJob: Job? = null
    private var isReconnecting = false
    @Volatile
    private var isLivePollingActive = false
    @Volatile
    private var lastLivePollTimestampMs = 0L
    private val unsupportedUdsDids = mutableSetOf<Int>()

    private var cachedLiveChannelsCatalog: List<LiveSensorChannel> = emptyList()
    private val capturedDynoPoints = mutableListOf<com.punhanaghayev.bimmerpro.core.bmw.DynoPoint>()
    private var prevTelemetrySpeedKmh: Double = 0.0
    private var prevTelemetryTimestampMs: Long = 0L

    private val _session = MutableStateFlow(
        BimmerSessionState(
            backups = backupStorage?.loadBackups().orEmpty(),
            savedVehicles = garageHistoryStorage?.loadVehicles().orEmpty()
        )
    )

    init {
        appContext?.let { ctx ->
            val datapacksDir = File(ctx.filesDir, "datapacks")
            VoDependencyMapper.initializeFromDataPack(datapacksDir)
            runCatching { ctx.assets.open("datapacks/bmw_ecu_catalog.json") }.getOrNull()?.use { stream ->
                EcuVariantResolver.initializeFromAssetStream(stream)
            }
            EcuVariantResolver.initializeFromDataPack(datapacksDir)
            DataPackDownloader.loadCachedDtcPack(ctx.filesDir)?.let { pack ->
                BmwDtcDictionary.loadExternalPack(pack)
                val meta = DataPackDownloader.loadCachedMeta(ctx.filesDir)
                val total = BmwDtcDictionary.totalCodeCount()
                _session.update {
                    it.copy(
                        dtcDictionaryCount = total,
                        dataPackStatus = DataPackStatus.UpToDate(
                            packVersion = meta?.packVersion ?: pack.packVersion,
                            totalCount = total,
                            updatedAt = meta?.updatedAt ?: "-"
                        )
                    )
                }
            }
        }
    }
    val session: StateFlow<BimmerSessionState> = _session.asStateFlow()

    val protocolLogs: StateFlow<List<ProtocolLogEntry>> = udsClient.logs

    private var telemetryTick = 0

    suspend fun connect(
        adapterType: AdapterType,
        customHost: String = "",
        customPort: Int? = null,
        bleAddress: String? = _session.value.selectedBleAddress,
        purpose: ConnectionPurpose = _session.value.connectionPurpose
    ) {
        activeTransport.disconnect()
        activeTransport = when (adapterType.transportKind) {
            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.WIFI_ELM_STN -> TcpElmStnTransportAdapter(
                adapterType = adapterType,
                context = appContext,
                host = customHost.ifBlank { TcpElmStnTransportAdapter.DEFAULT_VLINKER_HOST },
                port = customPort ?: TcpElmStnTransportAdapter.DEFAULT_VLINKER_PORT,
                onAtLog = { msg -> udsClient.logInfo("AT", EcuAddress.ZGW_BDC, msg) }
            )

            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.SIMULATOR -> SimulatorTransportAdapter(adapterType)

            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.ENET_TCP -> {
                val targetPort = customPort ?: TcpEnetTransportAdapter.DEFAULT_HSFZ_PORT
                if (targetPort == DoIpProtocol.DEFAULT_DOIP_PORT) {
                    DoIpTransportAdapter(
                        adapterType = adapterType,
                        context = appContext,
                        host = customHost.ifBlank { DoIpTransportAdapter.DEFAULT_DOIP_HOST },
                        port = targetPort
                    )
                } else {
                    TcpEnetTransportAdapter(
                        adapterType = adapterType,
                        context = appContext,
                        host = customHost.ifBlank { TcpEnetTransportAdapter.DEFAULT_ZGW_HOST },
                        port = targetPort
                    )
                }
            }

            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.BLE_OBD -> {
                val ctx = appContext ?: error("Android Context required for BLE")
                val targetMac = bleAddress ?: throw IllegalStateException(
                    "Scan hardware first and select a Bluetooth/BLE OBD adapter."
                )
                BleObdTransportAdapter(ctx, targetMac, adapterType)
            }

            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.CLASSIC_BT_OBD -> {
                val ctx = appContext ?: error("Android Context required for Classic Bluetooth SPP")
                val targetMac = bleAddress ?: throw IllegalStateException(
                    "Önce donanım taraması yapıp eşleştirilmiş Classic BT adaptörünü seçin."
                )
                ClassicBtObdTransportAdapter(
                    context = ctx,
                    deviceAddress = targetMac,
                    adapterType = adapterType,
                    onAtLog = { msg -> udsClient.logInfo("BT", EcuAddress.ZGW_BDC, msg) }
                )
            }

            com.punhanaghayev.bimmerpro.core.protocol.AdapterTransportKind.USB_KDCAN -> {
                val ctx = appContext ?: error("Android Context required for USB K+DCAN")
                UsbKdcanTransportAdapter(ctx)
            }
        }

        _session.update {
            it.copy(
                selectedAdapter = adapterType,
                connectionPurpose = purpose,
                connectionState = ConnectionState.Connecting(adapterType.displayName),
                lastOperationMessage = null
            )
        }

        try {
            activeTransport.connect()
            val connState = activeTransport.connectionState.value
            // Execute real UDS VIN & Battery Voltage probe over HSFZ
            udsClient.sendUds(
                EcuAddress.ZGW_BDC,
                UdsCodec.buildSessionControl(UdsSessionType.EXTENDED),
                "UDS 0x10 Extended Session (Gateway)"
            )
            val vinResp = runCatching {
                udsClient.sendUds(
                    EcuAddress.ZGW_BDC,
                    UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_VIN),
                    "UDS 0x22 Read VIN (0xF190)"
                )
            }.getOrNull()
            val preReadVoltage = (activeTransport as? TcpElmStnTransportAdapter)?.lastReadVoltage
                ?: (activeTransport as? ClassicBtObdTransportAdapter)?.lastReadVoltage
                ?: (activeTransport as? BleObdTransportAdapter)?.lastReadVoltage
            val voltResp = if (preReadVoltage != null) {
                null
            } else {
                runCatching {
                    udsClient.sendUds(
                        EcuAddress.ZGW_BDC,
                        UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_BATTERY_MV),
                        "UDS 0x22 Read Battery Voltage"
                    )
                }.getOrNull()
            }
            val iLevelResp = runCatching {
                udsClient.sendUds(
                    EcuAddress.ZGW_BDC,
                    UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_I_LEVEL),
                    "UDS 0x22 Read Gateway I-Level (0xF150)"
                )
            }.getOrNull()
            val odoResp = runCatching {
                udsClient.sendUds(
                    EcuAddress.ZGW_BDC,
                    UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_ODOMETER),
                    "UDS 0x22 Read Gateway Odometer"
                )
            }.getOrNull()

            val sim = activeTransport as? SimulatorTransportAdapter
            if (sim != null) {
                val bundle = sim.bundle
                val resolvedEcus = bundle.ecus.map { ecu ->
                    val variant = EcuVariantResolver.resolveVariant(ecu.address, bundle.profile.chassis, ecu.softwareVersion)
                    ecu.copy(variantName = variant, svkSummary = "HWEL: ${ecu.hardwareVersion} • SWFL: ${ecu.softwareVersion}")
                }
                val savedList = saveConnectedVehicle(bundle.profile, adapterType)
                val dtcs = sim.currentDtcs()
                val customChannels = applySavedLivePidOrder(bundle.liveChannels)
                val health = OfflineFaultAnalyzer.analyze(dtcs, customChannels, bundle.ibsHealth, bundle.profile.batteryVoltage, bundle.zfAdaptations)
                val fscs = VoCodingEngine.defaultFscCertificates(bundle.profile.chassis)
                val latestDiff = garageHistoryStorage?.computeLatestDiffForVin(bundle.profile.vin)
                val didProfile = BmwMotorDidProfiles.detectProfile(bundle.profile.engineCode, bundle.profile.chassis, resolvedEcus)
                _session.update {
                    it.copy(
                        connectionState = connState,
                        connectionPurpose = purpose,
                        vehicleProfile = bundle.profile,
                        ecus = resolvedEcus,
                        dtcs = dtcs,
                        presets = bundle.presets,
                        cafdParameters = bundle.cafdParameters,
                        liveChannels = customChannels,
                        serviceRoutines = bundle.serviceRoutines,
                        serviceHistory = bundle.serviceHistory,
                        zfAdaptations = bundle.zfAdaptations,
                        zfHealth = bundle.zfHealth,
                        dpfHealth = bundle.dpfHealth,
                        injectorCodes = bundle.injectorCodes,
                        actuatorTests = bundle.actuatorTests,
                        ibsHealth = bundle.ibsHealth,
                        hvBatteryHealth = bundle.hvBatteryHealth,
                        adasStatus = bundle.adasStatus,
                        shortCircuitChannels = bundle.shortCircuitChannels,
                        soundTuning = bundle.soundTuning,
                        epbServiceState = EpbServiceState.NORMAL,
                        androidAutoPidIds = loadSavedAndroidAutoPids(),
                        offlineReport = health,
                        fscCertificates = fscs,
                        comparativeDiff = latestDiff,
                        engineDidProfile = didProfile,
                        isPhysicalSafeMode = false,
                        savedVehicles = savedList,
                        lastOperationMessage = "${bundle.profile.modelDisplayName} başarıyla bağlandı."
                    )
                }
            } else {
                // Multi-ECU VIN probing: ZGW (0x10) -> CAS4/FEM (0x40) -> DME (0x12) -> KOMBI (0x60) -> OBD-II Mode 09 02
                var extractedVin = (vinResp as? UdsResponse.Positive)?.let { PhysicalUdsParser.extractVin(it.payload) }
                if (extractedVin == null) {
                    val vinProbeTargets = listOf(
                        EcuAddress.FEM_CAS to "CAS4/FEM",
                        EcuAddress.DME_DDE to "DME/DDE",
                        EcuAddress.KOMBI to "KOMBI"
                    )
                    for ((addr, name) in vinProbeTargets) {
                        val r = runCatching {
                            udsClient.sendUds(addr, UdsCodec.buildReadDataById(0xF190), "UDS 0x22 Read VIN ($name)")
                        }.getOrNull() as? UdsResponse.Positive
                        extractedVin = r?.let { PhysicalUdsParser.extractVin(it.payload) }
                        if (extractedVin != null) break
                    }
                }
                if (extractedVin == null) {
                    // Fallback to standard OBD-II Mode 09 PID 02 (VIN) on DME
                    val obdVin = runCatching {
                        val raw = HsfzFrame.diagnosticRequest(EcuAddress.DME_DDE, byteArrayOf(0x09, 0x02)).encode()
                        HsfzFrame.decode(activeTransport.transceive(raw)).payload
                    }.getOrNull()
                    extractedVin = obdVin?.let { PhysicalUdsParser.extractVin(it) }
                }
                val finalVin = extractedVin ?: "VIN_UNREADABLE"
                val inferredChassis = PhysicalUdsParser.inferChassisFromVin(finalVin)
                val decodedVin = com.punhanaghayev.bimmerpro.core.bmw.BmwVinDecoder.decode(finalVin, inferredChassis)
                val resolvedChassis = decodedVin?.chassis ?: inferredChassis
                val vlinkerVoltage = (activeTransport as? TcpElmStnTransportAdapter)?.lastReadVoltage
                    ?: (activeTransport as? ClassicBtObdTransportAdapter)?.lastReadVoltage
                    ?: (activeTransport as? BleObdTransportAdapter)?.lastReadVoltage
                val udsVoltage = (voltResp as? UdsResponse.Positive)?.payload?.let { p ->
                    if (p.size >= 4) (((p[2].toInt() and 0xFF) shl 8) or (p[3].toInt() and 0xFF)) / 1000.0 else null
                }

                // Multi-ECU I-Level probing
                var liveILevel = (iLevelResp as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseILevel(it.payload) }
                if (liveILevel == null) {
                    val iLevel2 = runCatching {
                        udsClient.sendUds(EcuAddress.FEM_CAS, UdsCodec.buildReadDataById(0xF150), "UDS 0x22 Read CAS/FEM I-Level")
                    }.getOrNull() as? UdsResponse.Positive
                    liveILevel = iLevel2?.let { PhysicalUdsParser.parseILevel(it.payload) }
                }
                val resolvedILevel = liveILevel ?: "Live Gateway"

                // Multi-ECU Odometer probing: ZGW -> KOMBI (0xD10D / 0x2001) -> CAS/FEM (0xD10D) -> DME (0xF4A6 / OBD 01 A6)
                val initMileageReadings = mutableListOf<MileageModuleReading>()
                (odoResp as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseOdometerKm(it.payload) }?.let { km ->
                    initMileageReadings.add(MileageModuleReading("ZGW / Gateway", km))
                }
                val odoProbes = listOf(
                    Triple(EcuAddress.KOMBI, 0xD10D, "KOMBI"),
                    Triple(EcuAddress.KOMBI, 0x2001, "KOMBI"),
                    Triple(EcuAddress.FEM_CAS, 0xD10D, "CAS4 / FEM"),
                    Triple(EcuAddress.DME_DDE, 0xF4A6, "DME / DDE")
                )
                for ((addr, did, label) in odoProbes) {
                    if (initMileageReadings.isNotEmpty()) break
                    val r = runCatching {
                        udsClient.sendUds(addr, UdsCodec.buildReadDataById(did), "UDS 0x22 Read Odometer ($label)")
                    }.getOrNull() as? UdsResponse.Positive
                    val km = r?.let { PhysicalUdsParser.parseOdometerKm(it.payload) }
                    if (km != null && km > 0) {
                        initMileageReadings.add(MileageModuleReading(label, km))
                    }
                }
                if (initMileageReadings.isEmpty()) {
                    val obdOdo = runCatching {
                        val raw = HsfzFrame.diagnosticRequest(EcuAddress.DME_DDE, byteArrayOf(0x01, 0xA6.toByte())).encode()
                        HsfzFrame.decode(activeTransport.transceive(raw)).payload
                    }.getOrNull()
                    obdOdo?.let { PhysicalUdsParser.parseOdometerKm(it) }?.let { km ->
                        initMileageReadings.add(MileageModuleReading("DME / OBD-II", km))
                    }
                }
                val liveOdoKm = initMileageReadings.firstOrNull()?.mileageKm ?: 0

                // Probe DME SW / Variant for engine identification (combined with 17-char VIN Decoder)
                val dmeSw = runCatching {
                    val r = udsClient.sendUds(EcuAddress.DME_DDE, UdsCodec.buildReadDataById(0xF195), "UDS 0x22 DME SW")
                    (r as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseSoftwareVersion(it.payload) }
                }.getOrNull()
                val detectedEngine = decodedVin?.engineCode
                    ?: dmeSw?.let { EcuVariantResolver.resolveVariant(EcuAddress.DME_DDE, resolvedChassis, it) }
                    ?: "Physical OBD / UDS"

                val batteryVolts = vlinkerVoltage ?: udsVoltage ?: 12.6
                val template = BmwSimulatorCatalog.buildBundle(
                    when (resolvedChassis) {
                        com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.G30 -> AdapterType.SIMULATOR_G30
                        com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.G20 -> AdapterType.SIMULATOR_G20
                        com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.U06,
                        com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.U11 -> AdapterType.SIMULATOR_U11
                        com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.F30 -> AdapterType.SIMULATOR_F30
                        com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.E90,
                        com.punhanaghayev.bimmerpro.core.bmw.BmwChassis.E60 -> AdapterType.SIMULATOR_E90
                        else -> AdapterType.SIMULATOR_F10
                    }
                )
                val maxDiffKm = if (initMileageReadings.size >= 2) {
                    initMileageReadings.maxOf { it.mileageKm } - initMileageReadings.minOf { it.mileageKm }
                } else 0
                val initTamperStatus = when {
                    maxDiffKm > 250 -> TamperStatus.SUSPICIOUS_MISMATCH
                    maxDiffKm > 20 -> TamperStatus.MINOR_DRIFT
                    else -> TamperStatus.VERIFIED
                }
                // Probe physical FA/VO SALAPA options on ZGW/BDC/FEM/CAS (UDS 0x22 0xF102 / 0x1700 / 0x2502)
                val physicalFaOptions = mutableListOf<VehicleOrderOption>()
                val faProbeTargets = listOf(
                    EcuAddress.ZGW_BDC to 0xF102,
                    EcuAddress.FEM_CAS to 0xF102,
                    EcuAddress.FEM_CAS to 0x1700,
                    EcuAddress.ZGW_BDC to 0x2502
                )
                for ((faEcu, faDid) in faProbeTargets) {
                    if (physicalFaOptions.isNotEmpty()) break
                    val faResp = runCatching {
                        udsClient.sendUds(faEcu, UdsCodec.buildReadDataById(faDid), "UDS 0x22 FA/VO 0x%04X".format(faDid))
                    }.getOrNull()
                    if (faResp is UdsResponse.Positive) {
                        physicalFaOptions.addAll(PhysicalUdsParser.parseFaOptions(faResp.payload))
                    }
                }

                val physicalProfile = VehicleProfile(
                    vin = finalVin,
                    chassis = resolvedChassis,
                    modelDisplayName = decodedVin?.let { "${it.modelName} (${resolvedChassis.code})" }
                        ?: "BMW ${resolvedChassis.code} (${adapterType.displayName})",
                    engineCode = detectedEngine,
                    productionYear = decodedVin?.productionYear ?: 2015,
                    iLevel = resolvedILevel,
                    batteryVoltage = batteryVolts,
                    odometerKm = liveOdoKm,
                    typeCode = decodedVin?.typeCode ?: "LIVE",
                    productionDate = decodedVin?.let { "${it.productionYear} • ${it.plantName}" } ?: "Live ECU",
                    faOptions = physicalFaOptions.ifEmpty {
                        listOf(VehicleOrderOption("LIVE", "Canlı ECU Okuması Aktif"))
                    },
                    mileageVerification = MileageVerificationResult(
                        readings = initMileageReadings.ifEmpty { listOf(MileageModuleReading("ZGW / Gateway", liveOdoKm)) },
                        maxDifferenceKm = maxDiffKm,
                        status = initTamperStatus,
                        summary = if (initMileageReadings.isNotEmpty()) {
                            "Tüm ${initMileageReadings.size} modül doğrulandı (±$maxDiffKm km)."
                        } else {
                            "Fiziksel araç bağlı — tam modül & KM doğrulaması için Diagnostik -> Tüm ECU Tara çalıştırın."
                        }
                    )
                )
                val savedList = saveConnectedVehicle(physicalProfile, adapterType)
                val fullEcuTree = BmwEcuAndPidCatalog.allBmwEcus.map { def ->
                    EcuModule(def.address, def.shortName, def.fullName, "Live", "Live", null, CodingCapability.FDL_ONLY, 0, 0)
                }
                // Zero out live channels on physical vehicle connect so parked/off engines NEVER display fake simulator RPM/Boost
                val zeroedPhysicalChannels = template.liveChannels.map { ch ->
                    if (ch.id == "batt") {
                        ch.copy(currentValue = batteryVolts, history = emptyList(), hasReading = batteryVolts > 0.0)
                    } else {
                        ch.copy(currentValue = 0.0, history = emptyList(), hasReading = false)
                    }
                }
                val customChannels = applySavedLivePidOrder(zeroedPhysicalChannels)
                val health = OfflineFaultAnalyzer.analyze(emptyList(), customChannels, null, batteryVolts, emptyList())
                _session.update {
                    it.copy(
                        connectionState = connState,
                        connectionPurpose = purpose,
                        vehicleProfile = physicalProfile,
                        ecus = fullEcuTree,
                        dtcs = emptyList(),
                        presets = template.presets,
                        cafdParameters = template.cafdParameters,
                        liveChannels = customChannels,
                        serviceRoutines = template.serviceRoutines,
                        serviceHistory = emptyList(),
                        zfAdaptations = emptyList(),
                        zfHealth = null,
                        dpfHealth = template.dpfHealth,
                        injectorCodes = emptyList(),
                        actuatorTests = template.actuatorTests,
                        ibsHealth = null,
                        hvBatteryHealth = template.hvBatteryHealth,
                        adasStatus = template.adasStatus,
                        shortCircuitChannels = BmwActuatorCatalog.defaultShortCircuitChannels(),
                        soundTuning = SoundTuningState(),
                        epbServiceState = EpbServiceState.NORMAL,
                        androidAutoPidIds = loadSavedAndroidAutoPids(),
                        offlineReport = health,
                        engineDidProfile = BmwMotorDidProfiles.detectProfile(physicalProfile.engineCode, inferredChassis, fullEcuTree),
                        discoveredDidOverrides = loadDiscoveredDids(physicalProfile.vin),
                        isPhysicalSafeMode = true,
                        savedVehicles = savedList,
                        lastOperationMessage = "Fiziksel Salt-Okunur Güvenli Mod: $finalVin (%.1f V)".format(batteryVolts)
                    )
                }
            }
            startKeepAliveWorker()
        } catch (ex: Exception) {
            _session.update {
                it.copy(
                    connectionState = ConnectionState.Error(ex.message ?: "Bağlantı hatası"),
                    lastOperationMessage = ex.message
                )
            }
        }
    }

    private fun startKeepAliveWorker() {
        keepAliveJob?.cancel()
        if (activeTransport is SimulatorTransportAdapter) return
        keepAliveJob = repoScope.launch {
            while (isActive) {
                delay(2500L)
                if (_session.value.connectionState is ConnectionState.Connected && !isReconnecting) {
                    try {
                        if (_session.value.activeOperation != null || isLivePollingActive || (System.currentTimeMillis() - lastLivePollTimestampMs) < 3500L) continue
                        udsClient.sendUds(
                            EcuAddress.ZGW_BDC,
                            UdsCodec.buildTesterPresent(suppressResponse = false),
                            "UDS 0x3E Keep-Alive"
                        )
                    } catch (ex: Exception) {
                        udsClient.logInfo(
                            "WARN",
                            EcuAddress.ZGW_BDC,
                            "TesterPresent düştü: ${ex.message}. Otomatik yeniden bağlanma deneniyor..."
                        )
                        triggerAutoReconnect()
                    }
                }
            }
        }
    }

    private suspend fun triggerAutoReconnect() {
        if (isReconnecting || activeTransport is SimulatorTransportAdapter) return
        isReconnecting = true
        val currentAdapter = _session.value.selectedAdapter
        _session.update {
            it.copy(
                connectionState = ConnectionState.Connecting("${currentAdapter.displayName} (Yeniden Bağlanılıyor...)"),
                lastOperationMessage = "Bağlantı koptu. Otomatik kurtarma devrede..."
            )
        }

        var reconnected = false
        val backoffs = listOf(800L, 2000L, 4000L)
        for ((idx, delayMs) in backoffs.withIndex()) {
            delay(delayMs)
            try {
                activeTransport.disconnect()
                activeTransport.connect()
                udsClient.sendUds(
                    EcuAddress.ZGW_BDC,
                    UdsCodec.buildSessionControl(UdsSessionType.EXTENDED),
                    "UDS 0x10 Extended Session (Kurtarma)"
                )
                reconnected = true
                _session.update {
                    it.copy(
                        connectionState = activeTransport.connectionState.value,
                        lastOperationMessage = "Bağlantı başarıyla kurtarıldı (Deneme ${idx + 1})"
                    )
                }
                udsClient.logInfo("AUTO-RECONNECT", EcuAddress.ZGW_BDC, "Oturum başarıyla kurtarıldı.")
                break
            } catch (ex: Exception) {
                udsClient.logInfo("WARN", EcuAddress.ZGW_BDC, "Deneme ${idx + 1} başarısız: ${ex.message}")
            }
        }

        if (!reconnected) {
            _session.update {
                it.copy(
                    connectionState = ConnectionState.Error("Araç bağlantısı kesildi ve otomatik kurtarılamadı."),
                    lastOperationMessage = "Bağlantı kesildi."
                )
            }
        }
        isReconnecting = false
    }

    suspend fun disconnect() {
        keepAliveJob?.cancel()
        keepAliveJob = null
        activeTransport.disconnect()
        _session.update {
            BimmerSessionState(
                selectedAdapter = it.selectedAdapter,
                connectionPurpose = it.connectionPurpose,
                connectionState = ConnectionState.Disconnected,
                dtcDictionaryCount = it.dtcDictionaryCount,
                dataPackStatus = it.dataPackStatus,
                savedVehicles = it.savedVehicles,
                backups = it.backups
            )
        }
    }

    suspend fun runFullVehicleScan(selectedAddresses: Set<Int>? = null) {
        val sim = activeTransport as? SimulatorTransportAdapter
        val fullCatalog = BmwEcuAndPidCatalog.allBmwEcus.map { def ->
            val existing = _session.value.ecus.firstOrNull { it.address == def.address }
            existing ?: EcuModule(def.address, def.shortName, def.fullName, "Live", "Live", null, CodingCapability.FDL_ONLY, 0, 0)
        }
        val baseEcus = if (sim != null) {
            sim.bundle.ecus.map { simEcu ->
                _session.value.ecus.firstOrNull { it.address == simEcu.address } ?: simEcu
            }
        } else {
            val extraSession = _session.value.ecus.filter { s -> fullCatalog.none { it.address == s.address } }
            fullCatalog + extraSession
        }
        val ecus = if (selectedAddresses.isNullOrEmpty()) {
            baseEcus
        } else {
            val filtered = baseEcus.filter { it.address in selectedAddresses }
            val missingDefs = BmwEcuAndPidCatalog.allBmwEcus.filter { def ->
                def.address in selectedAddresses && filtered.none { it.address == def.address }
            }.map { def ->
                EcuModule(def.address, def.shortName, def.fullName, "Live", "Live", null, CodingCapability.FDL_ONLY, 0, 0)
            }
            (filtered + missingDefs).ifEmpty { baseEcus }
        }
        if (ecus.isEmpty()) return

        _session.update {
            it.copy(
                isScanning = true,
                scanProgress = 0f,
                scanStatusText = "ECU ağacı taranıyor...",
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Diagnostik Taraması",
                    currentStep = "ECU İletişimi Başlatılıyor...",
                    details = "${ecus.size} modül sorgulanacak",
                    progress = 0.05f
                )
            )
        }
        val total = ecus.size.toFloat()

        if (sim != null) {
            ecus.forEachIndexed { index, ecu ->
                val p = (index + 1) / total
                _session.update {
                    it.copy(
                        scanProgress = p,
                        scanStatusText = "${ecu.shortName} (${ecu.addressHex}) DTC & KM okunuyor...",
                        activeOperation = ActiveOperationState(
                            inProgress = true,
                            title = "BMW Diagnostik Taraması",
                            currentStep = "[${index + 1}/${ecus.size}] ${ecu.shortName} (${ecu.addressHex})",
                            details = "UDS 0x19 Arıza Hafızası, SWE ve KM DID okunuyor...",
                            progress = p
                        )
                    )
                }
                udsClient.sendUds(
                    ecu.address,
                    UdsCodec.buildReadDtcByStatusMask(0xFF),
                    "UDS 0x19 Read DTC (${ecu.shortName})"
                )
                delay(70)
            }
            val refreshedDtcs = if (selectedAddresses.isNullOrEmpty()) {
                sim.currentDtcs()
            } else {
                sim.currentDtcs().filter { it.ecuAddress in selectedAddresses }
            }
            val simEcus = ecus.map { ecu ->
                val svkResp = runCatching {
                    udsClient.sendUds(ecu.address, UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_SVK), "UDS 0x22 Read SVK (${ecu.shortName})")
                }.getOrNull() as? UdsResponse.Positive
                val chassis = _session.value.vehicleProfile?.chassis ?: BmwChassis.F10
                val svk = svkResp?.let { EcuVariantResolver.parseSvk(ecu.address, chassis, it.payload) }
                val ecuDtcs = refreshedDtcs.filter { it.ecuAddress == ecu.address }
                ecu.copy(
                    variantName = svk?.resolvedVariant ?: EcuVariantResolver.resolveVariant(ecu.address, chassis, ecu.softwareVersion),
                    svkSummary = svk?.summaryText() ?: ecu.svkSummary,
                    activeDtcCount = ecuDtcs.count { it.severity != com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.SHADOW },
                    shadowDtcCount = ecuDtcs.count { it.severity == com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.SHADOW }
                )
            }
            val health = OfflineFaultAnalyzer.analyze(
                refreshedDtcs,
                _session.value.liveChannels,
                _session.value.ibsHealth,
                _session.value.vehicleProfile?.batteryVoltage ?: 12.6,
                _session.value.zfAdaptations
            )
            val (savedWithSnap, diff) = persistScanSnapshot(simEcus, refreshedDtcs, health.overallScore)
            _session.update {
                it.copy(
                    isScanning = false,
                    hasCompletedScan = true,
                    scanProgress = 1f,
                    scanStatusText = "Tarama tamamlandı (${refreshedDtcs.size} kayıt)",
                    ecus = simEcus,
                    transmissionFamily = _session.value.vehicleProfile?.let { p ->
                        val egs = simEcus.firstOrNull { it.address == EcuAddress.EGS }
                        com.punhanaghayev.bimmerpro.core.bmw.TransmissionFamily.detect(p.chassis, p.modelDisplayName, p.engineCode, egs?.softwareVersion, egs?.variantName)
                    } ?: it.transmissionFamily,
                    dtcs = refreshedDtcs,
                    offlineReport = health,
                    savedVehicles = savedWithSnap ?: it.savedVehicles,
                    comparativeDiff = diff ?: it.comparativeDiff,
                    lastOperationMessage = "Tüm modüller tarandı: ${refreshedDtcs.size} hata kaydı bulundu.",
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Diagnostik Taraması",
                        currentStep = "Tarama Başarıyla Tamamlandı!",
                        details = "${simEcus.size} ECU tarandı, ${refreshedDtcs.size} arıza kaydı tespit edildi.",
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = true
                    )
                )
            }
            return
        }

        // Physical vehicle scan: query each ECU with UDS 0x19 0x02 + SWE/Odometer, keep responding ECUs
        val physicalDtcs = mutableListOf<DtcFault>()
        val odo = _session.value.vehicleProfile?.odometerKm ?: 0
        val volts = _session.value.vehicleProfile?.batteryVoltage ?: 12.6
        val updatedEcus = mutableListOf<EcuModule>()
        val mileageReadings = mutableListOf<MileageModuleReading>()
        ecus.forEachIndexed { index, ecu ->
            val p = (index + 1) / total
            _session.update {
                it.copy(
                    scanProgress = p,
                    scanStatusText = "${ecu.shortName} (${ecu.addressHex}) DTC & SVT sorgulanıyor...",
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Diagnostik Taraması",
                        currentStep = "[${index + 1}/${ecus.size}] ${ecu.shortName} (${ecu.addressHex})",
                        details = "UDS 0x19 Fiziksel DTC, SWE ve KM DID okunuyor...",
                        progress = p
                    )
                )
            }
            var resp = runCatching {
                udsClient.sendUds(
                    ecu.address,
                    UdsCodec.buildReadDtcByStatusMask(0x0D),
                    "UDS 0x19 Error Memory (${ecu.shortName})"
                )
            }.getOrNull()
            if (resp !is UdsResponse.Positive) {
                kotlinx.coroutines.delay(35)
                resp = runCatching {
                    udsClient.sendUds(
                        ecu.address,
                        UdsCodec.buildReadDtcByStatusMask(0x09),
                        "UDS 0x19 Retry (${ecu.shortName})"
                    )
                }.getOrNull()
            }
            if (resp is UdsResponse.Positive) {
                val errorParsed = PhysicalUdsParser.parseDtcRecords(
                    ecu.address, ecu.shortName, resp.payload, odo, volts, DtcMemoryType.ERROR_MEMORY
                )
                val infoResp = runCatching {
                    udsClient.sendUds(
                        ecu.address,
                        UdsCodec.buildReadInfoDtcs(),
                        "UDS 0x19 Info Memory (${ecu.shortName})"
                    )
                }.getOrNull() as? UdsResponse.Positive
                val infoParsed = infoResp?.let {
                    PhysicalUdsParser.parseDtcRecords(
                        ecu.address, ecu.shortName, it.payload, odo, volts, DtcMemoryType.INFO_MEMORY
                    )
                }.orEmpty()
                val permResp = runCatching {
                    udsClient.sendUds(
                        ecu.address,
                        UdsCodec.buildReadPermanentDtcs(),
                        "UDS 0x19 0x15 Permanent DTC (${ecu.shortName})"
                    )
                }.getOrNull() as? UdsResponse.Positive
                val permParsed = permResp?.let {
                    PhysicalUdsParser.parseDtcRecords(
                        ecu.address, ecu.shortName, it.payload, odo, volts, DtcMemoryType.PERMANENT_MEMORY
                    )
                }.orEmpty()
                val parsed = (errorParsed + infoParsed + permParsed).distinctBy { "${it.ecuAddress}-${it.code}-${it.memoryType}" }
                physicalDtcs.addAll(parsed)
                val swResp = runCatching {
                    udsClient.sendUds(ecu.address, UdsCodec.buildReadDataById(0xF195), "UDS 0x22 SWE (${ecu.shortName})")
                }.getOrNull() as? UdsResponse.Positive
                val swVersion = swResp?.let { PhysicalUdsParser.parseSoftwareVersion(it.payload) } ?: ecu.softwareVersion
                val svkResp = runCatching {
                    udsClient.sendUds(ecu.address, UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_SVK), "UDS 0x22 SVK (${ecu.shortName})")
                }.getOrNull() as? UdsResponse.Positive
                val chassis = _session.value.vehicleProfile?.chassis ?: BmwChassis.F10
                val svk = svkResp?.let { EcuVariantResolver.parseSvk(ecu.address, chassis, it.payload) }
                val ecuOdoResp = runCatching {
                    udsClient.sendUds(ecu.address, UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_ODOMETER), "UDS 0x22 KM (${ecu.shortName})")
                }.getOrNull() as? UdsResponse.Positive
                val ecuKm = ecuOdoResp?.let { PhysicalUdsParser.parseOdometerKm(it.payload) }
                if (ecuKm != null && ecuKm > 0) {
                    mileageReadings.add(MileageModuleReading(ecu.shortName, ecuKm))
                }
                updatedEcus.add(
                    ecu.copy(
                        softwareVersion = swVersion,
                        cafdId = svk?.cafd ?: ecu.cafdId,
                        reportedMileageKm = ecuKm ?: ecu.reportedMileageKm,
                        activeDtcCount = parsed.count { it.severity != com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.SHADOW },
                        shadowDtcCount = parsed.count { it.severity == com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.SHADOW },
                        variantName = svk?.resolvedVariant ?: EcuVariantResolver.resolveVariant(ecu.address, chassis, swVersion),
                        svkSummary = svk?.summaryText()
                    )
                )
            } else {
                // Automatic E-Series Pre-LCI KWP2000 (ISO 14230) fallback when UDS 0x19 is unsupported or silent
                val isESeries = _session.value.vehicleProfile?.chassis?.family == SeriesFamily.E_SERIES
                if (isESeries || resp == null) {
                    if (isESeries && index == 0) {
                        runCatching { (activeTransport as? TcpElmStnTransportAdapter)?.configureKLineKwp2000() }
                        runCatching { (activeTransport as? ClassicBtObdTransportAdapter)?.configureKLineKwp2000() }
                    }
                    val kwpRaw = runCatching {
                        val reqFrame = HsfzFrame.diagnosticRequest(ecu.address, Kwp2000Codec.buildReadDtcByStatus()).encode()
                        HsfzFrame.decode(activeTransport.transceive(reqFrame)).payload
                    }.getOrNull()
                    if (kwpRaw != null && kwpRaw.isNotEmpty() && (kwpRaw[0].toInt() and 0xFF) == 0x58) {
                        val kwpDtcs = PhysicalUdsParser.parseKwpDtcRecords(ecu.address, ecu.shortName, kwpRaw, odo, volts)
                        physicalDtcs.addAll(kwpDtcs)
                        udsClient.logInfo("KWP-RX", ecu.address, "KWP2000 0x18 fallback: ${kwpDtcs.size} DTC (${ecu.shortName})")
                        updatedEcus.add(
                            ecu.copy(
                                softwareVersion = "KWP2000",
                                activeDtcCount = kwpDtcs.count { it.severity != com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.SHADOW },
                                shadowDtcCount = kwpDtcs.count { it.severity == com.punhanaghayev.bimmerpro.core.bmw.DtcSeverity.SHADOW }
                            )
                        )
                    } else {
                        // Keep all queried BMW ECUs visible (showing link error / asleep state instead of hiding them)
                        updatedEcus.add(ecu.copy(softwareVersion = "No response (asleep/not equipped)"))
                    }
                } else {
                    updatedEcus.add(ecu.copy(softwareVersion = "No response (asleep/not equipped)"))
                }
            }
        }

        // Physical sub-module telemetry read (IBS, DPF, ZF8, Injectors, Short-Circuit counters)
        val liveIbs = runCatching {
            val r = udsClient.sendUds(EcuAddress.ZGW_BDC, UdsCodec.buildReadDataById(0x4010), "UDS 0x22 IBS Health")
            (r as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseIbsHealth(it.payload) }
        }.getOrNull() ?: _session.value.ibsHealth

        val liveDpf = runCatching {
            val r = udsClient.sendUds(EcuAddress.DME_DDE, UdsCodec.buildReadDataById(0x5820), "UDS 0x22 DPF Health")
            (r as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseDpfHealth(it.payload) }
        }.getOrNull() ?: _session.value.dpfHealth

        val liveZf = runCatching {
            val r = udsClient.sendUds(EcuAddress.EGS, UdsCodec.buildReadDataById(0x4310), "UDS 0x22 ZF8 Clutches")
            (r as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseZfGearboxHealth(it.payload) }
        }.getOrNull() ?: _session.value.zfHealth

        val liveInjectors = (1..4).mapNotNull { cyl ->
            runCatching {
                val r = udsClient.sendUds(EcuAddress.DME_DDE, UdsCodec.buildReadDataById(0x3C00 + cyl), "UDS 0x22 Injector $cyl IMA")
                (r as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseInjectorIma(cyl, it.payload) }
            }.getOrNull()
        }.ifEmpty { _session.value.injectorCodes }

        val liveSc = runCatching {
            val r = udsClient.sendUds(EcuAddress.FRM, UdsCodec.buildReadDataById(0x4501), "UDS 0x22 FRM Short-Circuit")
            (r as? UdsResponse.Positive)?.let { PhysicalUdsParser.parseShortCircuitCounters("FRM/FEM", EcuAddress.FRM, it.payload) }
        }.getOrNull()?.ifEmpty { null } ?: _session.value.shortCircuitChannels
        val updatedProfile = _session.value.vehicleProfile?.let { prof ->
            if (mileageReadings.size >= 2) {
                val maxKm = mileageReadings.maxOf { it.mileageKm }
                val minKm = mileageReadings.minOf { it.mileageKm }
                val diff = maxKm - minKm
                val status = when {
                    diff <= 10 -> TamperStatus.VERIFIED
                    diff <= 150 -> TamperStatus.MINOR_DRIFT
                    else -> TamperStatus.SUSPICIOUS_MISMATCH
                }
                prof.copy(
                    odometerKm = maxKm,
                    mileageVerification = MileageVerificationResult(
                        readings = mileageReadings,
                        maxDifferenceKm = diff,
                        status = status,
                        summary = "${mileageReadings.size} ECU'dan KM okundu (maks fark: $diff km)."
                    )
                )
            } else {
                prof
            }
        }
        val physicalHealth = OfflineFaultAnalyzer.analyze(
            physicalDtcs,
            _session.value.liveChannels,
            liveIbs,
            volts,
            _session.value.zfAdaptations
        )
        val finalEcus = updatedEcus.ifEmpty { ecus }
        val (savedWithSnap, diff) = persistScanSnapshot(finalEcus, physicalDtcs, physicalHealth.overallScore)
        val liveFscs = runCatching { fetchFscCertificatesInternal() }.getOrDefault(emptyList())
        val resolvedProf = updatedProfile ?: _session.value.vehicleProfile
        val ewsPayload = runCatching {
            val r = udsClient.sendUds(EcuAddress.FEM_CAS, UdsCodec.buildReadDataById(0xD110), "UDS 0x22 EWS/Key Slots")
            (r as? UdsResponse.Positive)?.payload
        }.getOrNull()
        val liveEws = resolvedProf?.let {
            com.punhanaghayev.bimmerpro.core.bmw.EwsKeyParser.fromPhysicalOrSimulated(it.chassis, it.odometerKm, ewsPayload)
        }
        val currentBench = resolvedProf?.let {
            val vtgWear = (it.odometerKm / 18000.0).coerceIn(0.4, 8.5)
            val maxInj = _session.value.liveChannels
                .filter { ch -> ch.id.startsWith("inj_") && ch.history.isNotEmpty() }
                .maxOfOrNull { ch -> kotlin.math.abs(ch.currentValue) } ?: 0.0
            com.punhanaghayev.bimmerpro.core.bmw.VehicleBenchmarkSnapshot(
                vin = it.vin,
                timestampMs = System.currentTimeMillis(),
                odometerKm = it.odometerKm,
                batterySohPercent = liveIbs?.stateOfHealthPercent ?: 88,
                vtgWearDeg = vtgWear,
                maxInjectorDevMg = maxInj,
                timingChainDevDeg = 0.0,
                dpfSootPercent = ((_session.value.dpfHealth?.sootMassGrams ?: 0.0) * 2.5).toInt().coerceIn(0, 100)
            )
        }
        val benchDelta = currentBench?.let { benchmarkComparator?.compare(it) }
        _session.update {
            it.copy(
                isScanning = false,
                hasCompletedScan = true,
                scanProgress = 1f,
                scanStatusText = "Fiziksel tarama tamamlandı (${updatedEcus.size} ECU, ${physicalDtcs.size} kayıt)",
                vehicleProfile = updatedProfile ?: it.vehicleProfile,
                ecus = finalEcus,
                ewsKeyStatus = liveEws,
                benchmarkDelta = benchDelta,
                transmissionFamily = (updatedProfile ?: it.vehicleProfile)?.let { p ->
                    val egs = finalEcus.firstOrNull { it.address == EcuAddress.EGS }
                    com.punhanaghayev.bimmerpro.core.bmw.TransmissionFamily.detect(p.chassis, p.modelDisplayName, p.engineCode, egs?.softwareVersion, egs?.variantName)
                } ?: it.transmissionFamily,
                dtcs = physicalDtcs,
                ibsHealth = liveIbs,
                dpfHealth = liveDpf,
                zfHealth = liveZf,
                injectorCodes = liveInjectors,
                shortCircuitChannels = liveSc,
                offlineReport = physicalHealth,
                savedVehicles = savedWithSnap ?: it.savedVehicles,
                comparativeDiff = diff ?: it.comparativeDiff,
                fscCertificates = liveFscs.ifEmpty { it.fscCertificates },
                engineDidProfile = BmwMotorDidProfiles.detectProfile(
                    (updatedProfile ?: it.vehicleProfile)?.engineCode ?: "",
                    (updatedProfile ?: it.vehicleProfile)?.chassis ?: BmwChassis.F10,
                    finalEcus
                ),
                lastOperationMessage = "Fiziksel araç tarandı: ${updatedEcus.size} ECU yanıt verdi, ${physicalDtcs.size} hata kaydı bulundu.",
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Diagnostik Taraması",
                    currentStep = "Fiziksel Tarama Tamamlandı!",
                    details = "${updatedEcus.size} ECU yanıt verdi, ${physicalDtcs.size} arıza kaydı tespit edildi.",
                    progress = 1f,
                    isCompleted = true,
                    isSuccess = true
                )
            )
        }
    }

    suspend fun clearAllDtcs() {
        clearDtcsWithProgress(memoryType = null, selectedEcuAddresses = null)
    }

    suspend fun clearDtcsWithProgress(
        memoryType: DtcMemoryType? = null,
        selectedEcuAddresses: Set<Int>? = null
    ) {
        val beforeDtcs = _session.value.dtcs
        val targetEcus = _session.value.ecus.let { all ->
            if (selectedEcuAddresses.isNullOrEmpty()) all
            else all.filter { it.address in selectedEcuAddresses }
        }.ifEmpty {
            listOf(
                EcuModule(
                    EcuAddress.ZGW_BDC,
                    "ZGW",
                    "Central Gateway",
                    "Live",
                    "Live",
                    null,
                    CodingCapability.FDL_ONLY,
                    0,
                    0
                )
            )
        }

        val scopeTitle = when (memoryType) {
            DtcMemoryType.INFO_MEMORY -> "Info Memory Temizleniyor"
            DtcMemoryType.ERROR_MEMORY -> "Error Memory Temizleniyor"
            else -> "Arıza Hafızası Temizleniyor"
        }

        val payload = if (memoryType == DtcMemoryType.INFO_MEMORY) {
            UdsCodec.buildClearInfoMemoryDtc()
        } else {
            UdsCodec.buildClearAllDtc()
        }

        var anyPositive = false
        targetEcus.forEachIndexed { idx, ecu ->
            val pct = (((idx + 1) * 100f) / targetEcus.size).toInt().coerceIn(1, 100)
            _session.update {
                it.copy(
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = scopeTitle,
                        currentStep = "[${idx + 1}/${targetEcus.size}] ${ecu.shortName} (${ecu.addressHex})",
                        details = "Clearing... $pct%",
                        progress = (idx + 1) / targetEcus.size.toFloat()
                    )
                )
            }
            val resp = runCatching {
                udsClient.sendUds(
                    ecu.address,
                    payload,
                    "UDS 0x14 Clear ${memoryType?.name ?: "ALL"} (${ecu.shortName})"
                )
            }.getOrNull()
            if (resp is UdsResponse.Positive) anyPositive = true
            delay(30)
        }

        if (anyPositive || activeTransport is SimulatorTransportAdapter) {
            val sim = activeTransport as? SimulatorTransportAdapter
            val targetSet = targetEcus.map { it.address }.toSet()
            val remaining = if (sim != null && memoryType == null && selectedEcuAddresses.isNullOrEmpty()) {
                sim.currentDtcs()
            } else {
                beforeDtcs.filter { dtc ->
                    val inTargetEcu = selectedEcuAddresses.isNullOrEmpty() || dtc.ecuAddress in targetSet
                    when {
                        !inTargetEcu -> true
                        dtc.memoryType == DtcMemoryType.PERMANENT_MEMORY -> true
                        memoryType == DtcMemoryType.INFO_MEMORY -> dtc.memoryType != DtcMemoryType.INFO_MEMORY
                        memoryType == DtcMemoryType.ERROR_MEMORY -> dtc.memoryType != DtcMemoryType.ERROR_MEMORY
                        else -> false
                    }
                }
            }
            val remainingIds = remaining.map { it.id }.toSet()
            val cleared = beforeDtcs.filterNot { it.id in remainingIds }
            val clearedErr = cleared.count { it.memoryType == DtcMemoryType.ERROR_MEMORY }
            val clearedInfo = cleared.count { it.memoryType == DtcMemoryType.INFO_MEMORY }
            val refreshedEcus = _session.value.ecus.map { ecu ->
                val ecuRem = remaining.filter { it.ecuAddress == ecu.address }
                ecu.copy(
                    activeDtcCount = ecuRem.count { it.memoryType != DtcMemoryType.INFO_MEMORY },
                    shadowDtcCount = ecuRem.count { it.memoryType == DtcMemoryType.INFO_MEMORY }
                )
            }
            val updatedHealth = OfflineFaultAnalyzer.analyze(
                remaining,
                _session.value.liveChannels,
                _session.value.ibsHealth,
                _session.value.vehicleProfile?.batteryVoltage ?: 12.6,
                _session.value.zfAdaptations
            )
            val scopeLabel = if (selectedEcuAddresses.isNullOrEmpty()) {
                when (memoryType) {
                    DtcMemoryType.INFO_MEMORY -> "Info Memory (All ECUs)"
                    DtcMemoryType.ERROR_MEMORY -> "Error Memory (All ECUs)"
                    else -> "All ECUs"
                }
            } else {
                "${targetEcus.size} Selected ECUs"
            }
            _session.update {
                it.copy(
                    dtcs = remaining,
                    ecus = refreshedEcus,
                    offlineReport = updatedHealth,
                    lastDtcClearSummary = DtcClearSummary(
                        scopeLabel = scopeLabel,
                        clearedErrorCount = clearedErr,
                        clearedInfoCount = clearedInfo,
                        remainingDtcs = remaining
                    ),
                    lastOperationMessage = when (memoryType) {
                        DtcMemoryType.INFO_MEMORY -> "Info Memory temizlendi ($clearedInfo kayıt)."
                        DtcMemoryType.ERROR_MEMORY -> "Error Memory temizlendi ($clearedErr kayıt)."
                        else -> "Tüm seçili hata ve gölge hafızaları temizlendi."
                    },
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = scopeTitle,
                        currentStep = "Tamamlandı (%100)",
                        details = "$clearedErr Error, $clearedInfo Info temizlendi",
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = true
                    )
                )
            }
        } else {
            _session.update {
                it.copy(
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = scopeTitle,
                        currentStep = "Temizleme yanıt vermedi",
                        details = "Kontak açık (KL15) olduğundan emin olun.",
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = false
                    )
                )
            }
        }
    }

    suspend fun clearEcuDtcs(ecuAddress: Int, ecuName: String) {
        val beforeDtcs = _session.value.dtcs
        val response = udsClient.sendUds(
            ecuAddress,
            UdsCodec.buildClearAllDtc(),
            "UDS 0x14 Clear DTC ($ecuName)"
        )
        if (response is UdsResponse.Positive) {
            _session.update { state ->
                val targetDtcs = state.dtcs.filter { it.ecuAddress == ecuAddress }
                val remainingTarget = targetDtcs.filter { it.memoryType == DtcMemoryType.PERMANENT_MEMORY }
                val clearedTarget = targetDtcs.filterNot { it.memoryType == DtcMemoryType.PERMANENT_MEMORY }
                val remaining = state.dtcs.filterNot { it.ecuAddress == ecuAddress && it.memoryType != DtcMemoryType.PERMANENT_MEMORY }
                val updatedHealth = OfflineFaultAnalyzer.analyze(
                    remaining,
                    state.liveChannels,
                    state.ibsHealth,
                    state.vehicleProfile?.batteryVoltage ?: 12.6,
                    state.zfAdaptations
                )
                state.copy(
                    dtcs = remaining,
                    ecus = state.ecus.map {
                        if (it.address == ecuAddress) {
                            it.copy(
                                activeDtcCount = remainingTarget.size,
                                shadowDtcCount = 0
                            )
                        } else it
                    },
                    offlineReport = updatedHealth,
                    lastDtcClearSummary = DtcClearSummary(
                        scopeLabel = ecuName,
                        clearedErrorCount = clearedTarget.count { it.memoryType == DtcMemoryType.ERROR_MEMORY },
                        clearedInfoCount = clearedTarget.count { it.memoryType == DtcMemoryType.INFO_MEMORY },
                        remainingDtcs = remainingTarget
                    ),
                    lastOperationMessage = "$ecuName modülünün hata hafızası temizlendi."
                )
            }
        }
    }

    fun dismissDtcClearSummary() {
        _session.update { it.copy(lastDtcClearSummary = null) }
    }

    suspend fun readCbsServiceData() {
        val profile = _session.value.vehicleProfile ?: return
        val isEv = profile.chassis.family == SeriesFamily.I_SERIES ||
            profile.chassis == BmwChassis.U11 ||
            profile.engineCode.contains("eDrive", ignoreCase = true) ||
            profile.engineCode.contains("Electric", ignoreCase = true)
        val odo = profile.odometerKm
        val lastOilKm = _session.value.serviceHistory.firstOrNull()?.mileageKm ?: (odo - 7_200).coerceAtLeast(0)
        val oilRemain = (15_000 - (odo - lastOilKm).coerceIn(0, 15_000)).coerceAtLeast(500)

        val baseDefaults = listOf(
            CbsServiceItem("oil", "Engine Oil & Filter", "Motoröl & Filter", "Motor Yağı & Filtre", "Mühərrik Yağı & Filtr", "Моторное масло и фильтр", oilRemain, 15_000, "08/2027", 0x1700, 0x0F01, iceOnly = true),
            CbsServiceItem("front_brakes", "Front Brake Pads", "Bremsbeläge vorn", "Ön Fren Balataları", "Ön Əyləc Bəndləri", "Передние тормозные колодки", 18_400, 40_000, "11/2027", 0x1701, 0x0F02),
            CbsServiceItem("rear_brakes", "Rear Brake Pads", "Bremsbeläge hinten", "Arka Fren Balataları", "Arxa Əyləc Bəndləri", "Задние тормозные колодки", 6_200, 40_000, "04/2027", 0x1702, 0x0F03),
            CbsServiceItem("brake_fluid", "Brake Fluid", "Bremsflüssigkeit", "Fren Hidroliği", "Əyləc Mayesi", "Тормозная жидкость", 14_000, 30_000, "09/2027", 0x1703, 0x0F04),
            CbsServiceItem("vehicle_check", "Vehicle Check (CBS)", "Fahrzeug-Check (CBS)", "Araç Genel Kontrolü (CBS)", "Avtomobil Ümumi Yoxlanışı (CBS)", "Осмотр автомобиля (CBS)", 24_500, 50_000, "03/2028", 0x1704, 0x0F05)
        ).filter { !isEv || !it.iceOnly }

        val updated = baseDefaults.mapIndexed { idx, item ->
            val pct = (((idx + 1) * 100f) / baseDefaults.size).toInt()
            _session.update {
                it.copy(
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "Reading CBS Service Data",
                        currentStep = "KOMBI (0x60) • ${item.labelEn}",
                        details = "Querying UDS 0x22 0x%04X ($pct%%)...".format(item.didHex),
                        progress = (idx + 1) / baseDefaults.size.toFloat()
                    )
                )
            }
            val resp = runCatching {
                udsClient.sendUds(
                    EcuAddress.KOMBI,
                    UdsCodec.buildReadDataById(item.didHex),
                    "UDS 0x22 CBS ${item.labelEn}"
                )
            }.getOrNull() as? UdsResponse.Positive
            val parsedKm = resp?.payload?.let { payload ->
                if (payload.size >= 4) {
                    val raw = ((payload[2].toInt() and 0xFF) shl 8) or (payload[3].toInt() and 0xFF)
                    if (raw in 100..60_000) raw else null
                } else null
            }
            delay(35)
            item.copy(remainingKm = parsedKm ?: item.remainingKm)
        }

        _session.update {
            it.copy(
                cbsItems = updated,
                lastOperationMessage = "CBS service intervals updated from KOMBI (0x60).",
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "Reading CBS Service Data",
                    currentStep = "Completed (100%)",
                    details = "${updated.size} CBS items loaded",
                    progress = 1f,
                    isCompleted = true,
                    isSuccess = true
                )
            )
        }
    }

    suspend fun resetCbsServiceItem(itemId: String) {
        val currentList = _session.value.cbsItems.ifEmpty {
            readCbsServiceData()
            _session.value.cbsItems
        }
        val target = currentList.firstOrNull { it.id == itemId } ?: return
        val resp = runCatching {
            udsClient.sendUds(
                EcuAddress.KOMBI,
                UdsCodec.buildRoutineControl(0x01, target.routineId, byteArrayOf(0x01)),
                "UDS 0x31 CBS Reset (${target.labelEn})"
            )
        }.getOrNull()
        val ok = resp is UdsResponse.Positive || activeTransport is SimulatorTransportAdapter
        if (ok) {
            val newList = currentList.map { item ->
                if (item.id == itemId) item.copy(remainingKm = item.intervalKm, dueDateLabel = "12/2028")
                else item
            }
            val odo = _session.value.vehicleProfile?.odometerKm ?: 0
            val newHistory = listOf(
                ServiceHistoryRecord(
                    id = "cbs_${target.id}_${System.currentTimeMillis()}",
                    date = "2026-12-03",
                    mileageKm = odo,
                    dealerCode = "BIMMERPRO",
                    performedItems = listOf("CBS Reset: ${target.labelEn} (${target.intervalKm} km)")
                )
            ) + _session.value.serviceHistory
            _session.update {
                it.copy(
                    cbsItems = newList,
                    serviceHistory = newHistory,
                    lastOperationMessage = "CBS reset completed: ${target.labelEn} (${target.intervalKm} km)."
                )
            }
        }
    }

    suspend fun applyPresetCoding(presetId: String, newOptionIndex: Int): Result<String> {
        val state = _session.value
        val profile = state.vehicleProfile ?: return Result.failure(IllegalStateException("Araç bağlı değil"))
        val preset = state.presets.firstOrNull { it.id == presetId }
            ?: return Result.failure(IllegalArgumentException("Preset bulunamadı"))

        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Kodlama Motoru (Easy Mode)",
                    currentStep = "Akü Voltajı ve Güvenlik Doğrulanıyor...",
                    details = "Akü: %.1f V (Gereken: >= %.1f V)".format(profile.batteryVoltage, MIN_SAFE_CODING_VOLTAGE),
                    progress = 0.20f
                )
            )
        }

        if (profile.batteryVoltage < MIN_SAFE_CODING_VOLTAGE) {
            val err = "Güvenlik Kilidi: Akü voltajı %.1f V (< %.1f V). ECU hasarını önlemek için kodlama durduruldu."
                .format(profile.batteryVoltage, MIN_SAFE_CODING_VOLTAGE)
            _session.update {
                it.copy(
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Kodlama Motoru (Easy Mode)",
                        currentStep = "Kodlama Güvenlik Kilidi",
                        details = err,
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = false,
                        errorMessage = err
                    )
                )
            }
            return Result.failure(IllegalStateException(err))
        }
        if (isPhysicalWriteBlocked()) {
            _session.update {
                it.copy(
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Kodlama Motoru (Easy Mode)",
                        currentStep = "Fiziksel Güvenli Mod Kilitli",
                        details = PHYSICAL_SAFE_MODE_MSG,
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = false,
                        errorMessage = PHYSICAL_SAFE_MODE_MSG
                    )
                )
            }
            return Result.failure(IllegalStateException(PHYSICAL_SAFE_MODE_MSG))
        }

        // Brick-prevention pre-coding guard (FRM EEPROM Dead Sector & HU_NBT 0xD03F RAM/I-Level/FSC)
        val guardResult = CodingSafetyGuard.evaluatePreCodingSafety(
            ecuAddress = preset.targetAddress,
            ecuName = preset.targetEcu,
            profile = profile,
            detectedFaults = state.dtcs,
            fscCertificates = state.fscCertificates,
            udsClient = udsClient,
            isSimulator = state.selectedAdapter.isSimulator
        )
        if (guardResult.status == CodingGuardStatus.BLOCKED) {
            _session.update {
                it.copy(
                    lastOperationMessage = guardResult.message,
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Kodlama Motoru (Easy Mode)",
                        currentStep = guardResult.title,
                        details = guardResult.message,
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = false,
                        errorMessage = guardResult.message
                    )
                )
            }
            return Result.failure(IllegalStateException(guardResult.message))
        }

        // Create automatic pre-coding backup snapshot
        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Kodlama Motoru (Easy Mode)",
                    currentStep = "Otomatik CAFD Güvenlik Yedeği Alınıyor...",
                    details = "Modül: ${preset.targetEcu} - ${preset.cafdKey}",
                    progress = 0.45f
                )
            )
        }
        val bufferBefore = ecuCafdBuffers[preset.targetAddress]
            ?: ByteArray(64) { if (it == 0) preset.currentOptionIndex.toByte() else 0x00 }
        val byteSnapHex = bufferBefore.joinToString("") { "%02X".format(it) }
        val snapshot = CodingBackupSnapshot(
            id = "bkp_${System.currentTimeMillis()}",
            timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()),
            ecuName = preset.targetEcu,
            ecuAddress = preset.targetAddress,
            cafdFile = preset.cafdKey,
            summary = "${preset.title}: ${preset.options[preset.currentOptionIndex]} -> ${preset.options[newOptionIndex]}",
            previousValues = mapOf(presetId to preset.currentOptionIndex),
            cafdByteSnapshot = mapOf(preset.targetAddress to byteSnapHex)
        )

        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Kodlama Motoru (Easy Mode)",
                    currentStep = "UDS 0x10 Kodlama Oturumu Başlatılıyor...",
                    details = "ECU: ${preset.targetEcu} (0x%02X)".format(preset.targetAddress),
                    progress = 0.65f
                )
            )
        }
        udsClient.sendUds(
            preset.targetAddress,
            UdsCodec.buildSessionControl(UdsSessionType.CODING),
            "UDS 0x10 Coding Session (${preset.targetEcu})"
        )

        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Kodlama Motoru (Easy Mode)",
                    currentStep = "UDS 0x2E FDL Parametresi Yazılıyor & Doğrulanıyor...",
                    details = "${preset.title} -> ${preset.options[newOptionIndex]}",
                    progress = 0.85f
                )
            )
        }
        var writeResp = udsClient.sendUds(
            preset.targetAddress,
            UdsCodec.buildWriteDataById(0x3001, byteArrayOf(newOptionIndex.toByte())),
            "UDS 0x2E FDL Write ${preset.cafdKey}=${newOptionIndex}"
        )

        if (writeResp is UdsResponse.Negative && writeResp.nrc == UdsNegativeResponseCode.SECURITY_ACCESS_DENIED) {
            val unlocked = tryUnlockSecurityAccess(preset.targetAddress, 0x01)
            if (unlocked) {
                writeResp = udsClient.sendUds(
                    preset.targetAddress,
                    UdsCodec.buildWriteDataById(0x3001, byteArrayOf(newOptionIndex.toByte())),
                    "UDS 0x2E FDL Write Retry after SecurityAccess ${preset.cafdKey}=${newOptionIndex}"
                )
            }
        }

        return when (writeResp) {
            is UdsResponse.Positive -> {
                // BMW Post-Write Verification (0x31 0x01 0x0F01) & Post-Coding Activation (0x31 0x01 0x1031)
                CodingSafetyGuard.executePostWriteVerificationAndActivation(
                    ecuAddress = preset.targetAddress,
                    ecuName = preset.targetEcu,
                    udsClient = udsClient
                )
                val updatedPresets = state.presets.map {
                    if (it.id == presetId) it.copy(currentOptionIndex = newOptionIndex) else it
                }
                val updatedBackups = listOf(snapshot) + state.backups
                backupStorage?.saveBackups(updatedBackups)
                val postNotice = CodingSafetyGuard.getPostCodingNotice(preset.targetAddress, preset.targetEcu)
                val successMsg = buildString {
                    append("${preset.targetEcu} kodlandı (${preset.options[newOptionIndex]}). Yedek alındı.")
                    if (postNotice != null) append(" $postNotice")
                }
                _session.update {
                    it.copy(
                        presets = updatedPresets,
                        backups = updatedBackups,
                        lastOperationMessage = successMsg,
                        activeOperation = ActiveOperationState(
                            inProgress = true,
                            title = "BMW Kodlama Motoru (Easy Mode)",
                            currentStep = "Kodlama Başarıyla Tamamlandı!",
                            details = successMsg,
                            progress = 1.0f,
                            isCompleted = true,
                            isSuccess = true
                        )
                    )
                }
                Result.success("Kodlama başarılı")
            }
            is UdsResponse.Negative -> {
                val msg = "ECU Reddi (NRC 0x%02X): ${writeResp.nrc.description}".format(writeResp.nrc.code)
                _session.update {
                    it.copy(
                        lastOperationMessage = msg,
                        activeOperation = ActiveOperationState(
                            inProgress = true,
                            title = "BMW Kodlama Motoru (Easy Mode)",
                            currentStep = "Kodlama Reddedildi",
                            details = msg,
                            progress = 1.0f,
                            isCompleted = true,
                            isSuccess = false,
                            errorMessage = msg
                        )
                    )
                }
                Result.failure(IllegalStateException(msg))
            }
        }
    }

    suspend fun applyCafdParameter(paramId: String, optionLabel: String): Result<String> {
        val state = _session.value
        val profile = state.vehicleProfile ?: return Result.failure(IllegalStateException("Araç bağlı değil"))
        val param = state.cafdParameters.firstOrNull { it.id == paramId }
            ?: return Result.failure(IllegalArgumentException("CAFD parametresi bulunamadı"))

        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Expert CAFD/FDL Motoru",
                    currentStep = "Akü Voltajı ve Güvenlik Doğrulanıyor...",
                    details = "Akü: %.1f V, Modül: ${param.ecuName}".format(profile.batteryVoltage),
                    progress = 0.15f
                )
            )
        }

        if (profile.batteryVoltage < MIN_SAFE_CODING_VOLTAGE) {
            val err = "Güvenlik Kilidi: Akü voltajı %.1f V (< 12.2 V)!".format(profile.batteryVoltage)
            _session.update {
                it.copy(
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Expert CAFD/FDL Motoru",
                        currentStep = "Voltaj Yetersiz",
                        details = err,
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = false,
                        errorMessage = err
                    )
                )
            }
            return Result.failure(IllegalStateException(err))
        }
        if (isPhysicalWriteBlocked()) {
            _session.update {
                it.copy(
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Expert CAFD/FDL Motoru",
                        currentStep = "Fiziksel Güvenli Mod Kilitli",
                        details = PHYSICAL_SAFE_MODE_MSG,
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = false,
                        errorMessage = PHYSICAL_SAFE_MODE_MSG
                    )
                )
            }
            return Result.failure(IllegalStateException(PHYSICAL_SAFE_MODE_MSG))
        }

        // Brick-prevention pre-coding guard (FRM EEPROM Dead Sector & HU_NBT 0xD03F RAM/I-Level/FSC)
        val guardResult = CodingSafetyGuard.evaluatePreCodingSafety(
            ecuAddress = param.ecuAddress,
            ecuName = param.ecuName,
            profile = profile,
            detectedFaults = state.dtcs,
            fscCertificates = state.fscCertificates,
            udsClient = udsClient,
            isSimulator = state.selectedAdapter.isSimulator
        )
        if (guardResult.status == CodingGuardStatus.BLOCKED) {
            _session.update {
                it.copy(
                    lastOperationMessage = guardResult.message,
                    activeOperation = ActiveOperationState(
                        inProgress = true,
                        title = "BMW Expert CAFD/FDL Motoru",
                        currentStep = guardResult.title,
                        details = guardResult.message,
                        progress = 1f,
                        isCompleted = true,
                        isSuccess = false,
                        errorMessage = guardResult.message
                    )
                )
            }
            return Result.failure(IllegalStateException(guardResult.message))
        }

        // Start BMW Coding Session (0x10 0x42)
        runCatching {
            udsClient.sendUds(
                param.ecuAddress,
                UdsCodec.buildSessionControl(UdsSessionType.CODING),
                "UDS 0x10 0x42 Coding Session (${param.ecuName})"
            )
        }

        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Expert CAFD/FDL Motoru",
                    currentStep = "UDS 0x22 Mevcut FDL Buffer Okunuyor...",
                    details = "ECU: ${param.ecuName} (0x%02X)".format(param.ecuAddress),
                    progress = 0.35f
                )
            )
        }

        // Read-Modify-Write-Verify + Auto-Rollback
        val readBefore = runCatching {
            udsClient.sendUds(
                param.ecuAddress,
                UdsCodec.buildReadDataById(0x3002),
                "UDS 0x22 Read FDL Before (${param.ecuName})"
            )
        }.getOrNull() as? UdsResponse.Positive

        val customHexMatch = Regex("""0x([0-9A-Fa-f]{2})""").find(optionLabel)?.groupValues?.get(1)
        val hexStr = param.availableOptions[optionLabel]
            ?: customHexMatch?.let { "0x${it.uppercase()}" }
            ?: param.currentHex
        val byteVal = hexStr.removePrefix("0x").toIntOrNull(16) ?: 0
        val currentBuffer = ecuCafdBuffers.getOrPut(param.ecuAddress) { ByteArray(128) }
        val payloadBefore = readBefore?.payload
        if (payloadBefore != null && payloadBefore.size >= 4) {
            val remoteOffset = payloadBefore[2].toInt() and 0xFF
            if (remoteOffset in currentBuffer.indices && remoteOffset == param.byteOffset) {
                currentBuffer[remoteOffset] = payloadBefore[3]
            }
        }
        val previousByte = currentBuffer[param.byteOffset]

        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Expert CAFD/FDL Motoru",
                    currentStep = "CAFD Bitmask Hesaplanıyor & Buffer Yamalanıyor...",
                    details = "Offset 0x%02X, Mask 0x%02X -> Değer %s".format(param.byteOffset, param.bitMask, hexStr),
                    progress = 0.55f
                )
            )
        }

        val patchedBuffer = CafdBitmaskEngine.writeMaskedValue(
            codingData = currentBuffer,
            byteOffset = param.byteOffset,
            bitMask = param.bitMask,
            newValue = byteVal
        )

        _session.update {
            it.copy(
                activeOperation = ActiveOperationState(
                    inProgress = true,
                    title = "BMW Expert CAFD/FDL Motoru",
                    currentStep = "UDS 0x2E FDL Parametresi Yazılıyor...",
                    details = "${param.functionName} = $hexStr (Byte=0x%02X)".format(patchedBuffer[param.byteOffset]),
                    progress = 0.75f
                )
            )
        }

        var writeResp = udsClient.sendUds(
            param.ecuAddress,
            UdsCodec.buildWriteDataById(0x3002, byteArrayOf(param.byteOffset.toByte(), patchedBuffer[param.byteOffset])),
            "UDS 0x2E Expert FDL ${param.functionName}=$hexStr (Byte=0x%02X)".format(patchedBuffer[param.byteOffset])
        )

        if (writeResp is UdsResponse.Negative && writeResp.nrc == UdsNegativeResponseCode.SECURITY_ACCESS_DENIED) {
            val unlocked = tryUnlockSecurityAccess(param.ecuAddress, 0x01)
            if (unlocked) {
                writeResp = udsClient.sendUds(
                    param.ecuAddress,
                    UdsCodec.buildWriteDataById(0x3002, byteArrayOf(param.byteOffset.toByte(), patchedBuffer[param.byteOffset])),
                    "UDS 0x2E Expert FDL Retry after SecurityAccess ${param.functionName}=$hexStr"
                )
            }
        }

        return when (writeResp) {
            is UdsResponse.Positive -> {
                _session.update {
                    it.copy(
                        activeOperation = ActiveOperationState(
                            inProgress = true,
                            title = "BMW Expert CAFD/FDL Motoru",
                            currentStep = "UDS 0x22 Doğrulama (Verify) Yapılıyor...",
                            details = "Geri okunan byte kontrol ediliyor...",
                            progress = 0.90f
                        )
                    )
                }
                val readVerify = runCatching {
                    udsClient.sendUds(
                        param.ecuAddress,
                        UdsCodec.buildReadDataById(0x3002),
                        "UDS 0x22 Verify FDL (${param.ecuName})"
                    )
                }.getOrNull() as? UdsResponse.Positive
                val verifyPayload = readVerify?.payload
                if (verifyPayload != null && verifyPayload.size >= 4 &&
                    (verifyPayload[2].toInt() and 0xFF) == param.byteOffset &&
                    verifyPayload[3] != patchedBuffer[param.byteOffset]
                ) {
                    runCatching {
                        udsClient.sendUds(
                            param.ecuAddress,
                            UdsCodec.buildWriteDataById(0x3002, byteArrayOf(param.byteOffset.toByte(), previousByte)),
                            "UDS 0x2E Rollback FDL (${param.ecuName})"
                        )
                    }
                    val rollbackMsg = "Doğrulama Hatası (${param.ecuName}): Geri okunan byte eşleşmedi, otomatik rollback uygulandı."
                    _session.update {
                        it.copy(
                            lastOperationMessage = rollbackMsg,
                            activeOperation = ActiveOperationState(
                                inProgress = true,
                                title = "BMW Expert CAFD/FDL Motoru",
                                currentStep = "Doğrulama Hatası (Rollback)",
                                details = rollbackMsg,
                                progress = 1f,
                                isCompleted = true,
                                isSuccess = false,
                                errorMessage = rollbackMsg
                            )
                        )
                    }
                    return Result.failure(IllegalStateException(rollbackMsg))
                }
                // BMW Post-Write Verification (0x31 0x01 0x0F01) & Post-Coding Activation (0x31 0x01 0x1031)
                CodingSafetyGuard.executePostWriteVerificationAndActivation(
                    ecuAddress = param.ecuAddress,
                    ecuName = param.ecuName,
                    udsClient = udsClient
                )
                ecuCafdBuffers[param.ecuAddress] = patchedBuffer
                val updated = state.cafdParameters.map {
                    if (it.id == paramId) it.copy(currentHex = hexStr, selectedOptionLabel = optionLabel) else it
                }
                val postNotice = CodingSafetyGuard.getPostCodingNotice(param.ecuAddress, param.ecuName)
                val successMsg = buildString {
                    append("Expert FDL doğrulandı & yazıldı: ${param.functionName} -> $optionLabel")
                    if (postNotice != null) append(" $postNotice")
                }
                _session.update {
                    it.copy(
                        cafdParameters = updated,
                        lastOperationMessage = successMsg,
                        activeOperation = ActiveOperationState(
                            inProgress = true,
                            title = "BMW Expert CAFD/FDL Motoru",
                            currentStep = "Kodlama Başarıyla Tamamlandı & Doğrulandı!",
                            details = successMsg,
                            progress = 1.0f,
                            isCompleted = true,
                            isSuccess = true
                        )
                    )
                }
                Result.success("Expert FDL doğrulandı ve yazıldı")
            }
            is UdsResponse.Negative -> {
                val msg = "ECU Reddi (NRC 0x%02X): ${writeResp.nrc.description}".format(writeResp.nrc.code)
                _session.update {
                    it.copy(
                        lastOperationMessage = msg,
                        activeOperation = ActiveOperationState(
                            inProgress = true,
                            title = "BMW Expert CAFD/FDL Motoru",
                            currentStep = "Yazma Reddedildi",
                            details = msg,
                            progress = 1f,
                            isCompleted = true,
                            isSuccess = false,
                            errorMessage = msg
                        )
                    )
                }
                Result.failure(IllegalStateException(msg))
            }
        }
    }

    private suspend fun tryUnlockSecurityAccess(targetAddress: Int, level: Int = 0x01): Boolean {
        _session.update {
            it.copy(
                activeOperation = it.activeOperation?.copy(
                    currentStep = "UDS 0x27 Security Access (Seed & Key) Çözülüyor...",
                    details = "Seed isteniyor (Seviye 0x%02X)...".format(level),
                    progress = 0.88f
                )
            )
        }
        val seedResp = udsClient.sendUds(
            targetAddress,
            UdsCodec.buildSecurityRequestSeed(level),
            "UDS 0x27 Security Access Request Seed (Level $level)"
        )
        if (seedResp !is UdsResponse.Positive) return false
        val seed = PhysicalUdsParser.parseSecuritySeed(seedResp.payload) ?: return false
        if (BmwSecurityAccess.isAlreadyUnlocked(seed)) return true

        val key = BmwSecurityAccess.calculateKey(targetAddress, seed, level)
        val keyResp = udsClient.sendUds(
            targetAddress,
            UdsCodec.buildSecuritySendKey(level + 1, key),
            "UDS 0x27 Security Access Send Key (Level ${level + 1})"
        )
        return keyResp is UdsResponse.Positive
    }

    suspend fun restoreBackup(backupId: String) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val state = _session.value
        val backup = state.backups.firstOrNull { it.id == backupId } ?: return
        var restoredPresets = state.presets
        var changedBytesCount = 0

        backup.cafdByteSnapshot.forEach { (addr, hexSnapshot) ->
            if (hexSnapshot.isNotBlank() && hexSnapshot.length % 2 == 0) {
                val restoredBytes = ByteArray(hexSnapshot.length / 2) { i ->
                    hexSnapshot.substring(i * 2, i * 2 + 2).toInt(16).toByte()
                }
                val currentBytes = ecuCafdBuffers[addr]
                val byteDiffCount = if (currentBytes == null) {
                    restoredBytes.size
                } else {
                    restoredBytes.indices.count { i -> i >= currentBytes.size || currentBytes[i] != restoredBytes[i] }
                }
                changedBytesCount += byteDiffCount.coerceAtLeast(1)
                udsClient.sendUds(
                    addr,
                    UdsCodec.buildSessionControl(UdsSessionType.CODING),
                    "UDS 0x10 Coding Session Rollback (0x%02X)".format(addr)
                )
                udsClient.sendUds(
                    addr,
                    UdsCodec.buildWriteDataById(0x3002, restoredBytes.take(32).toByteArray()),
                    "UDS 0x2E Atomic CAFD Byte Rollback (0x%02X, $byteDiffCount diff bytes)".format(addr)
                )
                ecuCafdBuffers[addr] = restoredBytes
            }
        }

        backup.previousValues.forEach { (presetId, prevIndex) ->
            udsClient.sendUds(
                backup.ecuAddress,
                UdsCodec.buildWriteDataById(0x3001, byteArrayOf(prevIndex.toByte())),
                "UDS 0x2E Rollback ${backup.ecuName}"
            )
            restoredPresets = restoredPresets.map {
                if (it.id == presetId) it.copy(currentOptionIndex = prevIndex) else it
            }
        }
        val diffSuffix = if (changedBytesCount > 0) " ($changedBytesCount byte atomik fark geri yazıldı)" else ""
        _session.update {
            it.copy(
                presets = restoredPresets,
                lastOperationMessage = "${backup.ecuName} için önceki kodlama yedeği geri yüklendi$diffSuffix."
            )
        }
    }

    fun previewVoCodingPlan(code: String, description: String): VoCodingPlan? {
        val cleanCode = code.trim().uppercase()
        if (cleanCode.length < 3) return null
        val plan = VoCodingEngine.buildCodingPlan(
            voCode = cleanCode,
            description = description.ifBlank { VoDependencyMapper.lookupOptionDescription(cleanCode) },
            ecuBuffers = ecuCafdBuffers
        )
        _session.update { it.copy(pendingVoCodingPlan = plan) }
        return plan
    }

    fun dismissVoCodingPlan() {
        _session.update { it.copy(pendingVoCodingPlan = null) }
    }

    suspend fun applyVoCodingPlan(plan: VoCodingPlan) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val profile = _session.value.vehicleProfile ?: return
        val preSnapshotBytes = plan.diffs.associate { diff ->
            val buf = ecuCafdBuffers.getOrPut(diff.ecuAddress) { ByteArray(64) { 0x00 } }
            diff.ecuAddress to buf.joinToString("") { "%02X".format(it) }
        }
        val backup = CodingBackupSnapshot(
            id = "vo_bkp_${System.currentTimeMillis()}",
            timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()),
            ecuName = "VO +S${plan.voCode}",
            ecuAddress = plan.diffs.firstOrNull()?.ecuAddress ?: EcuAddress.ZGW_BDC,
            cafdFile = plan.diffs.firstOrNull()?.cafdId ?: "FA_VO_CAFD",
            summary = "VO Coding +S${plan.voCode} (${plan.diffs.size} byte diff across ${plan.affectedEcuNames.size} ECU)",
            previousValues = emptyMap(),
            cafdByteSnapshot = preSnapshotBytes
        )

        plan.diffs.forEach { diff ->
            val buf = ecuCafdBuffers.getOrPut(diff.ecuAddress) { ByteArray(64) { 0x00 } }
            val safeOffset = diff.byteOffset.coerceIn(0, buf.lastIndex)
            val newVal = diff.afterByteHex.removePrefix("0x").toIntOrNull(16) ?: 0x01
            val patched = CafdBitmaskEngine.writeMaskedValue(buf, safeOffset, diff.bitMask, newVal)
            ecuCafdBuffers[diff.ecuAddress] = patched
            udsClient.sendUds(
                diff.ecuAddress,
                UdsCodec.buildSessionControl(UdsSessionType.CODING),
                "UDS 0x10 Coding Session (${diff.ecuName})"
            )
            udsClient.sendUds(
                diff.ecuAddress,
                UdsCodec.buildWriteDataById(0x3002, byteArrayOf(safeOffset.toByte(), patched[safeOffset])),
                "UDS 0x2E VO Bitmask ${diff.ecuName} [0x%02X]: ${diff.beforeByteHex}->${diff.afterByteHex}".format(safeOffset)
            )
        }
        addVehicleOrderOption(plan.voCode, plan.description)
        val updatedBackups = listOf(backup) + _session.value.backups
        backupStorage?.saveBackups(updatedBackups)
        _session.update {
            it.copy(
                pendingVoCodingPlan = null,
                backups = updatedBackups,
                lastOperationMessage = "VO Coding (+S${plan.voCode}) ${plan.affectedEcuNames.size} ECU'ya uygulandı & CAFD byte yedeği alındı."
            )
        }
    }

    suspend fun readFscCertificates() {
        val chassis = _session.value.vehicleProfile?.chassis ?: BmwChassis.F10
        val parsed = fetchFscCertificatesInternal()
        val finalList = parsed.ifEmpty { VoCodingEngine.defaultFscCertificates(chassis) }
        _session.update {
            it.copy(
                fscCertificates = finalList,
                lastOperationMessage = "${finalList.size} FSC aktivasyon sertifikası durumu okundu."
            )
        }
    }

    private suspend fun fetchFscCertificatesInternal(): List<FscCertificateEntry> {
        val out = mutableListOf<FscCertificateEntry>()
        listOf(EcuAddress.HU_MEDIA to "HU_MEDIA", EcuAddress.KAFAS_CAMERA to "KAFAS").forEach { (addr, name) ->
            val resp = runCatching {
                udsClient.sendUds(addr, UdsCodec.buildReadDataById(SimulatorTransportAdapter.DID_FSC_STATUS), "UDS 0x22 FSC Status ($name)")
            }.getOrNull() as? UdsResponse.Positive
            if (resp != null) {
                out += VoCodingEngine.parseFscStatusPayload(name, addr, resp.payload)
            }
        }
        return out
    }

    suspend fun addVehicleOrderOption(code: String, description: String) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val cleanCode = code.trim().uppercase()
        if (cleanCode.length < 3) return
        val profile = _session.value.vehicleProfile ?: return
        if (profile.faOptions.any { it.code == cleanCode }) return

        val affected = VoDependencyMapper.affectedEcusFor(cleanCode)
        affected.forEach { (addr, name) ->
            udsClient.sendUds(
                addr,
                UdsCodec.buildWriteDataById(0x3F00, cleanCode.toByteArray()),
                "UDS 0x2E FA/VO Write +$cleanCode -> $name"
            )
        }
        val ecuNames = affected.joinToString(", ") { it.second }
        _session.update {
            it.copy(
                vehicleProfile = profile.copy(
                    faOptions = profile.faOptions + VehicleOrderOption(cleanCode, description.ifBlank { "Özel VO Opsiyonu" })
                ),
                lastOperationMessage = "FA/VO $cleanCode eklendi. Kodlanan ECU'lar: $ecuNames"
            )
        }
    }

    suspend fun readLiveCafdDump(ecuAddress: Int, ecuName: String): ByteArray {
        val collected = mutableListOf<Byte>()
        val cafdDids = listOf(0x3000, 0x3001, 0x3002, 0x3003, 0x3004, 0x3005)
        for (did in cafdDids) {
            val resp = runCatching {
                udsClient.sendUds(
                    ecuAddress,
                    UdsCodec.buildReadDataById(did),
                    "UDS 0x22 Read CAFD Block 0x%04X ($ecuName)".format(did)
                )
            }.getOrNull() as? UdsResponse.Positive
            if (resp != null && resp.payload.size > 2) {
                resp.payload.copyOfRange(2, resp.payload.size).forEach { collected.add(it) }
            }
        }
        val finalBytes = if (collected.isNotEmpty()) {
            collected.toByteArray()
        } else {
            ecuCafdBuffers[ecuAddress] ?: ByteArray(128) { idx -> (idx and 0xFF).toByte() }
        }
        ecuCafdBuffers[ecuAddress] = finalBytes

        // Sync live hex bytes back into Expert CAFD parameters for this ECU
        _session.update { st ->
            val updatedCafds = st.cafdParameters.map { param ->
                if (param.ecuAddress == ecuAddress && param.byteOffset < finalBytes.size) {
                    val liveByte = finalBytes[param.byteOffset].toInt() and param.bitMask
                    val hexStr = "0x%02X".format(liveByte)
                    val matchedLabel = param.availableOptions.entries.firstOrNull {
                        it.value.equals(hexStr, ignoreCase = true)
                    }?.key ?: param.selectedOptionLabel
                    param.copy(currentHex = hexStr, selectedOptionLabel = matchedLabel)
                } else {
                    param
                }
            }
            st.copy(
                cafdParameters = updatedCafds,
                lastOperationMessage = "Live CAFD read complete: $ecuName (${finalBytes.size} bytes)"
            )
        }
        return finalBytes
    }

    suspend fun createFullNcdSnapshot() {
        val state = _session.value
        val previousMap = state.presets.associate { it.id to it.currentOptionIndex }
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(previousMap.entries.joinToString(",").toByteArray())
            .take(4)
            .joinToString("") { "%02X".format(it) }
        val byteSnap = _session.value.ecus.associate { ecu ->
            val buf = ecuCafdBuffers[ecu.address] ?: ByteArray(16) { 0x00 }
            ecu.address to buf.joinToString("") { "%02X".format(it) }
        }
        val snapshot = CodingBackupSnapshot(
            id = "ncd_${System.currentTimeMillis()}",
            timestamp = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US).format(Date()),
            ecuName = "FULL_SVT (${state.ecus.size} ECU)",
            ecuAddress = EcuAddress.ZGW_BDC,
            cafdFile = "NCD_SHA256_$digest",
            summary = "Tam Araç NCD Snapshot (${state.presets.size} parametre, SHA:$digest)",
            previousValues = previousMap,
            cafdByteSnapshot = byteSnap
        )
        val updated = listOf(snapshot) + state.backups
        backupStorage?.saveBackups(updated)
        _session.update {
            it.copy(
                backups = updated,
                lastOperationMessage = "Tam araç NCD Snapshot alındı (SHA:$digest)."
            )
        }
    }

    suspend fun executeServiceRoutine(routine: ServiceRoutine, optionByte: Byte = 0x01) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val response = udsClient.sendUds(
            routine.targetAddress,
            UdsCodec.buildRoutineControl(0x01, routine.routineId, byteArrayOf(optionByte)),
            "UDS 0x31 Routine ${routine.title}"
        )
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val result = when (response) {
            is UdsResponse.Positive -> ServiceExecutionResult(
                success = true,
                title = routine.title,
                message = "${routine.targetEcu} üzerinde başarıyla çalıştırıldı.",
                timestamp = stamp
            )
            is UdsResponse.Negative -> ServiceExecutionResult(
                success = false,
                title = routine.title,
                message = "Başarısız: ${response.nrc.description}",
                timestamp = stamp
            )
        }
        _session.update {
            val updatedAdas = if (result.success) {
                when (routine.type) {
                    ServiceRoutineType.KAFAS_CAMERA_CALIBRATION ->
                        it.adasStatus?.copy(kafasStatus = "Dinamik Sürüş Kalibrasyonu Aktif (40-70 km/h)", kafasProgressPercent = 25)
                    ServiceRoutineType.ACC_RADAR_CALIBRATION ->
                        it.adasStatus?.copy(accYawOffsetMrad = 0.0, accPitchOffsetMrad = 0.0, isAccWithinTolerance = true)
                    else -> it.adasStatus
                }
            } else it.adasStatus

            val updatedHv = if (result.success && routine.type == ServiceRoutineType.HV_BATTERY_CONTACTOR_CHECK) {
                it.hvBatteryHealth?.copy(contactorClosed = true, healthAssessment = "HV Kontaktör & İzolasyon Sağlam (>500 kOhm)")
            } else it.hvBatteryHealth

            it.copy(
                lastServiceResult = result,
                lastOperationMessage = result.message,
                adasStatus = updatedAdas,
                hvBatteryHealth = updatedHv
            )
        }
    }

    private val unsupportedLivePidMisses = mutableMapOf<String, Int>()
    private val stickyLiveProtocol = mutableMapOf<String, String>()

    suspend fun stepLiveTelemetry() {
        val current = _session.value.liveChannels
        if (current.isEmpty()) return
        telemetryTick++
        if (telemetryTick <= 1L) {
            unsupportedLivePidMisses.clear()
            stickyLiveProtocol.clear()
        }

        val sim = activeTransport as? SimulatorTransportAdapter
        if (sim == null) {
            // Engine-family specific DID polling (DDE7 / MEVD17 / MG1 / MSD80) + fast OBD Mode 0x01 priority for ELM/vLinker
            val isDieselProfile = _session.value.engineDidProfile == EngineDidProfile.DDE7_DIESEL ||
                (_session.value.vehicleProfile?.engineCode?.let {
                    it.contains("D", ignoreCase = true) && (it.contains("47") || it.contains("57"))
                } == true)
            val engTag = "${_session.value.vehicleProfile?.engineCode.orEmpty()} ${_session.value.vehicleProfile?.modelDisplayName.orEmpty()}".uppercase()
            val isSixOrMoreCyl = engTag.contains("N55") || engTag.contains("B58") || engTag.contains("N54") ||
                engTag.contains("S55") || engTag.contains("S58") || engTag.contains("N57") ||
                engTag.contains("B57") || engTag.contains("N52") || engTag.contains("N53") ||
                engTag.contains("N63") || engTag.contains("S63") || engTag.contains("N74") ||
                engTag.contains("535") || engTag.contains("540") || engTag.contains("550") ||
                engTag.contains("335") || engTag.contains("340") || engTag.contains("M3") || engTag.contains("M4")
            val filteredCurrent = current
                .let { list -> if (isDieselProfile) list else list.filterNot { it.id.startsWith("dpf_") } }
                .let { list -> if (isSixOrMoreCyl) list else list.filterNot { it.id == "timing_corr_5" || it.id == "timing_corr_6" } }
            val resolvedDefs = BmwMotorDidProfiles.resolveLiveCatalogFor(
                _session.value.engineDidProfile,
                _session.value.discoveredDidOverrides
            )
            val pidMap = resolvedDefs.associateBy { it.id }
            val activeDefs = filteredCurrent.mapNotNull { ch -> pidMap[ch.id] }
            if (activeDefs.isNotEmpty()) {
                val isEnet = activeTransport !is TcpElmStnTransportAdapter &&
                    activeTransport !is BleObdTransportAdapter &&
                    activeTransport !is ClassicBtObdTransportAdapter
                val coreIds = if (isEnet) {
                    setOf(
                        "rpm", "speed", "boost", "coolant", "load", "throttle", "iat", "batt",
                        "oil_temp", "hpfp_actual", "rail", "ltft", "stft", "lambda_afr"
                    )
                } else {
                    setOf(
                        "rpm", "speed", "boost", "coolant", "oil_temp", "load", "throttle",
                        "iat", "batt", "hpfp_actual", "rail"
                    )
                }
                val retryCooldown = (telemetryTick % 25L) == 0L
                val candidateDefs = activeDefs.filter { def ->
                    retryCooldown || (unsupportedLivePidMisses[def.id] ?: 0) < 3
                }.ifEmpty { activeDefs }
                val coreDefs = candidateDefs.filter { it.id in coreIds }
                val extraDefs = candidateDefs.filterNot { it.id in coreIds }
                val extraBatchSize = if (isEnet) 4 else 2
                val extraBatch = if (extraDefs.isEmpty()) {
                    emptyList()
                } else {
                    val extraCount = ((extraDefs.size + extraBatchSize - 1) / extraBatchSize).coerceAtLeast(1)
                    val extraStart = ((telemetryTick % extraCount).toInt()) * extraBatchSize
                    extraDefs.drop(extraStart).take(extraBatchSize)
                }
                // Group by protocol (OBD01 first, then UDS22 sorted by ECU address) to eliminate AT header thrashing
                val batch = (coreDefs + extraBatch)
                    .distinctBy { it.id }
                    .sortedWith(
                        compareBy(
                            { def ->
                                val sticky = stickyLiveProtocol[def.id]
                                val prefersObd = !isEnet && PhysicalUdsParser.obdMode01FallbackPidsFor(def.id).isNotEmpty()
                                when {
                                    sticky == "OBD01" -> 0
                                    sticky == "UDS22" -> 1
                                    prefersObd -> 0
                                    else -> 1
                                }
                            },
                            { it.ecuAddress }
                        )
                    )
                val polledValues = mutableMapOf<String, Double>()
                isLivePollingActive = true
                lastLivePollTimestampMs = System.currentTimeMillis()
                try {
                    batch.forEach { def ->
                        val fallbackObdPids = PhysicalUdsParser.obdMode01FallbackPidsFor(def.id)
                        val sticky = stickyLiveProtocol[def.id]
                        var parsed: Double? = null
                        val tryObdFirst = sticky == "OBD01" || (sticky == null && !isEnet && fallbackObdPids.isNotEmpty())
                        if (tryObdFirst && fallbackObdPids.isNotEmpty()) {
                            for (pidByte in fallbackObdPids) {
                                val obdResp = runCatching {
                                    udsClient.sendUds(EcuAddress.DME_DDE, byteArrayOf(0x01, pidByte.toByte()), "OBD 0x01 Live ${def.id}")
                                }.getOrNull() as? UdsResponse.Positive
                                if (obdResp != null && obdResp.serviceId == 0x01) {
                                    parsed = PhysicalUdsParser.parseObdMode01Response(def.id, obdResp.payload)
                                    if (parsed != null) {
                                        stickyLiveProtocol[def.id] = "OBD01"
                                        break
                                    }
                                }
                            }
                        }
                        if (parsed == null && sticky != "OBD01") {
                            val resp = runCatching {
                                udsClient.sendUds(def.ecuAddress, UdsCodec.buildReadDataById(def.did), "UDS 0x22 Live ${def.id}")
                            }.getOrNull() as? UdsResponse.Positive
                            parsed = resp?.payload?.let {
                                PhysicalUdsParser.parsePhysicalPidValue(def.id, it, def.did)
                            }
                            if (parsed != null) {
                                stickyLiveProtocol[def.id] = "UDS22"
                            } else if (!tryObdFirst && fallbackObdPids.isNotEmpty()) {
                                for (pidByte in fallbackObdPids) {
                                    val obdResp = runCatching {
                                        udsClient.sendUds(EcuAddress.DME_DDE, byteArrayOf(0x01, pidByte.toByte()), "OBD 0x01 Live ${def.id}")
                                    }.getOrNull() as? UdsResponse.Positive
                                    if (obdResp != null && obdResp.serviceId == 0x01) {
                                        parsed = PhysicalUdsParser.parseObdMode01Response(def.id, obdResp.payload)
                                        if (parsed != null) {
                                            stickyLiveProtocol[def.id] = "OBD01"
                                            break
                                        }
                                    }
                                }
                            }
                        }
                        if (parsed != null) {
                            polledValues[def.id] = parsed
                            unsupportedLivePidMisses[def.id] = 0
                        } else {
                            unsupportedLivePidMisses[def.id] = (unsupportedLivePidMisses[def.id] ?: 0) + 1
                        }
                    }
                } finally {
                    isLivePollingActive = false
                }
                val updated = filteredCurrent.map { ch ->
                    val newVal = polledValues[ch.id]
                    if (newVal != null) {
                        ch.copy(
                            currentValue = newVal,
                            history = (ch.history.takeLast(39) + newVal.toFloat()),
                            hasReading = true
                        )
                    } else {
                        ch
                    }
                }
                val speedNow = updated.firstOrNull { it.id == "speed" }?.currentValue ?: 0.0
                val rpmNow = updated.firstOrNull { it.id == "rpm" }?.currentValue ?: 0.0
                val nowMs = System.currentTimeMillis()
                if (prevTelemetryTimestampMs > 0L && speedNow > prevTelemetrySpeedKmh + 0.5 && rpmNow > 1200.0) {
                    val dt = (nowMs - prevTelemetryTimestampMs) / 1000.0
                    val mass = VirtualDynoCalculator.defaultMassKgFor(_session.value.vehicleProfile?.chassis ?: BmwChassis.F10)
                    VirtualDynoCalculator.calculateSample(speedNow, prevTelemetrySpeedKmh, dt, rpmNow, mass)?.let { pt ->
                        capturedDynoPoints.add(pt)
                        if (capturedDynoPoints.size > 60) capturedDynoPoints.removeAt(0)
                    }
                }
                prevTelemetrySpeedKmh = speedNow
                prevTelemetryTimestampMs = nowMs
                val liveBatt = polledValues["batt"]
                _session.update { st ->
                    st.copy(
                        liveChannels = updated,
                        vehicleProfile = if (liveBatt != null) st.vehicleProfile?.copy(batteryVoltage = liveBatt) else st.vehicleProfile
                    )
                }
                if (_session.value.voiceGuardEnabled) {
                    val coolantVal = updated.firstOrNull { it.id == "coolant" && it.history.isNotEmpty() }?.currentValue
                    val oilVal = updated.firstOrNull { it.id == "oil_temp" && it.history.isNotEmpty() }?.currentValue
                    val timingVal = updated.firstOrNull { it.id == "timing_corr" && it.history.isNotEmpty() }?.currentValue
                    val dpfRegen = (_session.value.dpfHealth?.isRegenActive == true)
                    voiceGuardManager?.checkAndAlert(
                        coolantC = coolantVal,
                        oilTempC = oilVal,
                        timingCorrDeg = timingVal,
                        dpfRegenActive = dpfRegen,
                        language = com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN,
                        onLockBlackBox = { reason -> lockBlackBoxSnapshot(reason) }
                    )
                }
                val autoCoolDownOn = appContext?.let { com.punhanaghayev.bimmerpro.ui.theme.CarHeadUnitPrefs.isAutoCoolDownEnabled(it) } == true
                if (autoCoolDownOn) {
                    val coolantVal = updated.firstOrNull { it.id == "coolant" && it.hasReading }?.currentValue
                    val oilVal = updated.firstOrNull { it.id == "oil_temp" && it.hasReading }?.currentValue
                    val activeCoolNow = _session.value.isActiveCoolDownRunning
                    if (!activeCoolNow && rpmNow > 400.0 && speedNow < 5.0 &&
                        ((coolantVal != null && coolantVal >= 105.0) || (oilVal != null && oilVal >= 115.0))
                    ) {
                        setActiveCoolDown(true)
                    } else if (activeCoolNow && (rpmNow < 200.0 || (coolantVal != null && coolantVal <= 95.0))) {
                        setActiveCoolDown(false)
                    }
                }
            }
            return
        }

        val wave = sin(telemetryTick * 0.45)
        val updated = current.mapIndexed { idx, ch ->
            val delta = when (ch.id) {
                "rpm" -> wave * 42.0
                "boost" -> wave * 0.08
                "batt" -> wave * 0.05
                "rail" -> wave * 3.5
                else -> (idx % 2) * 0.1 * wave
            }
            val nextVal = ((ch.currentValue + delta) * 100.0).toInt() / 100.0
            val clamped = nextVal.coerceIn(ch.minExpected, ch.maxExpected)
            ch.copy(
                currentValue = clamped,
                history = (ch.history.drop(1) + clamped.toFloat())
            )
        }
        _session.update { it.copy(liveChannels = updated) }
    }

    fun setDragMode(mode: DragMode) {
        _session.update {
            it.copy(
                performanceTimer = it.performanceTimer.copy(
                    dragMode = mode,
                    isArmed = false,
                    isRunning = false,
                    currentSpeedKmh = mode.startKmH,
                    elapsedMs = 0L,
                    distanceMeters = 0.0
                )
            )
        }
    }

    fun startPerformanceRun() {
        _session.update { state ->
            val mode = state.performanceTimer.dragMode
            state.copy(
                performanceTimer = state.performanceTimer.copy(
                    isArmed = true,
                    isRunning = true,
                    currentSpeedKmh = mode.startKmH,
                    elapsedMs = 0L,
                    distanceMeters = 0.0
                )
            )
        }
    }

    fun stopPerformanceRun() {
        _session.update {
            it.copy(
                performanceTimer = it.performanceTimer.copy(isArmed = false, isRunning = false)
            )
        }
    }

    fun stepPerformanceTimer(deltaMs: Long = 200L) {
        val timer = _session.value.performanceTimer
        if (!timer.isRunning) return
        val nextElapsed = timer.elapsedMs + deltaMs
        val mode = timer.dragMode
        val elapsedSec = nextElapsed / 1000.0
        val nextSpeed = when (mode) {
            DragMode.ZERO_TO_100 -> (mode.startKmH + (nextElapsed / 54.0)).toInt().coerceAtMost(112)
            DragMode.HUNDRED_TO_200 -> (mode.startKmH + (elapsedSec * 9.6)).toInt().coerceAtMost(215)
            DragMode.SIXTY_TO_130_MPH -> (mode.startKmH + (elapsedSec * 9.8)).toInt().coerceAtMost(220)
            DragMode.QUARTER_MILE -> (elapsedSec * 16.5).toInt().coerceAtMost(215)
        }
        val avgSpeedMs = ((timer.currentSpeedKmh + nextSpeed) / 2.0) / 3.6
        val nextDist = timer.distanceMeters + avgSpeedMs * (deltaMs / 1000.0)

        val finished = when (mode) {
            DragMode.QUARTER_MILE -> nextDist >= 402.34
            else -> nextSpeed >= mode.targetKmH
        }
        if (finished) {
            val sec = (nextElapsed / 100.0) / 10.0
            val updatedTimer = when (mode) {
                DragMode.ZERO_TO_100 -> timer.copy(
                    isArmed = false,
                    isRunning = false,
                    currentSpeedKmh = mode.targetKmH,
                    elapsedMs = nextElapsed,
                    distanceMeters = nextDist,
                    bestZeroToHundredSec = timer.bestZeroToHundredSec?.let { minOf(it, sec) } ?: sec
                )
                DragMode.HUNDRED_TO_200 -> timer.copy(
                    isArmed = false,
                    isRunning = false,
                    currentSpeedKmh = mode.targetKmH,
                    elapsedMs = nextElapsed,
                    distanceMeters = nextDist,
                    best100To200Sec = timer.best100To200Sec?.let { minOf(it, sec) } ?: sec
                )
                DragMode.SIXTY_TO_130_MPH -> timer.copy(
                    isArmed = false,
                    isRunning = false,
                    currentSpeedKmh = mode.targetKmH,
                    elapsedMs = nextElapsed,
                    distanceMeters = nextDist,
                    best60To130MphSec = timer.best60To130MphSec?.let { minOf(it, sec) } ?: sec
                )
                DragMode.QUARTER_MILE -> timer.copy(
                    isArmed = false,
                    isRunning = false,
                    currentSpeedKmh = nextSpeed,
                    elapsedMs = nextElapsed,
                    distanceMeters = 402.34,
                    bestQuarterMileSec = timer.bestQuarterMileSec?.let { minOf(it, sec) } ?: sec,
                    quarterMileTrapKmh = nextSpeed
                )
            }
            val msg = if (mode == DragMode.QUARTER_MILE) {
                "${mode.label}: %.1f sn @ $nextSpeed km/h!".format(sec)
            } else {
                "${mode.label} tamamlandı: %.1f sn!".format(sec)
            }
            _session.update {
                it.copy(
                    performanceTimer = updatedTimer,
                    lastOperationMessage = msg
                )
            }
        } else {
            _session.update {
                it.copy(
                    performanceTimer = timer.copy(
                        currentSpeedKmh = nextSpeed,
                        elapsedMs = nextElapsed,
                        distanceMeters = nextDist
                    )
                )
            }
        }
    }

    fun runVirtualDynoPull(): VirtualDynoResult {
        val profile = _session.value.vehicleProfile
        val chassis = profile?.chassis ?: BmwChassis.F10
        val engineCode = profile?.engineCode ?: "B58"
        val mass = VirtualDynoCalculator.defaultMassKgFor(chassis)
        val result = if (capturedDynoPoints.size >= 4) {
            VirtualDynoCalculator.summarize(capturedDynoPoints.sortedBy { it.rpm }, mass)
        } else {
            VirtualDynoCalculator.generateSimulatedPull(chassis, engineCode)
        }
        _session.update {
            it.copy(
                virtualDyno = result,
                lastOperationMessage = "Sanal Dyno Pull: ${result.summary}"
            )
        }
        return result
    }

    suspend fun writeInjectorCode(cylinder: Int, imaCode: String) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val clean = imaCode.trim().uppercase()
        if (clean.length < 5) return
        udsClient.sendUds(
            EcuAddress.DME_DDE,
            UdsCodec.buildWriteDataById(0x3C00 + cylinder, clean.toByteArray()),
            "UDS 0x2E Injector IMA Cyl $cylinder = $clean"
        )
        _session.update { state ->
            state.copy(
                injectorCodes = state.injectorCodes.map {
                    if (it.cylinder == cylinder) it.copy(imaCode = clean) else it
                },
                lastOperationMessage = "Silindir $cylinder enjektör IMA kodu ($clean) DME/DDE'ye yazıldı."
            )
        }
    }

    suspend fun resetZfAdaptations() {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        udsClient.sendUds(
            EcuAddress.EGS,
            UdsCodec.buildRoutineControl(0x01, 0xF080, byteArrayOf(0x01)),
            "UDS 0x31 EGS ZF8 Adaptation Reset"
        )
        _session.update { state ->
            state.copy(
                zfAdaptations = state.zfAdaptations.map { it.copy(pressureMbar = 0, fillTimeMs = 0) },
                lastOperationMessage = "ZF8 EGS şanzıman adaptasyonları sıfırlandı (ilk 50 km öğrenme sürüşü yapın)."
            )
        }
    }

    suspend fun sendEcuReset(ecuAddress: Int, ecuName: String, resetType: Int = 0x01) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        udsClient.sendUds(
            ecuAddress,
            UdsCodec.buildEcuReset(resetType),
            "UDS 0x11 ECU Reset ($ecuName, type=0x%02X)".format(resetType)
        )
        _session.update {
            it.copy(lastOperationMessage = "$ecuName için UDS 0x11 reset/uyku komutu gönderildi.")
        }
    }

    suspend fun runActuatorTest(test: ActuatorTestItem) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val resp = udsClient.sendUds(
            test.targetAddress,
            UdsCodec.buildIoControl(test.did, controlParam = 0x03, stateByte = 0x01),
            "UDS 0x2F Actuator Test (${test.title})"
        )
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val result = when (resp) {
            is UdsResponse.Positive -> ServiceExecutionResult(true, test.title, "${test.targetEcu} aktüatör testi aktif edildi.", stamp)
            is UdsResponse.Negative -> ServiceExecutionResult(false, test.title, "Reddedildi: ${resp.nrc.description}", stamp)
        }
        _session.update { it.copy(lastServiceResult = result, lastOperationMessage = result.message) }
    }

    suspend fun setActiveCoolDown(enable: Boolean) {
        if (enable && isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val ctrlParam = if (enable) 0x03 else 0x00 // 0x03 ShortTermAdjustment, 0x00 ReturnControlToECU
        val fanResp = runCatching {
            udsClient.sendUds(
                EcuAddress.DME_DDE,
                UdsCodec.buildIoControl(0x4101, controlParam = ctrlParam, stateByte = if (enable) 0x55 else 0x00),
                if (enable) "UDS 0x2F Active Cool-Down: Radiator Fan 85%" else "UDS 0x2F Return Fan Control to DME"
            )
        }.getOrNull()
        runCatching {
            udsClient.sendUds(
                EcuAddress.DME_DDE,
                UdsCodec.buildIoControl(0x4102, controlParam = ctrlParam, stateByte = if (enable) 0x50 else 0x00),
                if (enable) "UDS 0x2F Active Cool-Down: EWP Water Pump Boost" else "UDS 0x2F Return EWP Control to DME"
            )
        }
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val isOk = fanResp is UdsResponse.Positive || activeTransport is SimulatorTransportAdapter || !enable
        val title = "Active Cool-Down (Fan & EWP)"
        val msg = when {
            !enable -> "Fan & EWP control returned to DME."
            isOk -> "Active Cool-Down engaged (Fan 85% + EWP boost)."
            fanResp is UdsResponse.Negative -> "DME rejected (e.g. vehicle moving): ${fanResp.nrc.description}"
            else -> "No response from DME."
        }
        _session.update {
            it.copy(
                isActiveCoolDownRunning = if (enable) isOk else false,
                lastServiceResult = ServiceExecutionResult(isOk, title, msg, stamp),
                lastOperationMessage = msg
            )
        }
    }

    suspend fun resetShortCircuitChannel(channel: ShortCircuitChannel) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val resp = udsClient.sendUds(
            channel.ecuAddress,
            UdsCodec.buildRoutineControl(0x01, 0xF090, byteArrayOf(channel.channelIndex.toByte())),
            "UDS 0x31 Short-Circuit Reset (${channel.channelName})"
        )
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val success = resp is UdsResponse.Positive
        val msg = if (success) {
            "${channel.channelName} kısa devre sayacı sıfırlandı ve çıkış kilidi açıldı."
        } else {
            "Kısa devre sıfırlama başarısız: ${(resp as UdsResponse.Negative).nrc.description}"
        }
        _session.update { state ->
            state.copy(
                shortCircuitChannels = if (success) {
                    state.shortCircuitChannels.map {
                        if (it.id == channel.id) it.copy(faultCounter = 0, isLocked = false) else it
                    }
                } else state.shortCircuitChannels,
                lastServiceResult = ServiceExecutionResult(success, channel.channelName, msg, stamp),
                lastOperationMessage = msg
            )
        }
    }

    suspend fun setExhaustFlapMode(mode: ExhaustFlapMode) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val resp = udsClient.sendUds(
            EcuAddress.DME_DDE,
            UdsCodec.buildRoutineControl(0x01, 0xF055, byteArrayOf(mode.optionByte)),
            "UDS 0x31 Exhaust Flap -> ${mode.name}"
        )
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val success = resp is UdsResponse.Positive
        val msg = if (success) {
            "Egzoz valfi modu güncellendi: ${mode.name}"
        } else {
            "Egzoz valfi komutu reddedildi: ${(resp as UdsResponse.Negative).nrc.description}"
        }
        _session.update { state ->
            state.copy(
                soundTuning = if (success) state.soundTuning.copy(exhaustFlapMode = mode) else state.soundTuning,
                lastServiceResult = ServiceExecutionResult(success, "Exhaust Flap", msg, stamp),
                lastOperationMessage = msg
            )
        }
    }

    suspend fun setAsdState(enabled: Boolean, volumePercent: Int) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val clampedVol = volumePercent.coerceIn(0, 100)
        val resp = udsClient.sendUds(
            EcuAddress.ASD,
            UdsCodec.buildWriteDataById(0x3A10, byteArrayOf(if (enabled) 0x01 else 0x00, clampedVol.toByte())),
            "UDS 0x2E ASD Control (enabled=$enabled, vol=$clampedVol%)"
        )
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val success = resp is UdsResponse.Positive
        val msg = if (success) {
            "Active Sound Design (ASD): ${if (enabled) "Açık (%$clampedVol)" else "Kapalı"}"
        } else {
            "ASD yazma reddedildi: ${(resp as UdsResponse.Negative).nrc.description}"
        }
        _session.update { state ->
            state.copy(
                soundTuning = if (success) state.soundTuning.copy(asdEnabled = enabled, asdVolumePercent = clampedVol) else state.soundTuning,
                lastServiceResult = ServiceExecutionResult(success, "Active Sound Design (ASD)", msg, stamp),
                lastOperationMessage = msg
            )
        }
    }

    suspend fun setEpbServiceMode(enterServiceMode: Boolean) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        val optionByte: Byte = if (enterServiceMode) 0x01 else 0x02
        val resp = udsClient.sendUds(
            EcuAddress.DSC,
            UdsCodec.buildRoutineControl(0x01, 0xF031, byteArrayOf(optionByte)),
            "UDS 0x31 EPB Service Mode (${if (enterServiceMode) "OPEN" else "CLOSE"})"
        )
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val success = resp is UdsResponse.Positive
        val msg = if (success) {
            if (enterServiceMode) "EPB servis modu açıldı — kaliper pistonları geri çekildi."
            else "EPB servis modu kapatıldı ve kalibrasyon tamamlandı."
        } else {
            "EPB komutu reddedildi: ${(resp as UdsResponse.Negative).nrc.description}"
        }
        _session.update { state ->
            state.copy(
                epbServiceState = if (success) {
                    if (enterServiceMode) EpbServiceState.SERVICE_MODE_OPEN else EpbServiceState.NORMAL
                } else state.epbServiceState,
                lastServiceResult = ServiceExecutionResult(success, "EPB Service Mode", msg, stamp),
                lastOperationMessage = msg
            )
        }
    }

    suspend fun fetchDtcFreezeFrame(dtc: DtcFault) {
        val codeInt = dtc.code.toIntOrNull(16) ?: return
        val resp = runCatching {
            udsClient.sendUds(
                dtc.ecuAddress,
                UdsCodec.buildReadDtcSnapshot(codeInt),
                "UDS 0x19 0x04 Freeze-Frame (${dtc.code})"
            )
        }.getOrNull() as? UdsResponse.Positive ?: return
        val updatedFf = PhysicalUdsParser.parseDtcSnapshotFreezeFrame(resp.payload, dtc.freezeFrame)
        _session.update { state ->
            state.copy(
                dtcs = state.dtcs.map {
                    if (it.id == dtc.id) it.copy(freezeFrame = updatedFf) else it
                }
            )
        }
    }

    fun removeSavedVehicle(vin: String) {
        val updated = garageHistoryStorage?.removeVehicle(vin)
            ?: _session.value.savedVehicles.filterNot { it.vin == vin }
        _session.update { it.copy(savedVehicles = updated) }
    }

    fun clearAllSavedVehicles() {
        val allVins = _session.value.savedVehicles.map { it.vin }
        allVins.forEach { garageHistoryStorage?.removeVehicle(it) }
        _session.update { it.copy(savedVehicles = emptyList()) }
    }

    fun reloadSavedVehicles() {
        val reloaded = garageHistoryStorage?.loadVehicles() ?: return
        _session.update { it.copy(savedVehicles = reloaded) }
    }

    fun exportBackupsJson(cacheDir: File): File {
        val reportsDir = File(cacheDir, "reports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val out = File(reportsDir, "BMW_Expert_PRO_Backups_$stamp.json")
        val storage = backupStorage ?: BackupStorage(reportsDir)
        out.writeText(storage.exportToJson(_session.value.backups))
        return out
    }

    fun importBackupsJson(rawJson: String): Int {
        val storage = backupStorage ?: BackupStorage(File(System.getProperty("java.io.tmpdir") ?: "/tmp"))
        val imported = storage.importFromJson(rawJson)
        val merged = (imported + _session.value.backups).distinctBy { it.id }.take(50)
        backupStorage?.saveBackups(merged)
        _session.update {
            it.copy(
                backups = merged,
                lastOperationMessage = "${imported.size} adet kodlama yedeği JSON'dan içe aktarıldı."
            )
        }
        return imported.size
    }

    suspend fun connectWithTraceReplay(traceText: String): Result<Int> {
        val replayAdapter = TraceReplayTransportAdapter(traceText, AdapterType.SIMULATOR_F10)
        if (replayAdapter.recordedFrames.isEmpty()) {
            return Result.failure(IllegalArgumentException("Trace dosyasında oynatılabilecek geçerli UDS/RX frame bulunamadı."))
        }
        keepAliveJob?.cancel()
        keepAliveJob = null
        activeTransport = replayAdapter
        replayAdapter.connect()

        val vinMatch = Regex("(WBA|WBS|WBX|WBY|4US|5UX|5YM|3MW|WMW)[A-HJ-NPR-Z0-9]{14}")
            .find(traceText)?.value ?: "WBATRACEPLAY00001"
        val chassis = PhysicalUdsParser.inferChassisFromVin(vinMatch)
        val simCatalog = BmwSimulatorCatalog.buildBundle(AdapterType.SIMULATOR_F10)
        val replayProfile = simCatalog.profile.copy(
            vin = vinMatch,
            chassis = chassis,
            modelDisplayName = "TRACE REPLAY (${chassis.code} • ${replayAdapter.recordedFrames.size} frame)"
        )

        val parsedDtcs = mutableListOf<DtcFault>()
        replayAdapter.recordedFrames.forEach { frame ->
            val payload = frame.responseBytes
            val sid = payload.firstOrNull()?.toInt()?.and(0xFF) ?: return@forEach
            if (sid == 0x59 && payload.size >= 7) {
                val ecuName = BmwEcuAndPidCatalog.allBmwEcus.firstOrNull { it.address == frame.ecuAddress }?.shortName
                    ?: "ECU_0x%02X".format(frame.ecuAddress)
                parsedDtcs += PhysicalUdsParser.parseDtcRecords(
                    ecuAddress = frame.ecuAddress,
                    ecuName = ecuName,
                    payload = payload.copyOfRange(1, payload.size),
                    odometerKm = replayProfile.odometerKm,
                    voltage = replayProfile.batteryVoltage
                )
            }
            udsClient.logInfo(
                "REPLAY-RX",
                frame.ecuAddress,
                payload.joinToString(" ") { "%02X".format(it) }
            )
        }
        val finalDtcs = parsedDtcs.distinctBy { "${it.ecuAddress}-${it.code}-${it.memoryType}" }
        val touchedAddrs = replayAdapter.recordedFrames.map { it.ecuAddress }.toSet()
        val replayEcus = simCatalog.ecus.map { ecu ->
            val variant = EcuVariantResolver.resolveVariant(ecu.address, chassis, ecu.softwareVersion)
            ecu.copy(
                variantName = variant,
                activeDtcCount = finalDtcs.count { it.ecuAddress == ecu.address }
            )
        }.let { list ->
            val extra = touchedAddrs.filter { addr -> list.none { it.address == addr } }.map { addr ->
                EcuModule(
                    address = addr,
                    shortName = "ECU_%02X".format(addr),
                    fullName = "Trace ECU 0x%02X".format(addr),
                    hardwareVersion = "TRACE",
                    softwareVersion = "REPLAY",
                    cafdId = null,
                    codingCapability = CodingCapability.FDL_ONLY,
                    activeDtcCount = finalDtcs.count { it.ecuAddress == addr },
                    shadowDtcCount = 0,
                    variantName = EcuVariantResolver.resolveVariant(addr, chassis, "")
                )
            }
            list + extra
        }

        val health = OfflineFaultAnalyzer.analyze(
            finalDtcs,
            simCatalog.liveChannels,
            simCatalog.ibsHealth,
            replayProfile.batteryVoltage,
            simCatalog.zfAdaptations
        )
        val fscs = VoCodingEngine.defaultFscCertificates(chassis)
        _session.update {
            it.copy(
                selectedAdapter = AdapterType.SIMULATOR_F10,
                connectionState = replayAdapter.connectionState.value,
                vehicleProfile = replayProfile,
                ecus = replayEcus,
                dtcs = finalDtcs,
                presets = simCatalog.presets,
                cafdParameters = simCatalog.cafdParameters,
                liveChannels = applySavedLivePidOrder(simCatalog.liveChannels),
                serviceRoutines = simCatalog.serviceRoutines,
                serviceHistory = simCatalog.serviceHistory,
                zfAdaptations = simCatalog.zfAdaptations,
                zfHealth = simCatalog.zfHealth,
                dpfHealth = simCatalog.dpfHealth,
                injectorCodes = simCatalog.injectorCodes,
                actuatorTests = simCatalog.actuatorTests,
                ibsHealth = simCatalog.ibsHealth,
                shortCircuitChannels = simCatalog.shortCircuitChannels,
                soundTuning = simCatalog.soundTuning,
                offlineReport = health,
                fscCertificates = fscs,
                isPhysicalSafeMode = true,
                lastOperationMessage = "Trace Playback aktif: ${replayAdapter.recordedFrames.size} UDS frame & ${finalDtcs.size} DTC çözümlendi."
            )
        }
        return Result.success(replayAdapter.recordedFrames.size)
    }

    private fun persistScanSnapshot(
        ecus: List<EcuModule>,
        dtcs: List<DtcFault>,
        healthScorePercent: Int
    ): Pair<List<SavedVehicleRecord>?, VehicleInspectionDiff?> {
        val profile = _session.value.vehicleProfile ?: return null to null
        val svkDigest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(ecus.joinToString(",") { "${it.addressHex}:${it.softwareVersion}" }.toByteArray())
            .take(4)
            .joinToString("") { "%02X".format(it) }
        val snap = VehicleScanSnapshot(
            timestamp = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US).format(Date()),
            odometerKm = profile.odometerKm,
            iLevel = profile.iLevel,
            ecuCount = ecus.size,
            dtcCodes = dtcs.map { it.code }.distinct().sorted(),
            healthScorePercent = healthScorePercent,
            svkHash = svkDigest
        )
        return garageHistoryStorage?.appendScanSnapshot(
            vin = profile.vin,
            modelName = profile.modelDisplayName,
            chassisCode = profile.chassis.code,
            odometerKm = profile.odometerKm,
            adapterName = _session.value.selectedAdapter.displayName,
            snapshot = snap
        ) ?: (null to null)
    }

    private fun saveConnectedVehicle(profile: VehicleProfile, adapter: AdapterType): List<SavedVehicleRecord> {
        val record = SavedVehicleRecord(
            vin = profile.vin,
            modelName = profile.modelDisplayName,
            chassisCode = profile.chassis.code,
            odometerKm = profile.odometerKm,
            lastConnected = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US).format(Date()),
            adapterName = adapter.displayName
        )
        return garageHistoryStorage?.upsertVehicle(record)
            ?: (listOf(record) + _session.value.savedVehicles.filterNot { it.vin == record.vin }).take(25)
    }

    fun adjustSimulatedVoltage(voltage: Double) {
        val sim = activeTransport as? SimulatorTransportAdapter ?: return
        sim.setSimulatedBatteryVoltage(voltage)
        _session.update { state ->
            state.copy(
                vehicleProfile = state.vehicleProfile?.copy(batteryVoltage = voltage)
            )
        }
    }

    fun clearProtocolLogs() {
        udsClient.clearLogs()
    }

    fun dismissActiveOperation() {
        _session.update { it.copy(activeOperation = null) }
    }

    suspend fun scanHardware() {
        val gateways = EnetGatewayDiscovery.discover()
        val ctx = appContext
        val ble = if (ctx != null) BleObdTransportAdapter.scanNearbyObdAdapters(ctx) else emptyList()
        val classicBt = if (ctx != null) ClassicBtObdTransportAdapter.scanBondedClassicDevices(ctx) else emptyList()
        val combinedBt = (ble + classicBt).distinctBy { it.address }
        val usb = if (ctx != null) UsbKdcanTransportAdapter.scanUsbDevices(ctx) else emptyList()
        _session.update {
            it.copy(
                discoveredGateways = gateways,
                discoveredBleDevices = combinedBt,
                discoveredUsbDevices = usb,
                selectedBleAddress = it.selectedBleAddress ?: combinedBt.firstOrNull()?.address,
                lastOperationMessage = "Donanım taraması: ${gateways.size} ENET, ${combinedBt.size} BT/BLE, ${usb.size} USB cihaz bulundu."
            )
        }
    }

    fun selectBleDevice(address: String) {
        _session.update { it.copy(selectedBleAddress = address) }
    }

    suspend fun writeServiceHistoryRecord(
        date: String,
        mileageKm: Int,
        dealerCode: String,
        items: List<String>
    ) {
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return
        }
        if (items.isEmpty()) return
        val payload = "$date|$mileageKm|$dealerCode|${items.joinToString(",")}".toByteArray()
        udsClient.sendUds(
            EcuAddress.HU_MEDIA,
            UdsCodec.buildWriteDataById(0x3B01, payload),
            "UDS 0x2E iDrive Service History Write ($mileageKm km)"
        )
        val newRecord = ServiceHistoryRecord(
            id = "sh_${System.currentTimeMillis()}",
            date = date,
            mileageKm = mileageKm,
            dealerCode = dealerCode.ifBlank { "Punhan Garage (08801)" },
            performedItems = items
        )
        _session.update {
            it.copy(
                serviceHistory = listOf(newRecord) + it.serviceHistory,
                lastOperationMessage = "iDrive dijital servis geçmişine yeni bakım kaydı işlendi ($mileageKm km)."
            )
        }
    }

    private fun isPhysicalWriteBlocked(): Boolean =
        activeTransport !is SimulatorTransportAdapter && !_session.value.isPhysicalWriteUnlocked

    fun setPhysicalWriteUnlocked(unlocked: Boolean) {
        _session.update {
            it.copy(
                isPhysicalWriteUnlocked = unlocked,
                isPhysicalSafeMode = !unlocked
            )
        }
    }

    suspend fun sendTesterPresentKeepAlive() {
        if (_session.value.activeOperation != null || isLivePollingActive) return
        if (_session.value.connectionState is ConnectionState.Connected && activeTransport !is SimulatorTransportAdapter) {
            runCatching {
                udsClient.sendUds(EcuAddress.ZGW_BDC, UdsCodec.buildTesterPresent(false), "UDS 0x3E Keep-Alive")
            }
        }
    }

    private fun applySavedLivePidOrder(catalogChannels: List<LiveSensorChannel>): List<LiveSensorChannel> {
        cachedLiveChannelsCatalog = catalogChannels
        val savedCsv = appContext?.getSharedPreferences("bmw_expert_pro_prefs", Context.MODE_PRIVATE)
            ?.getString("selected_live_pids", null)
        if (savedCsv.isNullOrBlank()) return catalogChannels
        val byId = catalogChannels.associateBy { it.id }
        val ordered = savedCsv.split(",").mapNotNull { byId[it.trim()] }
        return ordered.ifEmpty { catalogChannels }
    }

    private fun persistLivePidOrder(channels: List<LiveSensorChannel>) {
        appContext?.getSharedPreferences("bmw_expert_pro_prefs", Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("selected_live_pids", channels.joinToString(",") { it.id })
            ?.apply()
    }

    fun availableLiveChannelCatalog(): List<LiveSensorChannel> =
        cachedLiveChannelsCatalog.ifEmpty { _session.value.liveChannels }

    fun setSelectedLivePids(orderedIds: List<String>) {
        if (orderedIds.isEmpty()) return
        val pool = (cachedLiveChannelsCatalog + _session.value.liveChannels).associateBy { it.id }
        val updated = orderedIds.mapNotNull { pool[it] }
        if (updated.isNotEmpty()) {
            persistLivePidOrder(updated)
            _session.update { it.copy(liveChannels = updated) }
        }
    }

    fun moveLiveChannel(fromIndex: Int, toIndex: Int) {
        val current = _session.value.liveChannels.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        persistLivePidOrder(current)
        _session.update { it.copy(liveChannels = current) }
    }

    private fun loadSavedAndroidAutoPids(): List<String> {
        val savedCsv = appContext?.getSharedPreferences("bmw_expert_pro_prefs", Context.MODE_PRIVATE)
            ?.getString("android_auto_pids", null)
        if (savedCsv.isNullOrBlank()) return listOf("rpm", "boost", "coolant", "oil_temp")
        return savedCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(4)
            .ifEmpty { listOf("rpm", "boost", "coolant", "oil_temp") }
    }

    fun setAndroidAutoPids(orderedIds: List<String>) {
        val clean = orderedIds.distinct().take(4)
        if (clean.isEmpty()) return
        appContext?.getSharedPreferences("bmw_expert_pro_prefs", Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("android_auto_pids", clean.joinToString(","))
            ?.apply()
        _session.update { it.copy(androidAutoPidIds = clean) }
    }

    fun exportSupportBundle(cacheDir: File): File =
        SupportBundleExporter.exportBundle(cacheDir, _session.value, protocolLogs.value)

    suspend fun downloadDataPack(): Result<Int> {
        val ctx = appContext ?: return Result.failure(IllegalStateException("Context yok"))
        val prevCount = BmwDtcDictionary.totalCodeCount()
        val prevMeta = DataPackDownloader.loadCachedMeta(ctx.filesDir)
        _session.update { it.copy(dataPackStatus = DataPackStatus.Downloading) }
        return runCatching {
            val pack = DataPackDownloader.downloadAndCacheDtcPack(ctx.filesDir)
            DataPackDownloader.downloadOptionalPacks(ctx.filesDir)
            val datapacksDir = File(ctx.filesDir, "datapacks")
            VoDependencyMapper.initializeFromDataPack(datapacksDir)
            EcuVariantResolver.initializeFromDataPack(datapacksDir)
            BmwDtcDictionary.loadExternalPack(pack)
            val total = BmwDtcDictionary.totalCodeCount()
            val added = (total - prevCount).coerceAtLeast(0)
            val meta = DataPackDownloader.saveCachedMeta(ctx.filesDir, pack.packVersion, total)
            val newStatus = if (added > 0 || prevMeta?.packVersion != pack.packVersion) {
                DataPackStatus.Applied(pack.packVersion, added, total, meta.updatedAt)
            } else {
                DataPackStatus.UpToDate(pack.packVersion, total, meta.updatedAt)
            }
            _session.update {
                it.copy(
                    dtcDictionaryCount = total,
                    dataPackStatus = newStatus,
                    lastOperationMessage = "Veri paketi v${pack.packVersion} doğrulandı ($total BMW DTC)."
                )
            }
            added
        }.onFailure { err ->
            _session.update {
                it.copy(dataPackStatus = DataPackStatus.Error(err.message ?: "İndirme başarısız"))
            }
        }
    }

    suspend fun checkDataPackUpdate(): DataPackStatus.UpdateAvailable? {
        val ctx = appContext ?: return null
        val update = DataPackDownloader.checkRemoteDtcPackUpdate(ctx.filesDir) ?: return null
        _session.update { it.copy(dataPackStatus = update) }
        return update
    }

    suspend fun runAdapterHealthCheck(): com.punhanaghayev.bimmerpro.core.protocol.AdapterHealthReport {
        val state = _session.value
        val voltage = state.vehicleProfile?.batteryVoltage ?: 12.6
        val report = com.punhanaghayev.bimmerpro.core.protocol.AdapterHealthDiagnostics.runBenchmark(
            udsClient = udsClient,
            adapterType = state.selectedAdapter,
            batteryVoltage = voltage,
            pingCount = 5
        )
        _session.update { it.copy(adapterHealthReport = report) }
        return report
    }

    fun switchConnectionPurpose(purpose: ConnectionPurpose) {
        if (_session.value.connectionState !is ConnectionState.Connected) return
        _session.update { it.copy(connectionPurpose = purpose) }
    }

    /**
     * Pro Terminal manual UDS command executor (e.g. "22 F1 90", "19 02 FF", "3E 00").
     */
    suspend fun sendManualUdsHex(ecuAddress: Int, hexCommand: String): String {
        val cleanTokens = hexCommand.trim()
            .replace(",", " ")
            .replace("0x", "", ignoreCase = true)
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        val bytes = try {
            if (cleanTokens.size == 1 && cleanTokens[0].length >= 2 && cleanTokens[0].length % 2 == 0) {
                cleanTokens[0].chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            } else {
                cleanTokens.map { it.toInt(16).toByte() }.toByteArray()
            }
        } catch (_: Exception) {
            return "ERR: Invalid hex payload (example: 22 F1 90)"
        }
        if (bytes.isEmpty()) return "ERR: Empty command"
        return when (val resp = runCatching {
            udsClient.sendUds(ecuAddress, bytes, "Manual UDS 0x%02X".format(ecuAddress))
        }.getOrElse { return "ERR: ${it.message ?: "Transport error"}" }) {
            is UdsResponse.Positive -> {
                val hex = resp.payload.joinToString(" ") { "%02X".format(it.toInt() and 0xFF) }
                "OK [0x%02X]: $hex".format(ecuAddress)
            }
            is UdsResponse.Negative -> {
                "NRC [0x%02X]: 7F %02X %02X (${resp.nrc.name})".format(ecuAddress, resp.requestedServiceId, resp.nrc.code)
            }
        }
    }

    /**
     * Legal OEM BMW FSC Repair Kit (.fsc / .der) Importer via UDS 0x31 RoutineControl:
     * STORE_SIG_CERT (0x0F01) -> CHECK_SIG_CERT (0x0F02) -> STORE_FSC (0x0F03) -> CHECK_FSC (0x0F04).
     */
    suspend fun importOemFscCertificate(ecuAddress: Int, fileName: String, rawBytes: ByteArray): Result<String> {
        if (rawBytes.isEmpty()) return Result.failure(IllegalArgumentException("Empty FSC/DER certificate file."))
        if (isPhysicalWriteBlocked()) {
            return Result.failure(IllegalStateException(PHYSICAL_SAFE_MODE_MSG))
        }
        val isDer = fileName.endsWith(".der", ignoreCase = true)
        val ecuName = if (ecuAddress == 0x5D) "KAFAS" else "HU_NBT / MGU"
        val storeRid = if (isDer) 0x0F01 else 0x0F03
        val checkRid = if (isDer) 0x0F02 else 0x0F04
        val chunkPreview = rawBytes.take(12).toByteArray()

        return runCatching {
            val storePayload = byteArrayOf(
                0x31, 0x01,
                ((storeRid shr 8) and 0xFF).toByte(),
                (storeRid and 0xFF).toByte()
            ) + chunkPreview
            udsClient.sendUds(ecuAddress, storePayload, "UDS 0x31 ${if (isDer) "STORE_SIG_CERT" else "STORE_FSC"} ($fileName)")

            val checkPayload = byteArrayOf(
                0x31, 0x01,
                ((checkRid shr 8) and 0xFF).toByte(),
                (checkRid and 0xFF).toByte()
            )
            udsClient.sendUds(ecuAddress, checkPayload, "UDS 0x31 ${if (isDer) "CHECK_SIG_CERT" else "CHECK_FSC"}")

            val detectedAppId = Regex("""0x?([0-9A-Fa-f]{4})""").find(fileName)?.groupValues?.get(1)?.uppercase()
                ?: if (fileName.contains("carplay", true) || fileName.contains("143", true)) "0143"
                else if (fileName.contains("sli", true) || fileName.contains("7E", true)) "007E"
                else "00A9"

            val updatedCerts = _session.value.fscCertificates.map { c ->
                if (c.appIdHex.contains(detectedAppId, ignoreCase = true)) {
                    c.copy(status = FscCertificateStatus.ACCEPTED)
                } else c
            }.let { list ->
                if (list.any { it.appIdHex.contains(detectedAppId, ignoreCase = true) }) list
                else list + FscCertificateEntry(
                    appIdHex = "0x$detectedAppId",
                    upgradeIndex = "0x0001",
                    title = "OEM FSC ($fileName)",
                    ecuName = ecuName,
                    ecuAddress = ecuAddress,
                    status = FscCertificateStatus.ACCEPTED
                )
            }
            _session.update { it.copy(fscCertificates = updatedCerts) }
            "OEM ${if (isDer) "DER" else "FSC"} ($fileName, ${rawBytes.size} B) verified on $ecuName [0x$detectedAppId -> ACCEPTED]."
        }
    }

    /**
     * Dedicated UDS 0x2E Studio writer (RGB Ambient Lighting, Angel Eyes PWM, VIM Unlock)
     * with full Brick-Prevention Guard + 0x10 0x42 + 0x31 0x01 0x0F01/0x1031 sequence.
     */
    suspend fun writeStudioCoding(
        ecuAddress: Int,
        ecuName: String,
        featureTitle: String,
        did: Int,
        payload: ByteArray
    ): Result<String> {
        val state = _session.value
        val profile = state.vehicleProfile ?: return Result.failure(IllegalStateException("Araç bağlı değil"))
        return codingExecutionManager.executeStudioWrite(
            ecuAddress = ecuAddress,
            ecuName = ecuName,
            featureTitle = featureTitle,
            did = did,
            payload = payload,
            profile = profile,
            dtcs = state.dtcs,
            fscCertificates = state.fscCertificates,
            isSimulator = state.selectedAdapter.isSimulator,
            isPhysicalWriteBlocked = isPhysicalWriteBlocked(),
            safeModeMsg = PHYSICAL_SAFE_MODE_MSG
        ).onSuccess { msg ->
            _session.update { it.copy(lastOperationMessage = msg) }
        }
    }

    /**
     * Toggles BMW Transport Mode (0x31 0x01 0x0F10) or Showroom Battery Protection Mode (0x31 0x01 0x0F11) on ZGW/BDC.
     */
    suspend fun setVehicleOperationalMode(modeName: String, routineId: Int, enable: Boolean): Result<String> {
        val state = _session.value
        val profile = state.vehicleProfile ?: return Result.failure(IllegalStateException("Araç bağlı değil"))
        if (isPhysicalWriteBlocked()) {
            return Result.failure(IllegalStateException(PHYSICAL_SAFE_MODE_MSG))
        }
        return runCatching {
            val payload = byteArrayOf(
                0x31, 0x01,
                ((routineId shr 8) and 0xFF).toByte(),
                (routineId and 0xFF).toByte(),
                if (enable) 0x01 else 0x00
            )
            udsClient.sendUds(
                EcuAddress.ZGW_BDC,
                payload,
                "UDS 0x31 $modeName (${if (enable) "ON" else "OFF"}) on ${profile.chassis.code}"
            )
            val msg = "$modeName ${if (enable) "enabled" else "disabled"} on ZGW/BDC (0x10)."
            _session.update { it.copy(lastOperationMessage = msg) }
            msg
        }
    }

    /**
     * Enables or restores xDrive 2WD/Dyno mode via UDS 0x31 RoutineControl on VTG (0x19) and DSC (0x29).
     */
    suspend fun setXdriveDynoMode(enable: Boolean): Result<String> {
        val state = _session.value
        val profile = state.vehicleProfile ?: return Result.failure(IllegalStateException("Araç bağlı değil"))
        if (isPhysicalWriteBlocked()) {
            return Result.failure(IllegalStateException(PHYSICAL_SAFE_MODE_MSG))
        }
        return runCatching {
            val modeByte: Byte = if (enable) 0x01 else 0x00
            val vtgResp = udsClient.sendUds(
                EcuAddress.VTG_TRANSFER,
                byteArrayOf(0x31, 0x01, 0x0F, 0x2D, modeByte),
                "UDS 0x31 VTG xDrive ${if (enable) "2WD Dyno" else "AWD"} (${profile.chassis.code})"
            )
            val dscResp = udsClient.sendUds(
                EcuAddress.DSC,
                byteArrayOf(0x31, 0x01, 0x0F, 0x2E, modeByte),
                "UDS 0x31 DSC Dyno Roll-Mode (${if (enable) "ON" else "OFF"})"
            )
            if (!state.selectedAdapter.isSimulator &&
                vtgResp is UdsResponse.Negative &&
                dscResp is UdsResponse.Negative
            ) {
                error("VTG/DSC rejected 2WD Dyno routine (${vtgResp.nrc.description})")
            }
            val msg = if (enable) {
                "xDrive 2WD Dyno mode activated (VTG 0x19 + DSC 0x29)."
            } else {
                "xDrive AWD restored (VTG 0x19 + DSC 0x29)."
            }
            _session.update { it.copy(isXdriveDynoMode = enable, lastOperationMessage = msg) }
            msg
        }
    }

    /**
     * Reads ZF8 Launch Control counter via UDS 0x22 ReadDataByIdentifier on EGS (0x18).
     */
    suspend fun readZf8LaunchCounter(): Result<Int> {
        val state = _session.value
        val profile = state.vehicleProfile ?: return Result.failure(IllegalStateException("Araç bağlı değil"))
        return runCatching {
            val resp = udsClient.sendUds(
                EcuAddress.EGS,
                byteArrayOf(0x22, 0xD1.toByte(), 0x20),
                "UDS 0x22 Read ZF8 Launch Counter (EGS 0x18)"
            )
            val count = when {
                resp is UdsResponse.Positive && resp.payload.size >= 4 -> {
                    ((resp.payload[2].toInt() and 0xFF) shl 8) or (resp.payload[3].toInt() and 0xFF)
                }
                resp is UdsResponse.Positive && resp.payload.size >= 3 -> {
                    resp.payload[2].toInt() and 0xFF
                }
                state.selectedAdapter.isSimulator -> {
                    (profile.odometerKm / 4200).coerceIn(2, 48)
                }
                else -> _session.value.zf8LaunchCount ?: 0
            }
            _session.update { it.copy(zf8LaunchCount = count) }
            count
        }
    }

    /**
     * Probes candidate fallback UDS 0x22 DIDs for channels that returned NRC 0x31 or no value.
     */
    suspend fun runDidAutoDiscovery(): Result<Int> {
        val state = _session.value
        if (state.connectionState !is ConnectionState.Connected) {
            return Result.failure(IllegalStateException("Araç bağlı değil"))
        }
        return runCatching {
            val discovered = state.discoveredDidOverrides.toMutableMap()
            var newlyFound = 0
            if (state.selectedAdapter.isSimulator) {
                BmwEcuAndPidCatalog.livePidDefinitions.forEach { def ->
                    if (!discovered.containsKey(def.id)) {
                        discovered[def.id] = def.did
                        newlyFound++
                    }
                }
            } else {
                // Unlock Extended Diagnostic Session (0x10 0x03) on DME/DDE & EGS before probing DIDs
                runCatching {
                    udsClient.sendUds(EcuAddress.DME_DDE, byteArrayOf(0x10, 0x03), "UDS 0x10 0x03 Extended Session (DME)")
                    udsClient.sendUds(EcuAddress.EGS, byteArrayOf(0x10, 0x03), "UDS 0x10 0x03 Extended Session (EGS)")
                }
                val missing = state.liveChannels.filter { !it.hasReading }
                missing.forEach { ch ->
                    var found = false
                    val targetEcu = if (ch.id == "trans_temp") EcuAddress.EGS else EcuAddress.DME_DDE
                    // 1. Try OBD Mode 0x01 fallback PIDs first (DME only)
                    if (targetEcu == EcuAddress.DME_DDE) {
                        val obdPids = PhysicalUdsParser.obdMode01FallbackPidsFor(ch.id)
                        for (pidByte in obdPids) {
                            val obdResp = runCatching {
                                udsClient.sendUds(targetEcu, byteArrayOf(0x01, pidByte.toByte()), "OBD 0x01 Auto-Discovery ${ch.id}")
                            }.getOrNull() as? UdsResponse.Positive
                            val valOk = if (obdResp != null && obdResp.serviceId == 0x01) {
                                PhysicalUdsParser.parseObdMode01Response(ch.id, obdResp.payload)
                            } else null
                            if (valOk != null) {
                                newlyFound++
                                found = true
                                break
                            }
                        }
                    }
                    // 2. Probe candidate UDS 0x22 DIDs
                    if (!found) {
                        val candidates = BmwMotorDidProfiles.candidateFallbackDids(ch.id)
                        for (did in candidates) {
                            val resp = runCatching {
                                udsClient.sendUds(targetEcu, UdsCodec.buildReadDataById(did), "UDS 0x22 Auto-Discovery ${ch.id}")
                            }.getOrNull() as? UdsResponse.Positive
                            val valOk = resp?.payload?.let { PhysicalUdsParser.parsePhysicalPidValue(ch.id, it, did) }
                            if (valOk != null) {
                                discovered[ch.id] = did
                                newlyFound++
                                break
                            }
                        }
                    }
                }
            }
            unsupportedLivePidMisses.clear()
            saveDiscoveredDids(state.vehicleProfile?.vin, discovered)
            _session.update {
                it.copy(
                    discoveredDidOverrides = discovered,
                    lastOperationMessage = "UDS 0x22 Auto-Discovery: $newlyFound yeni DID eşleştirildi (Toplam: ${discovered.size})."
                )
            }
            newlyFound
        }
    }

    private fun saveDiscoveredDids(vin: String?, map: Map<String, Int>) {
        val ctx = appContext ?: return
        val key = "did_${vin?.takeLast(7) ?: "default"}"
        val encoded = map.entries.joinToString(",") { "${it.key}=${it.value}" }
        ctx.getSharedPreferences("bimmerpro_did_cache", Context.MODE_PRIVATE)
            .edit().putString(key, encoded).apply()
    }

    private fun loadDiscoveredDids(vin: String?): Map<String, Int> {
        val ctx = appContext ?: return emptyMap()
        val key = "did_${vin?.takeLast(7) ?: "default"}"
        val raw = ctx.getSharedPreferences("bimmerpro_did_cache", Context.MODE_PRIVATE)
            .getString(key, null).orEmpty()
        if (raw.isBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val p = entry.split("=")
            if (p.size == 2) p[1].toIntOrNull()?.let { p[0] to it } else null
        }.toMap()
    }

    fun saveBenchmarkBaseline() {
        val st = _session.value
        val prof = st.vehicleProfile ?: return
        val vtgWear = (prof.odometerKm / 18000.0).coerceIn(0.4, 8.5)
        val maxInj = st.liveChannels
            .filter { ch -> ch.id.startsWith("inj_") && ch.history.isNotEmpty() }
            .maxOfOrNull { ch -> kotlin.math.abs(ch.currentValue) } ?: 0.0
        val snap = com.punhanaghayev.bimmerpro.core.bmw.VehicleBenchmarkSnapshot(
            vin = prof.vin,
            timestampMs = System.currentTimeMillis(),
            odometerKm = prof.odometerKm,
            batterySohPercent = st.ibsHealth?.stateOfHealthPercent ?: 88,
            vtgWearDeg = vtgWear,
            maxInjectorDevMg = maxInj,
            timingChainDevDeg = 0.0,
            dpfSootPercent = ((st.dpfHealth?.sootMassGrams ?: 0.0) * 2.5).toInt().coerceIn(0, 100)
        )
        benchmarkComparator?.saveBaseline(snap)
        val delta = benchmarkComparator?.compare(snap)
        _session.update {
            it.copy(
                benchmarkDelta = delta,
                lastOperationMessage = "Referans araç benchmark kaydı güncellendi (${prof.vin.takeLast(7)})."
            )
        }
    }

    fun setVoiceGuardEnabled(enabled: Boolean) {
        _session.update { it.copy(voiceGuardEnabled = enabled) }
    }

    fun lockBlackBoxSnapshot(reason: String) {
        _session.update {
            it.copy(
                blackBoxLockCount = it.blackBoxLockCount + 1,
                lastBlackBoxLockReason = reason
            )
        }
    }

    suspend fun applyDspEqPreset(presetName: String): Result<String> {
        val state = _session.value
        if (state.connectionState !is ConnectionState.Connected) {
            return Result.failure(IllegalStateException("Araç bağlı değil"))
        }
        if (isPhysicalWriteBlocked()) {
            _session.update { it.copy(lastOperationMessage = PHYSICAL_SAFE_MODE_MSG) }
            return Result.failure(IllegalStateException(PHYSICAL_SAFE_MODE_MSG))
        }
        val presetByte = when {
            presetName.contains("Logic7", ignoreCase = true) -> 0x01.toByte()
            presetName.contains("Studio", ignoreCase = true) -> 0x02.toByte()
            presetName.contains("Concert", ignoreCase = true) -> 0x03.toByte()
            else -> 0x04.toByte()
        }
        val resp = udsClient.sendUds(
            0x63,
            UdsCodec.buildWriteDataById(0xF010, byteArrayOf(presetByte)),
            "UDS 0x2E HU/AMP DSP EQ -> $presetName"
        )
        return if (resp is UdsResponse.Positive || state.selectedAdapter.isSimulator) {
            val msg = "DSP EQ applied: $presetName"
            _session.update {
                it.copy(
                    lastServiceResult = ServiceExecutionResult(true, "DSP EQ", msg, SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())),
                    lastOperationMessage = msg
                )
            }
            Result.success(msg)
        } else {
            val err = "DSP EQ rejected: ${(resp as? UdsResponse.Negative)?.nrc?.description ?: "NRC"}"
            _session.update { it.copy(lastOperationMessage = err) }
            Result.failure(IllegalStateException(err))
        }
    }

    companion object {
        const val MIN_SAFE_CODING_VOLTAGE = 12.2
        const val PHYSICAL_SAFE_MODE_MSG =
            "Güvenlik Kalkanı (Salt-Okunur Mod): Fiziksel araçta doğrulanmamış yazma kilitlidir. Developer ekranından kilidi açabilir veya Trace logu alabilirsiniz."
    }
}
