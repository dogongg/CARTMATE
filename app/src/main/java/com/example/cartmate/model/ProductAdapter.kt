package com.example.cartmate.model

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cartmate.databinding.ListItemBarcodeBinding // 이름 확인: list_item_barcode.xml
import java.text.DecimalFormat

class ProductAdapter(
    private val items: ArrayList<Product>,
    private val onItemChanged: () -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val decimalFormat = DecimalFormat("#,###")

    inner class ProductViewHolder(private val binding: ListItemBarcodeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.tvName.text = product.name

            // 1. 개당 단가 표시
            binding.tvPrice.text = "개당 ₩${decimalFormat.format(product.price)}"

            // 2. ★ 총 금액 계산 (단가 * 수량)
            val totalItemPrice = product.price * product.count
            binding.tvTotalPrice.text = "₩${decimalFormat.format(totalItemPrice)}"

            binding.tvQuantity.text = "${product.count}"

            // 마이너스 버튼
            binding.btnMinus.setOnClickListener {
                if (product.count > 1) {
                    product.count--
                    notifyItemChanged(adapterPosition) // 해당 줄만 갱신
                    onItemChanged() // 전체 합계 갱신
                }
            }

            // 플러스 버튼
            binding.btnPlus.setOnClickListener {
                product.count++
                notifyItemChanged(adapterPosition) // 해당 줄만 갱신
                onItemChanged() // 전체 합계 갱신
            }

            // 삭제 버튼
            binding.btnDelete.setOnClickListener {
                items.removeAt(adapterPosition)
                notifyDataSetChanged()
                onItemChanged()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ListItemBarcodeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}