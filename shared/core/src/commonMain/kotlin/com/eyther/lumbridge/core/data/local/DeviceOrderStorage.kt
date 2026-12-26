package com.eyther.lumbridge.core.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val SEPARATOR = ","

/**
 * The order somebody gave things on this device, by id. It is never sent anywhere. Everybody who
 * reads one [key] follows the same order, as when a household's graph is rebuilt mid-session.
 */
class DeviceOrderStorage(private val key: String) {
    private val order = orders.getOrPut(key) { MutableStateFlow(read()) }

    fun stream(): StateFlow<List<String>> = order.asStateFlow()

    fun put(ids: List<String>) {
        PlatformStorage.put(key, ids.joinToString(separator = SEPARATOR))
        order.value = ids
    }

    private fun read(): List<String> =
        PlatformStorage.get(key).orEmpty().split(SEPARATOR).filter { it.isNotEmpty() }

    private companion object {
        val orders = mutableMapOf<String, MutableStateFlow<List<String>>>()
    }
}
