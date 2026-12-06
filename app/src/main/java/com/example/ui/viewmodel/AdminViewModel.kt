package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AcademyDefaults
import com.example.data.model.AdminUser
import com.example.data.model.Advantage
import com.example.data.model.ContactMessage
import com.example.data.model.Course
import com.example.data.model.GalleryItem
import com.example.data.model.SiteSettings
import com.example.data.model.UiState
import com.example.data.repository.AcademyRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AdminAuthCheckState {
    data object Checking : AdminAuthCheckState
    data object Authorized : AdminAuthCheckState
    data object Unauthorized : AdminAuthCheckState
}

class AdminViewModel(
    private val repository: AcademyRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _authCheckState = MutableStateFlow<AdminAuthCheckState>(AdminAuthCheckState.Checking)
    val authCheckState: StateFlow<AdminAuthCheckState> = _authCheckState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        verifyAdminAccess()
    }

    fun verifyAdminAccess() {
        viewModelScope.launch {
            _authCheckState.value = AdminAuthCheckState.Checking
            val authorized = repository.checkIsAuthorizedAdmin()
            _authCheckState.value = if (authorized) {
                AdminAuthCheckState.Authorized
            } else {
                AdminAuthCheckState.Unauthorized
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val siteSettings: StateFlow<SiteSettings> = _authCheckState
        .flatMapLatest { status ->
            if (status == AdminAuthCheckState.Authorized) {
                repository.observeSiteSettings().map { it.first }
            } else {
                flowOf(AcademyDefaults.defaultSiteSettings)
            }
        }
        .catch { error ->
            if (unwrapFirestoreError(error) == null && error is CancellationException) throw error
            emit(AcademyDefaults.defaultSiteSettings)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AcademyDefaults.defaultSiteSettings
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val coursesState: StateFlow<UiState<List<Course>>> = _authCheckState
        .flatMapLatest { status ->
            if (status == AdminAuthCheckState.Authorized) {
                repository.observeAllCourses()
                    .map<List<Course>, UiState<List<Course>>> { UiState.Success(it) }
                    .catch { error -> emitErrorState(error, "Kurslarni yuklashda xatolik") }
            } else {
                flowOf(UiState.Loading)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val galleryState: StateFlow<UiState<List<GalleryItem>>> = _authCheckState
        .flatMapLatest { status ->
            if (status == AdminAuthCheckState.Authorized) {
                repository.observeAllGallery()
                    .map<List<GalleryItem>, UiState<List<GalleryItem>>> { UiState.Success(it) }
                    .catch { error -> emitErrorState(error, "Galereyani yuklashda xatolik") }
            } else {
                flowOf(UiState.Loading)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val advantagesState: StateFlow<UiState<List<Advantage>>> = _authCheckState
        .flatMapLatest { status ->
            if (status == AdminAuthCheckState.Authorized) {
                repository.observeAllAdvantages()
                    .map<List<Advantage>, UiState<List<Advantage>>> { UiState.Success(it) }
                    .catch { error -> emitErrorState(error, "Afzalliklarni yuklashda xatolik") }
            } else {
                flowOf(UiState.Loading)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val messagesState: StateFlow<UiState<List<ContactMessage>>> = _authCheckState
        .flatMapLatest { status ->
            if (status == AdminAuthCheckState.Authorized) {
                repository.observeContactMessages()
                    .map<List<ContactMessage>, UiState<List<ContactMessage>>> { UiState.Success(it) }
                    .catch { error -> emitErrorState(error, "Murojaatlarni yuklashda xatolik") }
            } else {
                flowOf(UiState.Loading)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminUsersState: StateFlow<UiState<List<AdminUser>>> = _authCheckState
        .flatMapLatest { status ->
            if (status == AdminAuthCheckState.Authorized) {
                repository.observeAdminUsers()
                    .map<List<AdminUser>, UiState<List<AdminUser>>> { UiState.Success(it) }
                    .catch { error -> emitErrorState(error, "Adminlarni yuklashda xatolik") }
            } else {
                flowOf(UiState.Loading)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun seedInitialContent() {
        runAction("Boshlang'ich ma'lumotlar bazaga yuklandi") {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun saveSiteSettings(settings: SiteSettings) {
        runAction("Sayt sozlamalari saqlandi") {
            repository.saveSiteSettings(settings)
        }
    }

    fun saveCourse(course: Course) {
        runAction(if (course.id.isBlank()) "Yangi kurs qo'shildi" else "Kurs yangilandi") {
            repository.saveCourse(course)
        }
    }

    fun toggleCoursePublished(courseId: String, published: Boolean) {
        runAction(if (published) "Kurs chop etildi" else "Kurs yashirildi") {
            repository.toggleCoursePublished(courseId, published)
        }
    }

    fun deleteCourse(courseId: String) {
        runAction("Kurs o'chirildi") {
            repository.deleteCourse(courseId)
        }
    }

    fun saveGalleryItem(item: GalleryItem) {
        runAction(if (item.id.isBlank()) "Galereya lavhasi qo'shildi" else "Lavha yangilandi") {
            repository.saveGalleryItem(item)
        }
    }

    fun toggleGalleryPublished(itemId: String, published: Boolean) {
        runAction(if (published) "Lavha chop etildi" else "Lavha qoralama holatiga o'tkazildi") {
            repository.toggleGalleryPublished(itemId, published)
        }
    }

    fun deleteGalleryItem(itemId: String) {
        runAction("Lavha o'chirildi") {
            repository.deleteGalleryItem(itemId)
        }
    }

    fun saveAdvantage(advantage: Advantage) {
        runAction(if (advantage.id.isBlank()) "Afzallik qo'shildi" else "Afzallik yangilandi") {
            repository.saveAdvantage(advantage)
        }
    }

    fun deleteAdvantage(advantageId: String) {
        runAction("Afzallik o'chirildi") {
            repository.deleteAdvantage(advantageId)
        }
    }

    fun markMessageRead(messageId: String, read: Boolean) {
        runAction(if (read) "O'qilgan deb belgilandi" else "O'qilmagan deb belgilandi") {
            repository.markContactMessageRead(messageId, read)
        }
    }

    fun deleteMessage(messageId: String) {
        runAction("Murojaat o'chirildi") {
            repository.deleteContactMessage(messageId)
        }
    }

    fun addAdminUser(uid: String, email: String, displayName: String, role: String) {
        runAction("Yangi administrator qo'shildi") {
            repository.addAdminUser(uid, email, displayName, role)
        }
    }

    fun deleteAdminUser(uid: String) {
        runAction("Administrator o'chirildi") {
            repository.deleteAdminUser(uid)
        }
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            _actionMessage.value = res.fold(
                onSuccess = { successMessage },
                onFailure = { err -> err.localizedMessage ?: "Amalni bajarishda xatolik yuz berdi" }
            )
        }
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<UiState<T>>.emitErrorState(
        error: Throwable,
        fallbackMessage: String
    ) {
        val firestoreError = unwrapFirestoreError(error)
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w("AdminVM", fallbackMessage, root)
        emit(UiState.Error(root.localizedMessage ?: fallbackMessage))
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? {
        return generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
    }
}
