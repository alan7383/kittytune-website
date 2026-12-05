package com.alananasss.kittytunewebsite.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

data class FeatureText(val title: String, val desc: String)

data class CategoryText(val id: String, val label: String, val title: String, val subtitle: String, val items: List<FeatureText>)

data class CompareRow(val label: String, val web: String, val kitty: String)

/**
 * Copy for the redesigned home and features pages. The constructor defaults are the English copy;
 * other locales override what they translate and fall back to English for the rest.
 */
data class SiteStrings(
    // chrome
    val getApp: String = "Get KittyTune",
    val themeLabel: String = "Appearance",
    val darkLabel: String = "Dark",
    val lightLabel: String = "Light",

    // hero
    val heroEyebrow: String = "v3 · Android · Windows · macOS · Linux · Wear OS",
    val heroLine1: String = "Your music.",
    val heroLine2: String = "Unbound.",
    val heroSubtitle: String = "A free, open-source player built around SoundCloud, with lossless upgrades, word-by-word lyrics, 34 audio effects and zero ads. On your phone, your desktop and your wrist.",
    val ctaDownload: String = "Download for free",
    val ctaSource: String = "View on GitHub",
    val heroTrust: List<String> = listOf("No ads", "No telemetry", "MIT licensed", "100% Kotlin"),
    val heroDrawnNote: String = "Everything you see here is drawn live in Kotlin, tap it.",

    val marquee: List<String> = listOf(
        "SoundCloud sync", "Lossless upgrades", "Word-by-word lyrics", "34 DSP effects", "AutoEQ",
        "AI stem isolation", "DJ Automix", "Listen Together", "Shazam", "Material You", "Kitty Pet",
        "Discord Rich Presence", "Wear OS", "Offline downloads", "MPRIS & SMTC", "Music Passport",
    ),

    // numbers
    val stats: List<Pair<String, String>> = listOf(
        "34" to "audio effects", "14" to "lyrics providers", "8,850+" to "AutoEQ headphone profiles",
        "47" to "achievements", "7" to "platforms to import from", "0" to "ads, ever",
    ),

    // platforms
    val platformsEyebrow: String = "Everywhere",
    val platformsTitle: String = "One player.\nEvery screen.",
    val platformsSubtitle: String = "Same account, same library, same soul, tuned for each device instead of stretched across them.",
    val androidTitle: String = "Android",
    val androidDesc: String = "The original. Material You, widgets, Android Auto, a pet cat on your home screen. Android 8.0 and up.",
    val desktopTitle: String = "Desktop",
    val desktopDesc: String = "Native JVM app for Windows, macOS and Linux. No Electron. Stems, Automix, lossless and a cat that lives on your desktop.",
    val wearTitle: String = "Wear OS",
    val wearDesc: String = "Control playback from your wrist with rotary-crown volume and a full Material 3 watch UI.",

    // bento
    val bentoEyebrow: String = "Inside",
    val bentoTitle: String = "Everything a music app\nshould have. Then more.",
    val bentoSubtitle: String = "Every card below is live: press play, pick a color, identify a song, switch the cat's mood. It's KittyTune itself, running in your browser.",
    val lyricsTitle: String = "Lyrics that sing along",
    val lyricsDesc: String = "Syllable-level karaoke from 14 providers, with live translation, romanization and duet split.",
    val fxTitle: String = "34 effects, zero latency",
    val fxDesc: String = "Speed, pitch and every effect in one sheet, the real Audio Settings panel. Try it.",
    val shazamTitle: String = "What's that song?",
    val shazamDesc: String = "Built-in ShazamKit recognition. Tap the shape.",
    val togetherTitle: String = "Listen Together",
    val togetherDesc: String = "Rooms with invite codes, shared queues, reactions and end-to-end encryption.",
    val colorTitle: String = "It wears your colors",
    val colorDesc: String = "Material You dynamic color. Pick a seed and the whole site re-themes, just like the app.",
    val stemsTitle: String = "AI stem isolation",
    val stemsDesc: String = "Split vocals, drums, bass and the rest on your own machine. HTDemucs v4, GPU-accelerated.",
    val automixTitle: String = "DJ Automix",
    val automixDesc: String = "Beat-matched transitions with harmonic mixing on the Camelot wheel.",
    val losslessTitle: String = "Lossless, automatically",
    val losslessDesc: String = "ISRC matching upgrades streams to studio masters from Qobuz, TIDAL or Deezer.",
    val passportTitle: String = "Music Passport",
    val passportDesc: String = "Your listening, stamped. Recaps, streaks and stats that stay on your device.",
    val petTitle: String = "Meet the Kitty Pet",
    val petDesc: String = "A tamagotchi that dances to your beats, on your home screen or your desktop.",
    val eqTitle: String = "AutoEQ",
    val eqDesc: String = "16-band EQ plus 8,850 measured headphone profiles. Pick one, hear the difference.",
    val syncTitle: String = "Real SoundCloud sync",
    val syncDesc: String = "OAuth PKCE, two-way. Likes, playlists, reposts, history and DMs stay in sync everywhere.",
    val canvasTitle: String = "Living artwork",
    val canvasDesc: String = "Looping Canvas videos and animated covers fill the full-screen player.",

    // new home cards & features hints
    val demoPaletteLabel: String = "Palette generated from it",
    val translateTitle: String = "Lyrics in your language",
    val translateDesc: String = "Translation and romanization under every line. Switch views and follow along.",
    val connectTitle: String = "Phone ⇄ desktop",
    val connectDesc: String = "Start on your phone, carry on at your desk. Tap a device to move playback there.",
    val waveTitle: String = "My Wave",
    val waveDesc: String = "An endless radio built from your taste. Pick a vibe and the queue follows.",
    val offlineTitle: String = "Take it offline",
    val offlineDesc: String = "Download tracks or whole playlists, in the format you choose, with artwork embedded.",
    val demoOriginal: String = "Original",
    val demoRomanized: String = "Romanized",
    val demoTranslated: String = "Translated",
    val demoTranslatedLines: List<String> = listOf("We dance until dawn", "I can hear your voice", "The stars are still burning"),
    val demoPlayingOn: String = "Playing on",
    val demoVibes: List<String> = listOf("Feel good", "Calm", "Focus", "Energy"),
    val demoDownloaded: String = "Downloaded",
    val demoDownloadAll: String = "All",
    val tryPlayer: String = "Tap play, skip or like",
    val tryTranslate: String = "Switch between the three views",
    val tryFx: String = "Drag the speed, toggle effects",
    val tryStems: String = "Tap a stem to mute it",
    val tryWave: String = "Pick a vibe, tap the shape",
    val tryOffline: String = "Pick a format, tap a track",
    val tryTogether: String = "Tap a listener to react",
    val tryConnect: String = "Tap a device to move playback",
    val tryPet: String = "Tap the cat or pick a mood",

    // Linux first & censorship
    val linuxCardTitle: String = "Linux first, not Linux too",
    val linuxCta: String = "Linux downloads",
    val bypassCardTitle: String = "SoundCloud blocked? Not here.",
    val bypassModes: List<String> = listOf("Off", "Zapret", "Proxy"),
    val bypassBlocked: String = "Blocked by your network",
    val bypassConnecting: String = "Bypassing DPI…",
    val bypassStreaming: String = "Streaming normally",

    val linuxEyebrow: String = "Linux first",
    val linuxCardDesc: String = "KittyTune Desktop is developed on Linux, for Linux. Every feature is built and tried here before it ships anywhere else.",
    val linuxPerks: List<FeatureText> = listOf(FeatureText("Native media controls", "MPRIS v2 for KDE, GNOME, Hyprland and every widget that speaks it."), FeatureText("Protected streams", "Widevine-protected tracks decrypted natively, right on Linux."), FeatureText("A package for your distro", "AppImage, .deb, .rpm, AUR and a Nix flake. Nothing to compile."), FeatureText("Tested here first", "New features land on Linux first, so they are never an afterthought port.")),
    val linuxOthersTitle: String = "Not Linux only",
    val linuxOthersDesc: String = "Windows, macOS and Android aren't left out: same app, same features, same updates.",
    val blockEyebrow: String = "No borders",
    val bypassCardDesc: String = "In Russia and everywhere SoundCloud is blocked or throttled, the built-in Zapret DPI bypass and HTTP/SOCKS5 proxy get you streaming again. No separate VPN app needed.",
    val blockCountries: List<String> = listOf("Russia", "China", "Iran", "Turkmenistan"),
    val blockNetworks: String = "School and work networks",
    val blockStatusBlocked: String = "Blocked",
    val blockStatusFiltered: String = "Filtered",
    val blockStatusUnlocked: String = "Unlocked",
    val blockHint: String = "Turn the bypass on and watch the globe light up.",

    // screenshots
    val screensEyebrow: String = "Real screens",
    val screensTitle: String = "And here's the real thing.",
    val screensSubtitle: String = "Captured on a Pixel and on desktop, exactly what you get after installing.",
    val tabAndroid: String = "Android",
    val tabDesktop: String = "Desktop",
    val desktopShots: List<String> = listOf("Home", "Full-screen player", "Lyrics", "Playlists"),

    // compare
    val compareEyebrow: String = "Why switch",
    val compareTitle: String = "KittyTune vs. SoundCloud in a browser",
    val compareWeb: String = "SoundCloud web",
    val compareKitty: String = "KittyTune",
    val advantagesEyebrow: String = "Why KittyTune",
    val advantagesTitle: String = "Everything SoundCloud on the web\ncan't do.",
    val advantagesSubtitle: String = "A native app, your real account and sound far beyond 128 kbps. Here's what changes the moment you switch.",
    val advantages: List<FeatureText> = listOf(
        FeatureText("Native, not a browser tab", "A real JVM app built with Compose. No Electron, no bundled Chromium eating your RAM."),
        FeatureText("Your real account", "Official OAuth PKCE. Every like, repost, playlist edit and DM syncs both ways."),
        FeatureText("Studio sound", "Lossless masters via ISRC, and protected streams decrypted natively with Widevine on Linux and Windows."),
        FeatureText("Zero ads. Zero tracking.", "No ads, no telemetry. Stats, settings and history stay on your device."),
        FeatureText("Instant everything", "Shuffle a ten-thousand-track library instantly, no lazy loading, no waiting."),
        FeatureText("Every device, one session", "Pair Android and desktop to control one from the other, or listen together in sync."),
        FeatureText("Tools nobody else gives you", "34 effects, 16-band EQ, AutoEQ, AI stems and DJ Automix."),
        FeatureText("Works where you are", "Built-in HTTP/SOCKS5 proxy and Zapret DPI tools when networks get in the way."),
    ),
    val compareRows: List<CompareRow> = listOf(
        CompareRow("App runtime", "Browser tab", "Native app, no Electron"),
        CompareRow("Account sync", "Basic web session", "OAuth PKCE, two-way"),
        CompareRow("Library shuffle", "Lazy loading", "Instant, whole library"),
        CompareRow("Audio quality", "128–256 kbps", "Lossless (Qobuz · TIDAL · Deezer)"),
        CompareRow("Protected streams", "Web player only", "Native Widevine CDM"),
        CompareRow("Audio effects", "—", "Speed, pitch, 34 DSP"),
        CompareRow("Ads", "Audio & banners", "None"),
        CompareRow("Synced lyrics", "—", "Syllable-level, duets"),
        CompareRow("Video canvas", "—", "Canvas & animated covers"),
        CompareRow("Headphone tuning", "—", "AutoEQ · 8,850+ profiles"),
        CompareRow("DJ Automix", "—", "Beat-matched & harmonic"),
        CompareRow("AI tools", "—", "Stem isolation"),
        CompareRow("Offline downloads", "—", "Tracks & playlists"),
        CompareRow("Desktop pet", "—", "Ivy the cat"),
        CompareRow("Listen together", "—", "Synced rooms"),
        CompareRow("Song recognition", "—", "Built-in ShazamKit"),
        CompareRow("OS media controls", "Browser keys", "MPRIS · SMTC"),
        CompareRow("Discord status", "Extension needed", "Native Rich Presence"),
        CompareRow("Network bypass", "—", "Proxy + Zapret"),
    ),

    // integrations
    val integrationsEyebrow: String = "Plays nice",
    val integrationsTitle: String = "Fits right into your system.",
    val integrations: List<FeatureText> = listOf(
        FeatureText("Discord Rich Presence", "Show what you're playing, with a Join button for Together rooms."),
        FeatureText("MPRIS & SMTC", "Native media controls on Linux and Windows, including KDE, GNOME and Hyprland widgets."),
        FeatureText("Android Auto", "Browse and play from your car's screen."),
        FeatureText("Widgets", "Configurable home, mini-player and search widgets."),
        FeatureText("Keyboard first", "Space, arrows, G-then-L… the desktop app is fully drivable from the keyboard."),
        FeatureText("Proxy & DPI bypass", "Built-in HTTP/SOCKS5 proxy with Zapret tools when networks get in the way."),
    ),
    val osShotsTitle: String = "Native media panels",

    // final CTA
    val ctaTitle: String = "Ready to press play?",
    val ctaSubtitle: String = "Free forever, open source, made by one person and a lot of cats. If you like it, a coffee keeps it going.",
    val ctaKofi: String = "Support on Ko-fi",

    // footer
    val footerTagline: String = "The open-source music player for people who care about their music.",
    val footerProduct: String = "Product",
    val footerSource: String = "Source",
    val footerCommunity: String = "Community",
    val footerAndroidRepo: String = "Android app",
    val footerDesktopRepo: String = "Desktop app",
    val footerWebsiteRepo: String = "This website",
    val footerIssues: String = "Report a bug",
    val footerReleases: String = "Releases",
    val footerMade: String = "Made with Kotlin & Compose Multiplatform. This site too.",

    // demo labels
    val demoNowPlaying: String = "NOW PLAYING",
    val demoFrom: String = "Playlist • Liked Tracks",
    val demoPause: String = "Pause",
    val demoPlay: String = "Play",
    val demoListening: String = "Listening…",
    val demoTapToIdentify: String = "Tap to identify",
    val demoFound: String = "Found it",
    val demoListenersSuffix: String = "listening",
    val demoRoom: String = "Room",
    val demoSeedHint: String = "Pick a seed color",
    val demoStems: List<String> = listOf("Vocals", "Drums", "Bass", "Other"),
    val demoHours: String = "hours",
    val demoTopArtists: String = "Top artists",
    val demoStreak: String = "day streak",
    val demoUpgraded: String = "Upgraded",
    val demoLikes: String = "Likes",
    val demoPlaylists: String = "Playlists",
    val demoHistory: String = "History",
    val demoRaw: String = "Raw",
    val demoCorrected: String = "AutoEQ",
    val demoMoods: List<String> = listOf("DJ", "Hello", "Love", "Headbang", "Disco", "Loaf"),
    val demoAudioSettings: String = "Audio Settings",
    val demoAudioFx: String = "Audio FX",
    val demoPitch: String = "Pitch",

    // features page
    val featuresEyebrow: String = "Features",
    val featuresTitle: String = "Every detail,\nin detail.",
    val featuresSubtitle: String = "Ten chapters, a hundred little things. Pick a chapter or just scroll.",
    val platformBoth: String = "Android & Desktop",
    val platformDesktop: String = "Desktop",
    val platformAndroid: String = "Android",
    val categories: List<CategoryText> = listOf(
        CategoryText(
            "player", "Player", "A player that feels alive.",
            "Wavy sliders, morphing buttons and a queue that never forgets where you were.",
            listOf(
                FeatureText("Expressive player", "Material 3 Expressive controls, wavy progress and spring-physics everywhere."),
                FeatureText("A queue that remembers", "Played sections stay, play-next is one tap, old queues are archived instead of lost."),
                FeatureText("Speed & pitch", "Change them independently, in precise steps."),
                FeatureText("Sleep timer", "Custom duration or end of track, with an optional gentle fade-out."),
                FeatureText("3D covers", "Layered album art with gyroscope parallax on Android."),
                FeatureText("Instant shuffle", "Shuffle a whole library of thousands of tracks without waiting for pagination."),
            )
        ),
        CategoryText(
            "lyrics", "Lyrics", "Lyrics without borders.",
            "Sing along syllable by syllable, in any script, in your own language.",
            listOf(
                FeatureText("Word-by-word karaoke", "Syllable-level sync with spring animations, on every platform."),
                FeatureText("14 providers", "LRCLIB, KuGou and many more, with manual search when you need it."),
                FeatureText("Live translation", "Understand the song without leaving the player."),
                FeatureText("Romanization", "Japanese, Korean, Chinese and Cyrillic, readable at a glance."),
                FeatureText("Duet split", "Different singers get their own side."),
                FeatureText("Local lyrics", "Embedded lyrics in your own files just work."),
            )
        ),
        CategoryText(
            "sound", "Sound", "The sound stays in your hands.",
            "From pristine lossless to full-on nightcore, and everything in between.",
            listOf(
                FeatureText("34 DSP effects", "Bass boost, 8D, reverb, muffled, rain, lo-fi and many more, in real time."),
                FeatureText("16-band EQ + AutoEQ", "Graphic EQ with 8,850+ measured headphone profiles and a peak limiter."),
                FeatureText("Loudness normalization", "EBU R128 measured natively in C++, with a look-ahead limiter."),
                FeatureText("AI stem isolation", "HTDemucs v4 on Vulkan or ONNX Runtime. Mute the vocals, keep the groove."),
                FeatureText("Lossless matching", "ISRC lookups pull studio masters from Qobuz, TIDAL and Deezer."),
                FeatureText("DJ Automix", "Beat tracking, Camelot harmonic mixing and bass ducking between tracks."),
            )
        ),
        CategoryText(
            "soundcloud", "SoundCloud", "Your SoundCloud, perfectly in sync.",
            "Official OAuth sign-in, two-way sync, or no account at all with guest mode.",
            listOf(
                FeatureText("Two-way sync", "Likes, reposts and listening history push to your account, and back."),
                FeatureText("Playlist editing", "Create, reorder, rename and delete, your online sets change too."),
                FeatureText("Messages & comments", "DMs, notifications and timed comments, right in the app."),
                FeatureText("Profile & uploads", "Edit avatar and banner; upload tracks with a cover cropper on desktop."),
                FeatureText("Guest mode", "Browse and play without connecting an account."),
                FeatureText("YouTube fallback", "Restricted or missing tracks fall back to a matching YouTube stream."),
            )
        ),
        CategoryText(
            "discover", "Discover", "Find your next favourite.",
            "Feeds, charts, moods and an endless radio that learns what you like.",
            listOf(
                FeatureText("My Wave", "An endless personal radio built from your taste."),
                FeatureText("Shazam built in", "Identify what's playing around you and jump straight to it."),
                FeatureText("Verified search", "Cross-checks title, artist, cover and duration to hide re-uploads."),
                FeatureText("Feeds & charts", "Stream, charts, moods, genres, tags and stations."),
                FeatureText("Import from anywhere", "Spotify, Apple Music, YouTube Music, Deezer, TIDAL, Amazon Music, Boomplay."),
                FeatureText("Paste any link", "SoundCloud or YouTube URLs open the right track, set or profile."),
            )
        ),
        CategoryText(
            "library", "Library", "A library built for control.",
            "Streaming and local files, side by side, online or not.",
            listOf(
                FeatureText("Offline downloads", "Single tracks or whole playlists, tagged with embedded artwork."),
                FeatureText("Local files", "Recursive folder scanning: MP3, FLAC, WAV, M4A, OGG, OPUS and more."),
                FeatureText("Folders & vibes", "Nested playlist folders and vibe filters for huge libraries."),
                FeatureText("Backup & restore", "Playlists, favourites, stats, achievements and settings in one file."),
                FeatureText("Storage manager", "See what takes space and clean it selectively."),
                FeatureText("Custom location", "Download wherever you want."),
            )
        ),
        CategoryText(
            "together", "Together", "Listen together, anywhere.",
            "Share a code, press play, and everyone hears the same beat at the same time.",
            listOf(
                FeatureText("Rooms & invites", "8-character codes, QR invitations and a web invite page, this site."),
                FeatureText("Synced playback", "Sub-second sync across Android and desktop listeners."),
                FeatureText("Shared queue", "Everyone sees what's next, and can propose tracks."),
                FeatureText("Reactions", "Send a quick reaction without breaking the vibe."),
                FeatureText("Encrypted relay", "AES-GCM end-to-end encryption over public MQTT brokers."),
                FeatureText("Discord party", "Your Rich Presence gets a Join button."),
            )
        ),
        CategoryText(
            "style", "Make it yours", "The Pixel look, pushed to the limit.",
            "Material You, Google Sans Flex and enough knobs to make it unmistakably yours.",
            listOf(
                FeatureText("Dynamic color", "Palettes from your wallpaper or the current cover, in many palette styles."),
                FeatureText("Pure black", "AMOLED mode turns grey surfaces into true #000000."),
                FeatureText("Variable type", "Tune Google Sans Flex weight, width, slant and roundness."),
                FeatureText("App icons", "Dozens of alternative icons to pick from."),
                FeatureText("Living artwork", "Apple Music Canvas and TIDAL animated covers behind the player."),
                FeatureText("Player backgrounds", "Blurred art, gradients or solid, your call."),
            )
        ),
        CategoryText(
            "fun", "Fun & stats", "A little joy on top.",
            "A cat, some stamps and a lot of numbers about you, that never leave your device.",
            listOf(
                FeatureText("Kitty Pet", "A home-screen tamagotchi that dances in sync with the beat."),
                FeatureText("Ivy on desktop", "An animated cat that roams your desktop and reacts to the music's mood."),
                FeatureText("Music Passport", "A collectible card of where your listening has taken you."),
                FeatureText("Recaps", "Story-style listening recaps, Material 3 Expressive style."),
                FeatureText("47 achievements", "XP, streaks and optional unlock pop-ups."),
                FeatureText("Listening stats", "Top tracks, top artists and total time, all local."),
            )
        ),
        CategoryText(
            "system", "System", "At home on every OS.",
            "Native media controls, your wrist, your car and your keyboard.",
            listOf(
                FeatureText("MPRIS & SMTC", "Native media panels on Linux and Windows."),
                FeatureText("Discord Rich Presence", "Configurable status with artwork."),
                FeatureText("Wear OS", "A full Material 3 watch app with rotary-crown control."),
                FeatureText("Android Auto", "Your library on the dashboard."),
                FeatureText("Remote control", "Pair Android and desktop and control one from the other."),
                FeatureText("Update checker", "New GitHub releases, one tap away."),
            )
        ),
    ),
)


internal val SiteStringsEn = SiteStrings()

fun siteStrings(locale: WebLocale): SiteStrings = localeBundle(locale).site

@androidx.compose.runtime.Composable
@androidx.compose.runtime.ReadOnlyComposable
fun site(): SiteStrings = siteStrings(LocalWebLocale.current)
