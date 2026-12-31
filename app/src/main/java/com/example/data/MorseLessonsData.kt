package com.example.data

object MorseLessonsData {

    val LESSONS: List<Lesson> = listOf(
        Lesson(
            id = "lesson_1_basics",
            title = "Level 1: The Foundations",
            level = 1,
            category = "Basics",
            description = "Start with the most fundamental single and double element signals.",
            characters = listOf(
                MorseChar('E', ".", "Dit", "Single eye blink (1 dot)"),
                MorseChar('T', "-", "Dah", "Tall straight tree trunk (1 dash)"),
                MorseChar('I', "..", "Di-dit", "Two eyes looking (2 dots)"),
                MorseChar('M', "--", "Dah-dah", "Two mountain peaks (2 dashes)"),
                MorseChar('A', ".-", "Di-dah", "Archway rising (dot then dash)"),
                MorseChar('N', "-.", "Dah-dit", "Needle dropping (dash then dot)")
            ),
            practiceWords = listOf("TEA", "MEAT", "TIE", "NET", "MAN", "TEN"),
            xpReward = 60
        ),
        Lesson(
            id = "lesson_2_triples",
            title = "Level 2: Triple Signals",
            level = 2,
            category = "Alphabet",
            description = "Master common 3-element symbols and the legendary SOS components.",
            characters = listOf(
                MorseChar('S', "...", "Di-di-dit", "Three rattlesnake hisses"),
                MorseChar('O', "---", "Dah-dah-dah", "Three long round rings"),
                MorseChar('H', "....", "Di-di-di-dit", "Four quick heartbeat taps"),
                MorseChar('B', "-...", "Dah-di-di-dit", "One big drum & three taps"),
                MorseChar('D', "-..", "Dah-di-dit", "Door opening wide"),
                MorseChar('U', "..-", "Di-di-dah", "Under the sea upwards")
            ),
            practiceWords = listOf("SOS", "BOAT", "HOME", "DUST", "SHOE", "SUN"),
            xpReward = 80
        ),
        Lesson(
            id = "lesson_3_rhythm",
            title = "Level 3: Rhythm & Flow",
            level = 3,
            category = "Alphabet",
            description = "Learn balanced letters with distinctive syncopated musical rhythms.",
            characters = listOf(
                MorseChar('R', ".-.", "Di-dah-dit", "Racecar back and forth"),
                MorseChar('K', "-.-", "Dah-di-dah", "Kangaroo jumping over"),
                MorseChar('W', ".--", "Di-dah-dah", "Waves washing outwards"),
                MorseChar('G', "--.", "Dah-dah-dit", "Grandfather clock chime"),
                MorseChar('C', "-.-.", "Dah-di-dah-dit", "Coca-cola syncopation"),
                MorseChar('L', ".-..", "Di-dah-di-dit", "Lantern lighting up")
            ),
            practiceWords = listOf("RADIO", "GROW", "CALL", "WIRE", "LIGHT", "ROCK"),
            xpReward = 100
        ),
        Lesson(
            id = "lesson_4_advanced",
            title = "Level 4: Full Alphabet",
            level = 4,
            category = "Alphabet",
            description = "Complete the entire English alphabet with the remaining complex letters.",
            characters = listOf(
                MorseChar('P', ".--.", "Di-dah-dah-dit", "Paper plane soaring"),
                MorseChar('Q', "--.-", "Dah-dah-di-dah", "Queen commanding silence"),
                MorseChar('J', ".---", "Di-dah-dah-dah", "Jet climbing steeply"),
                MorseChar('X', "-..-", "Dah-di-di-dah", "X marks the spot enclosed"),
                MorseChar('Y', "-.--", "Dah-di-dah-dah", "Yellow yo-yo swinging"),
                MorseChar('Z', "--..", "Dah-dah-di-dit", "Zig-zag lightning bolt"),
                MorseChar('V', "...-", "Di-di-di-dah", "Beethoven's 5th Symphony intro"),
                MorseChar('F', "..-.", "Di-di-dah-dit", "Firefly flickering fast")
            ),
            practiceWords = listOf("QUICK", "PIXEL", "ZEBRA", "VOYAGE", "FOX", "JUMP"),
            xpReward = 120
        ),
        Lesson(
            id = "lesson_5_numbers",
            title = "Level 5: Tactical Numbers",
            level = 5,
            category = "Numbers",
            description = "Master the logical 5-element shift pattern from 1 through 0.",
            characters = listOf(
                MorseChar('1', ".----", "1 dot, 4 dashes", "One dot starts"),
                MorseChar('2', "..---", "2 dots, 3 dashes", "Two dots follow"),
                MorseChar('3', "...--", "3 dots, 2 dashes", "Three dots climbing"),
                MorseChar('4', "....-", "4 dots, 1 dash", "Four dots almost full"),
                MorseChar('5', ".....", "5 dots", "Five quick rapid dots"),
                MorseChar('6', "-....", "1 dash, 4 dots", "One dash starts descent"),
                MorseChar('7', "--...", "2 dashes, 3 dots", "Two dashes lead"),
                MorseChar('8', "---..", "3 dashes, 2 dots", "Three dashes roll"),
                MorseChar('9', "----.", "4 dashes, 1 dot", "Four dashes nearly full"),
                MorseChar('0', "-----", "5 dashes", "Five heavy long tones")
            ),
            practiceWords = listOf("100", "73", "505", "2026", "911", "1844"),
            xpReward = 140
        ),
        Lesson(
            id = "lesson_6_prosigns",
            title = "Level 6: Emergency & Prosigns",
            level = 6,
            category = "Emergency",
            description = "Crucial operational prosigns used worldwide across maritime and air radio.",
            characters = listOf(
                MorseChar('!', "-.-.--", "Exclamation", "Urgent alert signal"),
                MorseChar('?', "..--..", "Question mark", "Say again / repeat"),
                MorseChar('/', "-..-.", "Fraction slash", "Separator between calls"),
                MorseChar('.', ".-.-.-", "Full stop / Period", "Sentence terminal")
            ),
            practiceWords = listOf("SOS", "MAYDAY", "HELP?", "CQ/CQ", "URGENT!"),
            xpReward = 160
        )
    )
}
