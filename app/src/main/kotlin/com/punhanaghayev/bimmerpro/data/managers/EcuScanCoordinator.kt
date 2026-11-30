package com.punhanaghayev.bimmerpro.data.managers

import com.punhanaghayev.bimmerpro.core.bmw.BmwChassis
import com.punhanaghayev.bimmerpro.core.bmw.BmwEcuAndPidCatalog
import com.punhanaghayev.bimmerpro.core.bmw.BmwEcuDefinition
import com.punhanaghayev.bimmerpro.core.bmw.MileageModuleReading
import com.punhanaghayev.bimmerpro.core.bmw.MileageVerificationResult
import com.punhanaghayev.bimmerpro.core.bmw.TamperStatus
import kotlin.math.abs

/**
 * Dedicated ECU Scan & Cross-ECU Mileage Verification Coordinator extracted from BimmerRepository.
 */
class EcuScanCoordinator {

    fun getTargetScanList(selectedAddresses: Set<Int>? = null): List<BmwEcuDefinition> {
        val full = BmwEcuAndPidCatalog.allBmwEcus
        return if (selectedAddresses.isNullOrEmpty()) full
        else full.filter { it.address in selectedAddresses }
    }

    fun evaluateMileageConsistency(readings: List<MileageModuleReading>): MileageVerificationResult {
        if (readings.isEmpty()) {
            return MileageVerificationResult(
                readings = emptyList(),
                maxDifferenceKm = 0,
                status = TamperStatus.VERIFIED,
                summary = "ECU KM okuması bekleniyor."
            )
        }
        val minKm = readings.minOf { it.mileageKm }
        val maxKm = readings.maxOf { it.mileageKm }
        val diff = abs(maxKm - minKm)
        val status = when {
            diff <= 50 -> TamperStatus.VERIFIED
            diff <= 150 -> TamperStatus.MINOR_DRIFT
            else -> TamperStatus.SUSPICIOUS_MISMATCH
        }
        return MileageVerificationResult(
            readings = readings,
            maxDifferenceKm = diff,
            status = status,
            summary = "${readings.size} ECU'dan KM okundu (maks fark: $diff km)."
        )
    }

    fun resolveBrandLabel(chassis: BmwChassis): String = when (chassis) {
        BmwChassis.R56, BmwChassis.F55, BmwChassis.F56, BmwChassis.F60, BmwChassis.U25 -> "MINI"
        BmwChassis.J29 -> "Toyota GR Supra"
        BmwChassis.K50, BmwChassis.K51, BmwChassis.K67, BmwChassis.K80 -> "BMW Motorrad"
        else -> "BMW"
    }
}
