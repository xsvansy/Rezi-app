package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReziDao {
    @Query("SELECT * FROM preloved_items WHERE isSold = 0 ORDER BY isFeatured DESC, createdAt DESC")
    fun observeAvailableItems(): Flow<List<PrelovedItemEntity>>

    @Query("SELECT * FROM preloved_items WHERE id = :itemId")
    fun observeItemById(itemId: Long): Flow<PrelovedItemEntity?>

    @Query("SELECT * FROM preloved_items WHERE isWishlisted = 1 AND isSold = 0 ORDER BY createdAt DESC")
    fun observeWishlistedItems(): Flow<List<PrelovedItemEntity>>

    @Query("SELECT * FROM preloved_items WHERE isInBag = 1 AND isSold = 0 ORDER BY createdAt DESC")
    fun observeBagItems(): Flow<List<PrelovedItemEntity>>

    @Query("SELECT * FROM preloved_items WHERE isUserListed = 1 ORDER BY createdAt DESC")
    fun observeUserListings(): Flow<List<PrelovedItemEntity>>

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM preloved_items")
    suspend fun getItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<PrelovedItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: PrelovedItemEntity): Long

    @Query("UPDATE preloved_items SET isWishlisted = :wishlisted WHERE id = :itemId")
    suspend fun updateWishlist(itemId: Long, wishlisted: Boolean)

    @Query("UPDATE preloved_items SET isInBag = :inBag WHERE id = :itemId")
    suspend fun updateBag(itemId: Long, inBag: Boolean)

    @Query("UPDATE preloved_items SET isSold = 1, isInBag = 0, isWishlisted = 0 WHERE id IN (:itemIds)")
    suspend fun markItemsSold(itemIds: List<Long>)

    @Query("DELETE FROM preloved_items WHERE id = :itemId AND isUserListed = 1")
    suspend fun deleteUserListing(itemId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long
}
