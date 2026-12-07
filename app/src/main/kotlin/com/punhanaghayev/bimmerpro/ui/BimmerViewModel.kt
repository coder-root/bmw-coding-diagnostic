package com.punhanaghayev.bimmerpro.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.punhanaghayev.bimmerpro.BuildConfig
import com.punhanaghayev.bimmerpro.core.bmw.ActuatorTestItem
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.ExhaustFlapMode
import com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutine
import com.punhanaghayev.bimmerpro.core.bmw.ShortCircuitChannel
import com.punhanaghayev.bimmerpro.core.bmw.VoCodingPlan
import com.punhanaghayev.bimmerpro.data.DragMode
import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage
import com.punhanaghayev.bimmerpro.core.i18n.AppLocalization
import com.punhanaghayev.bimmerpro.core.protocol.AdapterType
import com.punhanaghayev.bimmerpro.core.protocol.ConnectionState
import com.punhanaghayev.bimmerpro.core.protocol.ProtocolLogEntry
import com.punhanaghayev.bimmerpro.core.protocol.SessionTraceRecorder
import com.punhanaghayev.bimmerpro.core.protocol.TcpEnetTransportAdapter
import com.punhanaghayev.bimmerpro.core.report.InspectionReportGenerator
import com.punhanaghayev.bimmerpro.core.report.TelemetryCsvExporter
import com.punhanaghayev.bimmerpro.core.service.CodingSessionService
import com.punhanaghayev.bimmerpro.core.update.AppReleaseInfo
import com.punhanaghayev.bimmerpro.core.update.OtaCheckState
import com.punhanaghayev.bimmerpro.core.update.OtaUpdateManager
import com.punhanaghayev.bimmerpro.core.update.SemVerComparator
import com.punhanaghayev.bimmerpro.data.BimmerRepository
import com.punhanaghayev.bimmerpro.data.BimmerRepositoryProvider
import com.punhanaghayev.bimmerpro.data.BimmerSessionState
import com.punhanaghayev.bimmerpro.data.ConnectionPurpose
import com.punhanaghayev.bimmerpro.ui.theme.AppThemeStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class BimmerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: BimmerRepository = BimmerRepositoryProvider.get(application.applicationContext)

    val session: StateFlow<BimmerSessionState> = repository.session
    val protocolLogs: StateFlow<List<ProtocolLogEntry>> = repository.protocolLogs

    private val _isLiveStreamRunning = MutableStateFlow(false)
    val isLiveStreamRunning: StateFlow<Boolean> = _isLiveStreamRunning.asStateFlow()

    private val _otaState = MutableStateFlow<OtaCheckState>(OtaCheckState.Idle)
    val otaState: StateFlow<OtaCheckState> = _otaState.asStateFlow()

    private val _appLanguage = MutableStateFlow(AppLocalization.loadSavedLanguage(application))
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _themeStyle = MutableStateFlow(AppThemeStyle.loadSaved(application))
    val themeStyle: StateFlow<AppThemeStyle> = _themeStyle.asStateFlow()

    private val prefs = application.getSharedPreferences("bimmerpro_prefs", Context.MODE_PRIVATE)
    private val workshopStorage = com.punhanaghayev.bimmerpro.data.WorkshopProfileStorage(application)

    private val _workshopProfile = MutableStateFlow(workshopStorage.load())
    val workshopProfile: StateFlow<com.punhanaghayev.bimmerpro.data.WorkshopProfile> = _workshopProfile.asStateFlow()

    private val _isDisclaimerAccepted = MutableStateFlow(prefs.getBoolean("disclaimer_accepted_v1", false))
    val isDisclaimerAccepted: StateFlow<Boolean> = _isDisclaimerAccepted.asStateFlow()

    private val _isLanguageConfirmed = MutableStateFlow(AppLocalization.hasConfirmedLanguage(application))
    val isLanguageConfirmed: StateFlow<Boolean> = _isLanguageConfirmed.asStateFlow()

    private val _otaPromptDismissed = MutableStateFlow(false)
    val otaPromptDismissed: StateFlow<Boolean> = _otaPromptDismissed.asStateFlow()

    private val _isLiveRefreshing = MutableStateFlow(false)
    val isLiveRefreshing: StateFlow<Boolean> = _isLiveRefreshing.asStateFlow()

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()

    private var telemetryJob: Job? = null
    private var perfJob: Job? = null
    private var keepAliveJob: Job? = null

    fun confirmInitialLanguage(language: AppLanguage) {
        AppLocalization.saveLanguage(getApplication(), language, markConfirmed = true)
        _appLanguage.value = language
        _isLanguageConfirmed.value = true
    }

    fun saveWorkshopProfile(profile: com.punhanaghayev.bimmerpro.data.WorkshopProfile) {
        workshopStorage.save(profile)
        _workshopProfile.value = profile
        viewModelScope.launch {
            _uiEvents.emit(UiEvent.Snackbar("Workshop profile saved for PDF reports."))
        }
    }

    fun dismissOtaPrompt() {
        _otaPromptDismissed.value = true
    }

    fun acceptDisclaimer() {
        prefs.edit().putBoolean("disclaimer_accepted_v1", true).apply()
        _isDisclaimerAccepted.value = true
    }

    fun connect(
        adapterType: AdapterType,
        customHost: String = "",
        customPort: Int? = null,
        purpose: ConnectionPurpose = ConnectionPurpose.DIAGNOSTICS
    ) {
        keepAliveJob?.cancel()
        keepAliveJob = null
        viewModelScope.launch {
            repository.connect(adapterType, customHost, customPort, purpose = purpose)
            if (!adapterType.isSimulator && session.value.connectionState is ConnectionState.Connected) {
                keepAliveJob = viewModelScope.launch {
                    while (isActive && session.value.connectionState is ConnectionState.Connected) {
                        delay(2500)
                        repository.sendTesterPresentKeepAlive()
                    }
                }
            }
        }
    }

    fun disconnect() {
        stopLiveTelemetry()
        keepAliveJob?.cancel()
        keepAliveJob = null
        viewModelScope.launch {
            repository.disconnect()
        }
    }

    fun switchConnectionPurpose(purpose: ConnectionPurpose) {
        if (purpose == ConnectionPurpose.CODING) {
            stopLiveTelemetry()
        }
        repository.switchConnectionPurpose(purpose)
    }

    fun sendManualUdsCommand(ecuAddress: Int, hexPayload: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.sendManualUdsHex(ecuAddress, hexPayload)
            onResult(result)
        }
    }

    fun importOemFscCertificate(ecuAddress: Int, fileName: String, bytes: ByteArray) {
        viewModelScope.launch {
            val res = repository.importOemFscCertificate(ecuAddress, fileName, bytes)
            _uiEvents.emit(
                UiEvent.Snackbar(
                    res.getOrElse { "FSC Import Error: ${it.message ?: "Failed"}" }
                )
            )
        }
    }

    fun runFullScan(selectedAddresses: Set<Int>? = null) {
        viewModelScope.launch {
            repository.runFullVehicleScan(selectedAddresses)
        }
    }

    fun clearAllDtcs() {
        clearDtcsByScope(memoryType = null, selectedEcuAddresses = null)
    }

    fun clearDtcsByScope(
        memoryType: com.punhanaghayev.bimmerpro.core.bmw.DtcMemoryType? = null,
        selectedEcuAddresses: Set<Int>? = null
    ) {
        viewModelScope.launch {
            repository.clearDtcsWithProgress(memoryType, selectedEcuAddresses)
            val msg = when (appLanguage.value) {
                AppLanguage.EN -> "Fault memory cleared."
                AppLanguage.DE -> "Fehlerspeicher gelöscht."
                AppLanguage.AZ -> "Xəta yaddaşı təmizləndi."
                AppLanguage.RU -> "Память ошибок очищена."
                AppLanguage.TR -> "Seçili hata hafızası temizlendi."
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun runQuickHealthCheck() {
        viewModelScope.launch {
            val coreEcus = setOf(
                com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.DME_DDE,
                com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.EGS,
                com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.FEM_CAS,
                com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.DSC
            )
            repository.runFullVehicleScan(coreEcus)
        }
    }

    fun clearEcuDtcs(ecuAddress: Int, ecuName: String) {
        viewModelScope.launch {
            repository.clearEcuDtcs(ecuAddress, ecuName)
            val msg = when (appLanguage.value) {
                AppLanguage.EN -> "$ecuName fault memory cleared."
                AppLanguage.DE -> "$ecuName Fehlerspeicher gelöscht."
                AppLanguage.AZ -> "$ecuName xəta yaddaşı təmizləndi."
                AppLanguage.RU -> "Память ошибок $ecuName очищена."
                AppLanguage.TR -> "$ecuName hata kodları temizlendi."
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun dismissDtcClearSummary() {
        repository.dismissDtcClearSummary()
    }

    fun readCbsServiceData() {
        viewModelScope.launch {
            repository.readCbsServiceData()
            val msg = when (appLanguage.value) {
                AppLanguage.EN -> "CBS service intervals read from KOMBI."
                AppLanguage.DE -> "CBS-Serviceintervalle aus KOMBI gelesen."
                AppLanguage.AZ -> "CBS servis intervalları KOMBI-dən oxundu."
                AppLanguage.RU -> "Сервисные интервалы CBS считаны из KOMBI."
                AppLanguage.TR -> "CBS bakım aralıkları KOMBI üzerinden okundu."
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun resetCbsServiceItem(itemId: String) {
        viewModelScope.launch {
            repository.resetCbsServiceItem(itemId)
            val msg = when (appLanguage.value) {
                AppLanguage.EN -> "CBS service interval reset completed."
                AppLanguage.DE -> "CBS-Serviceintervall zurückgesetzt."
                AppLanguage.AZ -> "CBS servis intervalı sıfırlandı."
                AppLanguage.RU -> "Сервисный интервал CBS сброшен."
                AppLanguage.TR -> "CBS bakım sayacı sıfırlandı."
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun applyPresetCoding(presetId: String, newIndex: Int) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            CodingSessionService.start(ctx, "ECU FDL Kodlama Yazılıyor...")
            try {
                val res = repository.applyPresetCoding(presetId, newIndex)
                res.onSuccess {
                    _uiEvents.emit(UiEvent.Snackbar("Kodlama tamamlandı ve yedek oluşturuldu."))
                }.onFailure { err ->
                    _uiEvents.emit(UiEvent.Snackbar(err.message ?: "Kodlama başarısız"))
                }
            } finally {
                CodingSessionService.stop(ctx)
            }
        }
    }

    fun applyBatchCoding(presets: Map<String, Int>, cafds: Map<String, String>) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val total = presets.size + cafds.size
            if (total == 0) return@launch
            CodingSessionService.start(ctx, "Araca $total adet kodlama yazılıyor...")
            var successCount = 0
            try {
                for ((presetId, newIndex) in presets) {
                    val res = repository.applyPresetCoding(presetId, newIndex)
                    if (res.isSuccess) successCount++
                }
                for ((paramId, optLabel) in cafds) {
                    val res = repository.applyCafdParameter(paramId, optLabel)
                    if (res.isSuccess) successCount++
                }
                _uiEvents.emit(UiEvent.Snackbar("$successCount / $total kodlama başarıyla uygulandı."))
            } catch (e: Exception) {
                _uiEvents.emit(UiEvent.Snackbar("Kodlama sırasında hata: ${e.message}"))
            } finally {
                CodingSessionService.stop(ctx)
            }
        }
    }

    fun applyCafdParameter(paramId: String, optionLabel: String) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            CodingSessionService.start(ctx, "Expert CAFD Parametresi Yazılıyor...")
            try {
                val res = repository.applyCafdParameter(paramId, optionLabel)
                res.onSuccess {
                    _uiEvents.emit(UiEvent.Snackbar("Expert FDL parametresi yazıldı."))
                }.onFailure { err ->
                    _uiEvents.emit(UiEvent.Snackbar(err.message ?: "FDL yazma hatası"))
                }
            } finally {
                CodingSessionService.stop(ctx)
            }
        }
    }

    fun restoreBackup(backupId: String) {
        viewModelScope.launch {
            repository.restoreBackup(backupId)
            _uiEvents.emit(UiEvent.Snackbar("Önceki ECU kodlama yedeği geri yüklendi."))
        }
    }

    fun addVehicleOrderOption(code: String, description: String) {
        viewModelScope.launch {
            repository.addVehicleOrderOption(code, description)
            _uiEvents.emit(UiEvent.Snackbar("FA/VO opsiyonu eklendi: ${code.uppercase()}"))
        }
    }

    fun createFullNcdSnapshot() {
        viewModelScope.launch {
            repository.createFullNcdSnapshot()
            _uiEvents.emit(UiEvent.Snackbar("Tam ECU NCD Snapshot kaydedildi."))
        }
    }

    fun readAndExportCafdNcd(context: Context, ecuAddress: Int, ecuName: String) {
        viewModelScope.launch {
            runCatching {
                val bytes = repository.readLiveCafdDump(ecuAddress, ecuName)
                val vin = repository.session.value.vehicleProfile?.vin ?: "BMW"
                val ncdDir = java.io.File(context.cacheDir, "ncd").apply { mkdirs() }
                val safeEcu = ecuName.replace(Regex("[^A-Za-z0-9_-]"), "_")
                val outFile = java.io.File(ncdDir, "${vin}_${safeEcu}_CAFD.ncd")
                outFile.writeBytes(bytes)
                _uiEvents.emit(UiEvent.Snackbar("CAFD .NCD dump saved: ${outFile.name} (${bytes.size} B)"))
                _uiEvents.emit(UiEvent.ShareFile(outFile, "application/octet-stream", "Export CAFD .NCD"))
            }.onFailure { err ->
                _uiEvents.emit(UiEvent.Snackbar("CAFD Read Error: ${err.message ?: "Unknown"}"))
            }
        }
    }

    fun executeServiceRoutine(routine: ServiceRoutine, optionByte: Byte = 0x01) {
        viewModelScope.launch {
            repository.executeServiceRoutine(routine, optionByte)
            val lang = appLanguage.value
            val strings = AppLocalization.stringsFor(lang)
            val svcRes = repository.session.value.lastServiceResult
            val rTitle = routine.localizedTitle(strings)
            val msg = when {
                svcRes != null && svcRes.success -> when (lang) {
                    AppLanguage.EN -> "$rTitle: Executed successfully on ${routine.targetEcu}."
                    AppLanguage.DE -> "$rTitle: Erfolgreich auf ${routine.targetEcu} ausgeführt."
                    AppLanguage.AZ -> "$rTitle: ${routine.targetEcu} üzərində uğurla icra edildi."
                    AppLanguage.RU -> "$rTitle: Успешно выполнено на ${routine.targetEcu}."
                    AppLanguage.TR -> "$rTitle: ${routine.targetEcu} üzerinde başarıyla çalıştırıldı."
                }
                svcRes != null -> "$rTitle: ${com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(svcRes.message, lang)}"
                else -> repository.session.value.lastOperationMessage ?: "$rTitle (${routine.targetEcu})"
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun writeServiceHistory(date: String, mileageKm: Int, dealerCode: String, items: List<String>) {
        viewModelScope.launch {
            repository.writeServiceHistoryRecord(date, mileageKm, dealerCode, items)
            _uiEvents.emit(UiEvent.Snackbar("iDrive servis geçmişi kaydı yazıldı."))
        }
    }

    fun writeInjectorCode(cylinder: Int, imaCode: String) {
        viewModelScope.launch {
            repository.writeInjectorCode(cylinder, imaCode)
            _uiEvents.emit(UiEvent.Snackbar("Silindir $cylinder IMA kodu yazıldı."))
        }
    }

    fun resetZfAdaptations() {
        viewModelScope.launch {
            repository.resetZfAdaptations()
            _uiEvents.emit(UiEvent.Snackbar("ZF8 EGS adaptasyonları sıfırlandı."))
        }
    }

    fun runActuatorTest(test: ActuatorTestItem) {
        viewModelScope.launch {
            repository.runActuatorTest(test)
            val msg = repository.session.value.lastOperationMessage ?: "${test.targetEcu} aktüatör testi aktif edildi."
            _uiEvents.emit(UiEvent.Snackbar("${test.title} — $msg"))
        }
    }

    fun resetShortCircuitChannel(channel: ShortCircuitChannel) {
        viewModelScope.launch {
            repository.resetShortCircuitChannel(channel)
            _uiEvents.emit(UiEvent.Snackbar(repository.session.value.lastOperationMessage ?: channel.channelName))
        }
    }

    fun setExhaustFlapMode(mode: ExhaustFlapMode) {
        viewModelScope.launch {
            repository.setExhaustFlapMode(mode)
            _uiEvents.emit(UiEvent.Snackbar(repository.session.value.lastOperationMessage ?: mode.name))
        }
    }

    fun setAsdState(enabled: Boolean, volumePercent: Int) {
        viewModelScope.launch {
            repository.setAsdState(enabled, volumePercent)
            _uiEvents.emit(UiEvent.Snackbar(repository.session.value.lastOperationMessage ?: "ASD"))
        }
    }

    fun setEpbServiceMode(enterServiceMode: Boolean) {
        viewModelScope.launch {
            repository.setEpbServiceMode(enterServiceMode)
            _uiEvents.emit(UiEvent.Snackbar(repository.session.value.lastOperationMessage ?: "EPB"))
        }
    }

    fun fetchDtcFreezeFrame(dtc: DtcFault) {
        viewModelScope.launch {
            repository.fetchDtcFreezeFrame(dtc)
        }
    }

    fun toggleLiveTelemetry() {
        if (_isLiveStreamRunning.value) {
            stopLiveTelemetry()
        } else {
            startLiveTelemetry()
        }
    }

    fun startLiveTelemetry() {
        if (telemetryJob?.isActive == true) return
        _isLiveStreamRunning.value = true
        telemetryJob = viewModelScope.launch {
            while (isActive) {
                repository.stepLiveTelemetry()
                delay(100)
            }
        }
    }

    fun stopLiveTelemetry() {
        telemetryJob?.cancel()
        telemetryJob = null
        _isLiveStreamRunning.value = false
    }

    fun refreshLiveTelemetryOnce() {
        if (_isLiveRefreshing.value) return
        viewModelScope.launch {
            _isLiveRefreshing.value = true
            runCatching {
                repository.stepLiveTelemetry()
            }
            delay(250)
            _isLiveRefreshing.value = false
        }
    }

    fun adjustSimulatedVoltage(voltage: Double) {
        repository.adjustSimulatedVoltage(voltage)
    }

    fun generateInspectionPdf(context: Context) {
        val state = session.value
        val profile = state.vehicleProfile ?: return
        viewModelScope.launch {
            runCatching {
                val file = withContext(Dispatchers.IO) {
                    InspectionReportGenerator.generatePdf(
                        context = context,
                        profile = profile,
                        ecus = state.ecus,
                        dtcs = state.dtcs,
                        ibsHealth = state.ibsHealth,
                        dpfHealth = state.dpfHealth,
                        zfHealth = state.zfHealth,
                        serviceHistory = state.serviceHistory,
                        hvBatteryHealth = state.hvBatteryHealth,
                        offlineReport = state.offlineReport,
                        comparativeDiff = state.comparativeDiff,
                        fscCertificates = state.fscCertificates,
                        language = appLanguage.value,
                        workshopProfile = workshopProfile.value
                    )
                }
                _uiEvents.emit(UiEvent.Snackbar("✓ Download/BMW Expert PRO/${file.name}"))
                _uiEvents.emit(UiEvent.ShareFile(file, "application/pdf", "BMW Expert PRO PDF Report"))
            }.onFailure { err ->
                _uiEvents.emit(UiEvent.Snackbar("PDF Error: ${err.message ?: "Unknown"}"))
            }
        }
    }

    fun generateInspectionHtml(context: Context) {
        val state = session.value
        val profile = state.vehicleProfile ?: return
        viewModelScope.launch {
            runCatching {
                val file = withContext(Dispatchers.IO) {
                    InspectionReportGenerator.generateHtmlReport(
                        context = context,
                        profile = profile,
                        ecus = state.ecus,
                        dtcs = state.dtcs,
                        ibsHealth = state.ibsHealth,
                        dpfHealth = state.dpfHealth,
                        zfHealth = state.zfHealth,
                        serviceHistory = state.serviceHistory,
                        hvBatteryHealth = state.hvBatteryHealth,
                        offlineReport = state.offlineReport,
                        comparativeDiff = state.comparativeDiff,
                        fscCertificates = state.fscCertificates,
                        language = appLanguage.value,
                        workshopProfile = workshopProfile.value
                    )
                }
                _uiEvents.emit(UiEvent.ShareFile(file, "text/html", "BMW Expert PRO HTML Report"))
            }.onFailure { err ->
                _uiEvents.emit(UiEvent.Snackbar("HTML Error: ${err.message ?: "Unknown"}"))
            }
        }
    }

    fun runAdapterHealthCheck() {
        viewModelScope.launch {
            runCatching {
                val report = repository.runAdapterHealthCheck()
                _uiEvents.emit(
                    UiEvent.Snackbar(
                        "Ping: ${report.avgLatencyMs}ms (${report.minLatencyMs}-${report.maxLatencyMs}ms) • Loss: ${report.packetLossPercent}%"
                    )
                )
            }.onFailure { err ->
                _uiEvents.emit(UiEvent.Snackbar("Adapter Check Error: ${err.message ?: "Unknown"}"))
            }
        }
    }

    fun clearProtocolLogs() {
        repository.clearProtocolLogs()
    }

    fun dismissActiveOperation() {
        repository.dismissActiveOperation()
    }

    fun scanHardware() {
        viewModelScope.launch {
            repository.scanHardware()
        }
    }

    fun selectBleDevice(address: String) {
        repository.selectBleDevice(address)
    }

    fun setAppLanguage(language: AppLanguage) {
        AppLocalization.saveLanguage(getApplication(), language)
        _appLanguage.value = language
    }

    fun setThemeStyle(style: AppThemeStyle) {
        AppThemeStyle.save(getApplication(), style)
        _themeStyle.value = style
    }

    fun removeSavedVehicle(vin: String) {
        repository.removeSavedVehicle(vin)
    }

    fun clearAllSavedVehicles() {
        repository.clearAllSavedVehicles()
    }

    fun reloadSavedVehicles() {
        repository.reloadSavedVehicles()
    }

    fun sendEcuReset(ecuAddress: Int, ecuName: String, resetType: Int = 0x01) {
        viewModelScope.launch {
            repository.sendEcuReset(ecuAddress, ecuName, resetType)
            _uiEvents.emit(UiEvent.Snackbar("$ecuName reset/uyku komutu gönderildi."))
        }
    }

    fun exportBackupsJson(context: Context) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                repository.exportBackupsJson(context.cacheDir)
            }
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                        context = context,
                        fileName = file.name,
                        mimeType = "application/json",
                        content = file.readText()
                    ).getOrNull()
                }.getOrNull()
            }
            if (savedPath != null) {
                _uiEvents.emit(UiEvent.Snackbar("✓ $savedPath"))
            }
            _uiEvents.emit(UiEvent.ShareFile(file, "application/json", "Kodlama Yedeklerini JSON Paylaş"))
        }
    }

    fun importBackupsJson(rawJson: String) {
        viewModelScope.launch {
            runCatching { repository.importBackupsJson(rawJson) }
                .onSuccess { count -> _uiEvents.emit(UiEvent.Snackbar("$count yedek içe aktarıldı.")) }
                .onFailure { _uiEvents.emit(UiEvent.Snackbar("Geçersiz JSON yedek dosyası.")) }
        }
    }

    fun exportTelemetryCsv(context: Context) {
        val state = session.value
        val chassisCode = state.vehicleProfile?.chassis?.code ?: return
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                TelemetryCsvExporter.exportCsv(context, chassisCode, state.liveChannels)
            }
            _uiEvents.emit(UiEvent.ShareFile(file, "text/csv", "Canlı Telemetri CSV Paylaş"))
        }
    }

    fun checkForOtaUpdates(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _otaState.value = OtaCheckState.Checking
            runCatching {
                OtaUpdateManager.fetchReleases()
            }.onSuccess { remoteReleases ->
                val combined = (remoteReleases + OtaUpdateManager.builtinChangelog)
                    .distinctBy { it.versionName }
                val latest = remoteReleases.firstOrNull()
                if (latest != null && SemVerComparator.isNewer(latest.versionName, BuildConfig.VERSION_NAME)) {
                    _otaState.value = OtaCheckState.UpdateAvailable(latest, combined)
                } else if (!silent) {
                    _otaState.value = OtaCheckState.UpToDate(BuildConfig.VERSION_NAME, combined)
                }
            }.onFailure { err ->
                if (!silent) {
                    _otaState.value = OtaCheckState.Error(err.message ?: "OTA server unreachable")
                }
            }
            val packUpdate = repository.checkDataPackUpdate()
            if (packUpdate != null) {
                val msg = when (_appLanguage.value) {
                    AppLanguage.EN -> "Offline DTC Data Pack update available (v${packUpdate.remoteVersion}, ${packUpdate.remoteCount} codes)."
                    AppLanguage.DE -> "Offline-DTC-Datenpaket-Update verfügbar (v${packUpdate.remoteVersion}, ${packUpdate.remoteCount} Codes)."
                    AppLanguage.AZ -> "Oflayn DTC Məlumat Paketi yeniləməsi mövcuddur (v${packUpdate.remoteVersion}, ${packUpdate.remoteCount} kod)."
                    AppLanguage.RU -> "Доступно обновление офлайн-базы DTC (v${packUpdate.remoteVersion}, ${packUpdate.remoteCount} кодов)."
                    AppLanguage.TR -> "Çevrimdışı DTC Veri Paketi güncellemesi mevcut (v${packUpdate.remoteVersion}, ${packUpdate.remoteCount} kod)."
                }
                _uiEvents.emit(UiEvent.Snackbar(msg))
            }
        }
    }

    fun downloadAndInstallOta(context: Context, release: AppReleaseInfo) {
        val url = release.apkDownloadUrl ?: run {
            viewModelScope.launch {
                _uiEvents.emit(UiEvent.Snackbar("Bu sürümde indirilebilir APK dosyası bulunamadı."))
            }
            return
        }
        viewModelScope.launch {
            _otaState.value = OtaCheckState.Downloading(0f, release.versionName)
            runCatching {
                OtaUpdateManager.downloadApk(url, context.cacheDir, release.versionName) { p ->
                    _otaState.value = OtaCheckState.Downloading(p, release.versionName)
                }
            }.onSuccess { apkFile ->
                _otaState.value = OtaCheckState.ReadyToInstall(apkFile, release.versionName)
                _uiEvents.emit(UiEvent.InstallApk(apkFile))
            }.onFailure { err ->
                _otaState.value = OtaCheckState.Error("İndirme hatası: ${err.message}")
            }
        }
    }

    fun togglePerformanceRun() {
        if (session.value.performanceTimer.isRunning) {
            perfJob?.cancel()
            perfJob = null
            repository.stopPerformanceRun()
        } else {
            repository.startPerformanceRun()
            perfJob?.cancel()
            perfJob = viewModelScope.launch {
                while (isActive && session.value.performanceTimer.isRunning) {
                    delay(200)
                    repository.stepPerformanceTimer(200L)
                }
            }
        }
    }

    fun setPhysicalWriteUnlocked(unlocked: Boolean) {
        repository.setPhysicalWriteUnlocked(unlocked)
    }

    fun availableLiveChannels() = repository.availableLiveChannelCatalog()

    fun setSelectedLivePids(orderedIds: List<String>) {
        repository.setSelectedLivePids(orderedIds)
    }

    fun moveLiveChannel(fromIndex: Int, toIndex: Int) {
        repository.moveLiveChannel(fromIndex, toIndex)
    }

    fun setAndroidAutoPids(orderedIds: List<String>) {
        repository.setAndroidAutoPids(orderedIds)
        viewModelScope.launch {
            _uiEvents.emit(UiEvent.Snackbar("Android Auto sensörleri güncellendi."))
        }
    }

    fun exportSupportBundle(context: Context) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                repository.exportSupportBundle(context.cacheDir)
            }
            val savedPath = withContext(Dispatchers.IO) {
                val content = runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("")
                com.punhanaghayev.bimmerpro.core.backup.PublicExportStorage.saveTextFile(
                    context = context,
                    fileName = file.name,
                    mimeType = "text/plain",
                    content = content
                ).getOrNull()
            }
            if (savedPath != null) {
                _uiEvents.emit(UiEvent.Snackbar("✓ Saved: $savedPath"))
            }
            _uiEvents.emit(UiEvent.ShareFile(file, "text/plain", "Destek & Teşhis Paketini Paylaş"))
        }
    }

    fun downloadDataPack() {
        viewModelScope.launch {
            repository.downloadDataPack()
                .onSuccess { added ->
                    _uiEvents.emit(
                        UiEvent.Snackbar(
                            if (added > 0) "Data pack updated: +$added codes (${session.value.dtcDictionaryCount} total)."
                            else "Data pack is up to date (${session.value.dtcDictionaryCount} codes)."
                        )
                    )
                }
                .onFailure { err ->
                    _uiEvents.emit(UiEvent.Snackbar("Data pack error: ${err.message ?: "Network error"}"))
                }
        }
    }

    fun exportSessionTrace(context: Context) {
        val state = session.value
        val logs = protocolLogs.value
        if (logs.isEmpty()) {
            viewModelScope.launch { _uiEvents.emit(UiEvent.Snackbar("Dışa aktarılacak paket logu yok.")) }
            return
        }
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                SessionTraceRecorder.exportTraceFile(
                    cacheDir = context.cacheDir,
                    vin = state.vehicleProfile?.vin ?: "NO_VIN",
                    adapterName = state.selectedAdapter.displayName,
                    logs = logs
                )
            }
            _uiEvents.emit(UiEvent.ShareFile(file, "text/plain", "Protokol Trace Dosyasını Paylaş"))
        }
    }

    fun previewVoCodingPlan(code: String, description: String) {
        val plan = repository.previewVoCodingPlan(code, description)
        if (plan == null) {
            viewModelScope.launch { _uiEvents.emit(UiEvent.Snackbar("Geçerli bir VO kodu girin (örn: 6WB veya 2TB).")) }
        }
    }

    fun dismissVoCodingPlan() {
        repository.dismissVoCodingPlan()
    }

    fun applyVoCodingPlan(plan: VoCodingPlan) {
        viewModelScope.launch {
            repository.applyVoCodingPlan(plan)
            session.value.lastOperationMessage?.let { _uiEvents.emit(UiEvent.Snackbar(it)) }
        }
    }

    fun toggleActiveCoolDown() {
        val next = !session.value.isActiveCoolDownRunning
        viewModelScope.launch {
            repository.setActiveCoolDown(next)
            session.value.lastOperationMessage?.let { _uiEvents.emit(UiEvent.Snackbar(it)) }
        }
    }

    fun readFscCertificates() {
        viewModelScope.launch {
            repository.readFscCertificates()
            session.value.lastOperationMessage?.let { _uiEvents.emit(UiEvent.Snackbar(it)) }
        }
    }

    fun setDragMode(mode: DragMode) {
        perfJob?.cancel()
        repository.setDragMode(mode)
    }

    fun runVirtualDynoPull() {
        val result = repository.runVirtualDynoPull()
        viewModelScope.launch {
            _uiEvents.emit(UiEvent.Snackbar("Virtual Dyno: ${result.summary}"))
        }
    }

    fun connectWithTraceReplay(traceText: String) {
        viewModelScope.launch {
            repository.connectWithTraceReplay(traceText)
                .onSuccess { count ->
                    _uiEvents.emit(UiEvent.Snackbar("Trace Playback: $count UDS frame yüklendi."))
                }
                .onFailure { err ->
                    _uiEvents.emit(UiEvent.Snackbar(err.message ?: "Trace dosyası okunamadı."))
                }
        }
    }

    fun writeStudioCoding(
        ecuAddress: Int,
        ecuName: String,
        featureTitle: String,
        did: Int,
        payload: ByteArray
    ) {
        viewModelScope.launch {
            repository.writeStudioCoding(ecuAddress, ecuName, featureTitle, did, payload)
                .onSuccess { msg -> _uiEvents.emit(UiEvent.Snackbar(msg)) }
                .onFailure { err -> _uiEvents.emit(UiEvent.Snackbar(err.message ?: "Studio coding failed")) }
        }
    }

    fun setVehicleOperationalMode(modeName: String, routineId: Int, enable: Boolean) {
        viewModelScope.launch {
            repository.setVehicleOperationalMode(modeName, routineId, enable)
                .onSuccess { msg -> _uiEvents.emit(UiEvent.Snackbar(msg)) }
                .onFailure { err -> _uiEvents.emit(UiEvent.Snackbar(err.message ?: "Mode switch failed")) }
        }
    }

    fun setXdriveDynoMode(enable: Boolean) {
        viewModelScope.launch {
            repository.setXdriveDynoMode(enable)
                .onSuccess { msg -> _uiEvents.emit(UiEvent.Snackbar(msg)) }
                .onFailure { err -> _uiEvents.emit(UiEvent.Snackbar(err.message ?: "xDrive Dyno switch failed")) }
        }
    }

    fun refreshZf8LaunchCounter() {
        viewModelScope.launch {
            repository.readZf8LaunchCounter()
        }
    }

    fun runDidAutoDiscovery() {
        viewModelScope.launch {
            repository.runDidAutoDiscovery()
                .onSuccess { count ->
                    val msg = when (appLanguage.value) {
                        AppLanguage.EN -> "DID Auto-Discovery: $count DID(s) mapped."
                        AppLanguage.DE -> "DID Auto-Discovery: $count DID(s) zugeordnet."
                        AppLanguage.AZ -> "DID Avto-Aşkarlama: $count DID uyğunlaşdırıldı."
                        AppLanguage.RU -> "Автопоиск DID: сопоставлено $count DID."
                        AppLanguage.TR -> "DID Otomatik Keşif: $count DID eşleştirildi."
                    }
                    _uiEvents.emit(UiEvent.Snackbar(msg))
                }
                .onFailure { err ->
                    _uiEvents.emit(UiEvent.Snackbar(err.message ?: "DID Auto-Discovery failed"))
                }
        }
    }

    fun saveBenchmarkBaseline() {
        repository.saveBenchmarkBaseline()
        viewModelScope.launch {
            val msg = when (appLanguage.value) {
                AppLanguage.EN -> "Baseline benchmark saved."
                AppLanguage.DE -> "Referenz-Benchmark gespeichert."
                AppLanguage.AZ -> "Referans benchmark saxlanıldı."
                AppLanguage.RU -> "Эталонный снимок сохранён."
                AppLanguage.TR -> "Referans benchmark kaydedildi."
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun setVoiceGuardEnabled(enabled: Boolean) {
        repository.setVoiceGuardEnabled(enabled)
    }

    fun setAsdEnabled(enabled: Boolean, volumePercent: Int = 85) {
        viewModelScope.launch {
            repository.setAsdState(enabled, volumePercent)
            val msg = when (appLanguage.value) {
                AppLanguage.EN -> if (enabled) "ASD enabled ($volumePercent%)." else "ASD disabled."
                AppLanguage.DE -> if (enabled) "ASD aktiviert ($volumePercent%)." else "ASD deaktiviert."
                AppLanguage.AZ -> if (enabled) "ASD aktiv edildi ($volumePercent%)." else "ASD söndürüldü."
                AppLanguage.RU -> if (enabled) "ASD включён ($volumePercent%)." else "ASD выключен."
                AppLanguage.TR -> if (enabled) "ASD açıldı (%$volumePercent)." else "ASD kapatıldı."
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun runDpfRegeneration() {
        viewModelScope.launch {
            val routine = repository.session.value.serviceRoutines.firstOrNull {
                it.type == com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutineType.DPF_REGENERATION
            } ?: com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutine(
                type = com.punhanaghayev.bimmerpro.core.bmw.ServiceRoutineType.DPF_REGENERATION,
                title = "DPF Active Regeneration",
                targetEcu = "DDE/DME",
                targetAddress = com.punhanaghayev.bimmerpro.core.bmw.EcuAddress.DME_DDE,
                routineId = 0x0F30,
                description = "Requests DME/DDE DPF regeneration routine (UDS 0x31)",
                warningNote = "Engine must be warm"
            )
            repository.executeServiceRoutine(routine)
            val res = repository.session.value.lastServiceResult
            val msg = if (res?.success == true) {
                when (appLanguage.value) {
                    AppLanguage.EN -> "DPF Regeneration requested on DDE/DME."
                    AppLanguage.DE -> "DPF-Regeneration auf DDE/DME angefordert."
                    AppLanguage.AZ -> "DDE/DME üzərində DPF regenerasiyası başladıldı."
                    AppLanguage.RU -> "Запущена регенерация DPF на DDE/DME."
                    AppLanguage.TR -> "DDE/DME üzerinde DPF rejenerasyonu başlatıldı."
                }
            } else {
                res?.message ?: when (appLanguage.value) {
                    AppLanguage.EN -> "DPF Regeneration blocked or rejected."
                    AppLanguage.DE -> "DPF-Regeneration blockiert oder abgelehnt."
                    AppLanguage.AZ -> "DPF regenerasiyası bloklandı və ya rədd edildi."
                    AppLanguage.RU -> "Регенерация DPF отклонена."
                    AppLanguage.TR -> "DPF rejenerasyonu engellendi veya reddedildi."
                }
            }
            _uiEvents.emit(UiEvent.Snackbar(msg))
        }
    }

    fun applyDspEqPreset(presetName: String) {
        viewModelScope.launch {
            repository.applyDspEqPreset(presetName)
                .onSuccess {
                    val msg = when (appLanguage.value) {
                        AppLanguage.EN -> "DSP EQ Preset applied: $presetName"
                        AppLanguage.DE -> "DSP EQ-Profil angewendet: $presetName"
                        AppLanguage.AZ -> "DSP EQ Profili tətbiq edildi: $presetName"
                        AppLanguage.RU -> "Профиль DSP применён: $presetName"
                        AppLanguage.TR -> "DSP EQ Profili uygulandı: $presetName"
                    }
                    _uiEvents.emit(UiEvent.Snackbar(msg))
                }
                .onFailure { err ->
                    _uiEvents.emit(UiEvent.Snackbar(err.message ?: "DSP EQ failed"))
                }
        }
    }

    override fun onCleared() {
        stopLiveTelemetry()
        keepAliveJob?.cancel()
        perfJob?.cancel()
        super.onCleared()
    }
}

sealed interface UiEvent {
    data class Snackbar(val message: String) : UiEvent
    data class ShareFile(val file: File, val mimeType: String, val chooserTitle: String) : UiEvent
    data class InstallApk(val apkFile: File) : UiEvent
}
