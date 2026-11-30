package com.punhanaghayev.bimmerpro.data.managers

import com.punhanaghayev.bimmerpro.core.bmw.LiveSensorChannel

/**
 * Dedicated Live Telemetry Ring-Buffer & Channel Update Manager extracted from BimmerRepository.
 */
class TelemetryStreamManager(
    private val maxHistoryPoints: Int = 40
) {

    fun appendChannelSamples(
        currentChannels: List<LiveSensorChannel>,
        updatesById: Map<String, Double>
    ): List<LiveSensorChannel> {
        if (updatesById.isEmpty()) return currentChannels
        return currentChannels.map { channel ->
            val newValue = updatesById[channel.id] ?: return@map channel
            val rounded = (newValue * 100.0).toInt() / 100.0
            val nextHistory = (channel.history + rounded.toFloat()).takeLast(maxHistoryPoints)
            channel.copy(
                currentValue = rounded,
                history = nextHistory
            )
        }
    }

    fun resetPhysicalChannelsToZero(channels: List<LiveSensorChannel>): List<LiveSensorChannel> =
        channels.map { ch ->
            ch.copy(
                currentValue = 0.0,
                history = listOf(0f)
            )
        }
}
