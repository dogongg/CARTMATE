package com.example.cartmate.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import com.example.cartmate.databinding.ActivityBarcodeScanBinding
import com.example.cartmate.model.Product
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

// ✅ [중요] Gson 관련 import 추가
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.concurrent.Executors

class BarcodeScanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBarcodeScanBinding
    private var cameraProvider: ProcessCameraProvider? = null
    private var processing = false   // 중복 스캔 방지
    private val cameraExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBarcodeScanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startCamera()
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val analyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analyzer.setAnalyzer(
                cameraExecutor // 별도 스레드에서 분석 실행
            ) { imageProxy -> processImageProxy(imageProxy) }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(
                    this, cameraSelector, preview, analyzer
                )
            } catch (e: Exception) {
                Log.e("BarcodeScan", "카메라 실행 실패: ${e.message}")
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(this))
    }

    @SuppressLint("UnsafeOptInUsageError")
    private fun processImageProxy(imageProxy: ImageProxy) {
        if (processing) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        processing = true

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        val scanner = BarcodeScanning.getClient()

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                if (barcodes.isNotEmpty()) {
                    val barcodeValue = barcodes.first().rawValue

                    if (!barcodeValue.isNullOrEmpty()) {
                        // ✅ [중요] Context(this)를 명시적으로 전달하여 호출
                        // runOnUiThread를 사용하여 UI 스레드에서 결과 처리 (안전성 확보)
                        runOnUiThread {
                            displayProductInfo(this@BarcodeScanActivity, barcodeValue)
                        }
                    } else {
                        // 바코드 값이 비어있으면 처리 완료로 변경하여 다음 스캔 대기
                        processing = false
                    }
                } else {
                    processing = false
                }
            }
            .addOnFailureListener {
                processing = false
            }
            .addOnCompleteListener {
                // 이미지 프록시는 성공/실패 여부와 관계없이 닫아야 함
                // 여기서 닫으면 성공 시 displayProductInfo 내부의 로직과 꼬일 수 있으므로
                // 성공 리스너 내부 로직에 따라 타이밍 조절이 필요하나, 기본적으로는 여기서 닫음
                imageProxy.close()
            }
    }

    // ✅ [수정됨] Context를 인자로 받아 Gson을 사용할 때 문제없도록 함
    private fun displayProductInfo(context: Context, barcode: String) {
        val productData = getProductFromJSON(context, barcode)

        if (productData != null) {
            val name = productData["name"] as? String ?: "Unknown Product"
            val price = (productData["price"] as? Number)?.toInt() ?: 0

            // Product 객체 생성 (수량은 기본 1)
            val product = Product(name = name, price = price, count = 1)

            // 결과 반환
            val result = Intent().apply {
                putExtra("scanned_product", product)
            }
            setResult(Activity.RESULT_OK, result)
            finish()
        } else {
            // 인식된 바코드가 DB에 없을 경우 다시 스캔 허용
            processing = false
        }
    }

    // ✅ [수정됨] Context를 인자로 받아 assets 접근
    private fun getProductFromJSON(context: Context, barcode: String): Map<String, Any>? {
        return try {
            val inputStream = context.assets.open("barcodes.json")
            val jsonString = inputStream.bufferedReader().use { it.readText() }

            val type = object : TypeToken<Map<String, Map<String, Any>>>() {}.type
            val barcodeData: Map<String, Map<String, Any>> = Gson().fromJson(jsonString, type)

            barcodeData[barcode]
        } catch (e: Exception) {
            Log.e("BarcodeScan", "JSON 파싱 오류: ${e.message}")
            null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown() // 스레드 종료
    }
}