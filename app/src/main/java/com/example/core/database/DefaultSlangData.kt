package com.example.core.database

object DefaultSlangData {
    fun getInitialEntries(): List<SlangEntry> {
        return listOf(
            // ==========================================
            // 1. ABBREVIATIONS & INTERNET ACRONYMS
            // ==========================================
            SlangEntry(
                term = "NGL",
                normalizedTerm = "ngl",
                category = "abbreviation",
                fullForm = "Not Gonna Lie",
                genZMeaning = "Used to introduce an honest or candid opinion",
                examples = "Bro ngl he cooked fr",
                confidence = 0.99
            ),
            SlangEntry(
                term = "FR",
                normalizedTerm = "fr",
                category = "abbreviation",
                fullForm = "For Real",
                genZMeaning = "Expresses agreement, emphasis, or authenticity (truth)",
                examples = "That test was impossible fr",
                confidence = 0.99
            ),
            SlangEntry(
                term = "FRFR",
                normalizedTerm = "frfr",
                category = "abbreviation",
                fullForm = "For Real For Real",
                genZMeaning = "Heavy emphasis on honesty, truth, or seriousness",
                examples = "I need to lock in frfr",
                confidence = 0.99
            ),
            SlangEntry(
                term = "IDK",
                normalizedTerm = "idk",
                category = "abbreviation",
                fullForm = "I Don't Know",
                genZMeaning = "Expression of uncertainty or lack of knowledge",
                examples = "idk why he did that 💀",
                confidence = 0.99
            ),
            SlangEntry(
                term = "TBH",
                normalizedTerm = "tbh",
                category = "abbreviation",
                fullForm = "To Be Honest",
                genZMeaning = "Shares a frank opinion or confession",
                examples = "tbh that fit is mid",
                confidence = 0.99
            ),
            SlangEntry(
                term = "LMAO",
                normalizedTerm = "lmao",
                category = "abbreviation",
                fullForm = "Laughing My Ass Off",
                genZMeaning = "Strong amusement or intense laughter",
                examples = "lmao look at what he just sent",
                confidence = 0.99
            ),
            SlangEntry(
                term = "LOL",
                normalizedTerm = "lol",
                category = "abbreviation",
                fullForm = "Laugh Out Loud",
                genZMeaning = "Used to express laughter or soften a statement",
                examples = "lol that's hilarious",
                confidence = 0.99
            ),
            SlangEntry(
                term = "LMFAO",
                normalizedTerm = "lmfao",
                category = "abbreviation",
                fullForm = "Laughing My Freaking Ass Off",
                genZMeaning = "Extreme laughter or uncontrollable amusement",
                examples = "lmfao I can't breathe",
                confidence = 0.99
            ),
            SlangEntry(
                term = "IMO",
                normalizedTerm = "imo",
                category = "abbreviation",
                fullForm = "In My Opinion",
                genZMeaning = "States a personal viewpoint",
                examples = "imo the first movie was way better",
                confidence = 0.99
            ),
            SlangEntry(
                term = "IMHO",
                normalizedTerm = "imho",
                category = "abbreviation",
                fullForm = "In My Humble Opinion",
                genZMeaning = "Polite or mock-polite way of stating a personal opinion",
                examples = "imho you should just text back",
                confidence = 0.99
            ),
            SlangEntry(
                term = "BRB",
                normalizedTerm = "brb",
                category = "abbreviation",
                fullForm = "Be Right Back",
                genZMeaning = "Stepping away temporarily from the conversation",
                examples = "brb getting water",
                confidence = 0.99
            ),
            SlangEntry(
                term = "RN",
                normalizedTerm = "rn",
                category = "abbreviation",
                fullForm = "Right Now",
                genZMeaning = "At the current moment or immediately",
                examples = "I'm so tired rn",
                confidence = 0.99
            ),
            SlangEntry(
                term = "SMH",
                normalizedTerm = "smh",
                category = "abbreviation",
                fullForm = "Shaking My Head",
                genZMeaning = "Disappointment, exasperation, or disbelief",
                examples = "smh he failed again",
                confidence = 0.99
            ),
            SlangEntry(
                term = "FOMO",
                normalizedTerm = "fomo",
                category = "abbreviation",
                fullForm = "Fear Of Missing Out",
                genZMeaning = "Anxiety that an exciting event is happening elsewhere without you",
                examples = "Got major FOMO seeing their concert pics",
                confidence = 0.98
            ),
            SlangEntry(
                term = "IKR",
                normalizedTerm = "ikr",
                category = "abbreviation",
                fullForm = "I Know, Right?",
                genZMeaning = "Enthusiastic agreement with someone else's observation",
                examples = "ikr it makes zero sense",
                confidence = 0.99
            ),
            SlangEntry(
                term = "OOTD",
                normalizedTerm = "ootd",
                category = "abbreviation",
                fullForm = "Outfit Of The Day",
                genZMeaning = "Sharing what clothes you are wearing today",
                examples = "posting my ootd on ig story",
                confidence = 0.98
            ),
            SlangEntry(
                term = "TFW",
                normalizedTerm = "tfw",
                category = "abbreviation",
                fullForm = "That Feeling When",
                genZMeaning = "Relatable emotional reaction to a common situation",
                examples = "tfw the professor cancels morning lecture",
                confidence = 0.98
            ),
            SlangEntry(
                term = "MFW",
                normalizedTerm = "mfw",
                category = "abbreviation",
                fullForm = "My Face When",
                genZMeaning = "Sharing a visual or facial expression reaction",
                examples = "mfw he sends the bill 💀",
                confidence = 0.98
            ),
            SlangEntry(
                term = "TLDR",
                normalizedTerm = "tldr",
                category = "abbreviation",
                fullForm = "Too Long; Didn't Read",
                genZMeaning = "A brief summary of long text",
                examples = "tldr: we won the match",
                confidence = 0.99
            ),
            SlangEntry(
                term = "BFFR",
                normalizedTerm = "bffr",
                category = "abbreviation",
                fullForm = "Be Freaking For Real",
                genZMeaning = "Calling someone out to stop being delusional, unreasonable, or untruthful",
                examples = "bffr right now, you knew about this",
                confidence = 0.99
            ),
            SlangEntry(
                term = "ISTG",
                normalizedTerm = "istg",
                category = "abbreviation",
                fullForm = "I Swear To God",
                genZMeaning = "Expresses extreme seriousness, frustration, or honesty",
                examples = "istg this wifi is testing my patience",
                confidence = 0.99
            ),
            SlangEntry(
                term = "WTV",
                normalizedTerm = "wtv",
                category = "abbreviation",
                fullForm = "Whatever",
                genZMeaning = "Casual indifference, dismissal, or acceptance",
                examples = "wtv happens happens",
                confidence = 0.98
            ),
            SlangEntry(
                term = "WDYM",
                normalizedTerm = "wdym",
                category = "abbreviation",
                fullForm = "What Do You Mean",
                genZMeaning = "Questioning someone's confusing statement",
                examples = "wdym you forgot the tickets 💀",
                confidence = 0.99
            ),
            SlangEntry(
                term = "WDM",
                normalizedTerm = "wdm",
                category = "abbreviation",
                fullForm = "What Do You Mean",
                genZMeaning = "Short variant asking for clarification",
                examples = "wdm bro?",
                confidence = 0.97
            ),
            SlangEntry(
                term = "HBU",
                normalizedTerm = "hbu",
                category = "abbreviation",
                fullForm = "How About You",
                genZMeaning = "Asking for the other person's status or opinion",
                examples = "I'm heading home, hbu?",
                confidence = 0.99
            ),
            SlangEntry(
                term = "WBU",
                normalizedTerm = "wbu",
                category = "abbreviation",
                fullForm = "What About You",
                genZMeaning = "Asking the listener what their stance or plan is",
                examples = "I'm down for pizza, wbu?",
                confidence = 0.99
            ),
            SlangEntry(
                term = "NVM",
                normalizedTerm = "nvm",
                category = "abbreviation",
                fullForm = "Never Mind",
                genZMeaning = "Dismissing the previous remark or dropping the subject",
                examples = "nvm figured it out",
                confidence = 0.99
            ),
            SlangEntry(
                term = "IYKYK",
                normalizedTerm = "iykyk",
                category = "abbreviation",
                fullForm = "If You Know, You Know",
                genZMeaning = "Inside joke or exclusive reference known only to insiders",
                examples = "Best study spot on campus iykyk",
                confidence = 0.99
            ),
            SlangEntry(
                term = "POV",
                normalizedTerm = "pov",
                category = "abbreviation",
                fullForm = "Point Of View",
                genZMeaning = "Setting up a scenario from a first-person perspective",
                examples = "pov: you woke up 5 minutes before class",
                confidence = 0.99
            ),
            SlangEntry(
                term = "GG",
                normalizedTerm = "gg",
                category = "abbreviation",
                fullForm = "Good Game",
                genZMeaning = "Sportsmanship sign-off; also means it's over or finished",
                examples = "gg bro you played well",
                confidence = 0.99
            ),
            SlangEntry(
                term = "AFK",
                normalizedTerm = "afk",
                category = "abbreviation",
                fullForm = "Away From Keyboard",
                genZMeaning = "Currently away or inactive from the device",
                examples = "going afk for 10 mins",
                confidence = 0.99
            ),
            SlangEntry(
                term = "ETA",
                normalizedTerm = "eta",
                category = "abbreviation",
                fullForm = "Estimated Time of Arrival",
                genZMeaning = "When you or someone will arrive",
                examples = "What's your eta?",
                confidence = 0.99
            ),
            SlangEntry(
                term = "NP",
                normalizedTerm = "np",
                category = "abbreviation",
                fullForm = "No Problem",
                genZMeaning = "Casual polite response to thanks",
                examples = "np anytime!",
                confidence = 0.99
            ),
            SlangEntry(
                term = "YW",
                normalizedTerm = "yw",
                category = "abbreviation",
                fullForm = "You're Welcome",
                genZMeaning = "Polite acknowledgement of gratitude",
                examples = "yw bro!",
                confidence = 0.99
            ),
            SlangEntry(
                term = "TY",
                normalizedTerm = "ty",
                category = "abbreviation",
                fullForm = "Thank You",
                genZMeaning = "Thanks",
                examples = "ty for the notes",
                confidence = 0.99
            ),
            SlangEntry(
                term = "THX",
                normalizedTerm = "thx",
                category = "abbreviation",
                fullForm = "Thanks",
                genZMeaning = "Casual expression of thanks",
                examples = "thx a lot",
                confidence = 0.99
            ),
            SlangEntry(
                term = "TMI",
                normalizedTerm = "tmi",
                category = "abbreviation",
                fullForm = "Too Much Information",
                genZMeaning = "Sharing overly personal or gross details nobody asked for",
                examples = "woah tmi bro 😭",
                confidence = 0.98
            ),
            SlangEntry(
                term = "LMK",
                normalizedTerm = "lmk",
                category = "abbreviation",
                fullForm = "Let Me Know",
                genZMeaning = "Keep me updated or tell me when ready",
                examples = "lmk when you're free",
                confidence = 0.99
            ),
            SlangEntry(
                term = "ATM",
                normalizedTerm = "atm",
                category = "abbreviation",
                fullForm = "At The Moment",
                genZMeaning = "Currently or right now",
                examples = "busy atm call you later",
                confidence = 0.98
            ),
            SlangEntry(
                term = "FYI",
                normalizedTerm = "fyi",
                category = "abbreviation",
                fullForm = "For Your Information",
                genZMeaning = "Providing relevant context or a heads-up",
                examples = "fyi meeting moved to 3pm",
                confidence = 0.99
            ),
            SlangEntry(
                term = "GOAT",
                normalizedTerm = "goat",
                category = "abbreviation",
                fullForm = "Greatest Of All Time",
                genZMeaning = "The absolute best person or thing in history",
                examples = "Messi is the undisputed goat 🐐",
                confidence = 0.99
            ),
            SlangEntry(
                term = "NPC",
                normalizedTerm = "npc",
                category = "abbreviation",
                fullForm = "Non-Playable Character",
                genZMeaning = "Someone who lacks independent thought or repeats generic lines",
                examples = "He walks like an npc in the hallway",
                confidence = 0.98
            ),
            SlangEntry(
                term = "OP",
                normalizedTerm = "op",
                category = "abbreviation",
                fullForm = "Original Poster / Overpowered",
                genZMeaning = "The person who made the post, or something excessively powerful",
                examples = "OP had the receipts; that weapon is so op",
                confidence = 0.96
            ),
            SlangEntry(
                term = "DND",
                normalizedTerm = "dnd",
                category = "abbreviation",
                fullForm = "Do Not Disturb",
                genZMeaning = "Phone mode silencing notifications; busy working",
                examples = "phone on dnd, locking in",
                confidence = 0.99
            ),
            SlangEntry(
                term = "DM",
                normalizedTerm = "dm",
                category = "abbreviation",
                fullForm = "Direct Message",
                genZMeaning = "Private message on social media (Instagram, Twitter)",
                examples = "slide in my dm",
                confidence = 0.99
            ),
            SlangEntry(
                term = "HMU",
                normalizedTerm = "hmu",
                category = "abbreviation",
                fullForm = "Hit Me Up",
                genZMeaning = "Text me, call me, or reach out to me",
                examples = "hmu if you're pulling up",
                confidence = 0.99
            ),
            SlangEntry(
                term = "FW",
                normalizedTerm = "fw",
                category = "abbreviation",
                fullForm = "Mess With / Heavily Like",
                genZMeaning = "I like, respect, or associate with something ('I fw this')",
                examples = "I heavy fw that song",
                confidence = 0.97
            ),
            SlangEntry(
                term = "DW",
                normalizedTerm = "dw",
                category = "abbreviation",
                fullForm = "Don't Worry",
                genZMeaning = "Reassuring someone everything is fine",
                examples = "dw we got this",
                confidence = 0.99
            ),
            SlangEntry(
                term = "ILY",
                normalizedTerm = "ily",
                category = "abbreviation",
                fullForm = "I Love You",
                genZMeaning = "Affectionate sign-off or friendly love",
                examples = "ily sm thanks for being there",
                confidence = 0.99
            ),
            SlangEntry(
                term = "IMY",
                normalizedTerm = "imy",
                category = "abbreviation",
                fullForm = "I Miss You",
                genZMeaning = "Expressing longing to see someone",
                examples = "imy let's link soon",
                confidence = 0.99
            ),
            SlangEntry(
                term = "IDC",
                normalizedTerm = "idc",
                category = "abbreviation",
                fullForm = "I Don't Care",
                genZMeaning = "Lack of concern or interest",
                examples = "idc do whatever you want",
                confidence = 0.99
            ),
            SlangEntry(
                term = "IRL",
                normalizedTerm = "irl",
                category = "abbreviation",
                fullForm = "In Real Life",
                genZMeaning = "Physical reality outside the digital world",
                examples = "He's way taller irl",
                confidence = 0.99
            ),
            SlangEntry(
                term = "ONG",
                normalizedTerm = "ong",
                category = "abbreviation",
                fullForm = "On God",
                genZMeaning = "I swear on God / completely truthful guarantee",
                examples = "that was the best burger ong",
                confidence = 0.98
            ),
            SlangEntry(
                term = "BTW",
                normalizedTerm = "btw",
                category = "abbreviation",
                fullForm = "By The Way",
                genZMeaning = "Introducing an incidental remark or extra fact",
                examples = "btw she called you earlier",
                confidence = 0.99
            ),
            SlangEntry(
                term = "FYP",
                normalizedTerm = "fyp",
                category = "abbreviation",
                fullForm = "For You Page",
                genZMeaning = "TikTok/Instagram algorithm recommendation feed",
                examples = "This popped up on my fyp 💀",
                confidence = 0.98
            ),
            SlangEntry(
                term = "GRWM",
                normalizedTerm = "grwm",
                category = "abbreviation",
                fullForm = "Get Ready With Me",
                genZMeaning = "Video format where creators do makeup/clothes while chatting",
                examples = "filming a grwm for tonight",
                confidence = 0.98
            ),
            SlangEntry(
                term = "ASAP",
                normalizedTerm = "asap",
                category = "abbreviation",
                fullForm = "As Soon As Possible",
                genZMeaning = "With highest urgency",
                examples = "reply asap",
                confidence = 0.99
            ),
            SlangEntry(
                term = "OOMF",
                normalizedTerm = "oomf",
                category = "abbreviation",
                fullForm = "One Of My Followers",
                genZMeaning = "Subtweeting or referring to a follower anonymously",
                examples = "oomf is acting weird today",
                confidence = 0.97
            ),

            // ==========================================
            // 2. GEN-Z SLANG WORDS & PHRASES
            // ==========================================
            SlangEntry(
                term = "rizz",
                normalizedTerm = "rizz",
                category = "slang",
                fullForm = "Romantic Charisma",
                genZMeaning = "Charm, magnetic romantic appeal, or ability to flirt effortlessly",
                examples = "Bro has unspoken rizz",
                confidence = 0.98
            ),
            SlangEntry(
                term = "the rizzler",
                normalizedTerm = "the rizzler",
                category = "phrase",
                fullForm = "Master of Charisma",
                genZMeaning = "Playful title for someone exceptionally charismatic or flirtatious",
                examples = "Look at him go, the rizzler in action",
                confidence = 0.97
            ),
            SlangEntry(
                term = "unspoken rizz",
                normalizedTerm = "unspoken rizz",
                category = "phrase",
                fullForm = "Effortless Charisma",
                genZMeaning = "Natural, effortless magnetism without needing to say a word",
                examples = "He just smiled and had unspoken rizz",
                confidence = 0.98
            ),
            SlangEntry(
                term = "w rizz",
                normalizedTerm = "w rizz",
                category = "phrase",
                fullForm = "Winning Charisma",
                genZMeaning = "Flirting or charm that succeeded brilliantly",
                examples = "Got her number instantly, pure w rizz",
                confidence = 0.98
            ),
            SlangEntry(
                term = "l rizz",
                normalizedTerm = "l rizz",
                category = "phrase",
                fullForm = "Failing Charisma",
                genZMeaning = "Awkward, cringey, or unsuccessful attempt at flirting",
                examples = "That pickup line was catastrophic l rizz 💀",
                confidence = 0.98
            ),
            SlangEntry(
                term = "skibidi",
                normalizedTerm = "skibidi",
                category = "slang",
                fullForm = "Internet Absurdist Meme",
                genZMeaning = "Absurdist Gen Alpha/Gen Z catchphrase signaling chaotic internet culture, cool, or bizarre humor",
                examples = "That's so skibidi",
                confidence = 0.95
            ),
            SlangEntry(
                term = "sigma",
                normalizedTerm = "sigma",
                category = "slang",
                fullForm = "Independent Lone Wolf",
                genZMeaning = "Independent, cool, self-reliant individual who doesn't follow the crowd",
                examples = "True sigma grindset",
                confidence = 0.96
            ),
            SlangEntry(
                term = "gyatt",
                normalizedTerm = "gyatt",
                category = "slang",
                fullForm = "Geez / Shock Exclamation",
                genZMeaning = "Exclamation of shock, awe, or being stunned by an attractive silhouette",
                examples = "bro saw her fit and said gyatt",
                confidence = 0.96
            ),
            SlangEntry(
                term = "gyat",
                normalizedTerm = "gyat",
                category = "slang",
                fullForm = "Geez / Exclamation",
                genZMeaning = "Short spelling expressing awe or astonishment",
                examples = "level 10 gyat",
                confidence = 0.95
            ),
            SlangEntry(
                term = "fanum tax",
                normalizedTerm = "fanum tax",
                category = "phrase",
                fullForm = "Friend Food Stealing",
                genZMeaning = "The act of playfully taking or stealing a bite of your friend's food",
                examples = "He hit my fries with the fanum tax",
                confidence = 0.97
            ),
            SlangEntry(
                term = "bussin",
                normalizedTerm = "bussin",
                category = "slang",
                fullForm = "Extremely Delicious / Great",
                genZMeaning = "Exceptionally delicious food, or something extraordinarily good",
                examples = "This burger is straight bussin fr",
                confidence = 0.98
            ),
            SlangEntry(
                term = "slay",
                normalizedTerm = "slay",
                category = "slang",
                fullForm = "Did Amazing / Dominated",
                literalMeaning = "To kill violently",
                genZMeaning = "To do something exceptionally well, look gorgeous, or achieve a flawless success",
                examples = "You slayed that presentation!",
                confidence = 0.98
            ),
            SlangEntry(
                term = "ate",
                normalizedTerm = "ate",
                category = "slang",
                fullForm = "Did Flawlessly",
                literalMeaning = "Consumed food",
                genZMeaning = "Did an outstanding, flawless job (often paired with 'and left no crumbs')",
                examples = "She ate with that choreography",
                confidence = 0.95
            ),
            SlangEntry(
                term = "left no crumbs",
                normalizedTerm = "left no crumbs",
                category = "phrase",
                fullForm = "Flawless Execution",
                genZMeaning = "Executed so flawlessly that nothing was left to critique",
                examples = "She ate that fit and left no crumbs",
                confidence = 0.98
            ),
            SlangEntry(
                term = "cooked",
                normalizedTerm = "cooked",
                category = "slang",
                fullForm = "Doomed or Succeeded",
                literalMeaning = "Prepared food using heat",
                genZMeaning = "Contextual: either completely ruined/doomed ('we are cooked') or performed masterfully ('he cooked')",
                examples = "Bro cooked in that match; if mom finds out I'm cooked",
                confidence = 0.95
            ),
            SlangEntry(
                term = "let him cook",
                normalizedTerm = "let him cook",
                category = "phrase",
                fullForm = "Allow Space to Perform",
                genZMeaning = "Give someone time and space to execute their vision, argument, or skill",
                examples = "Hold on, wait... let him cook!",
                confidence = 0.98
            ),
            SlangEntry(
                term = "we are cooked",
                normalizedTerm = "we are cooked",
                category = "phrase",
                fullForm = "We Are Doomed",
                genZMeaning = "We are finished, ruined, or facing certain disaster",
                examples = "Professor walked in with 20-page exam, we are cooked",
                confidence = 0.98
            ),
            SlangEntry(
                term = "i'm cooked",
                normalizedTerm = "i'm cooked",
                category = "phrase",
                fullForm = "I Am Doomed",
                genZMeaning = "I am in deep trouble or completely defeated",
                examples = "Forgot my laptop charger, i'm cooked",
                confidence = 0.98
            ),
            SlangEntry(
                term = "cap",
                normalizedTerm = "cap",
                category = "slang",
                fullForm = "Lie / Falsehood",
                literalMeaning = "A baseball cap or bottle lid",
                genZMeaning = "A lie, falsehood, or exaggeration",
                examples = "That story was straight cap",
                confidence = 0.97
            ),
            SlangEntry(
                term = "no cap",
                normalizedTerm = "no cap",
                category = "phrase",
                fullForm = "No Lie / 100% Truth",
                genZMeaning = "Telling complete truth with zero exaggeration",
                examples = "I studied 8 hours straight, no cap",
                confidence = 0.99
            ),
            SlangEntry(
                term = "capping",
                normalizedTerm = "capping",
                category = "slang",
                fullForm = "Lying",
                genZMeaning = "Actively lying, making things up, or exaggerating",
                examples = "Why are you capping bro? 🧢",
                confidence = 0.97
            ),
            SlangEntry(
                term = "bet",
                normalizedTerm = "bet",
                category = "slang",
                fullForm = "Agreed / Challenge Accepted",
                literalMeaning = "Wagering money on an outcome",
                genZMeaning = "Enthusiastic agreement, confirmation, or acceptance of a challenge",
                examples = "Meet at 7? Bet.",
                confidence = 0.96
            ),
            SlangEntry(
                term = "mid",
                normalizedTerm = "mid",
                category = "slang",
                fullForm = "Mediocre / Average",
                literalMeaning = "Middle portion",
                genZMeaning = "Underwhelming, boring, unimpressive, or strictly mediocre",
                examples = "The new season was so mid",
                confidence = 0.96
            ),
            SlangEntry(
                term = "delulu",
                normalizedTerm = "delulu",
                category = "slang",
                fullForm = "Delusional",
                genZMeaning = "Delusional in a playful, unrealistically optimistic, or romantic way",
                examples = "Being delulu is the only solulu",
                confidence = 0.98
            ),
            SlangEntry(
                term = "solulu",
                normalizedTerm = "solulu",
                category = "slang",
                fullForm = "Solution",
                genZMeaning = "A humorous, optimistic solution born out of delusional confidence",
                examples = "delulu is the solulu",
                confidence = 0.97
            ),
            SlangEntry(
                term = "mewing",
                normalizedTerm = "mewing",
                category = "slang",
                fullForm = "Jawline Technique / Staying Quiet",
                genZMeaning = "Tongue posture exercise; internet meme for locking in, remaining silent, or keeping sharp focus",
                examples = "Can't talk rn, I'm mewing 🤫🧏",
                confidence = 0.96
            ),
            SlangEntry(
                term = "looksmaxxing",
                normalizedTerm = "looksmaxxing",
                category = "slang",
                fullForm = "Maximizing Appearance",
                genZMeaning = "Self-care routine or dedication to maximizing physical aesthetics",
                examples = "Bro started looksmaxxing with skincare and gym",
                confidence = 0.97
            ),
            SlangEntry(
                term = "mog",
                normalizedTerm = "mog",
                category = "slang",
                fullForm = "Outshine in Looks",
                genZMeaning = "To look significantly more physically attractive or imposing than someone standing next to you",
                examples = "He mogged everyone in that group photo",
                confidence = 0.96
            ),
            SlangEntry(
                term = "mogging",
                normalizedTerm = "mogging",
                category = "slang",
                fullForm = "Outshining in Appearance",
                genZMeaning = "Actively out-styling or overshadowing others aesthetically",
                examples = "Stop mogging the squad bro",
                confidence = 0.96
            ),
            SlangEntry(
                term = "yap",
                normalizedTerm = "yap",
                category = "slang",
                fullForm = "Talk Excessively",
                genZMeaning = "To talk at great length without saying anything useful or interesting",
                examples = "He just kept yapping for 40 minutes",
                confidence = 0.97
            ),
            SlangEntry(
                term = "yapping",
                normalizedTerm = "yapping",
                category = "slang",
                fullForm = "Talking Nonstop",
                genZMeaning = "Ramble on endlessly about trivial topics",
                examples = "Bro is yapping into the void 💀",
                confidence = 0.97
            ),
            SlangEntry(
                term = "yapper",
                normalizedTerm = "yapper",
                category = "slang",
                fullForm = "Excessive Talker",
                genZMeaning = "Someone who won't stop talking or giving speeches",
                examples = "Certified yapper of the group",
                confidence = 0.97
            ),
            SlangEntry(
                term = "clout",
                normalizedTerm = "clout",
                category = "slang",
                fullForm = "Social Influence / Fame",
                genZMeaning = "Followers, digital fame, or social leverage on the internet",
                examples = "Doing anything for clout",
                confidence = 0.98
            ),
            SlangEntry(
                term = "clout chasing",
                normalizedTerm = "clout chasing",
                category = "phrase",
                fullForm = "Seeking Attention",
                genZMeaning = "Doing ridiculous or desperate stunts solely to gain viral internet views",
                examples = "That drama was pure clout chasing",
                confidence = 0.98
            ),
            SlangEntry(
                term = "bop",
                normalizedTerm = "bop",
                category = "slang",
                fullForm = "Great Catchy Song",
                genZMeaning = "A really catchy, danceable, high-energy music track",
                examples = "Turn that up, this song is an absolute bop",
                confidence = 0.97
            ),
            SlangEntry(
                term = "banger",
                normalizedTerm = "banger",
                category = "slang",
                fullForm = "Extraordinary Song / Track",
                genZMeaning = "An exceptionally hype, energetic, top-tier song",
                examples = "Their new album is full of bangers",
                confidence = 0.98
            ),
            SlangEntry(
                term = "drip",
                normalizedTerm = "drip",
                category = "slang",
                fullForm = "Stylish Fashion",
                literalMeaning = "Liquid droplets falling",
                genZMeaning = "Cool, trendy style, fashionable outfit, or luxury accessories",
                examples = "Look at his drip today, clean sneakers",
                confidence = 0.97
            ),
            SlangEntry(
                term = "fit",
                normalizedTerm = "fit",
                category = "slang",
                fullForm = "Outfit",
                literalMeaning = "Appropriate size or physical fitness",
                genZMeaning = "An outfit or clothing ensemble",
                examples = "Rate the fit from 1 to 10",
                confidence = 0.96
            ),
            SlangEntry(
                term = "fit check",
                normalizedTerm = "fit check",
                category = "phrase",
                fullForm = "Outfit Inspection",
                genZMeaning = "Showcasing and breaking down your outfit on camera",
                examples = "Quick fit check before we leave",
                confidence = 0.98
            ),
            SlangEntry(
                term = "snatched",
                normalizedTerm = "snatched",
                category = "slang",
                fullForm = "Looking Flawless",
                genZMeaning = "Looking impeccably styled, tailored, sharp, or hourglass",
                examples = "Her waist is snatched in that dress",
                confidence = 0.97
            ),
            SlangEntry(
                term = "glow up",
                normalizedTerm = "glow up",
                category = "phrase",
                fullForm = "Major Positive Transformation",
                genZMeaning = "A dramatic improvement in appearance, confidence, or style over time",
                examples = "Bro had an insane glow up over summer",
                confidence = 0.98
            ),
            SlangEntry(
                term = "ratio",
                normalizedTerm = "ratio",
                category = "slang",
                fullForm = "Outvoted by Replies",
                genZMeaning = "When negative replies or quote tweets vastly outnumber likes, signaling total defeat",
                examples = "He tried to argue and got ratioed immediately",
                confidence = 0.97
            ),
            SlangEntry(
                term = "caught in 4k",
                normalizedTerm = "caught in 4k",
                category = "phrase",
                fullForm = "Caught with Undeniable Proof",
                genZMeaning = "Caught doing something incriminating with crystal-clear visual evidence",
                examples = "Denying it won't help, you were caught in 4k",
                confidence = 0.99
            ),
            SlangEntry(
                term = "rent free",
                normalizedTerm = "rent free",
                category = "phrase",
                fullForm = "Obsessively Living in Thoughts",
                genZMeaning = "Occupying someone's mind constantly without any effort",
                examples = "That comeback is living in his head rent free",
                confidence = 0.98
            ),
            SlangEntry(
                term = "simp",
                normalizedTerm = "simp",
                category = "slang",
                fullForm = "Overly Attentive Admirer",
                genZMeaning = "Someone who does way too much to impress a crush who shows zero interest",
                examples = "Stop simping and focus on yourself",
                confidence = 0.97
            ),
            SlangEntry(
                term = "stan",
                normalizedTerm = "stan",
                category = "slang",
                fullForm = "Devoted Superfan",
                genZMeaning = "An intensely loyal, dedicated follower or fan of an artist or celebrity",
                examples = "We stan an accountable king",
                confidence = 0.97
            ),
            SlangEntry(
                term = "gatekeep",
                normalizedTerm = "gatekeep",
                category = "slang",
                fullForm = "Hiding Information / Exclusivity",
                genZMeaning = "Refusing to share where you bought something or a secret spot to keep it exclusive",
                examples = "Don't gatekeep the restaurant recommendation!",
                confidence = 0.98
            ),
            SlangEntry(
                term = "gaslight",
                normalizedTerm = "gaslight",
                category = "slang",
                fullForm = "Manipulate Reality",
                genZMeaning = "Psychologically manipulating someone into doubting their own sanity or recollection",
                examples = "Stop trying to gaslight me, I was literally there",
                confidence = 0.98
            ),
            SlangEntry(
                term = "girlboss",
                normalizedTerm = "girlboss",
                category = "slang",
                fullForm = "Ambitious Woman",
                genZMeaning = "A confident, career-driven woman who takes control",
                examples = "Gaslight, gatekeep, girlboss",
                confidence = 0.96
            ),
            SlangEntry(
                term = "main character",
                normalizedTerm = "main character",
                category = "phrase",
                fullForm = "Protagonist Complex",
                genZMeaning = "Behaving dramatically as if you are the center of the universe or film protagonist",
                examples = "Walking through the rain with main character energy",
                confidence = 0.98
            ),
            SlangEntry(
                term = "side eye",
                normalizedTerm = "side eye",
                category = "phrase",
                fullForm = "Disapproving Look",
                genZMeaning = "Glancing sideways in judgment, skepticism, or disbelief",
                examples = "Gave him the heavy side eye after that comment",
                confidence = 0.98
            ),
            SlangEntry(
                term = "bombastic side eye",
                normalizedTerm = "bombastic side eye",
                category = "phrase",
                fullForm = "Dramatic Disapproval",
                genZMeaning = "Viral audio phrase for an exaggerated, dramatic look of disgust or skepticism",
                examples = "Bombastic side eye... criminal offensive side eye 👀",
                confidence = 0.99
            ),
            SlangEntry(
                term = "touch grass",
                normalizedTerm = "touch grass",
                category = "phrase",
                fullForm = "Go Outside / Disconnect",
                genZMeaning = "Telling someone who spends too much time online to log off and experience real life",
                examples = "Argued on Twitter for 14 hours... go touch grass",
                confidence = 0.99
            ),
            SlangEntry(
                term = "ick",
                normalizedTerm = "ick",
                category = "slang",
                fullForm = "Sudden Disgust / Turn-Off",
                genZMeaning = "A sudden, cringey turn-off that instantly ruins your attraction to someone",
                examples = "He ran with his backpack on and I got the ick",
                confidence = 0.98
            ),
            SlangEntry(
                term = "red flag",
                normalizedTerm = "red flag",
                category = "phrase",
                fullForm = "Warning Sign",
                genZMeaning = "A glaring warning of toxic, dishonest, or dangerous character",
                examples = "Being rude to waitstaff is a massive red flag 🚩",
                confidence = 0.99
            ),
            SlangEntry(
                term = "green flag",
                normalizedTerm = "green flag",
                category = "phrase",
                fullForm = "Positive Sign",
                genZMeaning = "A reassuring sign of healthy, honest, and caring behavior",
                examples = "Remembering little details is a green flag",
                confidence = 0.98
            ),
            SlangEntry(
                term = "beige flag",
                normalizedTerm = "beige flag",
                category = "phrase",
                fullForm = "Odd Habit / Quirk",
                genZMeaning = "A strange or quirky trait in a partner that is neither good nor bad",
                examples = "His beige flag is narrating while he cooks",
                confidence = 0.97
            ),
            SlangEntry(
                term = "giving",
                normalizedTerm = "giving",
                category = "slang",
                fullForm = "Exuding an Aesthetic / Vibe",
                literalMeaning = "Handing over an object",
                genZMeaning = "Radiating or channeling a specific mood or style ('It's giving 90s vintage')",
                examples = "This decor is giving rich auntie vibes",
                confidence = 0.96
            ),
            SlangEntry(
                term = "serving",
                normalizedTerm = "serving",
                category = "slang",
                fullForm = "Delivering Excellence",
                literalMeaning = "Serving food or drinks",
                genZMeaning = "Delivering an incredible aesthetic, look, or outfit",
                examples = "Serving face and elegance tonight",
                confidence = 0.97
            ),
            SlangEntry(
                term = "valid",
                normalizedTerm = "valid",
                category = "slang",
                fullForm = "Understandable / Approved",
                genZMeaning = "Reasonable, understandable, or worthy of respect",
                examples = "Canceling plans to sleep is completely valid",
                confidence = 0.97
            ),
            SlangEntry(
                term = "unhinged",
                normalizedTerm = "unhinged",
                category = "slang",
                fullForm = "Wildly Chaotic / Crazy",
                genZMeaning = "Wildly erratic, hilarious, chaotic, or boundary-pushing behavior",
                examples = "That group chat conversation was totally unhinged",
                confidence = 0.98
            ),
            SlangEntry(
                term = "feral",
                normalizedTerm = "feral",
                category = "slang",
                fullForm = "Wild / Hyperactive",
                literalMeaning = "Wild animal",
                genZMeaning = "Acting completely uncontrolled, hyperactive, or wildly excited",
                examples = "The crowd went feral when the beat dropped",
                confidence = 0.97
            ),
            SlangEntry(
                term = "down bad",
                normalizedTerm = "down bad",
                category = "phrase",
                fullForm = "Desperately Desiring Affection",
                genZMeaning = "In an embarrassingly desperate state of longing for someone's attention",
                examples = "Texting her 5 times in a row? Bro is down bad",
                confidence = 0.98
            ),
            SlangEntry(
                term = "glazing",
                normalizedTerm = "glazing",
                category = "slang",
                fullForm = "Excessive Flattery",
                genZMeaning = "Over-complimenting or worshipping someone to an embarrassing extent",
                examples = "Stop glazing him, he barely did anything",
                confidence = 0.98
            ),
            SlangEntry(
                term = "blud",
                normalizedTerm = "blud",
                category = "slang",
                fullForm = "Bro / Dude",
                genZMeaning = "Informal slang for brother, dude, buddy, or a random person",
                examples = "What is blud doing over there 💀",
                confidence = 0.97
            ),
            SlangEntry(
                term = "chat",
                normalizedTerm = "chat",
                category = "slang",
                fullForm = "Audience / Group",
                genZMeaning = "Addressing friends or group chat as if addressing a livestream chat",
                examples = "Is this real chat? Chat am I dreaming?",
                confidence = 0.96
            ),
            SlangEntry(
                term = "brainrot",
                normalizedTerm = "brainrot",
                category = "slang",
                fullForm = "Mind-Numbing Internet Content",
                genZMeaning = "Low-substance viral internet memes and algorithms that rot your attention span",
                examples = "Too much TikTok gives you terminal brainrot",
                confidence = 0.98
            ),
            SlangEntry(
                term = "goated",
                normalizedTerm = "goated",
                category = "slang",
                fullForm = "Greatest / Top-Tier",
                genZMeaning = "Universally praised as top-tier or greatest in its category",
                examples = "That album is goated with the sauce",
                confidence = 0.98
            ),
            SlangEntry(
                term = "cheugy",
                normalizedTerm = "cheugy",
                category = "slang",
                fullForm = "Outdated / Uncool",
                genZMeaning = "Out of date, basic, or trying too hard with trends from the 2010s",
                examples = "Skinny jeans and chevron patterns are so cheugy",
                confidence = 0.96
            ),
            SlangEntry(
                term = "lowkey",
                normalizedTerm = "lowkey",
                category = "slang",
                fullForm = "Subtly / Secretly",
                genZMeaning = "To a small degree, quietly, or secretly without drawing attention",
                examples = "I lowkey want to stay home tonight",
                confidence = 0.99
            ),
            SlangEntry(
                term = "highkey",
                normalizedTerm = "highkey",
                category = "slang",
                fullForm = "Blatantly / Strongly",
                genZMeaning = "Openly, intensely, or without any hesitation",
                examples = "I highkey love that song",
                confidence = 0.99
            ),
            SlangEntry(
                term = "tea",
                normalizedTerm = "tea",
                category = "slang",
                fullForm = "Gossip / Drama",
                literalMeaning = "A brewed herbal or leaf beverage",
                genZMeaning = "Insider gossip, personal drama, or intriguing secrets",
                examples = "Sit down and spill the tea right now",
                confidence = 0.97
            ),
            SlangEntry(
                term = "spill the tea",
                normalizedTerm = "spill the tea",
                category = "phrase",
                fullForm = "Share the Gossip",
                genZMeaning = "Tell the whole story and reveal all the juicy details",
                examples = "Come on, spill the tea, what happened?",
                confidence = 0.99
            ),
            SlangEntry(
                term = "receipts",
                normalizedTerm = "receipts",
                category = "slang",
                fullForm = "Proof / Screenshots",
                literalMeaning = "Proof of purchase slip",
                genZMeaning = "Screenshots, messages, or undeniable evidence backing up a claim",
                examples = "He tried to deny it, but she showed the receipts",
                confidence = 0.98
            ),
            SlangEntry(
                term = "period",
                normalizedTerm = "period",
                category = "slang",
                fullForm = "End of Discussion",
                literalMeaning = "Full stop punctuation mark",
                genZMeaning = "Used for strong emphasis that the statement is conclusive and final",
                examples = "She is the greatest performer alive, period.",
                confidence = 0.97
            ),
            SlangEntry(
                term = "periodt",
                normalizedTerm = "periodt",
                category = "slang",
                fullForm = "Final Statement",
                genZMeaning = "Slang spelling of period for exaggerated finality",
                examples = "And that's that on that, periodt 💅",
                confidence = 0.98
            ),
            SlangEntry(
                term = "flex",
                normalizedTerm = "flex",
                category = "slang",
                fullForm = "Show Off",
                literalMeaning = "Contract a muscle",
                genZMeaning = "To show off wealth, status, looks, or achievements",
                examples = "Weird flex but okay",
                confidence = 0.98
            ),
            SlangEntry(
                term = "ghost",
                normalizedTerm = "ghost",
                category = "slang",
                fullForm = "Cut Contact Abruptly",
                literalMeaning = "Spectral apparition",
                genZMeaning = "To suddenly cut off all communication and messages without explanation",
                examples = "We talked for weeks and then he ghosted",
                confidence = 0.98
            ),
            SlangEntry(
                term = "ghosting",
                normalizedTerm = "ghosting",
                category = "slang",
                fullForm = "Disappearing on Someone",
                genZMeaning = "The practice of vanishing from conversations abruptly",
                examples = "Ghosting people is rude and cowardly",
                confidence = 0.98
            ),
            SlangEntry(
                term = "zesty",
                normalizedTerm = "zesty",
                category = "slang",
                fullForm = "Flamboyant / Energetic",
                literalMeaning = "Citrus flavored / tangy",
                genZMeaning = "Flamboyant, lively, theatrical, or energetic mannerisms",
                examples = "Why is he walking so zesty today 💀",
                confidence = 0.96
            ),
            SlangEntry(
                term = "crash out",
                normalizedTerm = "crash out",
                category = "phrase",
                fullForm = "Losing Control / Snapping",
                genZMeaning = "Completely losing one's temper, self-control, and reacting destructively",
                examples = "Don't crash out over a video game",
                confidence = 0.98
            ),
            SlangEntry(
                term = "locked in",
                normalizedTerm = "locked in",
                category = "phrase",
                fullForm = "Hyper-Focused",
                genZMeaning = "Entering an intense state of focus, discipline, and flow",
                examples = "Exam tomorrow morning, I'm officially locked in",
                confidence = 0.98
            ),
            SlangEntry(
                term = "lock in",
                normalizedTerm = "lock in",
                category = "phrase",
                fullForm = "Focus Up",
                genZMeaning = "Command to cut distractions and focus intensely",
                examples = "We need to win this round, lock in!",
                confidence = 0.98
            ),
            SlangEntry(
                term = "slaps",
                normalizedTerm = "slaps",
                category = "slang",
                fullForm = "Is Exceptionally Good",
                literalMeaning = "Hits with an open hand",
                genZMeaning = "Is remarkably good, catchy, or impactful (especially music or food)",
                examples = "This bassline slaps so hard",
                confidence = 0.97
            ),
            SlangEntry(
                term = "hits different",
                normalizedTerm = "hits different",
                category = "phrase",
                fullForm = "Evokes Unique Superior Feeling",
                genZMeaning = "Feels uniquely special, superior, or emotionally satisfying",
                examples = "Cold water at 3am hits different",
                confidence = 0.99
            ),
            SlangEntry(
                term = "say less",
                normalizedTerm = "say less",
                category = "phrase",
                fullForm = "Understood / Done Deal",
                genZMeaning = "I understand completely; no further explanation required",
                examples = "You need help moving? Say less, I'm pulling up",
                confidence = 0.99
            ),
            SlangEntry(
                term = "aura",
                normalizedTerm = "aura",
                category = "slang",
                fullForm = "Cool Energy / Presence",
                genZMeaning = "Subtle magnetic presence, coolness, dignity, and respect someone projects",
                examples = "Walking into the room with infinite aura",
                confidence = 0.98
            ),
            SlangEntry(
                term = "aura points",
                normalizedTerm = "aura points",
                category = "phrase",
                fullForm = "Social Coolness Score",
                genZMeaning = "Hypothetical social score representing one's dignity, prestige, and coolness",
                examples = "Tripping in public is -500 aura points",
                confidence = 0.98
            ),
            SlangEntry(
                term = "plus 1000 aura",
                normalizedTerm = "plus 1000 aura",
                category = "phrase",
                fullForm = "Major Cool Boost",
                genZMeaning = "A legendary move that dramatically elevates one's cool reputation",
                examples = "Catching the ball one-handed was +1000 aura",
                confidence = 0.98
            ),
            SlangEntry(
                term = "minus 1000 aura",
                normalizedTerm = "minus 1000 aura",
                category = "phrase",
                fullForm = "Major Cool Loss",
                genZMeaning = "An embarrassing blunder that annihilates one's composure",
                examples = "Waving at someone who wasn't looking at you: -1000 aura",
                confidence = 0.98
            ),
            SlangEntry(
                term = "opp",
                normalizedTerm = "opp",
                category = "slang",
                fullForm = "Opponent / Enemy",
                genZMeaning = "An adversary, rival, or enemy",
                examples = "The weather is an opp today",
                confidence = 0.97
            ),
            SlangEntry(
                term = "opps",
                normalizedTerm = "opps",
                category = "slang",
                fullForm = "Opponents / Rivals",
                genZMeaning = "The opposition or enemy crew",
                examples = "Can't let the opps catch me slipping",
                confidence = 0.97
            ),
            SlangEntry(
                term = "stand on business",
                normalizedTerm = "stand on business",
                category = "phrase",
                fullForm = "Keep Your Word / Take Responsibility",
                genZMeaning = "Back up what you say with actions, stay principled, and handle obligations",
                examples = "Said he'd finish the project alone and stood on business",
                confidence = 0.98
            ),
            SlangEntry(
                term = "d1 hater",
                normalizedTerm = "d1 hater",
                category = "phrase",
                fullForm = "Elite Level Hater",
                genZMeaning = "Someone whose dedication to hating or criticizing is top-tier division 1 quality",
                examples = "Bro woke up early just to hate, certified d1 hater",
                confidence = 0.98
            ),
            SlangEntry(
                term = "tweaking",
                normalizedTerm = "tweaking",
                category = "slang",
                fullForm = "Acting Crazy / Panicking",
                genZMeaning = "Acting erratic, paranoid, irrational, or freaking out over nothing",
                examples = "Why are you tweaking? It was just a joke",
                confidence = 0.97
            ),
            SlangEntry(
                term = "clutch",
                normalizedTerm = "clutch",
                category = "slang",
                fullForm = "Crucial Success Under Pressure",
                literalMeaning = "To grasp tightly",
                genZMeaning = "Delivering a critical success right at the wire when under immense pressure",
                examples = "That buzzer-beater shot was so clutch",
                confidence = 0.98
            ),
            SlangEntry(
                term = "choke",
                normalizedTerm = "choke",
                category = "slang",
                fullForm = "Fail Under Pressure",
                literalMeaning = "Obstructed airway",
                genZMeaning = "Failing catastrophically at the last second due to pressure or nerves",
                examples = "We had a 10-point lead and choked at the end",
                confidence = 0.97
            ),
            SlangEntry(
                term = "lore",
                normalizedTerm = "lore",
                category = "slang",
                fullForm = "Backstory / History",
                genZMeaning = "The complex background history or wild backstory behind someone or an event",
                examples = "You don't know the full lore behind why they broke up",
                confidence = 0.98
            ),
            SlangEntry(
                term = "canon event",
                normalizedTerm = "canon event",
                category = "phrase",
                fullForm = "Unavoidable Life Hardship",
                genZMeaning = "A painful or awkward life lesson that builds character and cannot be prevented",
                examples = "Getting a bad haircut at 16 is a canon event",
                confidence = 0.98
            ),
            SlangEntry(
                term = "pookie",
                normalizedTerm = "pookie",
                category = "slang",
                fullForm = "Affectionate Nickname",
                genZMeaning = "Cute, playful term of endearment for a beloved friend or partner",
                examples = "Good morning pookie 🎀",
                confidence = 0.98
            ),
            SlangEntry(
                term = "situationship",
                normalizedTerm = "situationship",
                category = "slang",
                fullForm = "Undefined Relationship",
                genZMeaning = "A romantic or sexual connection that remains murky, undefined, and uncommitted",
                examples = "Stuck in a 6-month situationship",
                confidence = 0.99
            ),
            SlangEntry(
                term = "soft launch",
                normalizedTerm = "soft launch",
                category = "phrase",
                fullForm = "Subtle Relationship Reveal",
                genZMeaning = "Subtly hinting at a new partner on social media without showing their full face",
                examples = "A hand across the dinner table: classic soft launch",
                confidence = 0.98
            ),
            SlangEntry(
                term = "hard launch",
                normalizedTerm = "hard launch",
                category = "phrase",
                fullForm = "Public Relationship Announcement",
                genZMeaning = "Explicitly posting a clear photo tagging a romantic partner for the world to see",
                examples = "Skipped the soft launch and went straight for the hard launch",
                confidence = 0.98
            ),
            SlangEntry(
                term = "photo dump",
                normalizedTerm = "photo dump",
                category = "phrase",
                fullForm = "Casual Photo Collection",
                genZMeaning = "Posting a casual carousel of unedited, unfiltered everyday snapshots on Instagram",
                examples = "October photo dump 🍂",
                confidence = 0.98
            ),
            SlangEntry(
                term = "in my era",
                normalizedTerm = "in my era",
                category = "phrase",
                fullForm = "Life Chapter / Focus",
                genZMeaning = "Currently immersed in a specific phase or personal theme ('in my villain era')",
                examples = "I'm in my peaceful boundaries era",
                confidence = 0.98
            ),
            SlangEntry(
                term = "pop off",
                normalizedTerm = "pop off",
                category = "phrase",
                fullForm = "Succeed Wildly / Speak Boldly",
                genZMeaning = "To achieve rapid success, look amazing, or passionately express your mind",
                examples = "Okay queen, pop off!",
                confidence = 0.98
            ),
            SlangEntry(
                term = "sheesh",
                normalizedTerm = "sheesh",
                category = "slang",
                fullForm = "Expression of Awe",
                genZMeaning = "High-pitched exclamation of disbelief, awe, or being impressed by someone's drip",
                examples = "Sheesh! Look at those new kicks!",
                confidence = 0.98
            ),
            SlangEntry(
                term = "deadass",
                normalizedTerm = "deadass",
                category = "slang",
                fullForm = "Completely Serious",
                genZMeaning = "100% serious, truthful, or genuine without kidding",
                examples = "I deadass thought today was Saturday",
                confidence = 0.98
            ),
            SlangEntry(
                term = "sus",
                normalizedTerm = "sus",
                category = "slang",
                fullForm = "Suspicious / Shady",
                genZMeaning = "Suspicious, questionable, shady, or untrustworthy",
                examples = "Why is he acting so sus?",
                confidence = 0.99
            ),
            SlangEntry(
                term = "finna",
                normalizedTerm = "finna",
                category = "slang",
                fullForm = "Fixing To / Going To",
                genZMeaning = "About to or planning to do something in the immediate future",
                examples = "I'm finna head out now",
                confidence = 0.98
            ),
            SlangEntry(
                term = "tripping",
                normalizedTerm = "tripping",
                category = "slang",
                fullForm = "Acting Irrational / Overreacting",
                literalMeaning = "Stumbling while walking",
                genZMeaning = "Being unreasonable, paranoid, or overreacting to a minor issue",
                examples = "You're tripping, everything will be fine",
                confidence = 0.97
            ),
            SlangEntry(
                term = "pressed",
                normalizedTerm = "pressed",
                category = "slang",
                fullForm = "Agitated / Bothered",
                literalMeaning = "Flattened under pressure",
                genZMeaning = "Angry, irritated, or unusually worked up over something minor",
                examples = "Why are you so pressed about this?",
                confidence = 0.97
            ),
            SlangEntry(
                term = "salty",
                normalizedTerm = "salty",
                category = "slang",
                fullForm = "Bitter / Resentful",
                literalMeaning = "Containing salt",
                genZMeaning = "Holding bitterness, resentment, or anger after losing",
                examples = "He was salty after losing the match",
                confidence = 0.97
            ),
            SlangEntry(
                term = "throw shade",
                normalizedTerm = "throw shade",
                category = "phrase",
                fullForm = "Subtly Disrespect",
                genZMeaning = "Making passive-aggressive, subtle, or witty insults toward someone",
                examples = "She threw major shade in that interview",
                confidence = 0.98
            ),
            SlangEntry(
                term = "thirst trap",
                normalizedTerm = "thirst trap",
                category = "phrase",
                fullForm = "Alluring Photo for Attention",
                genZMeaning = "A photo posted specifically to generate compliments and romantic attraction",
                examples = "Casual gym mirror thirst trap",
                confidence = 0.98
            ),
            SlangEntry(
                term = "vibe check",
                normalizedTerm = "vibe check",
                category = "phrase",
                fullForm = "Energy Assessment",
                genZMeaning = "Checking someone's mood, attitude, or authenticity in the moment",
                examples = "Time for an impromptu vibe check",
                confidence = 0.98
            ),
            SlangEntry(
                term = "clap back",
                normalizedTerm = "clap back",
                category = "phrase",
                fullForm = "Sharp Retort",
                genZMeaning = "A fast, witty, devastating comeback to criticism",
                examples = "Her clap back in the comments ended the debate",
                confidence = 0.98
            ),

            // ==========================================
            // 3. GEN-Z EMOJIS & SYMBOLS
            // ==========================================
            SlangEntry(
                term = "💀",
                normalizedTerm = "💀",
                category = "emoji",
                fullForm = "Skull Emoji",
                literalMeaning = "Human skull bone",
                genZMeaning = "Died of laughter, extreme embarrassment, or complete disbelief at something hilarious",
                examples = "Bro really tripped in front of everyone 💀",
                confidence = 0.99
            ),
            SlangEntry(
                term = "😭",
                normalizedTerm = "😭",
                category = "emoji",
                fullForm = "Loudly Crying Face",
                literalMeaning = "Sobbing tears loudly",
                genZMeaning = "Extreme laughter or overwhelming emotional overload (often equivalent to 💀)",
                examples = "Stop sending these videos 😭😭",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🤡",
                normalizedTerm = "🤡",
                category = "emoji",
                fullForm = "Clown Face",
                literalMeaning = "Circus performer in makeup",
                genZMeaning = "Acting foolish, being played for a fool, or putting yourself in an embarrassing position",
                examples = "Believed his excuses again 🤡",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🫠",
                normalizedTerm = "🫠",
                category = "emoji",
                fullForm = "Melting Face",
                literalMeaning = "Face liquefying into puddle",
                genZMeaning = "Coping through embarrassment, shame, existential sarcasm, or smiling through disaster",
                examples = "Sent the screenshot to the person it was about 🫠",
                confidence = 0.97
            ),
            SlangEntry(
                term = "🗿",
                normalizedTerm = "🗿",
                category = "emoji",
                fullForm = "Moai / Easter Island Stone Face",
                literalMeaning = "Stone statue monolith",
                genZMeaning = "Deadpan, unbothered, stoic, based, or absolute dead silence in response to absurdity",
                examples = "He looked me in the eye and said nothing 🗿",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🧢",
                normalizedTerm = "🧢",
                category = "emoji",
                fullForm = "Billed Cap",
                literalMeaning = "Baseball cap",
                genZMeaning = "Calling cap / calling out a lie, fabrication, or false statement",
                examples = "Stop capping 🧢",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🔥",
                normalizedTerm = "🔥",
                category = "emoji",
                fullForm = "Fire",
                literalMeaning = "Flames / combustion",
                genZMeaning = "Extremely good, impressive, exciting, or stylish",
                examples = "That new track is straight 🔥",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🐐",
                normalizedTerm = "🐐",
                category = "emoji",
                fullForm = "Goat",
                literalMeaning = "Animal",
                genZMeaning = "Greatest Of All Time (GOAT)",
                examples = "He really is the 🐐",
                confidence = 0.99
            ),
            SlangEntry(
                term = "💅",
                normalizedTerm = "💅",
                category = "emoji",
                fullForm = "Nail Polish",
                literalMeaning = "Polishing fingernails",
                genZMeaning = "Confidence, nonchalance, petty triumph, or 'slay'",
                examples = "Did it on the first try 💅",
                confidence = 0.98
            ),
            SlangEntry(
                term = "✨",
                normalizedTerm = "✨",
                category = "emoji",
                fullForm = "Sparkles",
                literalMeaning = "Shining bursts of light",
                genZMeaning = "Sarcastic emphasis, ironic quotation marks, or aesthetic sparkle",
                examples = "I am ~✨thriving✨~ (I am suffering)",
                confidence = 0.97
            ),
            SlangEntry(
                term = "👀",
                normalizedTerm = "👀",
                category = "emoji",
                fullForm = "Eyes",
                literalMeaning = "Pair of human eyes",
                genZMeaning = "Paying close attention, observing drama, or intrigued interest",
                examples = "Did you see what they posted? 👀",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🚩",
                normalizedTerm = "🚩",
                category = "emoji",
                fullForm = "Triangular Red Flag",
                literalMeaning = "Red pennant",
                genZMeaning = "Glaring warning of toxic character, manipulation, or danger",
                examples = "Checking your phone without asking is a 🚩",
                confidence = 0.99
            ),
            SlangEntry(
                term = "🫡",
                normalizedTerm = "🫡",
                category = "emoji",
                fullForm = "Saluting Face",
                literalMeaning = "Military hand salute",
                genZMeaning = "Acknowledging orders, utmost respect, or bravely enduring an unpleasant task",
                examples = "Taking the shift for you bro 🫡",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🤌",
                normalizedTerm = "🤌",
                category = "emoji",
                fullForm = "Pinched Fingers",
                literalMeaning = "Italian hand gesture",
                genZMeaning = "Perfection, chef's kiss, or expressing profound exasperation",
                examples = "The cinematography in that scene was 🤌",
                confidence = 0.97
            ),
            SlangEntry(
                term = "🤐",
                normalizedTerm = "🤐",
                category = "emoji",
                fullForm = "Zipper-Mouth Face",
                literalMeaning = "Zipped shut mouth",
                genZMeaning = "My lips are sealed / staying silent / not revealing secrets",
                examples = "I won't say a word 🤐",
                confidence = 0.98
            ),
            SlangEntry(
                term = "🤫",
                normalizedTerm = "🤫",
                category = "emoji",
                fullForm = "Shushing Face",
                literalMeaning = "Finger over lips",
                genZMeaning = "Mewing gesture, keeping focus, quiet determination, or secret keeping",
                examples = "🤫🧏",
                confidence = 0.97
            ),

            // ==========================================
            // Context-dependent everyday words (resolved by ContextResolver)
            // ==========================================
            SlangEntry(
                term = "fire",
                normalizedTerm = "fire",
                category = "slang",
                fullForm = "Excellent",
                literalMeaning = "Flames / burning",
                genZMeaning = "Excellent, amazing or impressive ('that song is fire')",
                examples = "NGL that new album is fire 🔥",
                confidence = 0.9
            ),
            SlangEntry(
                term = "sick",
                normalizedTerm = "sick",
                category = "slang",
                fullForm = "Really Cool",
                literalMeaning = "Ill / unwell",
                genZMeaning = "Extremely cool or impressive ('that trick was sick')",
                examples = "That kickflip was sick bro",
                confidence = 0.85
            ),
            SlangEntry(
                term = "🥶",
                normalizedTerm = "🥶",
                category = "emoji",
                fullForm = "Cold Face",
                literalMeaning = "Feeling very cold",
                genZMeaning = "Ice cold: impressive, ruthless or cool",
                examples = "That finish was cold 🥶",
                confidence = 0.9
            )
        )
    }
}
