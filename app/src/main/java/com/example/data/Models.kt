package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val displayName: String = "Morse Cadet",
    val email: String = "",
    val level: Int = 1,
    val totalXp: Int = 0,
    val gems: Int = 100, // Starter gems for the costume shop
    val equippedCostumeId: String = "classic",
    val unlockedCostumeIds: List<String> = listOf("classic"),
    val completedLessonIds: List<String> = emptyList(),
    val completedMissionIds: List<String> = emptyList(),
    val quizHighScore: Int = 0,
    val quizzesTaken: Int = 0,
    val wpmSetting: Int = 12,
    val toneHzSetting: Int = 650,
    val autoPlayAudio: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastStreakDate: String = "",
    val streakHistoryDates: List<String> = emptyList(),
    val hearts: Int = 5,
    val heartRefillStartMillis: Long = 0L,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val mode: String = "receive", // receive, transmit, speed
    val score: Int = 0,
    val totalQuestions: Int = 10,
    val accuracyPercentage: Int = 0,
    @ServerTimestamp
    val createdAt: Timestamp? = null
)

data class MorseChar(
    val char: Char,
    val code: String,
    val phonetic: String,
    val mnemonic: String
)

data class Lesson(
    val id: String,
    val title: String,
    val level: Int,
    val category: String,
    val description: String,
    val characters: List<MorseChar>,
    val practiceWords: List<String>,
    val xpReward: Int = 50
)

data class Costume(
    val id: String,
    val name: String,
    val description: String,
    val price: Int, // in gems
    val category: String,
    val badge: String,
    val primaryColorHex: Long,
    val accentColorHex: Long
)

object CostumeCatalog {
    val COSTUMES: List<Costume> = listOf(
        Costume(
            id = "classic",
            name = "Classic Brass",
            description = "The timeless golden telegraph look with brass headphones and warm amber glow.",
            price = 0,
            category = "Standard",
            badge = "FREE",
            primaryColorHex = 0xFFFFB300,
            accentColorHex = 0xFF5D4037
        ),
        Costume(
            id = "vintage_operator",
            name = "Telegraph Operator",
            description = "Green-shaded vintage eye visor, crisp arm garters, and rapid-fire keying gloves.",
            price = 40,
            category = "Historical",
            badge = "POPULAR",
            primaryColorHex = 0xFF2E7D32,
            accentColorHex = 0xFF81C784
        ),
        Costume(
            id = "maritime_captain",
            name = "Sea Captain",
            description = "North Atlantic skipper hat with golden anchor crest and rugged weather-beaten collar.",
            price = 70,
            category = "Maritime",
            badge = "RESCUE",
            primaryColorHex = 0xFF1A237E,
            accentColorHex = 0xFFFFD54F
        ),
        Costume(
            id = "space_explorer",
            name = "Cosmic Radio Specialist",
            description = "Lunar expedition pressurized helmet with gold-mirrored visor and satellite radar dish.",
            price = 100,
            category = "Sci-Fi",
            badge = "ORBITAL",
            primaryColorHex = 0xFF00ACC1,
            accentColorHex = 0xFF80DEEA
        ),
        Costume(
            id = "cyber_hacker",
            name = "Cyberpunk Pulse",
            description = "Holographic glowing cyber-shades and dynamic neon circuit traces that flicker with Morse dits.",
            price = 140,
            category = "Futuristic",
            badge = "NEON",
            primaryColorHex = 0xFFD500F9,
            accentColorHex = 0xFF00E5FF
        ),
        Costume(
            id = "grandmaster",
            name = "Morse Grandmaster",
            description = "Imperial golden laurel crown and flowing purple velvet cape awarded to supreme telegraphers.",
            price = 200,
            category = "Legendary",
            badge = "MYTHIC",
            primaryColorHex = 0xFFFFD700,
            accentColorHex = 0xFF6A1B9A
        )
    )
}

enum class MissionStatus {
    LOCKED,
    AVAILABLE,
    COMPLETED
}

data class StoryMission(
    val id: String,
    val chapter: Int,
    val title: String,
    val location: String,
    val characterName: String,
    val characterRole: String,
    val urgencyLevel: String,
    val briefing: String,
    val incomingMorse: String,
    val incomingTranscript: String,
    val incomingAudioHint: String,
    val replyPrompt: String,
    val expectedReplyText: String,
    val expectedReplyMorse: String,
    val outcomeSuccess: String,
    val outcomeDebrief: String,
    val xpReward: Int = 150
)
