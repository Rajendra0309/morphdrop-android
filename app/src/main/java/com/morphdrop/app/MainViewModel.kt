package com.morphdrop.app

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morphdrop.app.domain.model.UpdateInfo
import com.morphdrop.app.domain.model.WhatsNewInfo
import com.morphdrop.app.BuildConfig
import com.morphdrop.app.domain.repository.SettingsRepository
import com.morphdrop.app.domain.usecase.UpdateCheckUseCase
import com.morphdrop.app.data.updater.UpdateManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val updateCheckUseCase: UpdateCheckUseCase,
    private val updateManager: UpdateManager,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val themeMode: StateFlow<com.morphdrop.app.domain.model.ThemeMode> = settingsRepository.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = com.morphdrop.app.domain.model.ThemeMode.SYSTEM
        )

    val dynamicColorEnabled: StateFlow<Boolean> = settingsRepository.dynamicColorEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    /** Visual style (Neo-Brutalist by default). Read before the first frame. */
    val appThemeStyle: StateFlow<com.morphdrop.app.domain.model.AppThemeStyle> =
        settingsRepository.appThemeStyle
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = com.morphdrop.app.domain.model.AppThemeStyle.NEO_BRUTALIST
            )

    /** Haptics on taps and buttons (Settings > Feedback, on by default). */
    val hapticsEnabled: StateFlow<Boolean> = settingsRepository.hapticsEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = true
        )

    /** Short tick sound on taps (Settings > Feedback, off by default). */
    val soundEnabled: StateFlow<Boolean> = settingsRepository.soundEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    /** Last PDF opened in the viewer + page, for the Home continue-reading card. */
    val lastOpenedPdf: StateFlow<com.morphdrop.app.domain.model.LastOpenedPdf?> =
        settingsRepository.lastOpenedPdf
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = null
            )

    fun clearLastOpenedPdf() {
        viewModelScope.launch {
            settingsRepository.clearLastOpenedPdf()
        }
    }

    /**
     * Opens the last-read PDF in the viewer at the saved page. Returns false
     * (and clears the stale entry) when the file is no longer readable.
     */
    suspend fun openLastOpenedPdf(context: android.content.Context): Boolean {
        val last = settingsRepository.lastOpenedPdf.first() ?: return false
        val uri = try {
            android.net.Uri.parse(last.uri)
        } catch (_: Exception) {
            null
        }
        val readable = uri != null && withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { true } ?: false
            } catch (_: Exception) {
                false
            }
        }
        if (!readable) {
            settingsRepository.clearLastOpenedPdf()
            return false
        }
        return try {
            val intent = android.content.Intent(context, PdfViewerActivity::class.java).apply {
                action = android.content.Intent.ACTION_VIEW
                data = uri
                putExtra("pdf_uri", uri)
                putExtra("page", last.page)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    val hasSeenWelcome: StateFlow<Boolean?> = settingsRepository.hasSeenWelcome
        .map { it }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null // Use null to indicate "loading" state
        )

    private val _whatsNewInfo = MutableStateFlow<WhatsNewInfo?>(savedStateHandle.get<WhatsNewInfo?>("whats_new_info"))
    val whatsNewInfo = _whatsNewInfo.asStateFlow()

    // Bottom search (Home + History redesign): the search button beside
    // the navbar is permanent on those screens, and tapping it opens the
    // bottom search bar. The button only bumps a counter here — it never
    // holds a screen's callback. (The first version stored the tap action
    // as a lambda the screens registered in an effect and cleared on
    // dispose; on Home that registration went stale across navigation
    // and the button silently did nothing.) The screen that is composed
    // watches the counter and toggles its own bar, so the tap works no
    // matter which screen registered what, and when. While the user is
    // typing (keyboard open) the bottom navbar hides, so the bar and the
    // pill never fight for the same space — screens push that visibility
    // here too. Screens also report whether their bar is open, so the
    // button itself can read as active while a search is open.
    private val _searchRequests = MutableStateFlow(0)
    val searchRequests = _searchRequests.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen = _isSearchOpen.asStateFlow()

    private val _isBottomNavVisible = MutableStateFlow(true)
    val isBottomNavVisible = _isBottomNavVisible.asStateFlow()

    fun requestSearch() {
        _searchRequests.value += 1
    }

    fun setSearchOpen(open: Boolean) {
        _isSearchOpen.value = open
    }

    fun setBottomNavVisible(visible: Boolean) {
        _isBottomNavVisible.value = visible
    }

    fun resetSearch() {
        _isSearchOpen.value = false
        _isBottomNavVisible.value = true
    }

    /**
     * A file (or files) shared to the app from another app. Home shows
     * the same "Convert this file" picker for it as for a file picked
     * from its own drop zone — the share path must not auto-pick a tool.
     */
    data class PendingSharedFile(
        val uris: List<android.net.Uri>,
        val fileName: String = ""
    )

    private val _pendingSharedFile = MutableStateFlow<PendingSharedFile?>(null)
    val pendingSharedFile = _pendingSharedFile.asStateFlow()

    fun setPendingSharedFile(uris: List<android.net.Uri>, fileName: String = "") {
        _pendingSharedFile.value = PendingSharedFile(uris, fileName)
    }

    fun clearPendingSharedFile() {
        _pendingSharedFile.value = null
    }

    private val _updateInfo = MutableStateFlow<UpdateInfo?>(savedStateHandle.get<UpdateInfo?>("update_info"))
    val updateInfo = _updateInfo.asStateFlow()

    private var pendingUpdateInfo: UpdateInfo?
        get() = savedStateHandle.get<UpdateInfo?>("pending_update_info")
        set(value) { savedStateHandle["pending_update_info"] = value }

    private fun setUpdateInfo(info: UpdateInfo?) {
        _updateInfo.value = info
        savedStateHandle["update_info"] = info
    }

    private fun setWhatsNewInfo(info: WhatsNewInfo?) {
        _whatsNewInfo.value = info
        savedStateHandle["whats_new_info"] = info
    }

    private val _updateEvents = MutableSharedFlow<UpdateEvent>()
    val updateEvents: SharedFlow<UpdateEvent> = _updateEvents.asSharedFlow()

    private val _downloadProgress = MutableStateFlow(com.morphdrop.app.data.updater.DownloadProgress())
    val downloadProgress = _downloadProgress.asStateFlow()

    sealed interface UpdateEvent {
        data class Error(val message: String) : UpdateEvent
        data object UpToDate : UpdateEvent
        data object Checking : UpdateEvent
        data class Generic(val message: String) : UpdateEvent
    }

    init {
        checkForUpdates(force = false)
        checkWhatsNew()
    }

    fun checkWhatsNew() {
        viewModelScope.launch {
            val hasSeenWelcome = settingsRepository.hasSeenWelcome.first()
            if (hasSeenWelcome) {
                // If an update is already available or pending, prioritize update dialog
                if (_updateInfo.value != null || pendingUpdateInfo != null) return@launch

                val lastSeenVersion = settingsRepository.lastSeenAppVersion.first()
                if (lastSeenVersion != BuildConfig.VERSION_NAME) {
                    loadWhatsNewFromGithub()
                }
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsRepository.setHasSeenWelcome(true)
            val pending = pendingUpdateInfo
            if (pending != null) {
                // Prioritize update dialog immediately upon reaching home screen
                setUpdateInfo(pending)
                pendingUpdateInfo = null
                setWhatsNewInfo(null)
            } else {
                val lastSeenVersion = settingsRepository.lastSeenAppVersion.first()
                if (lastSeenVersion != BuildConfig.VERSION_NAME) {
                    loadWhatsNewFromGithub()
                }
            }
        }
    }

    private fun loadWhatsNewFromGithub() {
        viewModelScope.launch {
            if (_updateInfo.value != null || pendingUpdateInfo != null) return@launch
            val notes = updateCheckUseCase.getReleaseNotes(BuildConfig.VERSION_NAME)
            if (notes.isNotBlank() && _updateInfo.value == null && pendingUpdateInfo == null) {
                setWhatsNewInfo(
                    WhatsNewInfo(
                        versionName = BuildConfig.VERSION_NAME,
                        releaseNotes = notes
                    )
                )
            }
        }
    }

    fun dismissWhatsNewDialog() {
        viewModelScope.launch {
            setWhatsNewInfo(null)
            settingsRepository.setLastSeenAppVersion(BuildConfig.VERSION_NAME)
            // If an update was discovered while What's New was displaying, show it now
            pendingUpdateInfo?.let {
                setUpdateInfo(it)
                pendingUpdateInfo = null
            }
        }
    }

    fun checkForUpdates(force: Boolean = false) {
        viewModelScope.launch {
            if (force) _updateEvents.emit(UpdateEvent.Checking)
            
            val startTime = System.currentTimeMillis()
            updateCheckUseCase(force).onSuccess { info ->
                // Ensure "Checking" state is visible for at least 800ms for smoothness
                if (force) {
                    val elapsedTime = System.currentTimeMillis() - startTime
                    if (elapsedTime < 800) kotlinx.coroutines.delay(800 - elapsedTime)
                }

                if (info.isUpdateAvailable) {
                    val hasSeenWelcome = settingsRepository.hasSeenWelcome.first()
                    if (hasSeenWelcome) {
                        setUpdateInfo(info)
                        // Suppress what's new for the older version so update dialog shows first
                        setWhatsNewInfo(null)
                    } else {
                        // Queue update to show right after onboarding
                        pendingUpdateInfo = info
                    }
                } else if (force) {
                    _updateEvents.emit(UpdateEvent.UpToDate)
                }
            }.onFailure {
                if (force) {
                    val elapsedTime = System.currentTimeMillis() - startTime
                    if (elapsedTime < 800) kotlinx.coroutines.delay(800 - elapsedTime)
                    _updateEvents.emit(UpdateEvent.Error("Unable to check for updates"))
                }
            }
        }
    }

    fun downloadUpdate(info: UpdateInfo) {
        viewModelScope.launch {
            try {
                val downloadId = updateManager.downloadApk(info.downloadUrl, info.versionName)
                updateManager.pollDownloadProgress(downloadId).collect { progress ->
                    _downloadProgress.value = progress
                    if (progress.status == com.morphdrop.app.data.updater.DownloadStatus.SUCCESSFUL) {
                        kotlinx.coroutines.delay(1000)
                        setUpdateInfo(null)
                        _downloadProgress.value = com.morphdrop.app.data.updater.DownloadProgress()
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // downloadApk throws IllegalArgumentException on a bad URL scheme, among others
                _updateEvents.emit(UpdateEvent.Error("Unable to start download"))
            }
        }
    }

    fun skipVersion(versionName: String) {
        viewModelScope.launch {
            settingsRepository.setSkippedUpdateVersion(versionName)
            setUpdateInfo(null)
            _downloadProgress.value = com.morphdrop.app.data.updater.DownloadProgress()
        }
    }

    fun dismissUpdateDialog() {
        setUpdateInfo(null)
        _downloadProgress.value = com.morphdrop.app.data.updater.DownloadProgress()
    }
}
