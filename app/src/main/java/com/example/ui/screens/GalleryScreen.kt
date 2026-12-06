package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GalleryItem
import com.example.data.model.UiState
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.ImageLightboxDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.RoyalBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GalleryScreen(
    galleryState: UiState<List<GalleryItem>>,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMediaType by remember { mutableStateOf("all") } // all, photo, video
    var selectedCategory by remember { mutableStateOf("Barchasi") }
    var activePhotoItem by remember { mutableStateOf<GalleryItem?>(null) }
    var activeVideoItem by remember { mutableStateOf<GalleryItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (galleryState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = galleryState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is UiState.Success -> {
                val allItems = galleryState.data
                val categories = remember(allItems) {
                    listOf("Barchasi") + allItems.map { it.category }.filter { it.isNotBlank() }.distinct()
                }
                val filteredItems = remember(allItems, selectedMediaType, selectedCategory) {
                    allItems.filter { item ->
                        val typeMatch = selectedMediaType == "all" || item.mediaType == selectedMediaType
                        val catMatch = selectedCategory == "Barchasi" || item.category == selectedCategory
                        typeMatch && catMatch
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        SectionHeader(
                            eyebrow = "Akademiya hayoti",
                            title = "Dars jarayonidan lavhalar",
                            subtitle = "Campus IT Academy darslari, amaliy mashg'ulotlar va loyihalar taqdimotidan real foto hamda videolar."
                        )
                    }

                    // Media type + Category filters
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GalleryFilterPill(
                                    label = "Barchasi",
                                    selected = selectedMediaType == "all",
                                    onClick = { selectedMediaType = "all" }
                                )
                                GalleryFilterPill(
                                    label = "Rasmlar",
                                    selected = selectedMediaType == "photo",
                                    icon = Icons.Rounded.PhotoCamera,
                                    onClick = { selectedMediaType = "photo" }
                                )
                                GalleryFilterPill(
                                    label = "Videolar",
                                    selected = selectedMediaType == "video",
                                    icon = Icons.Rounded.Videocam,
                                    onClick = { selectedMediaType = "video" }
                                )
                            }

                            if (categories.size > 1) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    categories.forEach { category ->
                                        FilterChip(
                                            selected = selectedCategory == category,
                                            onClick = { selectedCategory = category },
                                            label = { Text(category) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredItems.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = if (allItems.isEmpty()) {
                                            "Hozircha dars jarayonidan lavhalar joylanmagan"
                                        } else {
                                            "Tanlangan filtr bo'yicha lavhalar topilmadi"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Admin panel orqali yangi foto yoki video qo'shib chop etilganda, bu yerda darhol ko'rinadi.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(onClick = onOpenAdmin) {
                                        Text("Admin panelga o'tish")
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredItems, key = { it.id }) { item ->
                            GalleryPostCard(
                                item = item,
                                onClick = {
                                    if (item.mediaType == "video") {
                                        activeVideoItem = item
                                    } else {
                                        activePhotoItem = item
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    activePhotoItem?.let { item ->
        ImageLightboxDialog(item = item, onDismiss = { activePhotoItem = null })
    }
    activeVideoItem?.let { item ->
        VideoPlayerDialog(item = item, onDismiss = { activeVideoItem = null })
    }
}

@Composable
private fun GalleryFilterPill(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        },
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DeepNavy,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = CyanAccent
        )
    )
}

@Composable
private fun GalleryPostCard(
    item: GalleryItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("gallery_card_${item.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                AcademyMediaImage(
                    imageUrl = if (item.mediaType == "photo") item.mediaUrl else "",
                    imageBase64 = item.mediaBase64,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                if (item.mediaType == "video") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepNavy.copy(alpha = 0.38f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = RoyalBlue,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(id = R.string.cd_play_video),
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
                Surface(
                    color = DeepNavy.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    color = if (item.mediaType == "video") RoyalBlue else Color.White.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (item.mediaType == "video") Icons.Rounded.Videocam else Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            tint = if (item.mediaType == "video") Color.White else DeepNavy,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (item.mediaType == "video") "Video" else "Foto",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.mediaType == "video") Color.White else DeepNavy
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (item.publishedDateText.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.publishedDateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (item.description.isNotBlank()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
