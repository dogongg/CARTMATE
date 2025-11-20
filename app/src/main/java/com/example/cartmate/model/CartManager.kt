package com.example.cartmate.model

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object CartManager {
    private const val PREF_NAME = "cart_pref"
    private const val KEY_ITEMS = "cart_items"

    // 저장하기
    fun saveCartItems(context: Context, items: ArrayList<Product>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val gson = Gson()
        val jsonString = gson.toJson(items)
        editor.putString(KEY_ITEMS, jsonString)
        editor.apply()
    }

    // 불러오기
    fun loadCartItems(context: Context): ArrayList<Product> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val jsonString = prefs.getString(KEY_ITEMS, null)

        return if (jsonString != null) {
            val gson = Gson()
            val type = object : TypeToken<ArrayList<Product>>() {}.type
            gson.fromJson(jsonString, type)
        } else {
            ArrayList()
        }
    }

    // ★ 장바구니 비우기 (결제 화면 진입 시 사용)
    fun clearCart(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}