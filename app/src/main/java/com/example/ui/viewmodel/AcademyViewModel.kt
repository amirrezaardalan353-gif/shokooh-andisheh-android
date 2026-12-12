package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.SecureTokenStorage
import com.example.data.local.StudentAccountEntity
import com.example.data.model.AnnouncementItem
import com.example.data.model.ArchiveSessionItem
import com.example.data.model.CalendarEventItem
import com.example.data.model.CampusBoardState
import com.example.data.model.CampusIdentityMe
import com.example.data.model.CampusMessageItem
import com.example.data.model.CampusTicketDetail
import com.example.data.model.CampusTicketSummary
import com.example.data.model.CertificateItem
import com.example.data.model.CourseClassSummary
import com.example.data.model.FileOpenOutcome
import com.example.data.model.LibraryCategory
import com.example.data.model.LibraryResource
import com.example.data.model.ResourceUiState
import com.example.data.remote.NetworkModule
import com.example.data.remote.ShokoohApiService
import com.example.data.repository.AcademyRepository
import com.example.data.repository.AuthResult
import com.example.data.repository.CampusResult
import com.example.data.repository.SessionCheckResult
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AcademyViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStorage = SecureTokenStorage(application)
    private val prefs = PreferencesManager(application)
    private val database = AppDatabase.getInstance(application)

    private val _sessionExpiredEvent = MutableStateFlow(false)
    val sessionExpiredEvent: StateFlow<Boolean> = _sessionExpiredEvent.asStateFlow()

    private val apiService: ShokoohApiService = NetworkModule.createApiService(
        tokenStorage = tokenStorage,
        onUnauthorized = {
            viewModelScope.launch {
                repository.logout()
                clearPortalState()
                _authError.value = "اعتبار نشست ۱۲ ساعته شما به پایان رسیده است. لطفاً دوباره وارد شوید."
                _sessionExpiredEvent.value = true
            }
        }
    )

    private val repository: AcademyRepository = AcademyRepository(
        database = database,
        prefs = prefs,
        tokenStorage = tokenStorage,
        apiService = apiService
    )

    val currentStudent: StateFlow<StudentAccountEntity?> = repository.currentStudent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val notifyClassStart: StateFlow<Boolean> = repository.notifyClassStart
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val notifyDeadline: StateFlow<Boolean> = repository.notifyDeadline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _initialRoute = MutableStateFlow<String?>(null)
    val initialRoute: StateFlow<String?> = _initialRoute.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _pendingMobile = MutableStateFlow("")
    val pendingMobile: StateFlow<String> = _pendingMobile.asStateFlow()

    private val _pendingMessage = MutableStateFlow<String?>(null)
    val pendingMessage: StateFlow<String?> = _pendingMessage.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    // ---- Connected Campus Resource States ----

    private val _meState = MutableStateFlow<CampusIdentityMe?>(null)
    val meState: StateFlow<CampusIdentityMe?> = _meState.asStateFlow()

    private val _messagesState = MutableStateFlow(ResourceUiState<List<CampusMessageItem>>(data = emptyList()))
    val messagesState: StateFlow<ResourceUiState<List<CampusMessageItem>>> = _messagesState.asStateFlow()

    private val _unreadMessagesCount = MutableStateFlow(0)
    val unreadMessagesCount: StateFlow<Int> = _unreadMessagesCount.asStateFlow()

    private val _isSendingMessage = MutableStateFlow(false)
    val isSendingMessage: StateFlow<Boolean> = _isSendingMessage.asStateFlow()

    private val _noticesState = MutableStateFlow(ResourceUiState<List<AnnouncementItem>>(data = emptyList()))
    val noticesState: StateFlow<ResourceUiState<List<AnnouncementItem>>> = _noticesState.asStateFlow()

    private val _calendarState = MutableStateFlow(ResourceUiState<List<CalendarEventItem>>(data = emptyList()))
    val calendarState: StateFlow<ResourceUiState<List<CalendarEventItem>>> = _calendarState.asStateFlow()

    private val _ticketsState = MutableStateFlow(ResourceUiState<List<CampusTicketSummary>>(data = emptyList()))
    val ticketsState: StateFlow<ResourceUiState<List<CampusTicketSummary>>> = _ticketsState.asStateFlow()

    private val _ticketDetails = MutableStateFlow<Map<Int, ResourceUiState<CampusTicketDetail?>>>(emptyMap())
    val ticketDetails: StateFlow<Map<Int, ResourceUiState<CampusTicketDetail?>>> = _ticketDetails.asStateFlow()

    private val _isCreatingTicket = MutableStateFlow(false)
    val isCreatingTicket: StateFlow<Boolean> = _isCreatingTicket.asStateFlow()

    private val _replyingTicketIds = MutableStateFlow<Set<Int>>(emptySet())
    val replyingTicketIds: StateFlow<Set<Int>> = _replyingTicketIds.asStateFlow()

    private val _libraryState = MutableStateFlow(ResourceUiState<List<LibraryResource>>(data = emptyList()))
    val libraryState: StateFlow<ResourceUiState<List<LibraryResource>>> = _libraryState.asStateFlow()

    private val _libraryQuery = MutableStateFlow("")
    val libraryQuery: StateFlow<String> = _libraryQuery.asStateFlow()

    private val _libraryCategory = MutableStateFlow(LibraryCategory.ALL)
    val libraryCategory: StateFlow<LibraryCategory> = _libraryCategory.asStateFlow()

    private val _archivesState = MutableStateFlow(ResourceUiState<List<ArchiveSessionItem>>(data = emptyList()))
    val archivesState: StateFlow<ResourceUiState<List<ArchiveSessionItem>>> = _archivesState.asStateFlow()

    private val _certificatesState = MutableStateFlow(ResourceUiState<List<CertificateItem>>(data = emptyList()))
    val certificatesState: StateFlow<ResourceUiState<List<CertificateItem>>> = _certificatesState.asStateFlow()

    private val _boardState = MutableStateFlow(ResourceUiState(data = CampusBoardState()))
    val boardState: StateFlow<ResourceUiState<CampusBoardState>> = _boardState.asStateFlow()

    private val _selectedBoardClassId = MutableStateFlow<Int?>(null)
    val selectedBoardClassId: StateFlow<Int?> = _selectedBoardClassId.asStateFlow()

    private val _openingFileKeys = MutableStateFlow<Set<String>>(emptySet())
    val openingFileKeys: StateFlow<Set<String>> = _openingFileKeys.asStateFlow()

    /**
     * Derives distinct classes strictly from verified server calendar, archive, and library payloads.
     */
    val derivedCourses: StateFlow<List<CourseClassSummary>> = combine(
        _calendarState,
        _archivesState,
        _libraryState
    ) { calendar, archives, library ->
        val classMap = linkedMapOf<Int, String>()
        calendar.data.forEach { ev ->
            val cid = ev.classId
            if (cid != null && cid > 0) {
                classMap.putIfAbsent(cid, ev.classTitle.ifBlank { ev.title })
            }
        }
        archives.data.forEach { arch ->
            val cid = arch.classId
            if (cid != null && cid > 0) {
                classMap.putIfAbsent(cid, arch.classTitle.ifBlank { arch.title })
            }
        }
        library.data.forEach { lib ->
            val cid = lib.classId
            if (cid != null && cid > 0) {
                classMap.putIfAbsent(cid, lib.classTitle.ifBlank { lib.title })
            }
        }
        classMap.entries.map { (cid, title) ->
            val nextEvent = calendar.data.firstOrNull { it.classId == cid }
            CourseClassSummary(
                classId = cid,
                title = title,
                nextEventTitle = nextEvent?.title,
                nextEventTime = nextEvent?.startsAt,
                archiveCount = archives.data.count { it.classId == cid },
                libraryCount = library.data.count { it.classId == cid }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _initialRoute.value = when (val check = repository.restoreAndVerifySession()) {
                is SessionCheckResult.Authenticated -> {
                    _sessionExpiredEvent.value = false
                    refreshPortalData()
                    com.example.ui.navigation.Routes.STUDENT_HOME
                }
                is SessionCheckResult.Pending -> {
                    _sessionExpiredEvent.value = false
                    _pendingMessage.value = check.message
                    com.example.ui.navigation.Routes.PENDING_APPROVAL
                }
                SessionCheckResult.Expired -> {
                    _sessionExpiredEvent.value = false
                    _authError.value = "اعتبار نشست شما منقضی شده است. لطفاً دوباره وارد شوید."
                    com.example.ui.navigation.Routes.LOGIN
                }
                SessionCheckResult.Unauthenticated -> {
                    _sessionExpiredEvent.value = false
                    com.example.ui.navigation.Routes.WELCOME
                }
            }
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun consumeSessionExpiredEvent() {
        _sessionExpiredEvent.value = false
    }

    fun login(mobile: String, password: String, onResult: (AuthResult) -> Unit) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            try {
                val result = repository.login(mobile, password)
                when (result) {
                    is AuthResult.Error -> _authError.value = result.message
                    is AuthResult.Pending -> {
                        _pendingMobile.value = result.mobile
                        _pendingMessage.value = result.message
                    }
                    is AuthResult.Success -> {
                        _pendingMobile.value = ""
                        _pendingMessage.value = null
                        _sessionExpiredEvent.value = false
                        clearPortalState()
                        refreshPortalData()
                    }
                }
                onResult(result)
            } finally {
                _isAuthLoading.value = false
            }
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        mobile: String,
        password: String,
        confirmPassword: String,
        onResult: (AuthResult) -> Unit
    ) {
        if (_isAuthLoading.value) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            try {
                val result = repository.register(firstName, lastName, mobile, password, confirmPassword)
                when (result) {
                    is AuthResult.Error -> _authError.value = result.message
                    is AuthResult.Pending -> {
                        _pendingMobile.value = result.mobile
                        _pendingMessage.value = result.message
                    }
                    is AuthResult.Success -> {
                        _pendingMobile.value = ""
                        _pendingMessage.value = null
                        _sessionExpiredEvent.value = false
                        clearPortalState()
                        refreshPortalData()
                    }
                }
                onResult(result)
            } finally {
                _isAuthLoading.value = false
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            clearPortalState()
            _pendingMobile.value = ""
            _pendingMessage.value = null
            _authError.value = null
            onComplete()
        }
    }

    private fun clearPortalState() {
        _meState.value = null
        _messagesState.value = ResourceUiState(data = emptyList())
        _unreadMessagesCount.value = 0
        _noticesState.value = ResourceUiState(data = emptyList())
        _calendarState.value = ResourceUiState(data = emptyList())
        _ticketsState.value = ResourceUiState(data = emptyList())
        _ticketDetails.value = emptyMap()
        _libraryState.value = ResourceUiState(data = emptyList())
        _libraryQuery.value = ""
        _libraryCategory.value = LibraryCategory.ALL
        _archivesState.value = ResourceUiState(data = emptyList())
        _certificatesState.value = ResourceUiState(data = emptyList())
        _boardState.value = ResourceUiState(data = CampusBoardState())
        _selectedBoardClassId.value = null
        _openingFileKeys.value = emptySet()
    }

    fun refreshPortalData() {
        viewModelScope.launch {
            coroutineScope {
                val meJob = async { loadMe() }
                val noticesJob = async { loadNotices() }
                val messagesJob = async { loadMessages() }
                val calendarJob = async { loadCalendar() }
                val archivesJob = async { loadArchives() }
                val libraryJob = async { loadLibrary() }
                val certificatesJob = async { loadCertificates() }
                val ticketsJob = async { loadTickets() }
                meJob.await()
                noticesJob.await()
                messagesJob.await()
                calendarJob.await()
                archivesJob.await()
                libraryJob.await()
                certificatesJob.await()
                ticketsJob.await()
            }
        }
    }

    fun loadMe() {
        viewModelScope.launch {
            when (val res = repository.fetchMe()) {
                is CampusResult.Success -> _meState.value = res.data
                is CampusResult.Error -> Unit
            }
        }
    }

    fun loadMessages() {
        viewModelScope.launch {
            _messagesState.update { it.copy(isLoading = true, error = null) }
            val studentId = currentStudent.value?.studentId ?: _meState.value?.id ?: 0
            when (val res = repository.fetchMessages(studentId)) {
                is CampusResult.Success -> {
                    _messagesState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data.items,
                        error = null,
                        hasLoaded = true
                    )
                    _unreadMessagesCount.value = res.data.unread
                }
                is CampusResult.Error -> {
                    _messagesState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun sendMessage(
        subject: String,
        message: String,
        onOutcome: (Boolean, String) -> Unit
    ) {
        val cleanMessage = message.trim()
        if (cleanMessage.isEmpty() || _isSendingMessage.value) return
        viewModelScope.launch {
            _isSendingMessage.value = true
            try {
                when (val res = repository.sendMessage(subject, cleanMessage)) {
                    is CampusResult.Success -> {
                        loadMessages()
                        onOutcome(true, "پیام شما با موفقیت به واحد آموزش ارسال شد.")
                    }
                    is CampusResult.Error -> onOutcome(false, res.message)
                }
            } finally {
                _isSendingMessage.value = false
            }
        }
    }

    fun markMessageRead(id: Int) {
        val existing = _messagesState.value.data.firstOrNull { it.id == id } ?: return
        if (existing.isRead) return
        _messagesState.update { state ->
            state.copy(
                data = state.data.map { if (it.id == id) it.copy(isRead = true) else it }
            )
        }
        _unreadMessagesCount.update { (it - 1).coerceAtLeast(0) }
        viewModelScope.launch {
            if (repository.markMessageRead(id) is CampusResult.Error) {
                loadMessages()
            }
        }
    }

    fun loadNotices() {
        viewModelScope.launch {
            _noticesState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.fetchNotices()) {
                is CampusResult.Success -> {
                    _noticesState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data,
                        error = null,
                        hasLoaded = true
                    )
                }
                is CampusResult.Error -> {
                    _noticesState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun markNoticeRead(id: Int) {
        val existing = _noticesState.value.data.firstOrNull { it.id == id } ?: return
        if (existing.isRead) return
        _noticesState.update { state ->
            state.copy(
                data = state.data.map { if (it.id == id) it.copy(isRead = true) else it }
            )
        }
        viewModelScope.launch {
            if (repository.markNoticeRead(id) is CampusResult.Error) {
                loadNotices()
            }
        }
    }

    fun loadCalendar() {
        viewModelScope.launch {
            _calendarState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.fetchCalendar()) {
                is CampusResult.Success -> {
                    _calendarState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data,
                        error = null,
                        hasLoaded = true
                    )
                }
                is CampusResult.Error -> {
                    _calendarState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun loadTickets() {
        viewModelScope.launch {
            _ticketsState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.fetchTickets()) {
                is CampusResult.Success -> {
                    _ticketsState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data,
                        error = null,
                        hasLoaded = true
                    )
                }
                is CampusResult.Error -> {
                    _ticketsState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun loadTicketDetail(ticketId: Int) {
        viewModelScope.launch {
            _ticketDetails.update { map ->
                val current = map[ticketId]?.data
                map + (ticketId to ResourceUiState(isLoading = true, data = current, error = null))
            }
            when (val res = repository.fetchTicketDetail(ticketId)) {
                is CampusResult.Success -> {
                    _ticketDetails.update { map ->
                        map + (ticketId to ResourceUiState(
                            isLoading = false,
                            data = res.data,
                            error = null,
                            hasLoaded = true
                        ))
                    }
                }
                is CampusResult.Error -> {
                    _ticketDetails.update { map ->
                        val current = map[ticketId]?.data
                        map + (ticketId to ResourceUiState(
                            isLoading = false,
                            data = current,
                            error = res.message,
                            hasLoaded = true
                        ))
                    }
                }
            }
        }
    }

    fun createSupportTicket(
        subject: String,
        message: String,
        category: String = "عمومی",
        priority: String = "normal",
        onOutcome: (Boolean, String) -> Unit
    ) {
        if (subject.isBlank() || message.isBlank() || _isCreatingTicket.value) return
        viewModelScope.launch {
            _isCreatingTicket.value = true
            try {
                when (val res = repository.createTicket(subject, message, category, priority)) {
                    is CampusResult.Success -> {
                        loadTickets()
                        onOutcome(true, "تیکت پشتیبانی با موفقیت در سرور ثبت شد.")
                    }
                    is CampusResult.Error -> onOutcome(false, res.message)
                }
            } finally {
                _isCreatingTicket.value = false
            }
        }
    }

    fun replySupportTicket(
        ticketId: Int,
        message: String,
        onOutcome: (Boolean, String) -> Unit
    ) {
        val clean = message.trim()
        if (clean.isEmpty() || ticketId in _replyingTicketIds.value) return
        viewModelScope.launch {
            _replyingTicketIds.update { it + ticketId }
            try {
                when (val res = repository.replyTicket(ticketId, clean)) {
                    is CampusResult.Success -> {
                        _ticketDetails.update { map ->
                            val existing = map[ticketId]?.data
                            if (existing != null) {
                                map + (ticketId to ResourceUiState(
                                    isLoading = false,
                                    data = existing.copy(replies = res.data),
                                    error = null,
                                    hasLoaded = true
                                ))
                            } else {
                                map
                            }
                        }
                        loadTicketDetail(ticketId)
                        onOutcome(true, "پاسخ شما ثبت شد.")
                    }
                    is CampusResult.Error -> onOutcome(false, res.message)
                }
            } finally {
                _replyingTicketIds.update { it - ticketId }
            }
        }
    }

    fun loadLibrary() {
        viewModelScope.launch {
            _libraryState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.fetchLibrary()) {
                is CampusResult.Success -> {
                    _libraryState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data,
                        error = null,
                        hasLoaded = true
                    )
                }
                is CampusResult.Error -> {
                    _libraryState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun setLibraryQuery(query: String) {
        _libraryQuery.value = query
    }

    fun setLibraryCategory(category: LibraryCategory) {
        _libraryCategory.value = category
    }

    fun loadArchives() {
        viewModelScope.launch {
            _archivesState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.fetchArchives()) {
                is CampusResult.Success -> {
                    _archivesState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data,
                        error = null,
                        hasLoaded = true
                    )
                }
                is CampusResult.Error -> {
                    _archivesState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun loadCertificates() {
        viewModelScope.launch {
            _certificatesState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.fetchCertificates()) {
                is CampusResult.Success -> {
                    _certificatesState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data,
                        error = null,
                        hasLoaded = true
                    )
                }
                is CampusResult.Error -> {
                    _certificatesState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun openBoardForClass(classId: Int?) {
        val courses = derivedCourses.value
        val targetId = classId ?: _selectedBoardClassId.value ?: courses.firstOrNull()?.classId
        if (targetId == null || targetId <= 0) {
            _selectedBoardClassId.value = null
            _boardState.value = ResourceUiState(
                isLoading = false,
                data = CampusBoardState(),
                error = null,
                hasLoaded = true
            )
            return
        }
        val title = courses.firstOrNull { it.classId == targetId }?.title ?: "کلاس آنلاین"
        _selectedBoardClassId.value = targetId
        viewModelScope.launch {
            _boardState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.fetchBoard(targetId, title)) {
                is CampusResult.Success -> {
                    _boardState.value = ResourceUiState(
                        isLoading = false,
                        data = res.data,
                        error = null,
                        hasLoaded = true
                    )
                }
                is CampusResult.Error -> {
                    _boardState.update {
                        it.copy(isLoading = false, error = res.message, hasLoaded = true)
                    }
                }
            }
        }
    }

    fun selectBoardPage(index: Int) {
        _boardState.update { current ->
            val maxIdx = (current.data.pages.size - 1).coerceAtLeast(0)
            current.copy(data = current.data.copy(activePage = index.coerceIn(0, maxIdx)))
        }
    }

    fun openCampusFile(
        context: Context,
        resource: String,
        fileId: Int,
        mimeHint: String,
        titleHint: String,
        fallbackUrl: String,
        onOutcome: (FileOpenOutcome) -> Unit
    ) {
        val key = "$resource:$fileId"
        if (key in _openingFileKeys.value) return
        viewModelScope.launch {
            _openingFileKeys.update { it + key }
            try {
                val outcome = repository.openCampusFile(
                    context = context,
                    resource = resource,
                    fileId = fileId,
                    mimeHint = mimeHint,
                    titleHint = titleHint,
                    fallbackUrl = fallbackUrl
                )
                onOutcome(outcome)
            } finally {
                _openingFileKeys.update { it - key }
            }
        }
    }

    fun setNotifyClassStart(enabled: Boolean) {
        viewModelScope.launch { repository.setNotifyClassStart(enabled) }
    }

    fun setNotifyDeadline(enabled: Boolean) {
        viewModelScope.launch { repository.setNotifyDeadline(enabled) }
    }
}
