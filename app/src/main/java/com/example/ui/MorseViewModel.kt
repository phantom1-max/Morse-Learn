package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.AuthManager
import com.example.data.FirestoreRepository
import com.example.data.HeartsManager
import com.example.data.HeartsState
import com.example.data.Lesson
import com.example.data.MorseLessonsData
import com.example.data.QuizResult
import com.example.data.StoryMission
import com.example.data.StoryMissionsData
import com.example.data.StreakDisplayState
import com.example.data.StreakManager
import com.example.data.StreakRenewalEvent
import com.example.data.UserProfile
import com.example.morse.MorseEngine
import com.example.morse.MorseTonePlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MorseViewModel(application: Application) : AndroidViewModel(application) {

    val authManager = AuthManager(application)
    private val firestoreRepo = FirestoreRepository(application)
    val morsePlayer = MorseTonePlayer(application)

    // Local profile state (active for guest or synchronized with Firestore)
    private val _localProfile = MutableStateFlow(
        UserProfile(
            userId = "",
            displayName = "Morse Cadet",
            level = 1,
            totalXp = 0,
            completedLessonIds = emptyList(),
            completedMissionIds = emptyList(),
            wpmSetting = 12,
            toneHzSetting = 650
        )
    )

    // Combined profile reacting to Auth and Firestore
    val userProfile: StateFlow<UserProfile> = combine(
        authManager.currentUser,
        _localProfile
    ) { user, local ->
        if (user != null) {
            local.copy(
                userId = user.uid,
                displayName = user.displayName ?: local.displayName,
                email = user.email ?: local.email
            )
        } else {
            local
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, _localProfile.value)

    // Audio & Visual playback state
    private val _isLampLit = MutableStateFlow(false)
    val isLampLit: StateFlow<Boolean> = _isLampLit.asStateFlow()

    private val _isPlayingAudio = MutableStateFlow(false)
    val isPlayingAudio: StateFlow<Boolean> = _isPlayingAudio.asStateFlow()

    private val _highlightedCharIndex = MutableStateFlow(-1)
    val highlightedCharIndex: StateFlow<Int> = _highlightedCharIndex.asStateFlow()

    // Active Mission & Quiz states
    private val _activeMission = MutableStateFlow<StoryMission?>(null)
    val activeMission: StateFlow<StoryMission?> = _activeMission.asStateFlow()

    // Derived live daily streak state for pills, profile card, and streak details modal
    val streakDisplayState: StateFlow<StreakDisplayState> = userProfile
        .map { StreakManager.evaluateDisplayState(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            StreakManager.evaluateDisplayState(_localProfile.value)
        )

    // Live ticker (epoch ms) so the 3-hour heart refill countdown updates every second
    private val _clockNowMillis = MutableStateFlow(System.currentTimeMillis())

    // Derived live heart state (max 5, auto-refill every 3 hours)
    val heartsState: StateFlow<HeartsState> = combine(
        userProfile,
        _clockNowMillis
    ) { profile, now ->
        HeartsManager.evaluateState(profile, now)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        HeartsManager.evaluateState(_localProfile.value)
    )

    private val _pendingStreakCelebration = MutableStateFlow<StreakRenewalEvent?>(null)
    val pendingStreakCelebration: StateFlow<StreakRenewalEvent?> = _pendingStreakCelebration.asStateFlow()

    fun dismissStreakCelebration() {
        _pendingStreakCelebration.value = null
    }

    init {
        // Restore guest/cached daily streak and hearts immediately on launch
        _localProfile.value = runCatching {
            val withStreak = StreakManager.mergeFromLocalPrefs(getApplication(), _localProfile.value)
            HeartsManager.mergeFromLocalPrefs(getApplication(), withStreak)
        }.getOrDefault(_localProfile.value)

        // Periodic heart refill timer check (only updates clock when hearts < MAX)
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                val current = _localProfile.value
                if (current.hearts < HeartsManager.MAX_HEARTS) {
                    _clockNowMillis.value = now
                    val refilled = HeartsManager.applyAutoRefill(current, now)
                    if (refilled.hearts != current.hearts || refilled.heartRefillStartMillis != current.heartRefillStartMillis) {
                        _localProfile.value = refilled
                        runCatching { HeartsManager.saveToLocalPrefs(getApplication(), refilled) }
                        persistProfileIfSignedIn(refilled)
                    }
                }
            }
        }

        // Observe cloud profile when user signs in
        viewModelScope.launch {
            authManager.currentUser.collect { user ->
                if (user != null) {
                    firestoreRepo.observeUserProfile(user.uid).collect { cloudProfile ->
                        if (cloudProfile != null) {
                            val merged = runCatching {
                                val withStreak = StreakManager.mergeFromLocalPrefs(getApplication(), cloudProfile)
                                HeartsManager.mergeFromLocalPrefs(getApplication(), withStreak)
                            }.getOrDefault(cloudProfile)
                            _localProfile.value = merged
                            runCatching {
                                StreakManager.saveToLocalPrefs(getApplication(), merged)
                                HeartsManager.saveToLocalPrefs(getApplication(), merged)
                            }
                        } else {
                            // First time cloud user: initialize document with current local profile
                            val initialCloudProfile = _localProfile.value.copy(
                                userId = user.uid,
                                displayName = user.displayName ?: "Morse Cadet",
                                email = user.email ?: ""
                            )
                            firestoreRepo.saveUserProfile(initialCloudProfile)
                            _localProfile.value = initialCloudProfile
                        }
                    }
                }
            }
        }

        // Silent startup sign-in attempt
        viewModelScope.launch {
            authManager.attemptAutoSignIn()
        }
    }

    fun setWpm(newWpm: Int) {
        val updated = _localProfile.value.copy(wpmSetting = newWpm.coerceIn(5, 35))
        _localProfile.value = updated
        persistProfileIfSignedIn(updated)
    }

    fun setToneHz(newHz: Int) {
        val updated = _localProfile.value.copy(toneHzSetting = newHz.coerceIn(400, 1000))
        _localProfile.value = updated
        persistProfileIfSignedIn(updated)
    }

    fun setAutoPlayAudio(enabled: Boolean) {
        val updated = _localProfile.value.copy(autoPlayAudio = enabled)
        _localProfile.value = updated
        persistProfileIfSignedIn(updated)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        val updated = _localProfile.value.copy(hapticsEnabled = enabled)
        _localProfile.value = updated
        persistProfileIfSignedIn(updated)
    }

    fun playMorseString(morseString: String, onFinished: (() -> Unit)? = null) {
        if (morseString.isBlank()) return
        _isPlayingAudio.value = true
        morsePlayer.playMorseSequence(
            scope = viewModelScope,
            morseString = morseString,
            wpm = userProfile.value.wpmSetting,
            frequencyHz = userProfile.value.toneHzSetting,
            enableVibration = userProfile.value.hapticsEnabled,
            onLampStateChanged = { lit -> _isLampLit.value = lit },
            onProgress = { index, _ -> _highlightedCharIndex.value = index },
            onComplete = {
                _isPlayingAudio.value = false
                _isLampLit.value = false
                _highlightedCharIndex.value = -1
                onFinished?.invoke()
            }
        )
    }

    fun stopAudio() {
        morsePlayer.stop()
        _isPlayingAudio.value = false
        _isLampLit.value = false
        _highlightedCharIndex.value = -1
    }

    fun playCorrectSound() {
        morsePlayer.playCorrectSound(enableVibration = userProfile.value.hapticsEnabled)
    }

    fun playWrongSound() {
        morsePlayer.playWrongSound(enableVibration = userProfile.value.hapticsEnabled)
    }

    fun playVictorySound() {
        morsePlayer.playVictorySound(enableVibration = userProfile.value.hapticsEnabled)
    }

    fun loseHeart() {
        val now = System.currentTimeMillis()
        val updated = HeartsManager.loseHeart(_localProfile.value, now)
        _localProfile.value = updated
        _clockNowMillis.value = now
        runCatching { HeartsManager.saveToLocalPrefs(getApplication(), updated) }
        persistProfileIfSignedIn(updated)
    }

    fun onWrongAnswer() {
        playWrongSound()
        loseHeart()
    }

    fun onCorrectAnswer() {
        playCorrectSound()
    }

    fun refillHeartsWithGems(): Boolean {
        val now = System.currentTimeMillis()
        val updated = HeartsManager.refillWithGems(_localProfile.value, nowMillis = now) ?: return false
        _localProfile.value = updated
        _clockNowMillis.value = now
        runCatching { HeartsManager.saveToLocalPrefs(getApplication(), updated) }
        persistProfileIfSignedIn(updated)
        playCorrectSound()
        return true
    }

    fun completeLesson(lesson: Lesson) {
        val current = _localProfile.value
        val base = if (!current.completedLessonIds.contains(lesson.id)) {
            val updatedCompleted = current.completedLessonIds + lesson.id
            val newXp = current.totalXp + lesson.xpReward
            current.copy(
                completedLessonIds = updatedCompleted,
                totalXp = newXp,
                level = calculateLevel(newXp)
            )
        } else {
            current
        }
        val withHeart = HeartsManager.gainHeart(base, amount = 1)
        applyStreakAndPersist(withHeart, sourceLabel = "Lesson")
        playVictorySound()
    }

    fun completePathNode(node: com.example.data.PathNode) {
        val current = _localProfile.value
        val base = if (!current.completedLessonIds.contains(node.id)) {
            val updatedCompleted = current.completedLessonIds + node.id
            val newXp = current.totalXp + node.xpReward
            val newGems = current.gems + 15
            current.copy(
                completedLessonIds = updatedCompleted,
                totalXp = newXp,
                gems = newGems,
                level = calculateLevel(newXp)
            )
        } else {
            current
        }
        val withHeart = HeartsManager.gainHeart(base, amount = 1)
        applyStreakAndPersist(withHeart, sourceLabel = "Lesson")
        playVictorySound()
    }

    fun completeMission(mission: StoryMission) {
        val current = _localProfile.value
        val base = if (!current.completedMissionIds.contains(mission.id)) {
            val updatedCompleted = current.completedMissionIds + mission.id
            val newXp = current.totalXp + mission.xpReward
            val newGems = current.gems + 30
            current.copy(
                completedMissionIds = updatedCompleted,
                totalXp = newXp,
                gems = newGems,
                level = calculateLevel(newXp)
            )
        } else {
            current
        }
        val withHeart = HeartsManager.gainHeart(base, amount = 1)
        applyStreakAndPersist(withHeart, sourceLabel = "Story Mission")
        playVictorySound()
    }

    private fun applyStreakAndPersist(profile: UserProfile, sourceLabel: String) {
        val result = StreakManager.recordActivityCompletion(profile, sourceLabel)
        _localProfile.value = result.updatedProfile
        runCatching {
            StreakManager.saveToLocalPrefs(getApplication(), result.updatedProfile)
            HeartsManager.saveToLocalPrefs(getApplication(), result.updatedProfile)
        }
        persistProfileIfSignedIn(result.updatedProfile)
        if (result.renewalEvent != null) {
            _pendingStreakCelebration.value = result.renewalEvent
        }
    }

    fun recordQuizCompletion(mode: String, score: Int, totalQuestions: Int) {
        val current = _localProfile.value
        val accuracy = if (totalQuestions > 0) (score * 100) / totalQuestions else 0
        val earnedXp = score * 15
        val earnedGems = score * 2
        val newXp = current.totalXp + earnedXp
        val newGems = current.gems + earnedGems
        val newHighScore = maxOf(current.quizHighScore, score)
        val updated = current.copy(
            totalXp = newXp,
            gems = newGems,
            level = calculateLevel(newXp),
            quizzesTaken = current.quizzesTaken + 1,
            quizHighScore = newHighScore
        )
        _localProfile.value = updated
        persistProfileIfSignedIn(updated)

        // Save detailed record if signed in
        val uid = authManager.currentUser.value?.uid
        if (!uid.isNullOrBlank()) {
            viewModelScope.launch {
                firestoreRepo.recordQuizResult(
                    QuizResult(
                        userId = uid,
                        mode = mode,
                        score = score,
                        totalQuestions = totalQuestions,
                        accuracyPercentage = accuracy
                    )
                )
            }
        }
    }

    fun equipCostume(costumeId: String) {
        val current = _localProfile.value
        if (current.unlockedCostumeIds.contains(costumeId)) {
            val updated = current.copy(equippedCostumeId = costumeId)
            _localProfile.value = updated
            persistProfileIfSignedIn(updated)
        }
    }

    fun buyCostume(costume: com.example.data.Costume): Boolean {
        val current = _localProfile.value
        if (current.gems >= costume.price && !current.unlockedCostumeIds.contains(costume.id)) {
            val updated = current.copy(
                gems = current.gems - costume.price,
                unlockedCostumeIds = current.unlockedCostumeIds + costume.id,
                equippedCostumeId = costume.id
            )
            _localProfile.value = updated
            persistProfileIfSignedIn(updated)
            return true
        }
        return false
    }

    private fun calculateLevel(xp: Int): Int {
        return (xp / 100) + 1
    }

    private fun persistProfileIfSignedIn(profile: UserProfile) {
        val uid = authManager.currentUser.value?.uid
        if (!uid.isNullOrBlank()) {
            viewModelScope.launch {
                firestoreRepo.saveUserProfile(profile.copy(userId = uid))
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        morsePlayer.release()
    }
}
