package com.example.data

object StoryMissionsData {

    val MISSIONS: List<StoryMission> = listOf(
        StoryMission(
            id = "mission_1_storm_at_sea",
            chapter = 1,
            title = "Storm at Sea",
            location = "North Atlantic • Sector 4B",
            characterName = "Captain Elena Cruz",
            characterRole = "Skipper of F/V Sea Star",
            urgencyLevel = "Critical",
            briefing = "A force-9 gale has knocked out main engine power and primary VHF radios on the fishing trawler Sea Star. In the blinding spray, their battery emergency lantern is flashing dots and dashes toward your coastal listening station. Decipher their distress call immediately!",
            incomingMorse = "... --- ... / -... --- .- - / ... .. -. -.- .. -. --.",
            incomingTranscript = "SOS BOAT SINKING",
            incomingAudioHint = "Listen for the classic 3-dit 3-dah pattern followed by B-O-A-T and S-I-N-K-I-N-G.",
            replyPrompt = "Transmit confirmation and life raft instruction to Captain Cruz. Key in: HOLD ON",
            expectedReplyText = "HOLD ON",
            expectedReplyMorse = ".... --- .-.. -.. / --- -.",
            outcomeSuccess = "Signal Acknowledged! Elena reports they secured all four crew onto the emergency survival raft. The Coast Guard cutter Steadfast has locked onto their beacon and is en route!",
            outcomeDebrief = "Mission 1 Complete: Prompt decoding saved 4 maritime lives.",
            xpReward = 150
        ),
        StoryMission(
            id = "mission_2_subterranean",
            chapter = 2,
            title = "Subterranean Echoes",
            location = "Mammoth Rift Caverns • 300m Underground",
            characterName = "Dr. Liam Vance",
            characterRole = "Lead Speleologist",
            urgencyLevel = "High",
            briefing = "A tremor collapsed the main descent shaft, trapping Dr. Vance's geological expedition. With radio waves blocked by solid limestone, Dr. Vance is striking an old iron water pipeline with a geological hammer. Acoustic sensors at the surface have picked up rhythmic pipe taps.",
            incomingMorse = "-. . . -.. / --- -..- -.-- --. . -.",
            incomingTranscript = "NEED OXYGEN",
            incomingAudioHint = "Acoustic taps against metal pipe: N-E-E-D / O-X-Y-G-E-N.",
            replyPrompt = "Transmit instructions down the pipeline to conserve their supplies. Key in: STAY CALM",
            expectedReplyText = "STAY CALM",
            expectedReplyMorse = "... - .- -.-- / -.-. .- .-.. --",
            outcomeSuccess = "Vance acknowledges with a double tap! Surface rescue crews begin pneumatic drilling along the acoustic line and breach the chamber with fresh air hoses just in time.",
            outcomeDebrief = "Mission 2 Complete: Trapped speleologists stabilized and rescued.",
            xpReward = 200
        ),
        StoryMission(
            id = "mission_3_lunar_beacon",
            chapter = 3,
            title = "Deep Space Beacon",
            location = "Shackleton Crater • Lunar South Pole",
            characterName = "Rover Artemis VII",
            characterRole = "Autonomous Polar Surveyor",
            urgencyLevel = "High",
            briefing = "Lunar surveyor Artemis VII tumbled into a shadowed trench. Its primary optical satellite uplink is blocked, but its low-frequency radar emitter is pulsing an emergency telemetry loop back toward the orbital relay. Decode the malfunction code!",
            incomingMorse = "-... .- - - / .-.. --- .--",
            incomingTranscript = "BATT LOW",
            incomingAudioHint = "Faint RF signal: B-A-T-T / L-O-W.",
            replyPrompt = "Transmit the emergency actuator command to orient its solar mast towards the rim sunlight. Key in: SUN ALIGN",
            expectedReplyText = "SUN ALIGN",
            expectedReplyMorse = "... ..- -. / .- .-.. .. --. -.",
            outcomeSuccess = "Uplink verified! Artemis VII drives its auxiliary servo motors, elevating its photovoltaic panel 18 degrees. Battery levels rebound to 74% and mission control regains telemetry!",
            outcomeDebrief = "Mission 3 Complete: Lunar exploration mission salvaged.",
            xpReward = 250
        ),
        StoryMission(
            id = "mission_4_alpine_blizzard",
            chapter = 4,
            title = "Mountain Blizzard",
            location = "Eagle Peak Ridge • 3,800m Altitude",
            characterName = "Ranger Marcus Reed",
            characterRole = "Alpine Search & Rescue",
            urgencyLevel = "Critical",
            briefing = "A sudden avalanche severed the power cables to Eagle Ridge Outpost. Ranger Reed and two injured hikers are stranded inside a damaged shelter while a blizzard rages. Using a signal mirror and searchlight, Reed is signaling through the clouds.",
            incomingMorse = "..-. .-.. .- .-. . / .-. . .- -.. -.--",
            incomingTranscript = "FLARE READY",
            incomingAudioHint = "High-altitude signal bursts: F-L-A-R-E / R-E-A-D-Y.",
            replyPrompt = "Confirm the rescue chopper is in the hover zone and command him to ignite the signal flare. Key in: FIRE NOW",
            expectedReplyText = "FIRE NOW",
            expectedReplyMorse = "..-. .. .-. . / -. --- .--",
            outcomeSuccess = "A brilliant crimson flare illuminates the swirling snow! The medevac pilot spots the smoke marker immediately and hoists the hikers safely aboard.",
            outcomeDebrief = "Mission 4 Complete: Alpine rescue operation concluded with zero casualties.",
            xpReward = 300
        )
    )
}
