package com.surakshaai.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class NetworkMonitor(context: Context) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun currentCondition(): NetworkCondition {
        val network = connectivityManager.activeNetwork ?: return NetworkCondition.Offline
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return NetworkCondition.Offline

        val downlink = capabilities.linkDownstreamBandwidthKbps
        val uplink = capabilities.linkUpstreamBandwidthKbps
        val isCellular = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        val isWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

        return when {
            !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> NetworkCondition.Offline
            downlink < 150 || uplink < 150 -> NetworkCondition.LowBandwidth
            isWifi || isCellular -> NetworkCondition.Online
            else -> NetworkCondition.LowBandwidth
        }
    }
}

sealed interface NetworkCondition {
    data object Online : NetworkCondition
    data object LowBandwidth : NetworkCondition
    data object Offline : NetworkCondition
}

