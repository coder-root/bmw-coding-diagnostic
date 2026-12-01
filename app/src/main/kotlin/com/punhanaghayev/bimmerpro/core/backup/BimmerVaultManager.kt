package com.punhanaghayev.bimmerpro.core.backup

import android.content.Context
import android.net.Uri
import com.punhanaghayev.bimmerpro.data.SavedVehicleRecord
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BimmerVaultSummary(
    val exportedAt: String,
    val appVersion: String,
    val vehicleCount: Int,
    val vehicles: List<SavedVehicleRecord>,
    val rawPrefsCount: Int
)

/**
 * Workshop Cloud Backup & Multi-Device Sync (.bimmervault JSON Archive).
 * Bundles saved vehicles, garage history, CRM dossiers, coding backups & favorite presets via SAF.
 */
object BimmerVaultManager {

    private const val VAULT_FORMAT = "BMW_EXPERT_PRO_VAULT_V1"

    fun buildVaultJson(
        context: Context,
        savedVehicles: List<SavedVehicleRecord>,
        appVersion: String = "9.0.0"
    ): String {
        val root = JSONObject()
        root.put("format", VAULT_FORMAT)
        root.put("appVersion", appVersion)
        root.put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()))

        val vehiclesArr = JSONArray()
        savedVehicles.forEach { v ->
            val obj = JSONObject()
            obj.put("vin", v.vin)
            obj.put("modelName", v.modelName)
            obj.put("chassisCode", v.chassisCode)
            obj.put("odometerKm", v.odometerKm)
            obj.put("lastConnected", v.lastConnected)
            obj.put("adapterName", v.adapterName)
            vehiclesArr.put(obj)
        }
        root.put("savedVehicles", vehiclesArr)

        // Include raw garage_vehicles.dat if present
        val garageFile = File(context.filesDir, "garage_vehicles.dat")
        if (garageFile.exists()) {
            root.put("garageHistoryRaw", garageFile.readText(Charsets.UTF_8))
        }

        // Include workshop preferences (favorites, CRM dossiers, coding backups)
        val prefsObj = JSONObject()
        val prefs = context.getSharedPreferences("bimmer_pro_prefs", Context.MODE_PRIVATE)
        prefs.all.forEach { (k, v) ->
            if (v != null) {
                prefsObj.put(k, v.toString())
            }
        }
        root.put("workshopPrefs", prefsObj)
        return root.toString(2)
    }

    fun exportToUri(
        context: Context,
        uri: Uri,
        savedVehicles: List<SavedVehicleRecord>,
        appVersion: String = "9.0.0"
    ): Result<Int> = runCatching {
        val payload = buildVaultJson(context, savedVehicles, appVersion)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(payload.toByteArray(Charsets.UTF_8))
        } ?: error("Cannot open output stream for .bimmervault")
        savedVehicles.size
    }

    fun importFromUri(context: Context, uri: Uri): Result<BimmerVaultSummary> = runCatching {
        val raw = context.contentResolver.openInputStream(uri)?.use { inp ->
            inp.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("Cannot open input stream for .bimmervault")

        val root = JSONObject(raw)
        val format = root.optString("format", "")
        require(format == VAULT_FORMAT) { "Invalid .bimmervault format: $format" }

        val vehiclesArr = root.optJSONArray("savedVehicles") ?: JSONArray()
        val vehicles = buildList {
            for (i in 0 until vehiclesArr.length()) {
                val obj = vehiclesArr.getJSONObject(i)
                add(
                    SavedVehicleRecord(
                        vin = obj.optString("vin", "WBAUNKNOWN0000000"),
                        modelName = obj.optString("modelName", "BMW"),
                        chassisCode = obj.optString("chassisCode", "F30"),
                        odometerKm = obj.optInt("odometerKm", 0),
                        lastConnected = obj.optString("lastConnected", ""),
                        adapterName = obj.optString("adapterName", "WIFI_ENET")
                    )
                )
            }
        }

        val garageRaw = root.optString("garageHistoryRaw", "")
        if (garageRaw.isNotBlank()) {
            File(context.filesDir, "garage_vehicles.dat").writeText(garageRaw, Charsets.UTF_8)
        }

        val prefsObj = root.optJSONObject("workshopPrefs")
        var restoredPrefs = 0
        if (prefsObj != null) {
            val prefs = context.getSharedPreferences("bimmer_pro_prefs", Context.MODE_PRIVATE).edit()
            val keys = prefsObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                prefs.putString(k, prefsObj.optString(k))
                restoredPrefs++
            }
            prefs.apply()
        }

        BimmerVaultSummary(
            exportedAt = root.optString("exportedAt", ""),
            appVersion = root.optString("appVersion", "9.0.0"),
            vehicleCount = vehicles.size,
            vehicles = vehicles,
            rawPrefsCount = restoredPrefs
        )
    }
}
