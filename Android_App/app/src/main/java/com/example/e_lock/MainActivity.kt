package com.example.e_lock

import android.Manifest
import android.app.AlertDialog
import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.*

class MainActivity : AppCompatActivity() {

    // UUIDs ESP32
    private val SERVICE_UUID = UUID.fromString("4fafc201-1fb5-459e-8fcc-c5c9c331914b")
    private val CHAR_UUID = UUID.fromString("beb5483e-36e1-4688-b7f5-ea07361b26a8")
    private val DEVICE_NAME = "E-Bike"

    // Bluetooth
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothGatt: BluetoothGatt? = null
    private var targetCharacteristic: BluetoothGattCharacteristic? = null
    private var isScanning = false

    // UI
    private lateinit var tvStatus: TextView
    private lateinit var tvBatState: TextView
    private lateinit var tvWheelState: TextView
    private lateinit var btnConnect: Button
    private lateinit var btnSettings: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Init UI
        tvStatus = findViewById(R.id.tvConnectionStatus)
        tvBatState = findViewById(R.id.tvBatState)
        tvWheelState = findViewById(R.id.tvWheelState)
        btnConnect = findViewById(R.id.btnConnect)
        btnSettings = findViewById(R.id.btnSettings)

        val btnBatLock: Button = findViewById(R.id.btnBatLock)
        val btnBatUnlock: Button = findViewById(R.id.btnBatUnlock)
        val btnWheelLock: Button = findViewById(R.id.btnWheelLock)
        val btnWheelUnlock: Button = findViewById(R.id.btnWheelUnlock)

        // Bluetooth Manager
        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter

        // Listeners
        btnConnect.setOnClickListener {
            if (checkPermissions()) {
                startScan()
            }
        }

        btnSettings.setOnClickListener {
            showAboutDialog()
        }

        btnBatLock.setOnClickListener { sendCommand("BAT_LOCK") }
        btnBatUnlock.setOnClickListener { sendCommand("BAT_UNLOCK") }
        btnWheelLock.setOnClickListener { sendCommand("WH_LOCK") }
        btnWheelUnlock.setOnClickListener { sendCommand("WH_UNLOCK") }
    }

    private fun showAboutDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_about, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val imgGithub = dialogView.findViewById<ImageView>(R.id.imgGithub)
        imgGithub.setOnClickListener {
            val url = "https://github.com/RuggeroCadamuroITA"
            val i = Intent(Intent.ACTION_VIEW)
            i.data = Uri.parse(url)
            startActivity(i)
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun checkPermissions(): Boolean {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), 1)
            return false
        }
        return true
    }

    private fun startScan() {
        if (isScanning) return
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return

        updateStatus("Ricerca...", Color.parseColor("#FFCC00"))
        isScanning = true

        Handler(Looper.getMainLooper()).postDelayed({
            if (isScanning) {
                isScanning = false
                bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
                if (bluetoothGatt == null) updateStatus("Non trovata", Color.RED)
            }
        }, 5000)

        bluetoothAdapter?.bluetoothLeScanner?.startScan(scanCallback)
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            val device = result?.device ?: return
            if (ActivityCompat.checkSelfPermission(this@MainActivity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return

            if (device.name == DEVICE_NAME) {
                isScanning = false
                bluetoothAdapter?.bluetoothLeScanner?.stopScan(this)
                updateStatus("Trovata! Connessione...", Color.CYAN)
                connectToDevice(device)
            }
        }
    }

    private fun connectToDevice(device: BluetoothDevice) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return
        bluetoothGatt = device.connectGatt(this, false, gattCallback)
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                runOnUiThread { updateStatus("CONNESSO", Color.parseColor("#00ff9d")) }
                if (ActivityCompat.checkSelfPermission(this@MainActivity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return
                gatt?.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                runOnUiThread { updateStatus("DISCONNESSO", Color.GRAY) }
                bluetoothGatt = null
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt?.getService(SERVICE_UUID)
                targetCharacteristic = service?.getCharacteristic(CHAR_UUID)
                if (targetCharacteristic != null) {
                    enableNotifications(gatt, targetCharacteristic!!)
                    sendCommand("STATUS")
                }
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            val data = String(value)
            parseData(data)
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(gatt: BluetoothGatt?, characteristic: BluetoothGattCharacteristic?) {
            val data = characteristic?.getStringValue(0) ?: return
            parseData(data)
        }
    }

    private fun enableNotifications(gatt: BluetoothGatt?, characteristic: BluetoothGattCharacteristic) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return
        gatt?.setCharacteristicNotification(characteristic, true)
        val descriptor = characteristic.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"))
        if (descriptor != null) {
            descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            gatt?.writeDescriptor(descriptor)
        }
    }

    private fun sendCommand(cmd: String) {
        if (bluetoothGatt == null || targetCharacteristic == null) {
            Toast.makeText(this, "Non connesso", Toast.LENGTH_SHORT).show()
            return
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return

        targetCharacteristic?.setValue(cmd)
        bluetoothGatt?.writeCharacteristic(targetCharacteristic)

        if (cmd != "STATUS") {
            Handler(Looper.getMainLooper()).postDelayed({ sendCommand("STATUS") }, 600)
        }
    }

    private fun parseData(data: String) {
        runOnUiThread {
            if (data.contains("BAT:")) {
                val parts = data.split("|")
                if (parts.isNotEmpty()) {
                    val batPart = parts[0].substringAfter("BAT:").trim()
                    tvBatState.text = "Stato: $batPart"
                    tvBatState.setTextColor(if (batPart.contains("BLOCCATO")) Color.parseColor("#ff3b3b") else Color.parseColor("#00ff9d"))
                }
                if (parts.size > 1) {
                    val whPart = parts[1].substringAfter("WH:").trim()
                    tvWheelState.text = "Stato: $whPart"
                    tvWheelState.setTextColor(if (whPart.contains("BLOCCATO")) Color.parseColor("#ff3b3b") else Color.parseColor("#00ff9d"))
                }
            }
        }
    }

    private fun updateStatus(msg: String, color: Int) {
        tvStatus.text = msg
        tvStatus.setTextColor(color)
    }
}