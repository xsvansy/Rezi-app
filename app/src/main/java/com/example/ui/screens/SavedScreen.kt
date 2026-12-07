package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PrelovedItemEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PrelovedItemCard

@Composable
fun SavedScreen(
    wishlistedItems: List<PrelovedItemEntity>,
    onItemClick: (Long) -> Unit,
    onWishlistToggle: (Long, Boolean) -> Unit,
    onMoveToBag: (Long) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 14.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Saved Archive",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (wishlistedItems.isEmpty()) {
                        "Curate pieces you love before they sell"
                    } else {
                        "${wishlistedItems.size} preloved pieces on your wishlist"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (wishlistedItems.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyStateView(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = stringResource(R.string.empty_saved_title),
                    subtitle = stringResource(R.string.empty_saved_body),
                    ctaLabel = "Discover Archive",
                    onCtaClick = onExploreClick
                )
            }
        } else {
            items(wishlistedItems, key = { it.id }) { item ->
                PrelovedItemCard(
                    item = item,
                    onClick = { onItemClick(item.id) },
                    onWishlistClick = { onWishlistToggle(item.id, item.isWishlisted) },
                    actionLabel = if (item.isInBag) "In Bag" else "Move to Bag",
                    onActionClick = {
                        if (!item.isInBag) onMoveToBag(item.id)
                    }
                )
            }
        }
    }
}
