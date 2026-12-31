package com.example.data

enum class PathNodeType {
    STAR,
    BOOK,
    RADIO,
    KEY,
    TROPHY,
    FLASH
}

sealed class Exercise {
    data class Intro(
        val character: MorseChar,
        val explanation: String
    ) : Exercise()

    data class ListenChoice(
        val targetChar: Char,
        val morseCode: String,
        val prompt: String = "Which letter did you hear?",
        val options: List<String>
    ) : Exercise()

    data class FlashChoice(
        val targetChar: Char,
        val morseCode: String,
        val prompt: String = "Which letter did the lamp flash?",
        val options: List<String>
    ) : Exercise()

    data class KeyInput(
        val targetChar: Char,
        val expectedMorse: String,
        val prompt: String = "Tap the Morse code for this letter:"
    ) : Exercise()

    data class ShortLong(
        val isLong: Boolean, // false = short (dit), true = long (dah)
        val prompt: String = "Listen to the sound. After listening, click Next to identify if it was short or long."
    ) : Exercise()
}

data class PathNode(
    val id: String,
    val unitNumber: Int,
    val unitTitle: String,
    val unitColorHex: Long = 0xFF58CC02, // Duolingo green default
    val title: String,
    val subtitle: String,
    val nodeType: PathNodeType,
    val xpReward: Int = 20,
    val characters: List<MorseChar>,
    val exercises: List<Exercise>
)

object MorsePathData {

    val E = MorseChar('E', ".", "Dit", "Single eye blink (1 dot)")
    val T = MorseChar('T', "-", "Dah", "Tall straight tree (1 dash)")
    val I = MorseChar('I', "..", "Di-dit", "Two eyes looking (2 dots)")
    val M = MorseChar('M', "--", "Dah-dah", "Two mountain peaks (2 dashes)")
    val A = MorseChar('A', ".-", "Di-dah", "Archway rising (dot then dash)")
    val N = MorseChar('N', "-.", "Dah-dit", "Needle dropping (dash then dot)")

    val S = MorseChar('S', "...", "Di-di-dit", "Three rattlesnake hisses")
    val O = MorseChar('O', "---", "Dah-dah-dah", "Three long round rings")
    val H = MorseChar('H', "....", "Di-di-di-dit", "Four quick heartbeat taps")
    val B = MorseChar('B', "-...", "Dah-di-di-dit", "One big drum & three taps")
    val D = MorseChar('D', "-..", "Dah-di-dit", "Door opening wide")
    val U = MorseChar('U', "..-", "Di-di-dah", "Under the sea upwards")

    val R = MorseChar('R', ".-.", "Di-dah-dit", "Racecar back and forth")
    val K = MorseChar('K', "-.-", "Dah-di-dah", "Kangaroo jumping over")
    val W = MorseChar('W', ".--", "Di-dah-dah", "Waves washing outwards")
    val G = MorseChar('G', "--.", "Dah-dah-dit", "Grandfather clock chime")
    val C = MorseChar('C', "-.-.", "Dah-di-dah-dit", "Coca-cola syncopation")
    val L = MorseChar('L', ".-..", "Di-dah-di-dit", "Lantern lighting up")

    val P = MorseChar('P', ".--.", "Di-dah-dah-dit", "Paper plane soaring")
    val Q = MorseChar('Q', "--.-", "Dah-dah-di-dah", "Queen commanding silence")
    val J = MorseChar('J', ".---", "Di-dah-dah-dah", "Jet climbing steeply")
    val X = MorseChar('X', "-..-", "Dah-di-di-dah", "X marks the spot enclosed")
    val Y = MorseChar('Y', "-.--", "Dah-di-dah-dah", "Yellow yo-yo swinging")
    val Z = MorseChar('Z', "--..", "Dah-dah-di-dit", "Zig-zag lightning bolt")
    val V = MorseChar('V', "...-", "Di-di-di-dah", "Victory rhythm (Beethoven 5th)")
    val F = MorseChar('F', "..-.", "Di-di-dah-dit", "Firefly flickering fast")

    val N1 = MorseChar('1', ".----", "1 dot, 4 dashes", "First count")
    val N2 = MorseChar('2', "..---", "2 dots, 3 dashes", "Second count")
    val N3 = MorseChar('3', "...--", "3 dots, 2 dashes", "Third count")
    val N4 = MorseChar('4', "....-", "4 dots, 1 dash", "Fourth count")
    val N5 = MorseChar('5', ".....", "5 dots", "Rapid five dots")
    val N6 = MorseChar('6', "-....", "1 dash, 4 dots", "One dash starts")
    val N7 = MorseChar('7', "--...", "2 dashes, 3 dots", "Two dashes start")
    val N8 = MorseChar('8', "---..", "3 dashes, 2 dots", "Three dashes start")
    val N9 = MorseChar('9', "----.", "4 dashes, 1 dot", "Four dashes start")
    val N0 = MorseChar('0', "-----", "5 dashes", "Five heavy long tones")

    val NODES: List<PathNode> = listOf(
        // UNIT 1: THE FOUNDATIONS (Green Theme: 0xFF58CC02)
        PathNode(
            id = "node_1_et",
            unitNumber = 1,
            unitTitle = "Unit 1: The Foundations",
            unitColorHex = 0xFF58CC02,
            title = "Letters E & T",
            subtitle = "Single Dit and Single Dah",
            nodeType = PathNodeType.STAR,
            xpReward = 20,
            characters = listOf(E, T),
            exercises = listOf(
                Exercise.Intro(E, "E is represented by a single short pulse: Dit (•)"),
                Exercise.Intro(T, "T is represented by a single long pulse: Dah (—)"),
                Exercise.ShortLong(false, "Listen to this Morse sound, then click Next."),
                Exercise.ShortLong(true, "Listen to this Morse sound, then click Next."),
                Exercise.ListenChoice('E', ".", options = listOf("E", "T", "I", "M")),
                Exercise.ListenChoice('T', "-", options = listOf("T", "E", "A", "N")),
                Exercise.KeyInput('E', ".", "Tap the Dit button for 'E'"),
                Exercise.KeyInput('T', "-", "Tap the Dah button for 'T'")
            )
        ),
        PathNode(
            id = "node_2_im",
            unitNumber = 1,
            unitTitle = "Unit 1: The Foundations",
            unitColorHex = 0xFF58CC02,
            title = "Letters I & M",
            subtitle = "Double Dit and Double Dah",
            nodeType = PathNodeType.BOOK,
            xpReward = 25,
            characters = listOf(I, M),
            exercises = listOf(
                Exercise.Intro(I, "I is two short dots: Di-dit (••)"),
                Exercise.Intro(M, "M is two long dashes: Dah-dah (——)"),
                Exercise.ListenChoice('I', "..", options = listOf("I", "E", "M", "T")),
                Exercise.FlashChoice('M', "--", options = listOf("M", "I", "T", "E")),
                Exercise.KeyInput('I', "..", "Key two dots for 'I'"),
                Exercise.KeyInput('M', "--", "Key two dashes for 'M'")
            )
        ),
        PathNode(
            id = "node_3_an",
            unitNumber = 1,
            unitTitle = "Unit 1: The Foundations",
            unitColorHex = 0xFF58CC02,
            title = "Letters A & N",
            subtitle = "Rising and Falling Opposites",
            nodeType = PathNodeType.RADIO,
            xpReward = 25,
            characters = listOf(A, N),
            exercises = listOf(
                Exercise.Intro(A, "A goes up: Di-dah (•—)"),
                Exercise.Intro(N, "N goes down: Dah-dit (—•)"),
                Exercise.ListenChoice('A', ".-", options = listOf("A", "N", "E", "T")),
                Exercise.ListenChoice('N', "-.", options = listOf("N", "A", "I", "M")),
                Exercise.KeyInput('A', ".-", "Key 'A' (Dit then Dah)"),
                Exercise.KeyInput('N', "-.", "Key 'N' (Dah then Dit)")
            )
        ),
        PathNode(
            id = "node_4_checkpoint_1",
            unitNumber = 1,
            unitTitle = "Unit 1: The Foundations",
            unitColorHex = 0xFF58CC02,
            title = "Unit 1 Trophy Challenge",
            subtitle = "Prove your mastery of E, T, I, M, A, N",
            nodeType = PathNodeType.TROPHY,
            xpReward = 40,
            characters = listOf(E, T, I, M, A, N),
            exercises = listOf(
                Exercise.ListenChoice('M', "--", options = listOf("M", "T", "I", "N")),
                Exercise.ListenChoice('A', ".-", options = listOf("A", "I", "N", "E")),
                Exercise.FlashChoice('N', "-.", options = listOf("N", "A", "M", "T")),
                Exercise.KeyInput('E', ".", "Quick Dit for 'E'"),
                Exercise.KeyInput('I', "..", "Two quick Dits for 'I'")
            )
        ),

        // UNIT 2: SOS & TRIPLES (Blue Theme: 0xFF1CB0F6)
        PathNode(
            id = "node_5_so",
            unitNumber = 2,
            unitTitle = "Unit 2: SOS & Triples",
            unitColorHex = 0xFF1CB0F6,
            title = "Letters S & O",
            subtitle = "The Components of SOS",
            nodeType = PathNodeType.STAR,
            xpReward = 25,
            characters = listOf(S, O),
            exercises = listOf(
                Exercise.Intro(S, "S is three fast dots: Di-di-dit (•••)"),
                Exercise.Intro(O, "O is three long dashes: Dah-dah-dah (———)"),
                Exercise.ListenChoice('S', "...", options = listOf("S", "O", "I", "E")),
                Exercise.ListenChoice('O', "---", options = listOf("O", "S", "M", "T")),
                Exercise.KeyInput('S', "...", "Key 3 dots for 'S'"),
                Exercise.KeyInput('O', "---", "Key 3 dashes for 'O'")
            )
        ),
        PathNode(
            id = "node_6_hb",
            unitNumber = 2,
            unitTitle = "Unit 2: SOS & Triples",
            unitColorHex = 0xFF1CB0F6,
            title = "Letters H & B",
            subtitle = "Four beats & the Bass Drum",
            nodeType = PathNodeType.BOOK,
            xpReward = 25,
            characters = listOf(H, B),
            exercises = listOf(
                Exercise.Intro(H, "H is four quick dots: Di-di-di-dit (••••)"),
                Exercise.Intro(B, "B is one dash and three dots: Dah-di-di-dit (—•••)"),
                Exercise.ListenChoice('H', "....", options = listOf("H", "S", "B", "I")),
                Exercise.ListenChoice('B', "-...", options = listOf("B", "D", "H", "N")),
                Exercise.KeyInput('H', "....", "Key 4 dots for 'H'"),
                Exercise.KeyInput('B', "-...", "Key Dah then 3 Dits for 'B'")
            )
        ),
        PathNode(
            id = "node_7_du",
            unitNumber = 2,
            unitTitle = "Unit 2: SOS & Triples",
            unitColorHex = 0xFF1CB0F6,
            title = "Letters D & U",
            subtitle = "Door & Under",
            nodeType = PathNodeType.KEY,
            xpReward = 25,
            characters = listOf(D, U),
            exercises = listOf(
                Exercise.Intro(D, "D is dash-dot-dot: Dah-di-dit (—••)"),
                Exercise.Intro(U, "U is dot-dot-dash: Di-di-dah (••—)"),
                Exercise.ListenChoice('D', "-..", options = listOf("D", "B", "U", "N")),
                Exercise.ListenChoice('U', "..-", options = listOf("U", "D", "A", "I")),
                Exercise.KeyInput('D', "-..", "Key 'D'"),
                Exercise.KeyInput('U', "..-", "Key 'U'")
            )
        ),
        PathNode(
            id = "node_8_checkpoint_2",
            unitNumber = 2,
            unitTitle = "Unit 2: SOS & Triples",
            unitColorHex = 0xFF1CB0F6,
            title = "Unit 2 Trophy Challenge",
            subtitle = "Emergency Signals Mastery",
            nodeType = PathNodeType.TROPHY,
            xpReward = 45,
            characters = listOf(S, O, H, B, D, U),
            exercises = listOf(
                Exercise.ListenChoice('S', "...", options = listOf("S", "H", "O", "I")),
                Exercise.ListenChoice('O', "---", options = listOf("O", "M", "S", "T")),
                Exercise.FlashChoice('B', "-...", options = listOf("B", "D", "H", "N")),
                Exercise.KeyInput('S', "...", "Key 'S'"),
                Exercise.KeyInput('O', "---", "Key 'O'")
            )
        ),

        // UNIT 3: RHYTHM & FLOW (Orange Theme: 0xFFFF9600)
        PathNode(
            id = "node_9_rk",
            unitNumber = 3,
            unitTitle = "Unit 3: Rhythm & Flow",
            unitColorHex = 0xFFFF9600,
            title = "Letters R & K",
            subtitle = "Symmetrical & Inviting",
            nodeType = PathNodeType.STAR,
            xpReward = 30,
            characters = listOf(R, K),
            exercises = listOf(
                Exercise.Intro(R, "R is sandwich: Di-dah-dit (•—•)"),
                Exercise.Intro(K, "K is inverse sandwich: Dah-di-dah (—•—)"),
                Exercise.ListenChoice('R', ".-.", options = listOf("R", "K", "A", "D")),
                Exercise.ListenChoice('K', "-.-", options = listOf("K", "R", "N", "C")),
                Exercise.KeyInput('R', ".-.", "Key 'R' (•—•)"),
                Exercise.KeyInput('K', "-.-", "Key 'K' (—•—)")
            )
        ),
        PathNode(
            id = "node_10_wg",
            unitNumber = 3,
            unitTitle = "Unit 3: Rhythm & Flow",
            unitColorHex = 0xFFFF9600,
            title = "Letters W & G",
            subtitle = "Wave & Grandfather Clock",
            nodeType = PathNodeType.BOOK,
            xpReward = 30,
            characters = listOf(W, G),
            exercises = listOf(
                Exercise.Intro(W, "W is dot-dash-dash: Di-dah-dah (.--)"),
                Exercise.Intro(G, "G is dash-dash-dot: Dah-dah-dit (--.)"),
                Exercise.ListenChoice('W', ".--", options = listOf("W", "G", "A", "M")),
                Exercise.ListenChoice('G', "--.", options = listOf("G", "W", "M", "N")),
                Exercise.KeyInput('W', ".--", "Key 'W'"),
                Exercise.KeyInput('G', "--.", "Key 'G'")
            )
        ),
        PathNode(
            id = "node_11_cl",
            unitNumber = 3,
            unitTitle = "Unit 3: Rhythm & Flow",
            unitColorHex = 0xFFFF9600,
            title = "Letters C & L",
            subtitle = "Coca-Cola & Lantern",
            nodeType = PathNodeType.RADIO,
            xpReward = 30,
            characters = listOf(C, L),
            exercises = listOf(
                Exercise.Intro(C, "C rhythm: Dah-di-dah-dit (-.-.)"),
                Exercise.Intro(L, "L rhythm: Di-dah-di-dit (.-..)"),
                Exercise.ListenChoice('C', "-.-.", options = listOf("C", "L", "K", "R")),
                Exercise.ListenChoice('L', ".-..", options = listOf("L", "C", "F", "P")),
                Exercise.KeyInput('C', "-.-.", "Key 'C'"),
                Exercise.KeyInput('L', ".-..", "Key 'L'")
            )
        ),
        PathNode(
            id = "node_12_checkpoint_3",
            unitNumber = 3,
            unitTitle = "Unit 3: Rhythm & Flow",
            unitColorHex = 0xFFFF9600,
            title = "Unit 3 Trophy Challenge",
            subtitle = "Musical Rhythm Mastery",
            nodeType = PathNodeType.TROPHY,
            xpReward = 50,
            characters = listOf(R, K, W, G, C, L),
            exercises = listOf(
                Exercise.ListenChoice('R', ".-.", options = listOf("R", "K", "L", "A")),
                Exercise.FlashChoice('K', "-.-", options = listOf("K", "R", "C", "G")),
                Exercise.ListenChoice('C', "-.-.", options = listOf("C", "L", "K", "Q")),
                Exercise.KeyInput('W', ".--", "Key 'W'")
            )
        ),

        // UNIT 4: COMPLEX ALPHABET (Purple Theme: 0xFFCE82FF)
        PathNode(
            id = "node_13_pq",
            unitNumber = 4,
            unitTitle = "Unit 4: Alphabet Mastery",
            unitColorHex = 0xFFCE82FF,
            title = "Letters P & Q",
            subtitle = "Paper Plane & Queen",
            nodeType = PathNodeType.STAR,
            xpReward = 30,
            characters = listOf(P, Q),
            exercises = listOf(
                Exercise.Intro(P, "P is dot-dash-dash-dot (.--.)"),
                Exercise.Intro(Q, "Q is dash-dash-dot-dash (--.-)"),
                Exercise.ListenChoice('P', ".--.", options = listOf("P", "Q", "L", "X")),
                Exercise.ListenChoice('Q', "--.-", options = listOf("Q", "P", "G", "Z")),
                Exercise.KeyInput('P', ".--.", "Key 'P'"),
                Exercise.KeyInput('Q', "--.-", "Key 'Q'")
            )
        ),
        PathNode(
            id = "node_14_jx",
            unitNumber = 4,
            unitTitle = "Unit 4: Alphabet Mastery",
            unitColorHex = 0xFFCE82FF,
            title = "Letters J & X",
            subtitle = "Jet & Crossbox",
            nodeType = PathNodeType.KEY,
            xpReward = 30,
            characters = listOf(J, X),
            exercises = listOf(
                Exercise.Intro(J, "J is dot then 3 dashes (.---)"),
                Exercise.Intro(X, "X is dash-dot-dot-dash (-..-)"),
                Exercise.ListenChoice('J', ".---", options = listOf("J", "1", "W", "A")),
                Exercise.ListenChoice('X', "-..-", options = listOf("X", "P", "H", "B")),
                Exercise.KeyInput('J', ".---", "Key 'J'"),
                Exercise.KeyInput('X', "-..-", "Key 'X'")
            )
        ),
        PathNode(
            id = "node_15_yzvf",
            unitNumber = 4,
            unitTitle = "Unit 4: Alphabet Mastery",
            unitColorHex = 0xFFCE82FF,
            title = "Letters Y, Z, V, F",
            subtitle = "Completing the English Alphabet",
            nodeType = PathNodeType.FLASH,
            xpReward = 35,
            characters = listOf(Y, Z, V, F),
            exercises = listOf(
                Exercise.Intro(V, "V is Beethoven's 5th: 3 dots, 1 dash (...-)"),
                Exercise.Intro(F, "F is 2 dots, 1 dash, 1 dot (..-.)"),
                Exercise.ListenChoice('V', "...-", options = listOf("V", "4", "B", "U")),
                Exercise.ListenChoice('Z', "--..", options = listOf("Z", "Q", "G", "7")),
                Exercise.KeyInput('V', "...-", "Key 'V'"),
                Exercise.KeyInput('Z', "--..", "Key 'Z'")
            )
        ),
        PathNode(
            id = "node_16_checkpoint_4",
            unitNumber = 4,
            unitTitle = "Unit 4: Alphabet Mastery",
            unitColorHex = 0xFFCE82FF,
            title = "Full Alphabet Trophy",
            subtitle = "Master of All 26 Letters",
            nodeType = PathNodeType.TROPHY,
            xpReward = 60,
            characters = listOf(P, Q, J, X, Y, Z, V, F),
            exercises = listOf(
                Exercise.ListenChoice('V', "...-", options = listOf("V", "B", "S", "H")),
                Exercise.FlashChoice('P', ".--.", options = listOf("P", "Q", "L", "R")),
                Exercise.ListenChoice('Z', "--..", options = listOf("Z", "G", "M", "7")),
                Exercise.KeyInput('Q', "--.-", "Key 'Q'")
            )
        ),

        // UNIT 5: TACTICAL NUMBERS (Teal Theme: 0xFF00CD9C)
        PathNode(
            id = "node_17_num_1_5",
            unitNumber = 5,
            unitTitle = "Unit 5: Tactical Numbers",
            unitColorHex = 0xFF00CD9C,
            title = "Numbers 1 to 5",
            subtitle = "The Ascending Dots",
            nodeType = PathNodeType.STAR,
            xpReward = 30,
            characters = listOf(N1, N2, N3, N4, N5),
            exercises = listOf(
                Exercise.Intro(N1, "1 is one dot and four dashes (.----)"),
                Exercise.Intro(N5, "5 is five quick dots (.....)"),
                Exercise.ListenChoice('1', ".----", options = listOf("1", "2", "J", "A")),
                Exercise.ListenChoice('5', ".....", options = listOf("5", "H", "4", "S")),
                Exercise.KeyInput('1', ".----", "Key '1'"),
                Exercise.KeyInput('5', ".....", "Key '5'")
            )
        ),
        PathNode(
            id = "node_18_num_6_0",
            unitNumber = 5,
            unitTitle = "Unit 5: Tactical Numbers",
            unitColorHex = 0xFF00CD9C,
            title = "Numbers 6 to 0",
            subtitle = "The Descending Dashes",
            nodeType = PathNodeType.BOOK,
            xpReward = 30,
            characters = listOf(N6, N7, N8, N9, N0),
            exercises = listOf(
                Exercise.Intro(N6, "6 is one dash and four dots (-....)"),
                Exercise.Intro(N0, "0 is five heavy dashes (-----)"),
                Exercise.ListenChoice('6', "-....", options = listOf("6", "7", "B", "1")),
                Exercise.ListenChoice('0', "-----", options = listOf("0", "O", "9", "M")),
                Exercise.KeyInput('6', "-....", "Key '6'"),
                Exercise.KeyInput('0', "-----", "Key '0'")
            )
        ),
        PathNode(
            id = "node_19_master_trophy",
            unitNumber = 5,
            unitTitle = "Unit 5: Tactical Numbers",
            unitColorHex = 0xFF00CD9C,
            title = "Grand Morse Champion",
            subtitle = "Ultimate Comprehensive Examination",
            nodeType = PathNodeType.TROPHY,
            xpReward = 100,
            characters = listOf(E, S, O, N1, N0, A),
            exercises = listOf(
                Exercise.ListenChoice('S', "...", options = listOf("S", "O", "H", "5")),
                Exercise.ListenChoice('O', "---", options = listOf("O", "S", "0", "M")),
                Exercise.FlashChoice('A', ".-", options = listOf("A", "N", "E", "T")),
                Exercise.KeyInput('E', ".", "Single Dit for 'E'"),
                Exercise.KeyInput('0', "-----", "Five Dashes for '0'")
            )
        )
    )
}
