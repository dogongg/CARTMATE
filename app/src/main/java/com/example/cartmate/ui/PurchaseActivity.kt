package com.example.cartmate.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cartmate.databinding.ActivityPurchaseBinding
import com.example.cartmate.model.CartManager
import com.example.cartmate.model.Product
import com.example.cartmate.model.ProductAdapter
import java.text.DecimalFormat

class PurchaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPurchaseBinding
    private var productList = ArrayList<Product>()
    private lateinit var adapter: ProductAdapter
    private val decimalFormat = DecimalFormat("#,###")

    private val barcodeScanLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scannedProduct = result.data?.getParcelableExtra<Product>("scanned_product")

            scannedProduct?.let { product ->
                val existing = productList.find { it.name == product.name }
                if (existing != null) {
                    existing.count += product.count
                } else {
                    productList.add(product)
                }
                // 저장: 여기서도 추가했으면 바로 저장해야 함
                CartManager.saveCartItems(this, productList)

                adapter.notifyDataSetChanged()
                updateTotal()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPurchaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // onCreate에서는 어댑터 연결만 해둡니다. (데이터 로딩은 onResume으로 이동)
        adapter = ProductAdapter(productList) {
            updateTotal()
            // 수량 변경/삭제 시에도 자동 저장
            CartManager.saveCartItems(this, productList)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnScan.setOnClickListener {
            val intent = Intent(this, BarcodeScanActivity::class.java)
            barcodeScanLauncher.launch(intent)
        }

        binding.btnCheckout.setOnClickListener {
            if (productList.isEmpty()) return@setOnClickListener // 빈 장바구니 방지

            val intent = Intent(this, CheckoutActivity::class.java).apply {
                putParcelableArrayListExtra("items", productList)
            }
            startActivity(intent)
        }

        binding.btnHome.setOnClickListener {
            finish()
        }
    }

    // ★ 여기가 제일 중요합니다!
    // 화면이 다시 보일 때(앱 켰을 때, 결제 화면에서 돌아왔을 때) 실행됩니다.
    override fun onResume() {
        super.onResume()

        // 1. 리스트 초기화하고 저장소에서 새로 불러오기
        productList.clear()
        productList.addAll(CartManager.loadCartItems(this))

        // 2. 결제하고 왔으면 빈 리스트가 불러와질 것이고,
        //    아니라면 기존 리스트가 불러와질 것입니다.
        adapter.notifyDataSetChanged()
        updateTotal()
    }

    private fun updateTotal() {
        val totalCount = productList.sumOf { it.count }
        val totalPrice = productList.sumOf { it.price * it.count }

        binding.tvTotalCount.text = "총 수량: ${totalCount}개"
        binding.tvTotalPrice.text = "총 금액: ₩${decimalFormat.format(totalPrice)}"
    }
}