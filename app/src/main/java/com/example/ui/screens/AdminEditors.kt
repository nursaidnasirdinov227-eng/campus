package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.Advantage
import com.example.data.model.Course
import com.example.data.model.GalleryItem
import com.example.ui.components.AcademyMediaImage
import com.example.util.MediaStorageHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CourseEditorDialog(
    initial: Course,
    onDismiss: () -> Unit,
    onSave: (Course) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(initial.title) }
    var shortDesc by remember { mutableStateOf(initial.shortDescription) }
    var fullDesc by remember { mutableStateOf(initial.fullDescription) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl) }
    var imageBase64 by remember { mutableStateOf(initial.imageBase64) }
    var priceText by remember { mutableStateOf(initial.priceText) }
    var durationText by remember { mutableStateOf(initial.durationText) }
    var scheduleText by remember { mutableStateOf(initial.scheduleText) }
    var ageGroupText by remember { mutableStateOf(initial.ageGroupText) }
    var iconKey by remember { mutableStateOf(initial.iconKey.ifBlank { "code" }) }
    var displayOrderText by remember { mutableStateOf(initial.displayOrder.toString()) }
    var published by remember { mutableStateOf(initial.published) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.encodeImageUriToBase64(context, uri).fold(
                    onSuccess = { encoded ->
                        imageBase64 = encoded
                        mediaError = null
                    },
                    onFailure = { err ->
                        mediaError = err.localizedMessage ?: "Rasmni qayta ishlashda xatolik"
                    }
                )
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial.id.isBlank()) "Yangi kurs qo'shish" else "Kursni tahrirlash",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (imageBase64.isNotBlank() || imageUrl.isNotBlank()) {
                    AcademyMediaImage(
                        imageUrl = imageUrl,
                        imageBase64 = imageBase64,
                        iconKey = iconKey,
                        contentDescription = title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.small)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Rasm yuklash")
                    }
                    if (imageBase64.isNotBlank()) {
                        IconButton(onClick = { imageBase64 = "" }) {
                            Icon(Icons.Rounded.Delete, "Rasmni olib tashlash")
                        }
                    }
                }
                mediaError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Yoki rasm havolasi (https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Kurs nomi *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shortDesc,
                    onValueChange = { shortDesc = it },
                    label = { Text("Qisqa tavsif *") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fullDesc,
                    onValueChange = { fullDesc = it },
                    label = { Text("Batafsil ma'lumot") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Yo'nalish belgisi", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("code" to "Kod", "robotics" to "Robot", "design" to "Dizayn", "ai" to "AI").forEach { (key, label) ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Davomiyligi (ixtiyoriy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = scheduleText,
                    onValueChange = { scheduleText = it },
                    label = { Text("Dars jadvali (ixtiyoriy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageGroupText,
                    onValueChange = { ageGroupText = it },
                    label = { Text("Yosh toifasi (ixtiyoriy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Narxi (ixtiyoriy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = displayOrderText,
                    onValueChange = { displayOrderText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Tartib raqami") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saytda chop etish", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = published, onCheckedChange = { published = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            shortDescription = shortDesc,
                            fullDescription = fullDesc,
                            imageUrl = imageUrl,
                            imageBase64 = imageBase64,
                            priceText = priceText,
                            durationText = durationText,
                            scheduleText = scheduleText,
                            ageGroupText = ageGroupText,
                            iconKey = iconKey,
                            displayOrder = displayOrderText.toLongOrNull() ?: 0L,
                            published = published
                        )
                    )
                },
                enabled = title.isNotBlank() && shortDesc.isNotBlank()
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GalleryEditorDialog(
    initial: GalleryItem,
    onDismiss: () -> Unit,
    onSave: (GalleryItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val today = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()) }

    var title by remember { mutableStateOf(initial.title) }
    var description by remember { mutableStateOf(initial.description) }
    var category by remember { mutableStateOf(initial.category.ifBlank { "Dasturlash" }) }
    var mediaType by remember { mutableStateOf(initial.mediaType.ifBlank { "photo" }) }
    var mediaUrl by remember { mutableStateOf(initial.mediaUrl) }
    var mediaBase64 by remember { mutableStateOf(initial.mediaBase64) }
    var publishedDateText by remember { mutableStateOf(initial.publishedDateText.ifBlank { today }) }
    var published by remember { mutableStateOf(initial.published) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.encodeImageUriToBase64(context, uri).fold(
                    onSuccess = { encoded ->
                        mediaBase64 = encoded
                        mediaType = "photo"
                        mediaError = null
                    },
                    onFailure = { err ->
                        mediaError = err.localizedMessage ?: "Rasm yuklashda xatolik"
                    }
                )
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.persistVideoUriLocally(context, uri).fold(
                    onSuccess = { videoRes ->
                        mediaUrl = videoRes.localUriString
                        mediaBase64 = videoRes.thumbnailBase64
                        mediaType = "video"
                        mediaError = null
                    },
                    onFailure = { err ->
                        mediaError = err.localizedMessage ?: "Video yuklashda xatolik"
                    }
                )
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial.id.isBlank()) "Yangi galereya lavhasi" else "Lavhani tahrirlash",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Media turi", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mediaType == "photo",
                        onClick = { mediaType = "photo" },
                        label = { Text("Rasm") }
                    )
                    FilterChip(
                        selected = mediaType == "video",
                        onClick = { mediaType = "video" },
                        label = { Text("Video") }
                    )
                }

                if (mediaType == "photo") {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Qurilmadan rasm yuklash")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.VideoLibrary, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Qurilmadan video yuklash")
                    }
                }

                if (mediaBase64.isNotBlank() || (mediaType == "photo" && mediaUrl.isNotBlank())) {
                    AcademyMediaImage(
                        imageUrl = if (mediaType == "photo") mediaUrl else "",
                        imageBase64 = mediaBase64,
                        contentDescription = title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.small)
                    )
                }

                mediaError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = {
                        Text(
                            if (mediaType == "video") "Video havolasi (YouTube / MP4)"
                            else "Yoki rasm havolasi (https://...)"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Sarlavha *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Tavsif / izoh") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kategoriya", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Dasturlash", "Robototexnika", "Grafik dizayn", "Sun'iy intellekt", "Tadbirlar").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                OutlinedTextField(
                    value = publishedDateText,
                    onValueChange = { publishedDateText = it },
                    label = { Text("Sana (masalan, $today)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Public galereyada ko'rsatish", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = published, onCheckedChange = { published = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            description = description,
                            category = category,
                            mediaType = mediaType,
                            mediaUrl = mediaUrl,
                            mediaBase64 = mediaBase64,
                            publishedDateText = publishedDateText,
                            published = published
                        )
                    )
                },
                enabled = title.isNotBlank() && category.isNotBlank() &&
                    (mediaBase64.isNotBlank() || mediaUrl.isNotBlank())
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvantageEditorDialog(
    initial: Advantage,
    onDismiss: () -> Unit,
    onSave: (Advantage) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var description by remember { mutableStateOf(initial.description) }
    var iconKey by remember { mutableStateOf(initial.iconKey.ifBlank { "school" }) }
    var orderText by remember { mutableStateOf(initial.displayOrder.toString()) }
    var published by remember { mutableStateOf(initial.published) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial.id.isBlank()) "Yangi afzallik" else "Afzallikni tahrirlash",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Sarlavha *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Tavsif *") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Ikonka", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("school" to "Ta'lim", "build" to "Amaliyot", "lightbulb" to "Kreativ", "rocket" to "Loyiha").forEach { (key, label) ->
                        FilterChip(selected = iconKey == key, onClick = { iconKey = key }, label = { Text(label) })
                    }
                }
                OutlinedTextField(
                    value = orderText,
                    onValueChange = { orderText = it.filter { c -> c.isDigit() } },
                    label = { Text("Tartib raqami") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Chop etish", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = published, onCheckedChange = { published = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            description = description,
                            iconKey = iconKey,
                            displayOrder = orderText.toLongOrNull() ?: 0L,
                            published = published
                        )
                    )
                },
                enabled = title.isNotBlank() && description.isNotBlank()
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("O'chirish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}
