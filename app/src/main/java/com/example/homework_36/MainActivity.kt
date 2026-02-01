package com.example.homework_36

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.homework_36.ui.theme.Homework36Theme

class MainActivity : ComponentActivity() {

    private var batteryLevel by mutableStateOf(0)
    private var isAirplaneModeOn by mutableStateOf(false)
    private var isWiFiEnabled by mutableStateOf(false)

    private val batteryManager by lazy {
        getSystemService(BATTERY_SERVICE) as BatteryManager
    }
    private val wifiManager by lazy {
        getSystemService(WIFI_SERVICE) as WifiManager
    }

    val myReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiManager.WIFI_STATE_CHANGED_ACTION -> {
                    val state = intent.getIntExtra(
                        WifiManager.EXTRA_WIFI_STATE,
                        WifiManager.WIFI_STATE_UNKNOWN
                    )
                    isWiFiEnabled = state == WifiManager.WIFI_STATE_ENABLED
                }

                Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                    isAirplaneModeOn = intent.getBooleanExtra("state", false)
                }

                Intent.ACTION_BATTERY_CHANGED -> {
                    batteryLevel =
                        batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                }

            }
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkSystemStatuses()
        enableEdgeToEdge()
        setContent {
            Homework36Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainUi(
                        modifier = Modifier.padding(innerPadding),
                        batteryLevel, isAirplaneModeOn, isWiFiEnabled
                    )
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onStart() {
        super.onStart()
        val intentFilter = IntentFilter().apply {
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        registerReceiver(myReceiver, intentFilter, RECEIVER_NOT_EXPORTED)
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(myReceiver)
    }
    private fun checkSystemStatuses() {
        batteryLevel = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        isAirplaneModeOn =
            Settings.Global.getInt(this.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        isWiFiEnabled = wifiManager.isWifiEnabled
    }
}

@Composable
fun MainUi(
    modifier: Modifier = Modifier,
    batteryLevel: Int,
    isAirplaneModeOn: Boolean,
    isWiFiEnabled: Boolean
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column() {
            Text("Battery level: $batteryLevel")
            Text("Airplane mode: $isAirplaneModeOn")
            Text("WiFi enabled: $isWiFiEnabled")
        }
    }

}