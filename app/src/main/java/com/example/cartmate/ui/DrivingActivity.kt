package com.example.cartmate.ui

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.cartmate.databinding.ActivityDrivingBinding
import com.example.cartmate.model.BluetoothManager
import java.io.IOException
import java.util.*

class DrivingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDrivingBinding
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    // ★ 사용자 라즈베리파이 MAC 주소 (수정됨: 2C로 시작)
    private val TARGET_MAC_ADDRESS = "2C:CF:67:12:31:32"

    // SPP UUID (표준)
    private val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDrivingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. 화면 진입 시 연결 확인
        if (!BluetoothManager.isConnected()) {
            connectToDevice()
        } else {
            binding.tvStatus.text = "상태: 이미 연결됨 ✅"
        }

        // 2. 홈 버튼
        binding.btnHome.setOnClickListener {
            finish()
        }

        // 3. GO 버튼
        binding.btnGo.setOnClickListener {
            if (BluetoothManager.isConnected()) {
                BluetoothManager.sendSignal("START")
                binding.tvStatus.text = "상태: 주행 중 🚀"
                Toast.makeText(this, "전송 성공: START", Toast.LENGTH_SHORT).show()
            } else {
                binding.tvStatus.text = "상태: 연결 끊김 ❌"
                Toast.makeText(this, "연결이 끊겼습니다. 다시 연결 시도 중...", Toast.LENGTH_SHORT).show()
                connectToDevice() // 재연결 시도
            }
        }

        // 4. STOP 버튼
        binding.btnStop.setOnClickListener {
            if (BluetoothManager.isConnected()) {
                BluetoothManager.sendSignal("END")
                binding.tvStatus.text = "상태: 정지 🛑"
                Toast.makeText(this, "전송 성공: STOP", Toast.LENGTH_SHORT).show()
            } else {
                binding.tvStatus.text = "상태: 연결 끊김 ❌"
                Toast.makeText(this, "블루투스 연결 확인 필요!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ★ 핵심: 3단계 연결 전략 (비보안 -> 보안 -> 강제)
    private fun connectToDevice() {
        // Android 12 이상 권한 체크 (S9+는 해당사항 없지만 호환성 유지)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 100)
                return
            }
        }

        binding.tvStatus.text = "상태: 연결 시도 중... (S9+ 최적화)"

        Thread {
            try {
                if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
                    runOnUiThread {
                        Toast.makeText(this, "블루투스를 먼저 켜주세요!", Toast.LENGTH_LONG).show()
                        binding.tvStatus.text = "상태: 블루투스 꺼짐"
                    }
                    return@Thread
                }

                val device = bluetoothAdapter.getRemoteDevice(TARGET_MAC_ADDRESS)
                var socket: BluetoothSocket? = null
                var connected = false

                // [시도 1] 비보안 연결 (S9+에서 가장 성공 확률 높음)
                try {
                    Log.d("Bluetooth", "시도 1: 비보안(Insecure) 연결 시도")
                    socket = device.createInsecureRfcommSocketToServiceRecord(MY_UUID)
                    socket?.connect()
                    connected = true
                    Log.d("Bluetooth", "시도 1 성공!")
                } catch (e1: IOException) {
                    Log.e("Bluetooth", "시도 1 실패", e1)

                    // [시도 2] 보안 연결 (일반적인 방법)
                    try {
                        Log.d("Bluetooth", "시도 2: 보안(Secure) 연결 시도")
                        socket = device.createRfcommSocketToServiceRecord(MY_UUID)
                        socket?.connect()
                        connected = true
                        Log.d("Bluetooth", "시도 2 성공!")
                    } catch (e2: IOException) {
                        Log.e("Bluetooth", "시도 2 실패", e2)

                        // [시도 3] 포트 1번 강제 연결 (Reflection - 최후의 수단)
                        try {
                            Log.d("Bluetooth", "시도 3: 포트 1번 강제 연결 시도")
                            val m = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                            socket = m.invoke(device, 1) as BluetoothSocket
                            socket?.connect()
                            connected = true
                            Log.d("Bluetooth", "시도 3 성공!")
                        } catch (e3: Exception) {
                            Log.e("Bluetooth", "모든 연결 방법 실패", e3)
                        }
                    }
                }

                // 연결 성공 시 처리
                if (connected && socket != null) {
                    BluetoothManager.bluetoothSocket = socket
                    BluetoothManager.outputStream = socket.outputStream

                    runOnUiThread {
                        binding.tvStatus.text = "상태: 연결 성공 ✅"
                        Toast.makeText(this@DrivingActivity, "라즈베리파이 연결 완료!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // 모든 시도 실패 시
                    throw IOException("3가지 방법 모두 실패")
                }

            } catch (e: Exception) {
                Log.e("Bluetooth", "Final Connection Error", e)
                runOnUiThread {
                    binding.tvStatus.text = "상태: 연결 실패 ❌"
                    Toast.makeText(this@DrivingActivity, "연결 실패. 라즈베리파이 코드가 켜져있나요?", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
}