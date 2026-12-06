package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.signOut
import com.example.data.model.AcademyStat
import com.example.data.model.AdminUser
import com.example.data.model.Advantage
import com.example.data.model.ContactMessage
import com.example.data.model.Course
import com.example.data.model.GalleryItem
import com.example.data.model.SiteSettings
import com.example.data.model.UiState
import com.example.data.repository.AcademyRepository
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.CampusLogoMark
import com.example.ui.components.dialPhone
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.viewmodel.AdminAuthCheckState
import com.example.ui.viewmodel.AdminViewModel
import com.example.util.MediaStorageHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class AdminSection(val label: String, val icon: ImageVector) {
    OVERVIEW("Umumiy", Icons.Rounded.Dashboard),
    COURSES("Kurslar", Icons.Rounded.School),
    GALLERY("Galereya", Icons.Rounded.PhotoLibrary),
    SETTINGS("Sayt matnlari", Icons.Rounded.Settings),
    MESSAGES("Murojaatlar", Icons.Rounded.Email),
    ADMINS("Adminlar", Icons.Rounded.People)
}

@Composable
fun AdminRouteScreen(
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AdminLoginScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            modifier = modifier
        )
    } else {
        val uid = user.uid
        key(uid) {
            val adminViewModel: AdminViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        AdminViewModel(AcademyRepository(db), uid)
                    }
                }
            )

            AdminAuthorizedGate(
                userEmail = user.email.orEmpty(),
                adminViewModel = adminViewModel,
                onSignOut = {
                    signOut(credentialManager, scope) {
                        currentUser = null
                    }
                },
                onShowSnackbar = onShowSnackbar,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun AdminLoginScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var authError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CampusLogoMark()

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Himoyalangan Admin Panel (/admin)", style = MaterialTheme.typography.labelSmall, color = DeepNavy)
                    }
                }

                Text(
                    text = "Administrator kirishi",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Kurslar, galereya rasmlari/videolari, sayt matnlari va murojaatlarni boshqarish uchun ruxsat etilgan Google akkauntingiz bilan kiring.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                authError?.let { msg ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                GoogleSignInButton(
                    onAuthSuccess = {
                        authError = null
                        onAuthSuccess()
                    },
                    onAuthError = { msg -> authError = msg }
                )
            }
        }
    }
}

@Composable
private fun AdminAuthorizedGate(
    userEmail: String,
    adminViewModel: AdminViewModel,
    onSignOut: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val authCheckState by adminViewModel.authCheckState.collectAsStateWithLifecycle()
    val actionMessage by adminViewModel.actionMessage.collectAsStateWithLifecycle()

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            onShowSnackbar(msg)
            adminViewModel.clearMessage()
        }
    }

    when (authCheckState) {
        AdminAuthCheckState.Checking -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                    Text("Administrator huquqlari tekshirilmoqda...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        AdminAuthCheckState.Unauthorized -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(44.dp)
                        )
                        Text("Ruxsat cheklangan", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "$userEmail hisobida Campus IT Academy administrator huquqi mavjud emas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onSignOut,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Boshqa akkaunt bilan kirish")
                        }
                    }
                }
            }
        }
        AdminAuthCheckState.Authorized -> {
            AdminDashboardWorkspace(
                userEmail = userEmail,
                adminViewModel = adminViewModel,
                onSignOut = onSignOut,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun AdminDashboardWorkspace(
    userEmail: String,
    adminViewModel: AdminViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf(AdminSection.OVERVIEW) }
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
    val siteSettings by adminViewModel.siteSettings.collectAsStateWithLifecycle()
    val coursesState by adminViewModel.coursesState.collectAsStateWithLifecycle()
    val galleryState by adminViewModel.galleryState.collectAsStateWithLifecycle()
    val advantagesState by adminViewModel.advantagesState.collectAsStateWithLifecycle()
    val messagesState by adminViewModel.messagesState.collectAsStateWithLifecycle()
    val adminUsersState by adminViewModel.adminUsersState.collectAsStateWithLifecycle()

    var editingCourse by remember { mutableStateOf<Course?>(null) }
    var editingGallery by remember { mutableStateOf<GalleryItem?>(null) }
    var editingAdvantage by remember { mutableStateOf<Advantage?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        val isWide = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                Surface(
                    color = DeepNavy,
                    contentColor = Color.White,
                    modifier = Modifier.width(220.dp).fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CampusLogoMark(lightText = true)
                        Spacer(Modifier.height(10.dp))
                        AdminSection.entries.forEach { section ->
                            val selected = activeSection == section
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (selected) RoyalBlue else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { activeSection = section }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else CyanAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Chiqish", color = Color.White)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                // Header bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Admin Boshqaruv Paneli",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!isWide) {
                                OutlinedButton(
                                    onClick = onSignOut,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("admin_signout_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Chiqish")
                                }
                            }
                        }

                        if (!isWide) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AdminSection.entries.forEach { section ->
                                    FilterChip(
                                        selected = activeSection == section,
                                        onClick = { activeSection = section },
                                        leadingIcon = {
                                            Icon(section.icon, null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text(section.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepNavy,
                                            selectedLabelColor = Color.White,
                                            selectedLeadingIconColor = CyanAccent
                                        ),
                                        modifier = Modifier.testTag("admin_tab_${section.name.lowercase()}")
                                    )
                                }
                            }
                        }
                        if (isBusy) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                // Active Section Content
                when (activeSection) {
                    AdminSection.OVERVIEW -> AdminOverviewTab(
                        coursesState = coursesState,
                        galleryState = galleryState,
                        messagesState = messagesState,
                        onNewCourse = { editingCourse = Course() },
                        onNewGallery = { editingGallery = GalleryItem() },
                        onOpenSettings = { activeSection = AdminSection.SETTINGS },
                        onSeedInitial = { adminViewModel.seedInitialContent() }
                    )
                    AdminSection.COURSES -> AdminCoursesTab(
                        coursesState = coursesState,
                        onAdd = { editingCourse = Course() },
                        onEdit = { editingCourse = it },
                        onTogglePublish = { id, pub -> adminViewModel.toggleCoursePublished(id, pub) },
                        onDelete = { id -> adminViewModel.deleteCourse(id) }
                    )
                    AdminSection.GALLERY -> AdminGalleryTab(
                        galleryState = galleryState,
                        onAdd = { editingGallery = GalleryItem() },
                        onEdit = { editingGallery = it },
                        onTogglePublish = { id, pub -> adminViewModel.toggleGalleryPublished(id, pub) },
                        onDelete = { id -> adminViewModel.deleteGalleryItem(id) }
                    )
                    AdminSection.SETTINGS -> AdminSettingsTab(
                        settings = siteSettings,
                        advantagesState = advantagesState,
                        onSaveSettings = { adminViewModel.saveSiteSettings(it) },
                        onAddAdvantage = { editingAdvantage = Advantage() },
                        onEditAdvantage = { editingAdvantage = it },
                        onDeleteAdvantage = { adminViewModel.deleteAdvantage(it) }
                    )
                    AdminSection.MESSAGES -> AdminMessagesTab(
                        messagesState = messagesState,
                        onToggleRead = { id, read -> adminViewModel.markMessageRead(id, read) },
                        onDelete = { id -> adminViewModel.deleteMessage(id) }
                    )
                    AdminSection.ADMINS -> AdminUsersTab(
                        adminUsersState = adminUsersState,
                        onAddAdmin = { uid, email, name, role ->
                            adminViewModel.addAdminUser(uid, email, name, role)
                        },
                        onDeleteAdmin = { uid -> adminViewModel.deleteAdminUser(uid) }
                    )
                }
            }
        }
    }

    editingCourse?.let { course ->
        CourseEditorDialog(
            initial = course,
            onDismiss = { editingCourse = null },
            onSave = {
                adminViewModel.saveCourse(it)
                editingCourse = null
            }
        )
    }

    editingGallery?.let { item ->
        GalleryEditorDialog(
            initial = item,
            onDismiss = { editingGallery = null },
            onSave = {
                adminViewModel.saveGalleryItem(it)
                editingGallery = null
            }
        )
    }

    editingAdvantage?.let { adv ->
        AdvantageEditorDialog(
            initial = adv,
            onDismiss = { editingAdvantage = null },
            onSave = {
                adminViewModel.saveAdvantage(it)
                editingAdvantage = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOverviewTab(
    coursesState: UiState<List<Course>>,
    galleryState: UiState<List<GalleryItem>>,
    messagesState: UiState<List<ContactMessage>>,
    onNewCourse: () -> Unit,
    onNewGallery: () -> Unit,
    onOpenSettings: () -> Unit,
    onSeedInitial: () -> Unit
) {
    val courses = (coursesState as? UiState.Success)?.data.orEmpty()
    val gallery = (galleryState as? UiState.Success)?.data.orEmpty()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val publishedCount = courses.count { it.published } + gallery.count { it.published }
    val unreadMessages = messages.count { !it.read }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricTile("Jami kurslar", courses.size.toString(), Icons.Rounded.School, Modifier.weight(1f).widthIn(min = 140.dp))
                MetricTile("Jami lavhalar", gallery.size.toString(), Icons.Rounded.PhotoLibrary, Modifier.weight(1f).widthIn(min = 140.dp))
                MetricTile("Chop etilgan", publishedCount.toString(), Icons.Rounded.CheckCircle, Modifier.weight(1f).widthIn(min = 140.dp))
                MetricTile("Yangi murojaatlar", unreadMessages.toString(), Icons.Rounded.Email, Modifier.weight(1f).widthIn(min = 140.dp))
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tezkor amallar", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = onNewCourse) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Yangi kurs")
                        }
                        Button(
                            onClick = onNewGallery,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lavha yuklash")
                        }
                        OutlinedButton(onClick = onOpenSettings) {
                            Icon(Icons.Rounded.Settings, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sayt sozlamalari")
                        }
                        OutlinedButton(onClick = onSeedInitial) {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Boshlang'ich ma'lumotlarni bazaga yuklash")
                        }
                    }
                }
            }
        }

        item {
            Text("So'nggi galereya lavhalari", style = MaterialTheme.typography.titleMedium)
        }
        if (gallery.isEmpty()) {
            item {
                Text(
                    "Hozircha galereya lavhalari yuklanmagan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(gallery.take(4), key = { it.id }) { post ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AcademyMediaImage(
                            imageUrl = if (post.mediaType == "photo") post.mediaUrl else "",
                            imageBase64 = post.mediaBase64,
                            contentDescription = post.title,
                            modifier = Modifier.size(56.dp).clip(MaterialTheme.shapes.extraSmall)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(post.title, style = MaterialTheme.typography.titleSmall)
                            Text("${post.category} • ${post.publishedDateText}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(published = post.published)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = RoyalBlue, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StatusPill(published: Boolean) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = if (published) SuccessSoft else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = if (published) "Chop etilgan" else "Qoralama",
            style = MaterialTheme.typography.labelSmall,
            color = if (published) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun AdminCoursesTab(
    coursesState: UiState<List<Course>>,
    onAdd: () -> Unit,
    onEdit: (Course) -> Unit,
    onTogglePublish: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<Course?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Kurslar boshqaruvi", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onAdd, modifier = Modifier.testTag("admin_add_course_btn")) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Kurs qo'shish")
                }
            }
        }

        when (coursesState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(coursesState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (coursesState.data.isEmpty()) {
                    item {
                        Text(
                            "Bazadagi kurslar ro'yxati bo'sh. \"Yangi kurs\" yoki Umumiy bo'limidan boshlang'ich kurslarni yuklang.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(coursesState.data, key = { it.id }) { course ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AcademyMediaImage(
                                    imageUrl = course.imageUrl,
                                    imageBase64 = course.imageBase64,
                                    iconKey = course.iconKey,
                                    contentDescription = course.title,
                                    modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.small)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(course.title, style = MaterialTheme.typography.titleMedium)
                                    Text(course.shortDescription, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                    StatusPill(published = course.published)
                                }
                                Column {
                                    IconButton(onClick = { onTogglePublish(course.id, !course.published) }) {
                                        Icon(
                                            if (course.published) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                            contentDescription = "Chop etish holati"
                                        )
                                    }
                                    IconButton(onClick = { onEdit(course) }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Tahrirlash")
                                    }
                                    IconButton(onClick = { pendingDelete = course }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "O'chirish", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { course ->
        ConfirmDeleteDialog(
            title = "Kursni o'chirish",
            message = "\"${course.title}\" kursini o'chirishni tasdiqlaysizmi?",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDelete(course.id)
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun AdminGalleryTab(
    galleryState: UiState<List<GalleryItem>>,
    onAdd: () -> Unit,
    onEdit: (GalleryItem) -> Unit,
    onTogglePublish: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<GalleryItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Galereya boshqaruvi", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onAdd, modifier = Modifier.testTag("admin_add_gallery_btn")) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Lavha yuklash")
                }
            }
        }

        when (galleryState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(galleryState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (galleryState.data.isEmpty()) {
                    item {
                        Text(
                            "Hozircha dars lavhalari yo'q. \"Lavha yuklash\" tugmasi orqali foto yoki video qo'shing.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(galleryState.data, key = { it.id }) { post ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AcademyMediaImage(
                                    imageUrl = if (post.mediaType == "photo") post.mediaUrl else "",
                                    imageBase64 = post.mediaBase64,
                                    contentDescription = post.title,
                                    modifier = Modifier.size(68.dp).clip(MaterialTheme.shapes.small)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(post.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${if (post.mediaType == "video") "Video" else "Foto"} • ${post.category} • ${post.publishedDateText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    StatusPill(published = post.published)
                                }
                                Column {
                                    IconButton(onClick = { onTogglePublish(post.id, !post.published) }) {
                                        Icon(
                                            if (post.published) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                            contentDescription = "Chop etish"
                                        )
                                    }
                                    IconButton(onClick = { onEdit(post) }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Tahrirlash")
                                    }
                                    IconButton(onClick = { pendingDelete = post }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "O'chirish", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { post ->
        ConfirmDeleteDialog(
            title = "Lavhani o'chirish",
            message = "\"${post.title}\" lavhasini o'chirishni tasdiqlaysizmi?",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDelete(post.id)
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun AdminSettingsTab(
    settings: SiteSettings,
    advantagesState: UiState<List<Advantage>>,
    onSaveSettings: (SiteSettings) -> Unit,
    onAddAdvantage: () -> Unit,
    onEditAdvantage: (Advantage) -> Unit,
    onDeleteAdvantage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var heroTitle by remember(settings) { mutableStateOf(settings.heroTitle) }
    var heroDesc by remember(settings) { mutableStateOf(settings.heroDescription) }
    var mainSlogan by remember(settings) { mutableStateOf(settings.mainSlogan) }
    var secondarySlogan by remember(settings) { mutableStateOf(settings.secondarySlogan) }
    var aboutTitle by remember(settings) { mutableStateOf(settings.aboutTitle) }
    var aboutDesc by remember(settings) { mutableStateOf(settings.aboutDescription) }
    var mission by remember(settings) { mutableStateOf(settings.mission) }
    var vision by remember(settings) { mutableStateOf(settings.vision) }
    var learningEnv by remember(settings) { mutableStateOf(settings.learningEnvironment) }
    var academyPhotos by remember(settings) { mutableStateOf(settings.academyPhotos) }
    var stats by remember(settings) { mutableStateOf(settings.stats) }
    var phone1 by remember(settings) { mutableStateOf(settings.phonePrimary) }
    var phone2 by remember(settings) { mutableStateOf(settings.phoneSecondary) }
    var tgAdmin by remember(settings) { mutableStateOf(settings.telegramAdmin) }
    var tgChannel by remember(settings) { mutableStateOf(settings.telegramChannel) }
    var mapsUrl by remember(settings) { mutableStateOf(settings.mapsUrl) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var footerDesc by remember(settings) { mutableStateOf(settings.footerDescription) }
    var copyright by remember(settings) { mutableStateOf(settings.copyrightText) }

    var newStatLabel by remember { mutableStateOf("") }
    var newStatValue by remember { mutableStateOf("") }
    var pendingDeleteAdv by remember { mutableStateOf<Advantage?>(null) }

    val academyPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && academyPhotos.size < 4) {
            scope.launch {
                MediaStorageHelper.encodeImageUriToBase64(context, uri).onSuccess { encoded ->
                    academyPhotos = academyPhotos + encoded
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Bosh sahifa va shiorlar", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(heroTitle, { heroTitle = it }, label = { Text("Bosh sahifa sarlavhasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(heroDesc, { heroDesc = it }, label = { Text("Bosh sahifa tavsifi") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(mainSlogan, { mainSlogan = it }, label = { Text("Asosiy shior") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(secondarySlogan, { secondarySlogan = it }, label = { Text("Qo'shimcha shior") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item {
            Text("Statistika ko'rsatkichlari (ixtiyoriy)", style = MaterialTheme.typography.titleMedium)
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    stats.forEachIndexed { idx, stat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${stat.label}: ${stat.value}+", style = MaterialTheme.typography.bodyMedium)
                            IconButton(onClick = { stats = stats.filterIndexed { i, _ -> i != idx } }) {
                                Icon(Icons.Rounded.Delete, "O'chirish", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    if (stats.size < 6) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newStatLabel,
                                onValueChange = { newStatLabel = it },
                                label = { Text("Nomi") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = newStatValue,
                                onValueChange = { newStatValue = it.filter { c -> c.isDigit() } },
                                label = { Text("Son") },
                                modifier = Modifier.width(90.dp),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    val num = newStatValue.toLongOrNull() ?: 0L
                                    if (newStatLabel.isNotBlank()) {
                                        stats = stats + AcademyStat(newStatLabel.trim(), num)
                                        newStatLabel = ""
                                        newStatValue = ""
                                    }
                                }
                            ) {
                                Text("Qo'shish")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Biz haqimizda & Akademiya rasmlari", style = MaterialTheme.typography.titleMedium)
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(aboutTitle, { aboutTitle = it }, label = { Text("Bo'lim sarlavhasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(aboutDesc, { aboutDesc = it }, label = { Text("Markaz haqida") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(mission, { mission = it }, label = { Text("Missiya") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(vision, { vision = it }, label = { Text("Maqsad va qarash") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(learningEnv, { learningEnv = it }, label = { Text("O'quv muhiti") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Akademiya rasmlari (${academyPhotos.size}/4)", style = MaterialTheme.typography.labelLarge)
                        OutlinedButton(
                            onClick = {
                                academyPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = academyPhotos.size < 4
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Rasm qo'shish")
                        }
                    }

                    if (academyPhotos.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(academyPhotos.indices.toList()) { idx ->
                                Box {
                                    val photo = academyPhotos[idx]
                                    AcademyMediaImage(
                                        imageUrl = if (photo.startsWith("http")) photo else "",
                                        imageBase64 = if (!photo.startsWith("http")) photo else "",
                                        contentDescription = "Academy photo",
                                        modifier = Modifier.size(110.dp).clip(MaterialTheme.shapes.small)
                                    )
                                    IconButton(
                                        onClick = { academyPhotos = academyPhotos.filterIndexed { i, _ -> i != idx } },
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Icon(Icons.Rounded.Delete, "O'chirish", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Aloqa va Footer", style = MaterialTheme.typography.titleMedium)
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(phone1, { phone1 = it }, label = { Text("Telefon 1") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(phone2, { phone2 = it }, label = { Text("Telefon 2") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(tgAdmin, { tgAdmin = it }, label = { Text("Telegram admin") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(tgChannel, { tgChannel = it }, label = { Text("Telegram kanal") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(mapsUrl, { mapsUrl = it }, label = { Text("Google Maps havolasi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(address, { address = it }, label = { Text("Manzil matni") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(footerDesc, { footerDesc = it }, label = { Text("Footer tavsifi") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(copyright, { copyright = it }, label = { Text("Copyright matni") }, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    heroTitle = heroTitle,
                                    heroDescription = heroDesc,
                                    mainSlogan = mainSlogan,
                                    secondarySlogan = secondarySlogan,
                                    aboutTitle = aboutTitle,
                                    aboutDescription = aboutDesc,
                                    mission = mission,
                                    vision = vision,
                                    learningEnvironment = learningEnv,
                                    academyPhotos = academyPhotos,
                                    stats = stats,
                                    phonePrimary = phone1,
                                    phoneSecondary = phone2,
                                    telegramAdmin = tgAdmin,
                                    telegramChannel = tgChannel,
                                    mapsUrl = mapsUrl,
                                    address = address,
                                    footerDescription = footerDesc,
                                    copyrightText = copyright
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Barcha sayt sozlamalarini saqlash")
                    }
                }
            }
        }

        // Advantages Management
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Afzalliklar (Nima uchun biz?)", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = onAddAdvantage) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Qo'shish")
                }
            }
        }

        when (advantagesState) {
            is UiState.Success -> {
                items(advantagesState.data, key = { it.id }) { adv ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(adv.title, style = MaterialTheme.typography.titleSmall)
                                Text(adv.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onEditAdvantage(adv) }) {
                                Icon(Icons.Rounded.Edit, "Tahrirlash")
                            }
                            IconButton(onClick = { pendingDeleteAdv = adv }) {
                                Icon(Icons.Rounded.Delete, "O'chirish", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    pendingDeleteAdv?.let { adv ->
        ConfirmDeleteDialog(
            title = "Afzallikni o'chirish",
            message = "\"${adv.title}\" kartasini o'chirishni tasdiqlaysizmi?",
            onDismiss = { pendingDeleteAdv = null },
            onConfirm = {
                onDeleteAdvantage(adv.id)
                pendingDeleteAdv = null
            }
        )
    }
}

@Composable
private fun AdminMessagesTab(
    messagesState: UiState<List<ContactMessage>>,
    onToggleRead: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<ContactMessage?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Kelgan murojaatlar", style = MaterialTheme.typography.titleLarge)
        }
        when (messagesState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(messagesState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (messagesState.data.isEmpty()) {
                    item {
                        Text("Hozircha murojaatlar yo'q.", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    items(messagesState.data, key = { it.id }) { msg ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (msg.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(msg.fullName, style = MaterialTheme.typography.titleMedium)
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = if (msg.read) MaterialTheme.colorScheme.surfaceVariant else RoyalBlue
                                    ) {
                                        Text(
                                            text = if (msg.read) "O'qilgan" else "Yangi",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (msg.read) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { dialPhone(context, msg.phone) }
                                ) {
                                    Icon(Icons.Rounded.Phone, null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(msg.phone, style = MaterialTheme.typography.labelLarge, color = RoyalBlue)
                                }
                                if (msg.courseName.isNotBlank()) {
                                    Text("Kurs: ${msg.courseName}", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                                }
                                if (msg.message.isNotBlank()) {
                                    Text(msg.message, style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { onToggleRead(msg.id, !msg.read) }) {
                                        Icon(
                                            if (msg.read) Icons.Rounded.MarkEmailUnread else Icons.Rounded.MarkEmailRead,
                                            null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (msg.read) "O'qilmagan" else "O'qilgan deb belgilash")
                                    }
                                    IconButton(onClick = { pendingDelete = msg }) {
                                        Icon(Icons.Rounded.Delete, "O'chirish", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { msg ->
        ConfirmDeleteDialog(
            title = "Murojaatni o'chirish",
            message = "${msg.fullName} murojaatini o'chirishni tasdiqlaysizmi?",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDelete(msg.id)
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun AdminUsersTab(
    adminUsersState: UiState<List<AdminUser>>,
    onAddAdmin: (String, String, String, String) -> Unit,
    onDeleteAdmin: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Administratorlar", style = MaterialTheme.typography.titleLarge)
                Button(onClick = { showAddDialog = true }) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Admin qo'shish")
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AdminPanelSettings, null, tint = RoyalBlue)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Asosiy Super Admin har doim tasdiqlangan egasining Google hisobi orqali kirish huquqiga ega.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepNavy
                    )
                }
            }
        }

        when (adminUsersState) {
            is UiState.Success -> {
                items(adminUsersState.data, key = { it.id }) { admin ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(admin.displayName.ifBlank { admin.email }, style = MaterialTheme.typography.titleSmall)
                                Text("${admin.email} • ${admin.role} • UID: ${admin.id}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onDeleteAdmin(admin.id) }) {
                                Icon(Icons.Rounded.Delete, "O'chirish", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            is UiState.Error -> item { Text(adminUsersState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Loading -> item { CircularProgressIndicator() }
        }
    }

    if (showAddDialog) {
        var uid by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("admin") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Yangi admin qo'shish") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(uid, { uid = it }, label = { Text("Firebase Auth UID *") }, singleLine = true)
                    OutlinedTextField(email, { email = it }, label = { Text("Google Email *") }, singleLine = true)
                    OutlinedTextField(name, { name = it }, label = { Text("Ism") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = role == "admin", onClick = { role = "admin" }, label = { Text("Admin") })
                        FilterChip(selected = role == "super_admin", onClick = { role = "super_admin" }, label = { Text("Super Admin") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddAdmin(uid, email, name, role)
                        showAddDialog = false
                    },
                    enabled = uid.isNotBlank() && email.isNotBlank()
                ) {
                    Text("Qo'shish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Bekor qilish") }
            }
        )
    }
}
