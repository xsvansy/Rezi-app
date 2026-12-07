package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.OrderEntity
import com.example.data.PrelovedItemEntity
import com.example.data.ReziRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SortOption(val label: String) {
    CURATED("Curated"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    SAVINGS("Biggest Savings")
}

data class FilterState(
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedCondition: String = "All",
    val sortOption: SortOption = SortOption.CURATED
)

data class ReziUiState(
    val allItems: List<PrelovedItemEntity> = emptyList(),
    val filteredItems: List<PrelovedItemEntity> = emptyList(),
    val featuredItems: List<PrelovedItemEntity> = emptyList(),
    val wishlistedItems: List<PrelovedItemEntity> = emptyList(),
    val bagItems: List<PrelovedItemEntity> = emptyList(),
    val userListings: List<PrelovedItemEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedCondition: String = "All",
    val sortOption: SortOption = SortOption.CURATED,
    val bagSubtotal: Double = 0.0,
    val buyerProtectionFee: Double = 0.0,
    val shippingFee: Double = 0.0,
    val bagTotal: Double = 0.0,
    val bagCo2SavedKg: Double = 0.0,
    val totalEcoCo2SavedKg: Double = 0.0,
    val lastPlacedOrder: OrderEntity? = null,
    val isLoading: Boolean = true
)

class ReziViewModel(
    private val repository: ReziRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())
    private val lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
    private val isSeeded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.ensureSeeded()
            }
            isSeeded.value = true
        }
    }

    private val marketplaceCollectionsFlow = combine(
        repository.availableItems,
        repository.wishlistedItems,
        repository.bagItems,
        repository.userListings,
        repository.orders
    ) { available, wishlisted, bag, userListings, orders ->
        MarketplaceCollections(available, wishlisted, bag, userListings, orders)
    }

    val uiState: StateFlow<ReziUiState> = combine(
        marketplaceCollectionsFlow,
        filterState,
        lastPlacedOrder,
        isSeeded
    ) { collections, filters, recentOrder, seeded ->
        val query = filters.searchQuery.trim().lowercase()
        val filtered = collections.available
            .filter { item ->
                val matchesCategory = filters.selectedCategory == "All" ||
                    item.category.equals(filters.selectedCategory, ignoreCase = true)
                val matchesCondition = filters.selectedCondition == "All" ||
                    item.condition.equals(filters.selectedCondition, ignoreCase = true)
                val matchesQuery = query.isEmpty() ||
                    item.title.lowercase().contains(query) ||
                    item.brand.lowercase().contains(query) ||
                    item.category.lowercase().contains(query) ||
                    item.description.lowercase().contains(query)
                matchesCategory && matchesCondition && matchesQuery
            }
            .let { list ->
                when (filters.sortOption) {
                    SortOption.CURATED -> list.sortedWith(
                        compareByDescending<PrelovedItemEntity> { it.isFeatured }
                            .thenByDescending { it.createdAt }
                    )
                    SortOption.PRICE_LOW -> list.sortedBy { it.price }
                    SortOption.PRICE_HIGH -> list.sortedByDescending { it.price }
                    SortOption.SAVINGS -> list.sortedByDescending { it.discountPercent }
                }
            }

        val subtotal = collections.bag.sumOf { it.price }
        val protection = if (collections.bag.isNotEmpty()) 2.50 else 0.0
        val shipping = when {
            collections.bag.isEmpty() -> 0.0
            subtotal >= 75.0 -> 0.0
            else -> 5.0
        }
        val total = subtotal + protection + shipping
        val bagCo2 = collections.bag.sumOf { it.co2SavedKg }
        val ordersCo2 = collections.orders.sumOf { it.co2SavedKg }
        val listedCo2 = collections.userListings.sumOf { it.co2SavedKg }

        ReziUiState(
            allItems = collections.available,
            filteredItems = filtered,
            featuredItems = collections.available.filter { it.isFeatured },
            wishlistedItems = collections.wishlisted,
            bagItems = collections.bag,
            userListings = collections.userListings,
            orders = collections.orders,
            searchQuery = filters.searchQuery,
            selectedCategory = filters.selectedCategory,
            selectedCondition = filters.selectedCondition,
            sortOption = filters.sortOption,
            bagSubtotal = subtotal,
            buyerProtectionFee = protection,
            shippingFee = shipping,
            bagTotal = total,
            bagCo2SavedKg = bagCo2,
            totalEcoCo2SavedKg = ordersCo2 + listedCo2,
            lastPlacedOrder = recentOrder,
            isLoading = !seeded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReziUiState()
    )

    fun observeItem(itemId: Long): Flow<PrelovedItemEntity?> = repository.observeItem(itemId)

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelect(category: String) {
        filterState.update { it.copy(selectedCategory = category) }
    }

    fun onConditionSelect(condition: String) {
        filterState.update { it.copy(selectedCondition = condition) }
    }

    fun onSortSelect(sortOption: SortOption) {
        filterState.update { it.copy(sortOption = sortOption) }
    }

    fun resetFilters() {
        filterState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = "All",
                selectedCondition = "All",
                sortOption = SortOption.CURATED
            )
        }
    }

    fun toggleWishlist(itemId: Long, currentlyWishlisted: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.setWishlist(itemId, !currentlyWishlisted)
            }
        }
    }

    fun setInBag(itemId: Long, inBag: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.setInBag(itemId, inBag)
            }
        }
    }

    fun publishListing(
        title: String,
        brand: String,
        category: String,
        condition: String,
        size: String,
        price: Double,
        originalPrice: Double,
        description: String,
        materialNotes: String,
        imageKey: String,
        onPublished: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val co2Estimate = when (category) {
                "Outerwear", "Denim" -> 9.8
                "Blazers" -> 6.8
                "Bags" -> 7.2
                "Footwear" -> 5.4
                else -> 6.0
            }
            val newId = withContext(Dispatchers.IO) {
                repository.publishListing(
                    PrelovedItemEntity(
                        title = title.trim(),
                        brand = brand.trim(),
                        category = category,
                        condition = condition,
                        size = size.trim().ifEmpty { "One Size" },
                        price = price,
                        originalPrice = originalPrice.coerceAtLeast(price),
                        description = description.trim(),
                        materialNotes = materialNotes.trim().ifEmpty { "Authenticated by Seller" },
                        sellerName = "You",
                        sellerHandle = "@rezi_member",
                        sellerRating = 5.0,
                        location = "Local Closet",
                        imageKey = imageKey,
                        isFeatured = true,
                        isUserListed = true,
                        co2SavedKg = co2Estimate
                    )
                )
            }
            onPublished(newId)
        }
    }

    fun deleteUserListing(itemId: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteListing(itemId)
            }
        }
    }

    fun placeOrder(shippingAddress: String, paymentMethod: String) {
        val currentState = uiState.value
        if (currentState.bagItems.isEmpty()) return
        viewModelScope.launch {
            val order = withContext(Dispatchers.IO) {
                repository.placeOrder(
                    bagItems = currentState.bagItems,
                    totalAmount = currentState.bagTotal,
                    shippingAddress = shippingAddress.trim(),
                    paymentMethod = paymentMethod
                )
            }
            lastPlacedOrder.value = order
        }
    }

    fun dismissOrderConfirmation() {
        lastPlacedOrder.value = null
    }

    private data class MarketplaceCollections(
        val available: List<PrelovedItemEntity>,
        val wishlisted: List<PrelovedItemEntity>,
        val bag: List<PrelovedItemEntity>,
        val userListings: List<PrelovedItemEntity>,
        val orders: List<OrderEntity>
    )
}

class ReziViewModelFactory(
    private val repository: ReziRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReziViewModel::class.java)) {
            return ReziViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
