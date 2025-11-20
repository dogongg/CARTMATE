package com.example.cartmate.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Product(
    val name: String,
    val price: Int,
    var count: Int = 1   // 기본 1개
) : Parcelable
