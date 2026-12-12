package com.example.data.model

enum class LibraryCategory {
    ALL,
    BOOKS_PDF,
    AUDIO_VIDEO
}

enum class ResourceType {
    PDF,
    AUDIO,
    VIDEO,
    OTHER
}

data class ResourceUiState<T>(
    val isLoading: Boolean = false,
    val data: T,
    val error: String? = null,
    val hasLoaded: Boolean = false
)

data class CampusIdentityMe(
    val type: String,
    val id: Int
)

data class CampusMessageItem(
    val id: Int,
    val senderType: String,
    val senderId: Int,
    val senderName: String,
    val toType: String,
    val toId: Int,
    val subject: String,
    val message: String,
    val attachmentUrl: String?,
    val isRead: Boolean,
    val createdAt: String,
    val isFromStudent: Boolean
)

data class AnnouncementItem(
    val id: Int,
    val categoryLabel: String,
    val isImportant: Boolean,
    val dateLabel: String,
    val title: String,
    val body: String,
    val isRead: Boolean
)

data class CalendarEventItem(
    val id: Int,
    val title: String,
    val details: String,
    val eventType: String,
    val startsAt: String,
    val endsAt: String,
    val classId: Int?,
    val classTitle: String,
    val createdAt: String,
    val isExam: Boolean
)

data class CampusTicketSummary(
    val id: Int,
    val subject: String,
    val message: String,
    val category: String,
    val priority: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String
)

data class CampusTicketReply(
    val id: Int,
    val senderType: String,
    val senderName: String,
    val message: String,
    val createdAt: String,
    val isFromStudent: Boolean
)

data class CampusTicketDetail(
    val ticket: CampusTicketSummary,
    val replies: List<CampusTicketReply>
)

data class LibraryResource(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val mime: String,
    val url: String,
    val classId: Int?,
    val teacherId: Int?,
    val createdAt: String,
    val classTitle: String,
    val type: ResourceType
)

data class ArchiveSessionItem(
    val id: Int,
    val classId: Int?,
    val title: String,
    val description: String,
    val mime: String,
    val url: String,
    val durationMinutes: Int?,
    val sessionDate: String,
    val createdAt: String,
    val classTitle: String,
    val type: ResourceType
)

data class CourseClassSummary(
    val classId: Int,
    val title: String,
    val nextEventTitle: String?,
    val nextEventTime: String?,
    val archiveCount: Int,
    val libraryCount: Int
)

data class BoardPage(
    val index: Int,
    val title: String,
    val lines: List<String>,
    val elementCount: Int
)

data class CampusBoardState(
    val classId: Int? = null,
    val classTitle: String = "",
    val pages: List<BoardPage> = emptyList(),
    val activePage: Int = 0,
    val updatedAt: String? = null,
    val readOnly: Boolean = true
)

data class CertificateItem(
    val id: Int,
    val title: String,
    val courseTitle: String,
    val certificateCode: String,
    val issuedAt: String
)

sealed interface FileOpenOutcome {
    data class Success(val message: String) : FileOpenOutcome
    data class Error(val message: String) : FileOpenOutcome
}
