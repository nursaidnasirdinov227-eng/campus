package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AcademyStat(
    val label: String = "",
    val value: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class SiteSettings(
    @DocumentId val id: String = "",
    val heroTitle: String = "",
    val heroDescription: String = "",
    val mainSlogan: String = "",
    val secondarySlogan: String = "",
    val aboutTitle: String = "",
    val aboutDescription: String = "",
    val mission: String = "",
    val vision: String = "",
    val learningEnvironment: String = "",
    val academyPhotos: List<String> = emptyList(),
    val stats: List<AcademyStat> = emptyList(),
    val phonePrimary: String = "",
    val phoneSecondary: String = "",
    val telegramAdmin: String = "",
    val telegramChannel: String = "",
    val mapsUrl: String = "",
    val address: String = "",
    val footerDescription: String = "",
    val copyrightText: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val title: String = "",
    val shortDescription: String = "",
    val fullDescription: String = "",
    val imageUrl: String = "",
    val imageBase64: String = "",
    val priceText: String = "",
    val durationText: String = "",
    val scheduleText: String = "",
    val ageGroupText: String = "",
    val iconKey: String = "code",
    val displayOrder: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val mediaType: String = "photo",
    val mediaUrl: String = "",
    val mediaBase64: String = "",
    val publishedDateText: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Advantage(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val iconKey: String = "school",
    val displayOrder: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContactMessage(
    @DocumentId val id: String = "",
    val fullName: String = "",
    val phone: String = "",
    val courseName: String = "",
    val message: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminUser(
    @DocumentId val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "admin",
    @ServerTimestamp val createdAt: Timestamp? = null
)

object AcademyDefaults {
    const val BOOTSTRAPPED_ADMIN_EMAIL = "nursaidnasirdinov227@gmail.com"

    val defaultSiteSettings = SiteSettings(
        id = "main",
        heroTitle = "Kelajagingni IT bilan yarat!",
        heroDescription = "Campus IT Academy — zamonaviy texnologiyalar, dasturlash va kreativ fikrlashni o'rganish uchun eng yaxshi muhit.",
        mainSlogan = "Kelajagingni bugundan yarat!",
        secondarySlogan = "Zamonaviy bilimlar. Cheksiz imkoniyatlar.",
        aboutTitle = "Biz haqimizda",
        aboutDescription = "Campus IT Academy — yoshlar va IT sohasiga qiziquvchilar uchun zamonaviy bilim va amaliy ko'nikmalar berishga yo'naltirilgan o'quv markazi.",
        mission = "Har bir o'quvchiga zamonaviy raqamli kasblarni amaliyotga asoslangan holda o'rgatish va texnologik fikrlashni rivojlantirish.",
        vision = "Xalqaro standartlarga mos, innovatsion loyihalar va kuchli IT mutaxassislarni yetishtiruvchi yetakchi ta'lim markaziga aylanish.",
        learningEnvironment = "Yorug' va zamonaviy jihozlangan auditoriyalar, jamoaviy kovorking hududi hamda amaliy laboratoriyalar o'quvchilarning erkin ijod qilishi uchun yaratilgan.",
        academyPhotos = emptyList(),
        stats = emptyList(), // Admin paneldan sozlanadi, o'ylab topilgan raqamlar yo'q
        phonePrimary = "+998 93 263 34 56",
        phoneSecondary = "+998 93 038 25 24",
        telegramAdmin = "@Campus_LC_admin",
        telegramChannel = "@Campus_AYTI_academy",
        mapsUrl = "https://maps.app.goo.gl/qNVE2dnvfTCQ53LX6",
        address = "Campus IT Academy (Google Maps orqali manzil)",
        footerDescription = "Campus IT Academy — zamonaviy texnologiyalar, dasturlash, robototexnika, grafik dizayn va sun'iy intellekt ta'lim markazi.",
        copyrightText = "© 2026 Campus IT Academy. Barcha huquqlar himoyalangan."
    )

    val defaultCourses = listOf(
        Course(
            id = "course_programming",
            title = "DASTURLASH",
            shortDescription = "Zamonaviy dasturlash tillari va web texnologiyalarini o'rganing.",
            fullDescription = "Algoritmlash asoslari, zamonaviy web dasturlash (HTML, CSS, JavaScript, TypeScript, React) hamda backend va mobil texnologiyalar bilan real loyihalar yaratishni o'rganasiz.",
            iconKey = "code",
            displayOrder = 1L,
            published = true
        ),
        Course(
            id = "course_robotics",
            title = "ROBOTOTEXNIKA",
            shortDescription = "Robotlar, elektronika va texnologik loyihalar yaratish sirlarini o'rganing.",
            fullDescription = "Mikrokontrollerlar, datchiklar, sxemotexnika va avtomatlashtirilgan tizimlarni loyihalash orqali muhandislik hamda mexatronika ko'nikmalarini amaliyotda egallaysiz.",
            iconKey = "robotics",
            displayOrder = 2L,
            published = true
        ),
        Course(
            id = "course_design",
            title = "GRAFIK DIZAYN",
            shortDescription = "Kreativ fikrlash va professional grafik dizayn ko'nikmalarini rivojlantiring.",
            fullDescription = "Vizual brending, kompozitsiya, tipografika, zamonaviy dizayn dasturlari va UI/UX asoslari yordamida portfolio uchun sifatli kreativ loyihalar tayyorlaysiz.",
            iconKey = "design",
            displayOrder = 3L,
            published = true
        ),
        Course(
            id = "course_ai",
            title = "SUN'IY INTELLEKT",
            shortDescription = "Sun'iy intellekt texnologiyalari va AI vositalaridan foydalanishni o'rganing.",
            fullDescription = "Zamonaviy AI vositalari, prompt muhandisligi, ma'lumotlar bilan ishlash va sun'iy intellektni kundalik ish hamda raqamli mahsulotlarga tatbiq etishni o'rganasiz.",
            iconKey = "ai",
            displayOrder = 4L,
            published = true
        )
    )

    val defaultAdvantages = listOf(
        Advantage(
            id = "adv_modern_knowledge",
            title = "Zamonaviy IT bilimlar",
            description = "Bozor talablariga mos, muntazam yangilanib boradigan o'quv dasturlari asosida ta'lim.",
            iconKey = "school",
            displayOrder = 1L,
            published = true
        ),
        Advantage(
            id = "adv_practical",
            title = "Amaliy mashg'ulotlar",
            description = "Har bir mavzu real kod, dizayn va muhandislik topshiriqlari orqali mustahkamlanadi.",
            iconKey = "build",
            displayOrder = 2L,
            published = true
        ),
        Advantage(
            id = "adv_creative",
            title = "Kreativ muhit",
            description = "O'quvchilarni ilhomlantiradigan, jamoaviy ishlash va fikr almashishga qulay zamonaviy makon.",
            iconKey = "lightbulb",
            displayOrder = 3L,
            published = true
        ),
        Advantage(
            id = "adv_projects",
            title = "Texnologik loyihalar",
            description = "Kurs davomida portfoliongizni boyitadigan haqiqiy texnologik loyihalar ishlab chiqasiz.",
            iconKey = "rocket",
            displayOrder = 4L,
            published = true
        )
    )
}
