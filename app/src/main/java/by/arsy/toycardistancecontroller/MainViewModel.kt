package by.arsy.toycardistancecontroller

import android.app.Application
import androidx.lifecycle.AndroidViewModel

class MainViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val wifiConnector = WifiConnector(application)
    val status = wifiConnector.status

    init {
        wifiConnector.discoveryEndpoint()
    }

    fun sendCommand(command: String) {
        wifiConnector.sendCommand(text = command)
    }
}