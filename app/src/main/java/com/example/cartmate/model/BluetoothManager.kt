package com.example.cartmate.model

import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.IOException
import java.io.OutputStream

object BluetoothManager {
    // 소켓을 여기에 보관하면 앱이 켜져있는 동안 계속 연결이 유지됩니다.
    var bluetoothSocket: BluetoothSocket? = null
    var outputStream: OutputStream? = null

    // 연결 여부 확인
    fun isConnected(): Boolean {
        return bluetoothSocket != null && bluetoothSocket!!.isConnected
    }

    // 신호 보내기
    fun sendSignal(message: String) {
        if (outputStream == null) return
        try {
            val msg = "$message/n" // 줄바꿈 문자 포함
            outputStream?.write(msg.toByteArray())
            Log.d("BluetoothManager", "전송 성공: $message")
        } catch (e: IOException) {
            Log.e("BluetoothManager", "전송 실패: ${e.message}")
        }
    }

    // 연결 끊기 (앱 종료시에만 호출)
    fun disconnect() {
        try {
            bluetoothSocket?.close()
            bluetoothSocket = null
            outputStream = null
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}