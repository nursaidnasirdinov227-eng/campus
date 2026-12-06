package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Advantage
import com.example.data.model.Course
import com.example.data.model.SiteSettings
import com.example.ui.components.AcademyFooter
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.dialPhone
import com.example.ui.components.iconForKey
import com.example.ui.components.openExternalUrl
import com.example.ui.components.openTelegramHandle
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.viewmodel.ContactSubmitState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AboutContactScreen(
    settings: SiteSettings,
    courses: List<Course>,
    advantages: List<Advantage>,
    preselectedCourse: String,
    contactSubmitState: ContactSubmitState,
    onSubmitContact: (String, String, String, String) -> Unit,
    onResetSubmitState: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateCourses: () -> Unit,
    onNavigateGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf(preselectedCourse) }
    var message by remember { mutableStateOf("") }
    var courseDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(preselectedCourse) {
        if (preselectedCourse.isNotBlank()) {
            selectedCourse = preselectedCourse
        }
    }

    LaunchedEffect(contactSubmitState) {
        if (contactSubmitState is ContactSubmitState.Success) {
            fullName = ""
            phone = ""
            message = ""
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // 1. About Us Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionHeader(
                    eyebrow = "Markaz haqida",
                    title = settings.aboutTitle,
                    subtitle = settings.aboutDescription
                )

                // Academy Photos (Admin uploaded or default hero)
                if (settings.academyPhotos.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(settings.academyPhotos) { photo ->
                            AcademyMediaImage(
                                imageUrl = if (photo.startsWith("http")) photo else "",
                                imageBase64 = if (!photo.startsWith("http")) photo else "",
                                contentDescription = stringResource(id = R.string.cd_hero_banner),
                                modifier = Modifier
                                    .width(290.dp)
                                    .aspectRatio(16f / 10f)
                                    .clip(MaterialTheme.shapes.medium)
                            )
                        }
                    }
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_academy),
                        contentDescription = stringResource(id = R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.large)
                    )
                }

                // Mission & Vision
                if (settings.mission.isNotBlank()) {
                    InfoBlockCard(
                        icon = Icons.Rounded.Flag,
                        title = "Missiyamiz",
                        body = settings.mission
                    )
                }
                if (settings.vision.isNotBlank()) {
                    InfoBlockCard(
                        icon = Icons.Rounded.Visibility,
                        title = "Maqsad va qarashimiz",
                        body = settings.vision
                    )
                }
                if (settings.learningEnvironment.isNotBlank()) {
                    InfoBlockCard(
                        icon = Icons.Rounded.LocationOn,
                        title = "O'quv muhiti",
                        body = settings.learningEnvironment
                    )
                }
            }
        }

        // 2. Why Choose Us Section
        if (advantages.isNotEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            eyebrow = "Nima uchun biz?",
                            title = "Campus IT Academy afzalliklari"
                        )
                        advantages.forEach { adv ->
                            InfoBlockCard(
                                icon = iconForKey(adv.iconKey),
                                title = adv.title,
                                body = adv.description
                            )
                        }
                    }
                }
            }
        }

        // 3. Contact Section ("Biz bilan bog'laning")
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionHeader(
                    eyebrow = "Aloqa",
                    title = "Biz bilan bog'laning",
                    subtitle = "Savollaringiz bormi yoki kursga yozilmoqchimisiz? Quyidagi rasmiy kanallar yoki ariza shakli orqali bog'laning."
                )

                // Phone Numbers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { dialPhone(context, settings.phonePrimary) }
                            .testTag("contact_phone_primary"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Rounded.Phone, null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("Telefon 1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(settings.phonePrimary, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { dialPhone(context, settings.phoneSecondary) }
                            .testTag("contact_phone_secondary"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Rounded.Phone, null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("Telefon 2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(settings.phoneSecondary, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                // Telegram & Google Maps Buttons
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { openTelegramHandle(context, settings.telegramAdmin) },
                        modifier = Modifier.height(48.dp).testTag("contact_telegram_admin"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Telegram admin (${settings.telegramAdmin})")
                    }

                    OutlinedButton(
                        onClick = { openTelegramHandle(context, settings.telegramChannel) },
                        modifier = Modifier.height(48.dp).testTag("contact_telegram_channel"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Rounded.Campaign, null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Telegram kanal (${settings.telegramChannel})")
                    }
                }

                // Location / Map Card
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openExternalUrl(context, settings.mapsUrl) }
                            .padding(16.dp)
                            .testTag("contact_google_maps"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.LocationOn, null, tint = RoyalBlue)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Google Maps manzili",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = settings.address.ifBlank { settings.mapsUrl },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Google Maps",
                            tint = RoyalBlue
                        )
                    }
                }

                // Contact Form Card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Ariza va murojaat yuborish",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                if (contactSubmitState !is ContactSubmitState.Idle) onResetSubmitState()
                            },
                            label = { Text("Ism va familiya *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("contact_name_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                if (contactSubmitState !is ContactSubmitState.Idle) onResetSubmitState()
                            },
                            label = { Text("Telefon raqami (+998 ...) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("contact_phone_input")
                        )

                        ExposedDropdownMenuBox(
                            expanded = courseDropdownExpanded,
                            onExpandedChange = { courseDropdownExpanded = !courseDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedCourse,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kursni tanlang") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseDropdownExpanded)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("contact_course_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = courseDropdownExpanded,
                                onDismissRequest = { courseDropdownExpanded = false }
                            ) {
                                courses.forEach { course ->
                                    DropdownMenuItem(
                                        text = { Text(course.title) },
                                        onClick = {
                                            selectedCourse = course.title
                                            courseDropdownExpanded = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Umumiy maslahat") },
                                    onClick = {
                                        selectedCourse = "Umumiy maslahat"
                                        courseDropdownExpanded = false
                                    }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = message,
                            onValueChange = {
                                message = it
                                if (contactSubmitState !is ContactSubmitState.Idle) onResetSubmitState()
                            },
                            label = { Text("Xabaringiz") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth().testTag("contact_message_input")
                        )

                        when (contactSubmitState) {
                            is ContactSubmitState.Success -> {
                                Surface(
                                    color = SuccessSoft,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Murojaatingiz muvaffaqiyatli yuborildi! Tez orada administrator siz bilan bog'lanadi.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DeepNavy
                                        )
                                    }
                                }
                            }
                            is ContactSubmitState.Error -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = contactSubmitState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                            else -> Unit
                        }

                        Button(
                            onClick = {
                                onSubmitContact(fullName, phone, selectedCourse, message)
                            },
                            enabled = contactSubmitState !is ContactSubmitState.Submitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("contact_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = MaterialTheme.shapes.small
                        ) {
                            if (contactSubmitState is ContactSubmitState.Submitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Yuborish", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // 4. Footer
        item {
            AcademyFooter(
                settings = settings,
                onNavigateHome = onNavigateHome,
                onNavigateCourses = onNavigateCourses,
                onNavigateGallery = onNavigateGallery,
                onNavigateContact = {}
            )
        }
    }
}

@Composable
private fun InfoBlockCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(4.dp))
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
