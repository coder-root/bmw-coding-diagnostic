package com.punhanaghayev.bimmerpro.core.bmw

import android.content.Context
import org.json.JSONObject

data class VehicleBenchmarkSnapshot(
    val vin: String,
    val timestampMs: Long,
    val odometerKm: Int,
    val batterySohPercent: Int,
    val vtgWearDeg: Double,
    val maxInjectorDevMg: Double,
    val timingChainDevDeg: Double,
    val dpfSootPercent: Int
)

data class BenchmarkDeltaReport(
    val previous: VehicleBenchmarkSnapshot,
    val current: VehicleBenchmarkSnapshot
) {
    val kmDiff: Int get() = current.odometerKm - previous.odometerKm
    val batterySohDiff: Int get() = current.batterySohPercent - previous.batterySohPercent
    val vtgWearDiff: Double get() = current.vtgWearDeg - previous.vtgWearDeg
    val injectorDiff: Double get() = current.maxInjectorDevMg - previous.maxInjectorDevMg
    val timingDiff: Double get() = current.timingChainDevDeg - previous.timingChainDevDeg
    val dpfSootDiff: Int get() = current.dpfSootPercent - previous.dpfSootPercent
}

class BenchmarkComparator(context: Context) {
    private val prefs = context.getSharedPreferences("bimmerpro_benchmarks", Context.MODE_PRIVATE)

    fun loadBaseline(vin: String): VehicleBenchmarkSnapshot? {
        val raw = prefs.getString("bench_${vin.uppercase()}", null) ?: return null
        return runCatching {
            val j = JSONObject(raw)
            VehicleBenchmarkSnapshot(
                vin = j.optString("vin", vin),
                timestampMs = j.optLong("timestampMs", 0L),
                odometerKm = j.optInt("odometerKm", 0),
                batterySohPercent = j.optInt("batterySohPercent", 85),
                vtgWearDeg = j.optDouble("vtgWearDeg", 0.0),
                maxInjectorDevMg = j.optDouble("maxInjectorDevMg", 0.0),
                timingChainDevDeg = j.optDouble("timingChainDevDeg", 0.0),
                dpfSootPercent = j.optInt("dpfSootPercent", 0)
            )
        }.getOrNull()
    }

    fun saveBaseline(snapshot: VehicleBenchmarkSnapshot) {
        val j = JSONObject().apply {
            put("vin", snapshot.vin)
            put("timestampMs", snapshot.timestampMs)
            put("odometerKm", snapshot.odometerKm)
            put("batterySohPercent", snapshot.batterySohPercent)
            put("vtgWearDeg", snapshot.vtgWearDeg)
            put("maxInjectorDevMg", snapshot.maxInjectorDevMg)
            put("timingChainDevDeg", snapshot.timingChainDevDeg)
            put("dpfSootPercent", snapshot.dpfSootPercent)
        }
        prefs.edit().putString("bench_${snapshot.vin.uppercase()}", j.toString()).apply()
    }

    fun compare(current: VehicleBenchmarkSnapshot): BenchmarkDeltaReport? {
        val prev = loadBaseline(current.vin) ?: return null
        return BenchmarkDeltaReport(prev, current)
    }
}
