package by.arsy.toycardistancecontroller

import android.app.Application
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val SERVICE_ID = "by.arsy.toycarcontroller"

private const val SERVICE_NAME = "toycardistancecontroller"

class WifiConnector(application: Application) {

    private val _status = MutableStateFlow("disconnected")
    val status = _status.asStateFlow()
    private val connectionsClient = Nearby.getConnectionsClient(application)
    private var endpoint: String? = null

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {}

        override fun onPayloadTransferUpdate(p0: String, p1: PayloadTransferUpdate) {}
    }

    private val connectionCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            connectionsClient.acceptConnection(endpointId, payloadCallback)
            _status.value = "connected"
        }

        override fun onConnectionResult(p0: String, connectionResolution: ConnectionResolution) {}

        override fun onDisconnected(p0: String) {}
    }
    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(
            endpointId: String,
            discoveredEndpointInfo: DiscoveredEndpointInfo
        ) {
            endpoint = endpointId
            connectionsClient.requestConnection(SERVICE_NAME, endpointId, connectionCallback)
            _status.value = "request connection"
        }

        override fun onEndpointLost(endpointId: String) {}
    }

    fun discoveryEndpoint() {
        connectionsClient.stopDiscovery()
        val options = DiscoveryOptions.Builder().setStrategy(Strategy.P2P_STAR).build()
        connectionsClient.startDiscovery(SERVICE_ID, endpointDiscoveryCallback, options)
            .addOnSuccessListener {
                _status.value = "discovery"
            }
            .addOnFailureListener { e ->
                _status.value = e.message!!
            }
    }

    fun sendCommand(text: String) {
        val bytesPayload = Payload.fromBytes(text.toByteArray(Charsets.UTF_8))
        try {
            connectionsClient.sendPayload(endpoint!!, bytesPayload)
            _status.value = "send to::$endpoint"
        } catch (e: Exception) {
            _status.value = "Error::${e.message}"
        }
    }

}