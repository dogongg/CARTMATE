package com.example.cartmate.ui

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cartmate.databinding.ActivityCheckoutBinding
import com.example.cartmate.model.CartManager // ★ 추가: 저장소 관리자
import com.example.cartmate.model.Product
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productList = intent.getParcelableArrayListExtra<Product>("items") ?: arrayListOf()

        if (productList.isEmpty()) {
            Toast.makeText(this, "결제할 상품 목록을 가져오지 못했습니다.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // ★ 핵심 코드 추가: 결제 화면에 들어왔으니 저장소를 깨끗이 비웁니다!
        // 이제 앱을 껐다 켜거나 뒤로 돌아가면 빈 장바구니가 됩니다.
        CartManager.clearCart(this)

        // 총 금액 계산 및 텍스트 생성
        val totalAmount = productList.sumOf { it.price * it.count }
        val summaryText = buildSummaryText(productList, totalAmount)
        val qrContent = buildQrContent(totalAmount)

        // QR 코드 생성
        val bitmap = createQrCode(qrContent)
        if (bitmap != null) {
            binding.ivQr.setImageBitmap(bitmap)
        } else {
            Toast.makeText(this, "QR 코드 생성에 실패했습니다.", Toast.LENGTH_LONG).show()
        }

        // 텍스트 요약 표시
        binding.tvSummary.text = summaryText

        // 닫기 버튼
        binding.btnClose.setOnClickListener {
            finish()
        }
    }

    private fun createQrCode(content: String): Bitmap? {
        return try {
            val barcodeEncoder = BarcodeEncoder()
            barcodeEncoder.encodeBitmap(content, BarcodeFormat.QR_CODE, 400, 400)
        } catch (e: Exception) {
            Log.e("CheckoutActivity", "QR 코드 생성 오류: ${e.message}")
            null
        }
    }

    private fun buildQrContent(total: Int): String {
        return "CARTMATE_PAYMENT|AMOUNT:$total"
    }

    private fun buildSummaryText(products: List<Product>, total: Int): String {
        val sb = StringBuilder()
        products.forEachIndexed { index, product ->
            val line = "${index + 1}. ${product.name} (${product.count}개) - ₩${product.price * product.count}"
            sb.append(line).append("\n")
        }
        sb.append("\n총 합계: ₩$total")
        return sb.toString()
    }
}