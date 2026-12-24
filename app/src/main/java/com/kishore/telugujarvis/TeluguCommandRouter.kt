package com.kishore.telugujarvis

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri

class TeluguCommandRouter(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val blockedPackages = setOf(
        "com.phonepe.app",
        "com.google.android.apps.nbu.paisa.user",
        "net.one97.paytm",
        "in.org.npci.upiapp",
        "money.super.payments",
        "com.naviapp",
        "com.sbi.lotusintouch",
        "com.sbicap.sec",
        "com.idfcfirstbank.optimus"
    )

    private val appAliases = mapOf(
        // --- Core & System ---
        "settings" to "com.android.settings",
        "సెట్టింగ్స్" to "com.android.settings",
        "camera" to "com.android.camera",
        "కెమెరా" to "com.android.camera",
        "gallery" to "com.miui.gallery",
        "గ్యాలరీ" to "com.miui.gallery",
        "file manager" to "com.mi.android.globalFileexplorer",
        "ఫైల్ మేనేజర్" to "com.mi.android.globalFileexplorer",
        "files" to "com.mi.android.globalFileexplorer",
        "notes" to "com.miui.notes",
        "నోట్స్" to "com.miui.notes",
        "calendar" to "com.google.android.calendar",
        "క్యాలెండర్" to "com.google.android.calendar",
        "weather" to "com.miui.weather2",
        "వెదర్" to "com.miui.weather2",
        "వాతావరణం" to "com.miui.weather2",
        "music" to "com.miui.player",
        "మ్యూజిక్" to "com.miui.player",
        "themes" to "com.android.thememanager",
        "థీమ్స్" to "com.android.thememanager",
        "security" to "com.miui.securitycenter",
        "సెక్యూరిటీ" to "com.miui.securitycenter",
        "shareme" to "com.xiaomi.midrop",
        "షేర్ మీ" to "com.xiaomi.midrop",
        "mi home" to "com.xiaomi.smarthome",
        "game centre" to "com.xiaomi.glgm",
        "game turbo" to "com.miui.securitycenter",
        "play store" to "com.android.vending",
        "ప్లే స్టోర్" to "com.android.vending",
        "opera" to "com.opera.browser",
        "ఒపేరా" to "com.opera.browser",
        "chrome" to "com.android.chrome",
        "క్రోమ్" to "com.android.chrome",
        "phone" to "com.google.android.dialer",
        "ఫోన్" to "com.google.android.dialer",
        "dialer" to "com.google.android.dialer",
        "messages" to "com.google.android.apps.messaging",
        "మెసేజెస్" to "com.google.android.apps.messaging",
        "sms" to "com.google.android.apps.messaging",

        // --- Google Suite ---
        "google" to "com.google.android.googlequicksearchbox",
        "గూగుల్" to "com.google.android.googlequicksearchbox",
        "gmail" to "com.google.android.gm",
        "జీమెయిల్" to "com.google.android.gm",
        "maps" to "com.google.android.apps.maps",
        "మ్యాప్స్" to "com.google.android.apps.maps",
        "google tv" to "com.google.android.videos",
        "drive" to "com.google.android.apps.docs",
        "డ్రైవ్" to "com.google.android.apps.docs",
        "meet" to "com.google.android.apps.tachyon",
        "మీట్" to "com.google.android.apps.tachyon",
        "photos" to "com.google.android.apps.photos",
        "ఫోటోస్" to "com.google.android.apps.photos",
        "google one" to "com.google.android.apps.subscriptions.red",
        "safety" to "com.google.android.apps.safetyhub",
        "google earth" to "com.google.earth",
        "earth" to "com.google.earth",
        "slides" to "com.google.android.apps.docs.editors.slides",
        "sheets" to "com.google.android.apps.docs.editors.sheets",
        "షీట్స్" to "com.google.android.apps.docs.editors.sheets",
        "authenticator" to "com.google.android.apps.authenticator2",
        "gemini" to "com.google.android.apps.bard",
        "జెమిని" to "com.google.android.apps.bard",

        // --- Social, Chat & AI ---
        "whatsapp" to "com.whatsapp",
        "వాట్సాప్" to "com.whatsapp",
        "వాట్సప్" to "com.whatsapp",
        "వాట్సాప్స్" to "com.whatsapp",
        "instagram" to "com.instagram.android",
        "ఇన్స్టాగ్రామ్" to "com.instagram.android",
        "insta" to "com.instagram.android",
        "threads" to "com.instagram.barcelona",
        "థ్రెడ్స్" to "com.instagram.barcelona",
        "x" to "com.twitter.android",
        "twitter" to "com.twitter.android",
        "ట్విట్టర్" to "com.twitter.android",
        "discord" to "com.discord",
        "డిస్కార్డ్" to "com.discord",
        "linkedin" to "com.linkedin.android",
        "లింక్డ్‌ఇన్" to "com.linkedin.android",
        "chatgpt" to "com.openai.chatgpt",
        "చాట్ జిపిటి" to "com.openai.chatgpt",
        "perplexity" to "ai.perplexity.app.android",
        "github" to "com.github.android",
        "గిట్‌హబ్" to "com.github.android",

        // --- Video, Streaming & Music ---
        "youtube" to "com.google.android.youtube",
        "యూట్యూబ్" to "com.google.android.youtube",
        "యూట్యుబ్" to "com.google.android.youtube",
        "yt music" to "com.google.android.apps.youtube.music",
        "యూట్యూబ్ మ్యూజిక్" to "com.google.android.apps.youtube.music",
        "yt studio" to "com.google.android.apps.youtube.creator",
        "netflix" to "com.netflix.mediaclient",
        "నెట్‌ఫ్లిక్స్" to "com.netflix.mediaclient",
        "prime video" to "com.amazon.avod.thirdpartyclient",
        "prime" to "com.amazon.avod.thirdpartyclient",
        "ప్రైమ్" to "com.amazon.avod.thirdpartyclient",
        "jiohotstar" to "in.startv.hotstar",
        "hotstar" to "in.startv.hotstar",
        "హాట్‌స్టార్" to "in.startv.hotstar",
        "jiocinema" to "com.jio.media.ondemand",
        "జియో సినిమా" to "com.jio.media.ondemand",
        "sun direct" to "com.sundirect.ott",
        "xstream" to "tv.accedo.airtel.wynk",
        "airtel xstream" to "tv.accedo.airtel.wynk",
        "apple tv" to "com.apple.atve.androidtv.appletv",
        "kick" to "com.kick.mobile",
        "pocket fm" to "com.radio.pocketfm",
        "way2news" to "sun.way2sms.hyd.com",
        "వే టూ న్యూస్" to "sun.way2sms.hyd.com",

        // --- Travel, Delivery & Shopping ---
        "amazon" to "in.amazon.mShop.android.shopping",
        "అమెజాన్" to "in.amazon.mShop.android.shopping",
        "flipkart" to "com.flipkart.android",
        "ఫ్లిప్‌కార్ట్" to "com.flipkart.android",
        "bigbasket" to "com.bigbasket.mobileapp",
        "బిగ్ బాస్కెట్" to "com.bigbasket.mobileapp",
        "zepto" to "com.zeptoconsumerapp",
        "జెప్టో" to "com.zeptoconsumerapp",
        "uber" to "com.ubercab",
        "ఉబర్" to "com.ubercab",
        "ola" to "com.olacabs.customer",
        "ఓలా" to "com.olacabs.customer",
        "rapido" to "com.rapido.passenger",
        "రాపిడో" to "com.rapido.passenger",
        "rapido captain" to "com.rapido.rider",
        "zomato delivery" to "com.zomato.delivery",
        "జోమాటో డెలివరీ" to "com.zomato.delivery",
        "where is my train" to "com.whereismytrain.android",
        "ixigo" to "com.ixigo.train.ixitrain",
        "irctc" to "cris.org.in.prs.ima",
        "railone" to "org.cris.aikyam",
        "tgsrtc" to "com.tgsrtc.gamyam",
        "gamyam" to "com.tgsrtc.gamyam",
        "district" to "com.application.zomato.district",

        // --- Games, Sports & Utilities ---
        "bgmi" to "com.pubg.imobile",
        "బిజిఎంఐ" to "com.pubg.imobile",
        "బి జి ఎం ఐ" to "com.pubg.imobile",
        "బీజీఎంఐ" to "com.pubg.imobile",
        "crex" to "com.crex.cricket",
        "క్రెక్స్" to "com.crex.cricket",
        "airtel" to "com.myairtelapp",
        "ఎయిర్‌టెల్" to "com.myairtelapp",
        "myjio" to "com.jio.myjio",
        "మై జియో" to "com.jio.myjio",
        "wps office" to "cn.wps.moffice_eng",
        "wps" to "cn.wps.moffice_eng",
        "adobe express" to "com.adobe.spark.post",
        "aadhaar" to "in.gov.uidai.mAadhaarPlus",
        "ఆధార్" to "in.gov.uidai.mAadhaarPlus",
        "ttdevasthanams" to "in.gov.ttd.online",
        "ttd" to "in.gov.ttd.online",
        "టిటిడి" to "in.gov.ttd.online",
        "myssc" to "in.gov.ssc.my"
    )

    fun handle(rawText: String): String {
        val text = rawText
            .replace("\u200B", "")
            .replace("\u200C", "")
            .replace("\u200D", "")
            .replace("\uFEFF", "")
            .lowercase()
            .trim()

        // 1. Volume controls
        if (text.contains("వాల్యూమ్ పెంచు") || text.contains("సౌండ్ పెంచు") ||
            text.contains("volume up") || text.contains("sound penchu")
        ) {
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
            return "Increased volume"
        }

        if (text.contains("వాల్యూమ్ తగ్గించు") || text.contains("సౌండ్ తగ్గించు") ||
            text.contains("volume down") || text.contains("sound tagginchu")
        ) {
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
            return "Decreased volume"
        }

        if (text.contains("మ్యూట్") || text.contains("mute") || text.contains("సైలెంట్")) {
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
            return "Muted audio"
        }

        // 2. Navigation controls
        if (text.contains("హోమ్") || text.contains("home")) {
            JarvisAccessibilityService.instance?.goHome()
            return "Went Home"
        }

        if (text.contains("బ్యాక్") || text.contains("back") || text.contains("వెనక్కి")) {
            JarvisAccessibilityService.instance?.goBack()
            return "Went Back"
        }

        if (text.contains("నోటిఫికేషన్") || text.contains("notifications")) {
            JarvisAccessibilityService.instance?.openNotifications()
            return "Opened Notifications"
        }

        if (text.contains("లాక్") || text.contains("lock screen")) {
            JarvisAccessibilityService.instance?.lockScreen()
            return "Locked screen"
        }

        // 2.5 YouTube Search / Open by YouTuber name
        if ((text.contains("youtube") || text.contains("యూట్యూబ్") || text.contains("యూట్యుబ్")) &&
            (text.contains("search") || text.contains("సెర్చ్") || text.contains("play") ||
                text.contains("ప్లే") || text.contains("వీడియో") || text.contains("video") ||
                text.contains("లో") || text.contains("lo"))
        ) {
            val query = text
                .replace("youtube", "")
                .replace("యూట్యూబ్", "")
                .replace("యూట్యుబ్", "")
                .replace("search", "")
                .replace("సెర్చ్", "")
                .replace("play", "")
                .replace("ప్లే", "")
                .replace("video", "")
                .replace("వీడియో", "")
                .replace("open", "")
                .replace("ఓపెన్", "")
                .replace("చెయ్యండి", "")
                .replace("చెయ్యి", "")
                .replace("చెయ్", "")
                .replace("cheyi", "")
                .replace("chey", "")
                .replace("లో", "")
                .replace("lo", "")
                .trim()

            if (query.isNotEmpty()) {
                return openYouTubeSearch(query)
            }
        }

        // 2.6 WhatsApp Message (10-digit number or general text picker)
        if ((text.contains("whatsapp") || text.contains("వాట్సాప్") || text.contains("వాట్సప్")) &&
            (text.contains("message") || text.contains("msg") || text.contains("మెసేజ్") ||
                text.contains("పంపు") || text.contains("send"))
        ) {
            val cleanMsg = text
                .replace("whatsapp", "")
                .replace("వాట్సాప్", "")
                .replace("వాట్సప్", "")
                .replace("message", "")
                .replace("msg", "")
                .replace("మెసేజ్", "")
                .replace("పంపు", "")
                .replace("send", "")
                .replace("చెయ్యండి", "")
                .replace("చెయ్యి", "")
                .replace("చెయ్", "")
                .replace("cheyi", "")
                .replace("chey", "")
                .replace("అని", "")
                .replace("ani", "")
                .replace("లో", "")
                .replace("lo", "")
                .trim()

            val numberMatch = Regex("\\b\\d{10}\\b").find(cleanMsg.replace(" ", ""))
            if (numberMatch != null) {
                val phone = "91${numberMatch.value}"
                val messageBody = cleanMsg.replace(numberMatch.value, "").trim().ifEmpty { "Hi" }
                return sendWhatsAppMessage(phone, messageBody)
            } else if (cleanMsg.isNotEmpty()) {
                return openWhatsAppWithText(cleanMsg)
            }
        }

        // 3. Open App (checks aliases first, then dynamically searches installed apps)
        if (text.contains("ఓపెన్") || text.contains("తెరు") || text.contains("open")) {
            for ((alias, pkg) in appAliases) {
                if (text.contains(alias)) {
                    return if (launchPackage(pkg)) {
                        "Opening $alias"
                    } else {
                        "Matched $alias ($pkg), but Android could not launch it"
                    }
                }
            }

            val cleanQuery = text
                .replace("ఓపెన్", "")
                .replace("తెరు", "")
                .replace("చెయ్యండి", "")
                .replace("చెయ్యి", "")
                .replace("చెయ్", "")
                .replace("cheyi", "")
                .replace("chey", "")
                .replace("open", "")
                .trim()

            if (cleanQuery.isNotEmpty()) {
                val matchedPkg = findInstalledAppByName(cleanQuery)
                if (matchedPkg != null && launchPackage(matchedPkg)) {
                    return "Opening $cleanQuery"
                }
            }
        }

        return "Heard: $rawText (no matching command yet)"
    }

    private fun openYouTubeSearch(query: String): String {
        return try {
            val intent = Intent(Intent.ACTION_SEARCH).apply {
                setPackage("com.google.android.youtube")
                putExtra(SearchManager.QUERY, query)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Searching YouTube for: $query"
        } catch (e: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            "Opening YouTube search: $query"
        }
    }

    private fun sendWhatsAppMessage(phoneWithCountryCode: String, message: String): String {
        return try {
            val url = "https://api.whatsapp.com/send?phone=$phoneWithCountryCode&text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                setPackage("com.whatsapp")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Opening WhatsApp chat with message: $message"
        } catch (e: Exception) {
            "Could not open WhatsApp"
        }
    }

    private fun openWhatsAppWithText(message: String): String {
        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Choose a contact in WhatsApp to send: $message"
        } catch (e: Exception) {
            "Could not open WhatsApp"
        }
    }

    private fun launchPackage(pkg: String): Boolean {
        if (blockedPackages.contains(pkg)) return false
        val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return true
    }

    private fun findInstalledAppByName(query: String): String? {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(mainIntent, 0)
        for (resolveInfo in apps) {
            val pkg = resolveInfo.activityInfo.packageName
            if (blockedPackages.contains(pkg)) continue
            val label = resolveInfo.loadLabel(pm).toString().lowercase()
            if (label.contains(query) || query.contains(label)) {
                return pkg
            }
        }
        return null
    }
}
