package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.copyPickedUriToAppStorage
import com.example.ui.components.resolveProductImageModel
import com.example.ui.theme.EcoBadgeBg
import com.example.ui.theme.EcoBadgeInk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SellCategories = listOf("Outerwear", "Bags", "Footwear", "Blazers", "Denim")
private val SellConditions = listOf("Like New", "Vintage Mint", "Gently Used", "Good")
private val SellSizes = listOf("XS", "S", "M", "L", "One Size", "EU 39", "EU 40", "EU 42")
private val StudioPresets = listOf(
    "img_prod_jacket" to "Wool Coat",
    "img_prod_bag" to "Leather Bag",
    "img_prod_sneakers" to "Sneakers",
    "img_prod_blazer" to "Linen Blazer",
    "img_prod_denim" to "Denim"
)

@Composable
fun SellScreen(
    onPublishListing: (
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
        onComplete: (Long) -> Unit
    ) -> Unit,
    onNavigateToItem: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Outerwear") }
    var condition by remember { mutableStateOf("Like New") }
    var size by remember { mutableStateOf("M") }
    var priceText by remember { mutableStateOf("") }
    var originalPriceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var materialNotes by remember { mutableStateOf("") }
    var selectedImageKey by remember { mutableStateOf("img_prod_jacket") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    copyPickedUriToAppStorage(context, uri)
                }
                if (savedPath != null) {
                    selectedImageKey = savedPath
                }
            }
        }
    }

    val parsedPrice = priceText.toDoubleOrNull() ?: 0.0
    val parsedOriginal = originalPriceText.toDoubleOrNull() ?: 0.0
    val estimatedSavingsPct = if (parsedOriginal > parsedPrice && parsedPrice > 0.0) {
        (((parsedOriginal - parsedPrice) / parsedOriginal) * 100).toInt().coerceIn(0, 95)
    } else {
        0
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Sell Preloved",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Give quality pieces a second chapter and earn from your closet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Photo Upload & Studio Preview Card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        AsyncImage(
                            model = resolveProductImageModel(selectedImageKey),
                            contentDescription = stringResource(R.string.cd_pick_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Listing Photo Ready",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_pick_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose Photo from Gallery")
                    }

                    Text(
                        text = "Or preview with a studio backdrop:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StudioPresets) { (key, label) ->
                            val isSelected = selectedImageKey == key
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { selectedImageKey = key }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Item Details Fields
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                label = { Text("Item Title *") },
                placeholder = { Text("e.g. Vintage Cashmere Crewneck") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sell_title_input")
            )

            OutlinedTextField(
                value = brand,
                onValueChange = {
                    brand = it
                    errorMessage = null
                },
                label = { Text("Brand / Label *") },
                placeholder = { Text("e.g. Eileen Fisher, Levi's, COS") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sell_brand_input")
            )

            // Category Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleSmall
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SellCategories) { itemCat ->
                        val selected = category == itemCat
                        FilterChip(
                            selected = selected,
                            onClick = { category = itemCat },
                            label = { Text(itemCat) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // Condition Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Condition",
                    style = MaterialTheme.typography.titleSmall
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SellConditions) { itemCond ->
                        val selected = condition == itemCond
                        FilterChip(
                            selected = selected,
                            onClick = { condition = itemCond },
                            label = { Text(itemCond) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // Size Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Size",
                    style = MaterialTheme.typography.titleSmall
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SellSizes) { itemSize ->
                        val selected = size == itemSize
                        FilterChip(
                            selected = selected,
                            onClick = { size = itemSize },
                            label = { Text(itemSize) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

            // Pricing Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        errorMessage = null
                    },
                    label = { Text("Selling Price ($) *") },
                    placeholder = { Text("65") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sell_price_input")
                )

                OutlinedTextField(
                    value = originalPriceText,
                    onValueChange = {
                        originalPriceText = it.filter { ch -> ch.isDigit() || ch == '.' }
                    },
                    label = { Text("Orig. Retail ($)") },
                    placeholder = { Text("180") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sell_original_price_input")
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Story & Fit Notes") },
                placeholder = { Text("Describe fabric feel, measurements, or any minor wear…") },
                minLines = 3,
                maxLines = 5,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sell_description_input")
            )

            OutlinedTextField(
                value = materialNotes,
                onValueChange = { materialNotes = it },
                label = { Text("Material / Care Tag") },
                placeholder = { Text("e.g. 100% Organic Cotton • Cold wash") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            )

            // Impact Preview Banner
            Surface(
                color = EcoBadgeBg,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        tint = EcoBadgeInk
                    )
                    Text(
                        text = if (estimatedSavingsPct > 0) {
                            "Buyers save $estimatedSavingsPct% off retail & keep ~6.5–9.8 kg CO2e out of landfills."
                        } else {
                            "Listing preloved pieces extends garment lifespan by 2.2 years on average."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = EcoBadgeInk
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val priceVal = priceText.toDoubleOrNull()
                    when {
                        title.isBlank() -> errorMessage = "Please enter an item title."
                        brand.isBlank() -> errorMessage = "Please enter a brand or label."
                        priceVal == null || priceVal <= 0.0 -> errorMessage = "Please enter a valid selling price."
                        else -> {
                            val origVal = (originalPriceText.toDoubleOrNull() ?: (priceVal * 2.2))
                                .coerceAtLeast(priceVal)
                            val descVal = description.ifBlank {
                                "Carefully kept $condition $category piece from $brand. Ready for a second wardrobe."
                            }
                            onPublishListing(
                                title,
                                brand,
                                category,
                                condition,
                                size,
                                priceVal,
                                origVal,
                                descVal,
                                materialNotes,
                                selectedImageKey
                            ) { createdId ->
                                title = ""
                                brand = ""
                                priceText = ""
                                originalPriceText = ""
                                description = ""
                                materialNotes = ""
                                onNavigateToItem(createdId)
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("sell_publish_button")
            ) {
                Text(
                    text = "Publish to ReZI Archive",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
