package com.example.data

import kotlinx.coroutines.flow.Flow

class ReziRepository(private val dao: ReziDao) {
    val availableItems: Flow<List<PrelovedItemEntity>> = dao.observeAvailableItems()
    val wishlistedItems: Flow<List<PrelovedItemEntity>> = dao.observeWishlistedItems()
    val bagItems: Flow<List<PrelovedItemEntity>> = dao.observeBagItems()
    val userListings: Flow<List<PrelovedItemEntity>> = dao.observeUserListings()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()

    fun observeItem(itemId: Long): Flow<PrelovedItemEntity?> = dao.observeItemById(itemId)

    suspend fun ensureSeeded() {
        if (dao.getItemCount() == 0) {
            dao.insertItems(ReziSeedData.initialItems())
        }
    }

    suspend fun setWishlist(itemId: Long, wishlisted: Boolean) {
        dao.updateWishlist(itemId, wishlisted)
    }

    suspend fun setInBag(itemId: Long, inBag: Boolean) {
        dao.updateBag(itemId, inBag)
    }

    suspend fun publishListing(item: PrelovedItemEntity): Long {
        return dao.insertItem(item)
    }

    suspend fun deleteListing(itemId: Long) {
        dao.deleteUserListing(itemId)
    }

    suspend fun placeOrder(
        bagItems: List<PrelovedItemEntity>,
        totalAmount: Double,
        shippingAddress: String,
        paymentMethod: String
    ): OrderEntity {
        val summary = when (bagItems.size) {
            0 -> ""
            1 -> bagItems.first().title
            else -> "${bagItems.first().title} + ${bagItems.size - 1} more"
        }
        val co2Total = bagItems.sumOf { it.co2SavedKg }
        val orderNumber = "RZ-${(100000..999999).random()}"
        val order = OrderEntity(
            orderNumber = orderNumber,
            itemSummary = summary,
            itemCount = bagItems.size,
            totalAmount = totalAmount,
            shippingAddress = shippingAddress,
            paymentMethod = paymentMethod,
            status = "Confirmed",
            co2SavedKg = co2Total
        )
        dao.insertOrder(order)
        dao.markItemsSold(bagItems.map { it.id })
        return order
    }
}
