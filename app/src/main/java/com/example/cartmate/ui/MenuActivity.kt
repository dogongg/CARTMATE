package com.example.cartmate.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.cartmate.databinding.ActivityMenuBinding

class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 주행 시작
        binding.btnDrive.setOnClickListener {
            startActivity(Intent(this, DrivingActivity::class.java))
        }

        // 상품 구매
        binding.btnPurchase.setOnClickListener {
            startActivity(Intent(this, PurchaseActivity::class.java))
        }

        // 이용 안내
        binding.btnGuide.setOnClickListener {
            startActivity(Intent(this, UserGuideActivity::class.java))
        }

        // 상품 위치 안내
        binding.btnLocation.setOnClickListener {
            startActivity(Intent(this, ProductLocationActivity::class.java))
        }
    }
}
