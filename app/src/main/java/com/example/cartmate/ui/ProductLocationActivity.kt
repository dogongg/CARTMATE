package com.example.cartmate.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.cartmate.databinding.ActivityProductLocationBinding
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

class ProductLocationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductLocationBinding
    private lateinit var productData: JSONObject
    private lateinit var productKeys: List<String>   // 🔥 keys() 를 리스트로 저장

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadProductData()
        setupSearch()
        setupHomeButton()
    }

    private fun loadProductData() {
        val inputStream = assets.open("product_locations.json")
        val jsonString = BufferedReader(InputStreamReader(inputStream)).use { it.readText() }

        productData = JSONObject(jsonString)

        // 🔥 안전하게 keys 리스트 생성 (문제 해결 핵심)
        productKeys = productData.keys().asSequence().toList()
    }

    private fun setupHomeButton() {
        binding.btnHome.setOnClickListener { finish() }
    }

    private fun setupSearch() {
        binding.editSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()

                if (query.isEmpty()) {
                    binding.resultCard.visibility = View.GONE
                    return
                }

                val key = findProductKey(query)

                if (key != null) {
                    val item = productData.getJSONObject(key)
                    val zone = item.getString("zone")
                    val row = item.getString("row")
                    val shelf = item.getString("shelf")

                    binding.tvProductName.text = key
                    binding.tvLocation.text = "$zone • $row • $shelf"
                    binding.resultCard.visibility = View.VISIBLE
                } else {
                    binding.resultCard.visibility = View.GONE
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    /** 부분 검색 가능하게 하는 함수 */
    private fun findProductKey(query: String): String? {
        val lowerQuery = query.lowercase()

        for (key in productKeys) {    // 🔥 keys() 대신 리스트 사용
            if (key.lowercase().contains(lowerQuery)) {
                return key
            }
        }
        return null
    }
}
