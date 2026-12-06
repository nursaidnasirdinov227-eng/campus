package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AcademyStat
import com.example.data.model.GalleryItem
import com.example.data.model.SiteSettings
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyLight
import com.example.ui.theme.RoyalBlue
import com.example.util.MediaStorageHelper

@Composable
fun CampusLogoMark(
    modifier: Modifier = Modifier,
    lightText: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = RoundedCornerShape(10.dp),
            color = DeepNavy
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_campus_logo_fg),
                contentDescription = stringResource(id = R.string.cd_academy_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "CAMPUS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (lightText) Color.White else MaterialTheme.colorScheme.primary
            )
            Text(
                text = "IT ACADEMY",
                style = MaterialTheme.typography.labelSmall,
                color = if (lightText) CyanAccent else MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50.dp)
        ) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun iconForKey(iconKey: String): ImageVector {
    return when (iconKey.lowercase()) {
        "code", "programming" -> Icons.Rounded.Code
        "robotics", "robot" -> Icons.Rounded.PrecisionManufacturing
        "design", "brush" -> Icons.Rounded.Brush
        "ai", "spark" -> Icons.Rounded.AutoAwesome
        "build", "practical" -> Icons.Rounded.Build
        "lightbulb", "creative" -> Icons.Rounded.Lightbulb
        "rocket", "projects" -> Icons.Rounded.RocketLaunch
        else -> Icons.Rounded.School
    }
}

@Composable
fun AiNeuralIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(DeepNavy, DeepNavyLight, RoyalBlue)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val nodesLeft = listOf(
                Offset(w * 0.22f, h * 0.28f),
                Offset(w * 0.22f, h * 0.52f),
                Offset(w * 0.22f, h * 0.76f)
            )
            val nodesMid = listOf(
                Offset(w * 0.50f, h * 0.22f),
                Offset(w * 0.50f, h * 0.50f),
                Offset(w * 0.50f, h * 0.78f)
            )
            val nodesRight = listOf(
                Offset(w * 0.78f, h * 0.36f),
                Offset(w * 0.78f, h * 0.64f)
            )

            // Draw neural connections
            nodesLeft.forEach { a ->
                nodesMid.forEach { b ->
                    drawLine(
                        color = CyanAccent.copy(alpha = 0.42f),
                        start = a,
                        end = b,
                        strokeWidth = 3f
                    )
                }
            }
            nodesMid.forEach { b ->
                nodesRight.forEach { c ->
                    drawLine(
                        color = Color.White.copy(alpha = 0.35f),
                        start = b,
                        end = c,
                        strokeWidth = 3f
                    )
                }
            }

            // Concentric pulse around center
            drawCircle(
                color = CyanAccent.copy(alpha = 0.16f),
                radius = h * 0.36f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = 2.5f)
            )

            // Draw nodes
            (nodesLeft + nodesMid + nodesRight).forEachIndexed { idx, pt ->
                drawCircle(
                    color = if (idx % 2 == 0) CyanAccent else Color.White,
                    radius = 12f,
                    center = pt
                )
                drawCircle(
                    color = DeepNavy,
                    radius = 5f,
                    center = pt
                )
            }
        }
        Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AI & Machine Learning",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AcademyMediaImage(
    imageUrl: String,
    imageBase64: String,
    iconKey: String = "default",
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(imageBase64) {
        MediaStorageHelper.decodeBase64ToBitmap(imageBase64)
    }

    when {
        bitmap != null -> {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        imageUrl.isNotBlank() && (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("file://") || imageUrl.startsWith("content://")) -> {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        iconKey == "code" -> {
            Image(
                painter = painterResource(id = R.drawable.img_course_programming),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        iconKey == "robotics" -> {
            Image(
                painter = painterResource(id = R.drawable.img_course_robotics),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        iconKey == "design" -> {
            Image(
                painter = painterResource(id = R.drawable.img_course_design),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        iconKey == "ai" -> {
            AiNeuralIllustration(modifier = modifier)
        }
        else -> {
            Box(
                modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

@Composable
fun AnimatedStatCounter(
    stat: AcademyStat,
    modifier: Modifier = Modifier
) {
    var target by remember { mutableStateOf(0) }
    LaunchedEffect(stat.value) {
        target = stat.value.toInt().coerceAtLeast(0)
    }
    val animatedValue by animateIntAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "stat_counter"
    )

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$animatedValue+",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = stat.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ImageLightboxDialog(
    item: GalleryItem,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = MaterialTheme.shapes.large,
            color = DeepNavy
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = RoyalBlue.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.cd_close),
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                AcademyMediaImage(
                    imageUrl = item.mediaUrl,
                    imageBase64 = item.mediaBase64,
                    contentDescription = item.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(MaterialTheme.shapes.medium)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                if (item.publishedDateText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.publishedDateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanAccent
                    )
                }
                if (item.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun VideoPlayerDialog(
    item: GalleryItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val url = item.mediaUrl.trim()
    val isDirectPlayable = url.startsWith("file://") ||
        url.startsWith("content://") ||
        url.endsWith(".mp4", ignoreCase = true) ||
        url.endsWith(".webm", ignoreCase = true)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = MaterialTheme.shapes.large,
            color = DeepNavy
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanAccent
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.cd_close),
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                if (isDirectPlayable && url.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(Color.Black)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setVideoURI(Uri.parse(url))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = false
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(DeepNavyLight),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.mediaBase64.isNotBlank()) {
                            AcademyMediaImage(
                                imageUrl = "",
                                imageBase64 = item.mediaBase64,
                                contentDescription = item.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.45f))
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = RoyalBlue,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clickable(enabled = url.isNotBlank()) {
                                        openExternalUrl(context, url)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(id = R.string.cd_play_video),
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                            if (url.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { openExternalUrl(context, url) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Videoni ochish")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                if (item.publishedDateText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.publishedDateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanAccent
                    )
                }
                if (item.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademyFooter(
    settings: SiteSettings,
    onNavigateHome: () -> Unit,
    onNavigateCourses: () -> Unit,
    onNavigateGallery: () -> Unit,
    onNavigateContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeepNavy,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            CampusLogoMark(lightText = true)
            Text(
                text = settings.footerDescription.ifBlank {
                    "Campus IT Academy — zamonaviy texnologiyalar, dasturlash va kreativ fikrlash ta'lim markazi."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f)
            )

            // Quick navigation links
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FooterNavChip("Bosh sahifa", onNavigateHome)
                FooterNavChip("Kurslar", onNavigateCourses)
                FooterNavChip("Galereya", onNavigateGallery)
                FooterNavChip("Bog'lanish", onNavigateContact)
            }

            // Contact links
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ALOQA VA MANZIL",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { dialPhone(context, settings.phonePrimary) }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.Phone, null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(settings.phonePrimary, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { dialPhone(context, settings.phoneSecondary) }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.Phone, null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(settings.phoneSecondary, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { openTelegramHandle(context, settings.telegramAdmin) },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(settings.telegramAdmin, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, settings.mapsUrl) },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Xarita", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }

            Text(
                text = settings.copyrightText.ifBlank { "© 2026 Campus IT Academy. Barcha huquqlar himoyalangan." },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.56f)
            )
        }
    }
}

@Composable
private fun FooterNavChip(label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("footer_nav_${label.lowercase()}")
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color.White)
    }
}

fun dialPhone(context: Context, phone: String) {
    val clean = phone.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
    runCatching { context.startActivity(intent) }
}

fun openTelegramHandle(context: Context, handle: String) {
    val clean = handle.trim().removePrefix("@").removePrefix("https://t.me/")
    if (clean.isBlank()) return
    openExternalUrl(context, "https://t.me/$clean")
}

fun openExternalUrl(context: Context, rawUrl: String) {
    val url = rawUrl.trim()
    if (url.isBlank()) return
    val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
    runCatching { context.startActivity(intent) }
}
