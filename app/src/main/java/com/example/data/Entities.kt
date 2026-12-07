package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "preloved_items")
data class PrelovedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val brand: String,
    val category: String,
    val condition: String,
    val size: String,
    val price: Double,
    val originalPrice: Double,
    val description: String,
    val materialNotes: String,
    val sellerName: String,
    val sellerHandle: String,
    val sellerRating: Double,
    val location: String,
    val imageKey: String,
    val isWishlisted: Boolean = false,
    val isInBag: Boolean = false,
    val isFeatured: Boolean = false,
    val isUserListed: Boolean = false,
    val isSold: Boolean = false,
    val co2SavedKg: Double = 6.5,
    val createdAt: Long = System.currentTimeMillis()
) {
    val discountPercent: Int
        get() = if (originalPrice > price && originalPrice > 0.0) {
            (((originalPrice - price) / originalPrice) * 100).toInt().coerceIn(5, 90)
        } else {
            0
        }
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val itemSummary: String,
    val itemCount: Int,
    val totalAmount: Double,
    val shippingAddress: String,
    val paymentMethod: String,
    val status: String,
    val co2SavedKg: Double,
    val createdAt: Long = System.currentTimeMillis()
)
