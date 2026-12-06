package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AcademyDefaults
import com.example.data.model.Advantage
import com.example.data.model.Course
import com.example.data.model.GalleryItem
import com.example.data.model.SiteSettings
import com.example.data.model.UiState
import com.example.data.repository.AcademyRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ContactSubmitState {
    data object Idle : ContactSubmitState
    data object Submitting : ContactSubmitState
    data object Success : ContactSubmitState
    data class Error(val message: String) : ContactSubmitState
}

class PublicViewModel(
    private val repository: AcademyRepository
) : ViewModel() {

    private val settingsFlow = repository.observeSiteSettings()
        .catch { error ->
            if (unwrapFirestoreError(error) == null && error is CancellationException) throw error
            Log.w("PublicVM", "Fallback to default site settings", error)
            emit(AcademyDefaults.defaultSiteSettings to false)
        }

    val siteSettings: StateFlow<SiteSettings> = settingsFlow
        .map { it.first }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AcademyDefaults.defaultSiteSettings
        )

    val coursesState: StateFlow<UiState<List<Course>>> = combine(
        repository.observePublishedCourses(),
        settingsFlow
    ) { remoteCourses, (_, hasServerSettings) ->
        if (remoteCourses.isEmpty() && !hasServerSettings) {
            UiState.Success(AcademyDefaults.defaultCourses)
        } else {
            UiState.Success(remoteCourses)
        }
    }.catch { error ->
        val firestoreError = unwrapFirestoreError(error)
        if (firestoreError == null && error is CancellationException) throw error
        Log.w("PublicVM", "Error observing courses", firestoreError ?: error)
        emit(UiState.Success(AcademyDefaults.defaultCourses))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    val galleryState: StateFlow<UiState<List<GalleryItem>>> = repository.observePublishedGallery()
        .map<List<GalleryItem>, UiState<List<GalleryItem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w("PublicVM", "Error observing gallery", firestoreError ?: error)
            emit(UiState.Error("Galereya ma'lumotlarini yuklashda xatolik yuz berdi"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val advantagesState: StateFlow<List<Advantage>> = combine(
        repository.observePublishedAdvantages(),
        settingsFlow
    ) { remoteAdvantages, (_, hasServerSettings) ->
        if (remoteAdvantages.isEmpty() && !hasServerSettings) {
            AcademyDefaults.defaultAdvantages
        } else {
            remoteAdvantages
        }
    }.catch { error ->
        if (unwrapFirestoreError(error) == null && error is CancellationException) throw error
        Log.w("PublicVM", "Error observing advantages", error)
        emit(AcademyDefaults.defaultAdvantages)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AcademyDefaults.defaultAdvantages
    )

    private val _selectedCourseForRegistration = MutableStateFlow("")
    val selectedCourseForRegistration: StateFlow<String> = _selectedCourseForRegistration.asStateFlow()

    private val _contactSubmitState = MutableStateFlow<ContactSubmitState>(ContactSubmitState.Idle)
    val contactSubmitState: StateFlow<ContactSubmitState> = _contactSubmitState.asStateFlow()

    fun selectCourseForRegistration(courseTitle: String) {
        _selectedCourseForRegistration.value = courseTitle
    }

    fun submitContactForm(
        fullName: String,
        phone: String,
        courseName: String,
        message: String
    ) {
        if (fullName.trim().length < 2) {
            _contactSubmitState.value = ContactSubmitState.Error("Iltimos, ism-familiyangizni kiriting.")
            return
        }
        if (phone.trim().length < 5) {
            _contactSubmitState.value = ContactSubmitState.Error("Iltimos, to'g'ri telefon raqamini kiriting.")
            return
        }
        _contactSubmitState.value = ContactSubmitState.Submitting
        viewModelScope.launch {
            val result = repository.submitContactMessage(fullName, phone, courseName, message)
            _contactSubmitState.value = result.fold(
                onSuccess = { ContactSubmitState.Success },
                onFailure = { err ->
                    ContactSubmitState.Error(err.localizedMessage ?: "Xabarni yuborib bo'lmadi.")
                }
            )
        }
    }

    fun resetContactSubmitState() {
        _contactSubmitState.value = ContactSubmitState.Idle
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? {
        return generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
    }
}
