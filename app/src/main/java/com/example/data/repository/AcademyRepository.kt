package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AcademyDefaults
import com.example.data.model.AcademyStat
import com.example.data.model.AdminUser
import com.example.data.model.Advantage
import com.example.data.model.ContactMessage
import com.example.data.model.Course
import com.example.data.model.GalleryItem
import com.example.data.model.SiteSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUid(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Admin amallari uchun Google orqali kirish talab qilinadi.")
    }

    private fun unwrapAndLogFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        handleFirestoreError(firestoreError ?: error, operationType, path)
        throw (firestoreError ?: error)
    }

    // --- Public Streams (No Auth Required for Published Content) ---

    fun observeSiteSettings(): Flow<Pair<SiteSettings, Boolean>> {
        val path = "site_settings/main"
        return db.collection("site_settings").document("main")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    val settings = parseSiteSettings(snapshot)
                    settings to true
                } else {
                    AcademyDefaults.defaultSiteSettings to false
                }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.GET, path) }
    }

    fun observePublishedCourses(): Flow<List<Course>> {
        val path = "courses"
        return db.collection("courses")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    fun observePublishedGallery(): Flow<List<GalleryItem>> {
        val path = "gallery"
        return db.collection("gallery")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(GalleryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    fun observePublishedAdvantages(): Flow<List<Advantage>> {
        val path = "advantages"
        return db.collection("advantages")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Advantage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    suspend fun submitContactMessage(
        fullName: String,
        phone: String,
        courseName: String,
        message: String
    ): Result<Unit> {
        val cleanName = fullName.trim()
        val cleanPhone = phone.trim()
        val cleanCourse = courseName.trim().take(120)
        val cleanMessage = message.trim().take(2000)

        if (cleanName.length !in 2..120) {
            return Result.failure(IllegalArgumentException("Ism-familiya 2 dan 120 belgigacha bo'lishi kerak."))
        }
        if (cleanPhone.length !in 5..40) {
            return Result.failure(IllegalArgumentException("Telefon raqamini to'g'ri kiriting."))
        }

        val docRef = db.collection("contact_messages").document()
        return try {
            val payload = mapOf(
                "fullName" to cleanName,
                "phone" to cleanPhone,
                "courseName" to cleanCourse,
                "message" to cleanMessage,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Admin Authorization & Streams ---

    suspend fun checkIsAuthorizedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (!user.isEmailVerified) return false
        if (user.email.equals(AcademyDefaults.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
            return true
        }
        val path = "admin_users/${user.uid}"
        return try {
            val doc = db.collection("admin_users").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    fun observeAllCourses(): Flow<List<Course>> {
        val path = "courses"
        return db.collection("courses")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    fun observeAllGallery(): Flow<List<GalleryItem>> {
        val path = "gallery"
        return db.collection("gallery")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(GalleryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    fun observeAllAdvantages(): Flow<List<Advantage>> {
        val path = "advantages"
        return db.collection("advantages")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Advantage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    fun observeContactMessages(): Flow<List<ContactMessage>> {
        val path = "contact_messages"
        return db.collection("contact_messages")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ContactMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    fun observeAdminUsers(): Flow<List<AdminUser>> {
        val path = "admin_users"
        return db.collection("admin_users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(AdminUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error -> unwrapAndLogFlowError(error, OperationType.LIST, path) }
    }

    // --- Admin Mutations ---

    suspend fun saveSiteSettings(settings: SiteSettings): Result<Unit> {
        val docRef = db.collection("site_settings").document("main")
        return try {
            requireUid()
            require(settings.heroTitle.isNotBlank() && settings.heroTitle.length <= 150) {
                "Bosh sahifa sarlavhasi 1..150 belgi bo'lishi kerak."
            }
            require(settings.heroDescription.isNotBlank() && settings.heroDescription.length <= 600) {
                "Bosh sahifa tavsifi 1..600 belgi bo'lishi kerak."
            }
            require(settings.aboutDescription.isNotBlank() && settings.aboutDescription.length <= 1200) {
                "Markaz haqida matni 1..1200 belgi bo'lishi kerak."
            }

            val statsPayload = settings.stats.take(6).map { stat ->
                mapOf(
                    "label" to stat.label.trim().take(80),
                    "value" to stat.value.coerceAtLeast(0L)
                )
            }
            val photosPayload = settings.academyPhotos.take(4).filter { it.isNotBlank() }

            val payload = mapOf(
                "heroTitle" to settings.heroTitle.trim().take(150),
                "heroDescription" to settings.heroDescription.trim().take(600),
                "mainSlogan" to settings.mainSlogan.trim().ifBlank { "Kelajagingni bugundan yarat!" }.take(150),
                "secondarySlogan" to settings.secondarySlogan.trim().ifBlank { "Zamonaviy bilimlar. Cheksiz imkoniyatlar." }.take(150),
                "aboutTitle" to settings.aboutTitle.trim().ifBlank { "Biz haqimizda" }.take(120),
                "aboutDescription" to settings.aboutDescription.trim().take(1200),
                "mission" to settings.mission.trim().take(800),
                "vision" to settings.vision.trim().take(800),
                "learningEnvironment" to settings.learningEnvironment.trim().take(1000),
                "academyPhotos" to photosPayload,
                "stats" to statsPayload,
                "phonePrimary" to settings.phonePrimary.trim().ifBlank { "+998 93 263 34 56" }.take(40),
                "phoneSecondary" to settings.phoneSecondary.trim().ifBlank { "+998 93 038 25 24" }.take(40),
                "telegramAdmin" to settings.telegramAdmin.trim().ifBlank { "@Campus_LC_admin" }.take(80),
                "telegramChannel" to settings.telegramChannel.trim().ifBlank { "@Campus_AYTI_academy" }.take(80),
                "mapsUrl" to settings.mapsUrl.trim().ifBlank { "https://maps.app.goo.gl/qNVE2dnvfTCQ53LX6" }.take(300),
                "address" to settings.address.trim().take(200),
                "footerDescription" to settings.footerDescription.trim().take(500),
                "copyrightText" to settings.copyrightText.trim().take(150),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCourse(course: Course): Result<Unit> {
        val isCreate = course.id.isBlank()
        val docRef = if (isCreate) {
            db.collection("courses").document()
        } else {
            db.collection("courses").document(course.id)
        }
        return try {
            requireUid()
            require(course.title.isNotBlank() && course.title.length <= 120) {
                "Kurs nomi 1..120 belgi bo'lishi kerak."
            }
            require(course.shortDescription.isNotBlank() && course.shortDescription.length <= 400) {
                "Qisqa tavsif 1..400 belgi bo'lishi kerak."
            }
            require(course.imageBase64.length <= 350_000) {
                "Rasm hajmi belgilangan limitdan oshib ketdi."
            }

            val baseFields = mutableMapOf<String, Any>(
                "title" to course.title.trim().take(120),
                "shortDescription" to course.shortDescription.trim().take(400),
                "fullDescription" to course.fullDescription.trim().take(2000),
                "imageUrl" to course.imageUrl.trim().take(600),
                "imageBase64" to course.imageBase64,
                "priceText" to course.priceText.trim().take(100),
                "durationText" to course.durationText.trim().take(100),
                "scheduleText" to course.scheduleText.trim().take(120),
                "ageGroupText" to course.ageGroupText.trim().take(100),
                "iconKey" to course.iconKey.ifBlank { "code" }.take(50),
                "displayOrder" to course.displayOrder.coerceIn(0L, 1000L),
                "published" to course.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(baseFields).await()
            } else {
                docRef.update(baseFields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleCoursePublished(courseId: String, published: Boolean): Result<Unit> {
        val docRef = db.collection("courses").document(courseId)
        return try {
            requireUid()
            require(courseId.isNotBlank())
            docRef.update(
                mapOf(
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCourse(courseId: String): Result<Unit> {
        val docRef = db.collection("courses").document(courseId)
        return try {
            requireUid()
            require(courseId.isNotBlank())
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveGalleryItem(item: GalleryItem): Result<Unit> {
        val isCreate = item.id.isBlank()
        val docRef = if (isCreate) {
            db.collection("gallery").document()
        } else {
            db.collection("gallery").document(item.id)
        }
        return try {
            requireUid()
            require(item.title.isNotBlank() && item.title.length <= 150) {
                "Sarlavha 1..150 belgi bo'lishi kerak."
            }
            require(item.category.isNotBlank() && item.category.length <= 80) {
                "Kategoriya tanlanishi kerak."
            }
            require(item.mediaType in listOf("photo", "video")) {
                "Media turi photo yoki video bo'lishi kerak."
            }
            require(item.mediaBase64.length <= 350_000) {
                "Media fayl hajmi juda katta."
            }

            val baseFields = mutableMapOf<String, Any>(
                "title" to item.title.trim().take(150),
                "description" to item.description.trim().take(1500),
                "category" to item.category.trim().take(80),
                "mediaType" to item.mediaType,
                "mediaUrl" to item.mediaUrl.trim().take(600),
                "mediaBase64" to item.mediaBase64,
                "publishedDateText" to item.publishedDateText.trim().take(40),
                "published" to item.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(baseFields).await()
            } else {
                docRef.update(baseFields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleGalleryPublished(itemId: String, published: Boolean): Result<Unit> {
        val docRef = db.collection("gallery").document(itemId)
        return try {
            requireUid()
            require(itemId.isNotBlank())
            docRef.update(
                mapOf(
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteGalleryItem(itemId: String): Result<Unit> {
        val docRef = db.collection("gallery").document(itemId)
        return try {
            requireUid()
            require(itemId.isNotBlank())
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveAdvantage(advantage: Advantage): Result<Unit> {
        val isCreate = advantage.id.isBlank()
        val docRef = if (isCreate) {
            db.collection("advantages").document()
        } else {
            db.collection("advantages").document(advantage.id)
        }
        return try {
            requireUid()
            require(advantage.title.isNotBlank() && advantage.title.length <= 120) {
                "Afzallik nomi 1..120 belgi bo'lishi kerak."
            }
            require(advantage.description.isNotBlank() && advantage.description.length <= 500) {
                "Tavsif 1..500 belgi bo'lishi kerak."
            }
            val baseFields = mutableMapOf<String, Any>(
                "title" to advantage.title.trim().take(120),
                "description" to advantage.description.trim().take(500),
                "iconKey" to advantage.iconKey.ifBlank { "school" }.take(50),
                "displayOrder" to advantage.displayOrder.coerceIn(0L, 1000L),
                "published" to advantage.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(baseFields).await()
            } else {
                docRef.update(baseFields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdvantage(advantageId: String): Result<Unit> {
        val docRef = db.collection("advantages").document(advantageId)
        return try {
            requireUid()
            require(advantageId.isNotBlank())
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markContactMessageRead(messageId: String, read: Boolean): Result<Unit> {
        val docRef = db.collection("contact_messages").document(messageId)
        return try {
            requireUid()
            require(messageId.isNotBlank())
            docRef.update(
                mapOf(
                    "read" to read,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteContactMessage(messageId: String): Result<Unit> {
        val docRef = db.collection("contact_messages").document(messageId)
        return try {
            requireUid()
            require(messageId.isNotBlank())
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun addAdminUser(uid: String, email: String, displayName: String, role: String): Result<Unit> {
        val cleanUid = uid.trim()
        val docRef = db.collection("admin_users").document(cleanUid)
        return try {
            requireUid()
            require(cleanUid.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) {
                "UID noto'g'ri formatda."
            }
            require(email.trim().length in 3..150) {
                "Email manzilini to'g'ri kiriting."
            }
            val safeRole = if (role == "super_admin") "super_admin" else "admin"
            val payload = mapOf(
                "email" to email.trim().take(150),
                "displayName" to displayName.trim().take(120),
                "role" to safeRole,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminUser(uid: String): Result<Unit> {
        val docRef = db.collection("admin_users").document(uid)
        return try {
            requireUid()
            require(uid.isNotBlank())
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialDataIfEmpty(): Result<Unit> {
        return try {
            requireUid()
            val settingsDoc = db.collection("site_settings").document("main").get().await()
            if (!settingsDoc.exists()) {
                saveSiteSettings(AcademyDefaults.defaultSiteSettings).getOrThrow()
            }
            val existingCourses = db.collection("courses").limit(1).get().await()
            if (existingCourses.isEmpty) {
                AcademyDefaults.defaultCourses.forEach { course ->
                    val payload = mapOf(
                        "title" to course.title,
                        "shortDescription" to course.shortDescription,
                        "fullDescription" to course.fullDescription,
                        "imageUrl" to "",
                        "imageBase64" to "",
                        "priceText" to "",
                        "durationText" to "",
                        "scheduleText" to "",
                        "ageGroupText" to "",
                        "iconKey" to course.iconKey,
                        "displayOrder" to course.displayOrder,
                        "published" to course.published,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("courses").document(course.id).set(payload).await()
                }
            }
            val existingAdvantages = db.collection("advantages").limit(1).get().await()
            if (existingAdvantages.isEmpty) {
                AcademyDefaults.defaultAdvantages.forEach { adv ->
                    val payload = mapOf(
                        "title" to adv.title,
                        "description" to adv.description,
                        "iconKey" to adv.iconKey,
                        "displayOrder" to adv.displayOrder,
                        "published" to adv.published,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("advantages").document(adv.id).set(payload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seedInitialData")
            Result.failure(e)
        }
    }

    private fun parseSiteSettings(snapshot: DocumentSnapshot): SiteSettings {
        val data = snapshot.data ?: return AcademyDefaults.defaultSiteSettings
        val rawStats = (data["stats"] as? List<*>)?.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val label = map["label"] as? String ?: return@mapNotNull null
            val value = (map["value"] as? Number)?.toLong() ?: 0L
            AcademyStat(label = label, value = value)
        } ?: emptyList()

        val rawPhotos = (data["academyPhotos"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

        return SiteSettings(
            id = snapshot.id,
            heroTitle = data["heroTitle"] as? String ?: AcademyDefaults.defaultSiteSettings.heroTitle,
            heroDescription = data["heroDescription"] as? String ?: AcademyDefaults.defaultSiteSettings.heroDescription,
            mainSlogan = data["mainSlogan"] as? String ?: AcademyDefaults.defaultSiteSettings.mainSlogan,
            secondarySlogan = data["secondarySlogan"] as? String ?: AcademyDefaults.defaultSiteSettings.secondarySlogan,
            aboutTitle = data["aboutTitle"] as? String ?: AcademyDefaults.defaultSiteSettings.aboutTitle,
            aboutDescription = data["aboutDescription"] as? String ?: AcademyDefaults.defaultSiteSettings.aboutDescription,
            mission = data["mission"] as? String ?: AcademyDefaults.defaultSiteSettings.mission,
            vision = data["vision"] as? String ?: AcademyDefaults.defaultSiteSettings.vision,
            learningEnvironment = data["learningEnvironment"] as? String ?: AcademyDefaults.defaultSiteSettings.learningEnvironment,
            academyPhotos = rawPhotos,
            stats = rawStats,
            phonePrimary = data["phonePrimary"] as? String ?: AcademyDefaults.defaultSiteSettings.phonePrimary,
            phoneSecondary = data["phoneSecondary"] as? String ?: AcademyDefaults.defaultSiteSettings.phoneSecondary,
            telegramAdmin = data["telegramAdmin"] as? String ?: AcademyDefaults.defaultSiteSettings.telegramAdmin,
            telegramChannel = data["telegramChannel"] as? String ?: AcademyDefaults.defaultSiteSettings.telegramChannel,
            mapsUrl = data["mapsUrl"] as? String ?: AcademyDefaults.defaultSiteSettings.mapsUrl,
            address = data["address"] as? String ?: AcademyDefaults.defaultSiteSettings.address,
            footerDescription = data["footerDescription"] as? String ?: AcademyDefaults.defaultSiteSettings.footerDescription,
            copyrightText = data["copyrightText"] as? String ?: AcademyDefaults.defaultSiteSettings.copyrightText,
            updatedAt = snapshot.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}
