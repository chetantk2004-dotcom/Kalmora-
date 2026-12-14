package com.example.data.samples

data class SampleShayari(
    val id: String,
    val title: String,
    val content: String,
    val language: String,
    val category: String,
    val label: String = "Featured Sample"
)

object KalamoraConstants {
    val BUILT_IN_CATEGORIES = listOf(
        "Love",
        "Friendship",
        "Sad",
        "Motivational",
        "Life",
        "Attitude",
        "Nature",
        "Inspirational"
    )

    val CATEGORY_HINDI_SUBTITLES = mapOf(
        "Love" to "इश्क़",
        "Friendship" to "दोस्ती",
        "Sad" to "दर्द",
        "Motivational" to "हौसला",
        "Life" to "ज़िंदगी",
        "Attitude" to "अंदाज़",
        "Nature" to "प्रकृति",
        "Inspirational" to "प्रेरणा"
    )

    val SUGGESTED_LANGUAGES = listOf(
        "Hindi",
        "English",
        "Hinglish",
        "Urdu",
        "Marathi",
        "Punjabi",
        "Gujarati",
        "Bengali"
    )

    val DIARY_MOODS = listOf(
        "Reflective",
        "Peaceful",
        "Grateful",
        "Inspired",
        "Joyful",
        "Melancholy"
    )

    val BOOK_GENRES = listOf(
        "Poetry Anthology",
        "Fiction",
        "Short Stories",
        "Memoir",
        "Romance",
        "Drama",
        "Philosophy",
        "Personal Essays"
    )

    fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
    }
}

object BundledShayariCatalog {
    val samples: List<SampleShayari> = listOf(
        SampleShayari(
            id = "sample_love_hi_1",
            title = "ख़ामोश इश्क़",
            content = "तुम्हारी ख़ामोशी में भी एक नर्म सी आवाज़ रहती है,\nजैसे रात की दहलीज़ पर चाँदनी की साज़ रहती है।\nलबों से कहा भी नहीं और दिल ने सब सुन लिया,\nसच्चे इश्क़ की बस यही सबसे ख़ूबसूरत बात रहती है।",
            language = "Hindi",
            category = "Love"
        ),
        SampleShayari(
            id = "sample_love_en_1",
            title = "Lantern in the Rain",
            content = "You are not a storm that rushes past the shore,\nYou are the quiet lantern waiting by my door.\nIn a noisy world of hurried, passing days,\nYour gentle name is where my restless heart stays.",
            language = "English",
            category = "Love"
        ),
        SampleShayari(
            id = "sample_love_hg_1",
            title = "Chai Aur Tum",
            content = "Shaam ki pehli baarish aur haathon mein garam chai,\nHar bheed mein bas ek teri hi yaad muskuraai.\nLafzon ki zaroorat kahan jab aankhein sab keh dein,\nTere saath chalti zindagi lage sabse haseen rubaai.",
            language = "Hinglish",
            category = "Love"
        ),
        SampleShayari(
            id = "sample_friendship_hi_1",
            title = "सच्चा यार",
            content = "वक़्त की आंधियों में जब हर साया बिखर जाता है,\nएक सच्चा दोस्त बिना बुलाए सामने खड़ा नज़र आता है।\nन शर्तें, न हिसाब, न दिखावे का कोई शोर,\nदोस्ती वो दिया है जो अंधेरों में भी राह दिखाता है।",
            language = "Hindi",
            category = "Friendship"
        ),
        SampleShayari(
            id = "sample_friendship_hg_1",
            title = "Purani Yaadein",
            content = "Kitne bhi shehar badal jaayein, kitni bhi badle rafaqat,\nPurane doston ki hansi aaj bhi deti hai dil ko raahat.\nBaatein adhoori reh jaayein toh bhi koi gila nahi,\nEk call par wahi purana waqt laut aata hai bina ijaazat.",
            language = "Hinglish",
            category = "Friendship"
        ),
        SampleShayari(
            id = "sample_sad_hi_1",
            title = "अधूरी शाम",
            content = "कुछ पन्ने किताब के आज भी मोड़ कर रखे हैं हमने,\nजहाँ तुम्हारी हँसी के निशान ठहर गए थे।\nअब शामें तो रोज़ ढलती हैं उसी खिड़की के पास,\nबस वो लोग नहीं रहे जो हमारे अपने थे।",
            language = "Hindi",
            category = "Sad"
        ),
        SampleShayari(
            id = "sample_sad_en_1",
            title = "Unfinished Letters",
            content = "Some goodbyes never make a sound at all,\nThey simply leave a silence in the hall.\nI folded all the words I meant to say,\nAnd watched the autumn carry them away.",
            language = "English",
            category = "Sad"
        ),
        SampleShayari(
            id = "sample_motivational_hi_1",
            title = "नई सुबह की उड़ान",
            content = "गिरकर संभलने का हुनर जिसे आ गया,\nसमझो वो तूफ़ानों से भी रास्ता बना गया।\nमंज़िलें इंतज़ार नहीं करतीं थके हुए क़दमों का,\nजो हौसलों की कलम से लिखे, वही इतिहास रचा गया।",
            language = "Hindi",
            category = "Motivational"
        ),
        SampleShayari(
            id = "sample_motivational_en_1",
            title = "Forge Your Dawn",
            content = "Do not fear the ink that trembles on the page,\nEvery quiet spark outlives a passing cage.\nStep by steady step, the mountain bows its crest,\nTo those who rise again when shadows do their best.",
            language = "English",
            category = "Motivational"
        ),
        SampleShayari(
            id = "sample_life_hi_1",
            title = "ज़िंदगी की किताब",
            content = "ज़िंदगी कोई दौड़ नहीं जिसे सबसे पहले जीतना है,\nयह तो एक सफ़र है जिसे हर मोड़ पर जीना है।\nकुछ पन्ने धूप से भरे, कुछ स्याही से भीगे हुए,\nहर तजुर्बे से ही इस कहानी को ख़ूबसूरत सीना है।",
            language = "Hindi",
            category = "Life"
        ),
        SampleShayari(
            id = "sample_life_hg_1",
            title = "Safar Ka Sukoon",
            content = "Har mod par jawaab mile yeh zaroori toh nahi,\nKabhi kabhi sawaalon mein bhi chhupi hoti hai roshni.\nThoda ruk kar saans lena bhi kala hai jeene ki,\nZindagi bhaagne ka nahi, mehsoos karne ka naam hai.",
            language = "Hinglish",
            category = "Life"
        ),
        SampleShayari(
            id = "sample_attitude_hi_1",
            title = "अपनी पहचान",
            content = "हम शोर मचाकर अपना वजूद नहीं जताते,\nहमारी ख़ामोशी ही हमारे किरदार का पता दे जाती है।\nजिन्हें परखना है वो कसौटी पर आज़मा लें,\nअसली सोना आग में तपकर और निखर कर आता है।",
            language = "Hindi",
            category = "Attitude"
        ),
        SampleShayari(
            id = "sample_attitude_hg_1",
            title = "Apna Andaaz",
            content = "Bheed ke hisaab se apne usool nahi badalte hum,\nJo sahi lage wahi raasta khud chunte hain hum.\nAaina sach bolta hai isliye pasand hai humein,\nKisi ki tareef ke mohtaaj kabhi nahi rehte hum.",
            language = "Hinglish",
            category = "Attitude"
        ),
        SampleShayari(
            id = "sample_nature_hi_1",
            title = "भोर की ओस",
            content = "पत्तों पर ठहरी ओस में जब पहला सूरज उतरता है,\nलगता है जैसे आसमान धरती का माथा चूमता है।\nहवा की सरगोशी में छिपी है अनकही सी कविता,\nप्रकृति हर सुबह एक नया अध्याय लिखती है।",
            language = "Hindi",
            category = "Nature"
        ),
        SampleShayari(
            id = "sample_nature_en_1",
            title = "Silver Monsoon",
            content = "First drops awaken the sleeping earth with spice,\nEmerald leaves shimmer in the silver mist.\nThe sky writes verses across the monsoon clouds,\nIn an ancient rhythm the rivers still remember.",
            language = "English",
            category = "Nature"
        ),
        SampleShayari(
            id = "sample_inspirational_hi_1",
            title = "कलम की ताक़त",
            content = "जहाँ आवाज़ें थम जाती हैं, वहाँ कलम बोलती है,\nसदियों के सन्नाटे में भी नई रोशनी घोलती है।\nअपने ख़्वाबों को सफ़ेद काग़ज़ पर उतरने दो,\nएक सच्चा लफ़्ज़ पूरी दुनिया का रुख़ मोड़ता है।",
            language = "Hindi",
            category = "Inspirational"
        ),
        SampleShayari(
            id = "sample_inspirational_en_1",
            title = "The Quiet Architect",
            content = "Every cathedral began as a solitary line,\nEvery timeless story started with a single ink-stained sign.\nTrust the fragile sentence whispering in your mind—\nWorlds are born from pages brave enough to shine.",
            language = "English",
            category = "Inspirational"
        ),
        SampleShayari(
            id = "sample_inspirational_hg_1",
            title = "Kalam Ki Duniya",
            content = "Jo dil mein dafan hai use kagaz par utaar de,\nApni har soch ko lafzon ka naya aakaar de.\nChhoti si chingari bhi raat ko subah bana deti hai,\nBas apni kalam par bharosa rakh aur likhna jaari rakh.",
            language = "Hinglish",
            category = "Inspirational"
        )
    )
}
