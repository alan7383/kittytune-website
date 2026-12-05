@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.alananasss.kittytunewebsite.ui

import androidx.compose.runtime.mutableStateMapOf
import kittytunewebsite.generated.resources.Res
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.withTimeoutOrNull

internal class LocaleBundle(
    val chrome: AppChromeStrings,
    val site: SiteStrings,
    val download: DownloadStrings,
    val listen: ListenAlongStrings,
)

private val EnglishBundle by lazy {
    LocaleBundle(AppChromeStringsEn, SiteStringsEn, DownloadStringsEn, ListenAlongStringsEn)
}

private val loadedBundles = mutableStateMapOf<WebLocale, LocaleBundle>()
private val inFlight = mutableMapOf<WebLocale, Deferred<LocaleBundle>>()

internal fun isLocaleLoaded(locale: WebLocale): Boolean =
    locale == WebLocale.EN || locale in loadedBundles

internal fun localeBundle(locale: WebLocale): LocaleBundle =
    if (locale == WebLocale.EN) EnglishBundle else (loadedBundles[locale] ?: EnglishBundle)

internal suspend fun ensureLocaleLoaded(locale: WebLocale): LocaleBundle {
    if (locale == WebLocale.EN) return EnglishBundle
    loadedBundles[locale]?.let { return it }
    inFlight[locale]?.let { return it.await() }
    val def = CompletableDeferred<LocaleBundle>()
    inFlight[locale] = def
    val bundle = try {
        val raw = withTimeoutOrNull(4000L) {
            Res.readBytes("files/i18n/${locale.code.lowercase()}.json").decodeToString()
        }
        if (raw != null) parseLocaleBundle(raw) else EnglishBundle
    } catch (_: Throwable) {
        EnglishBundle
    } finally {
        inFlight.remove(locale)
    }
    loadedBundles[locale] = bundle
    def.complete(bundle)
    return bundle
}

private fun parseJsonJs(s: String): JsAny? = js("JSON.parse(s)")
private fun objFieldJs(obj: JsAny, key: String): JsAny? = js("obj != null && typeof obj === 'object' ? (obj[key] === undefined ? null : obj[key]) : null")
private fun asStringJs(v: JsAny?): String? = js("typeof v === 'string' ? v : null")
private fun arrLenJs(arr: JsAny): Int = js("Array.isArray(arr) ? arr.length : 0")
private fun arrGetJs(arr: JsAny, i: Int): JsAny? = js("arr[i] === undefined ? null : arr[i]")

private fun jStr(obj: JsAny?, key: String, fallback: String): String =
    obj?.let { asStringJs(objFieldJs(it, key)) } ?: fallback

private fun jStrTpl(obj: JsAny?, key: String, fallback: (String) -> String): (String) -> String {
    val tpl = obj?.let { asStringJs(objFieldJs(it, key)) } ?: return fallback
    return { arg -> tpl.replace("{0}", arg) }
}

private fun jIntTpl(obj: JsAny?, key: String, fallback: (Int) -> String): (Int) -> String {
    val tpl = obj?.let { asStringJs(objFieldJs(it, key)) } ?: return fallback
    return { arg -> tpl.replace("{0}", arg.toString()) }
}

private inline fun <T> jList(obj: JsAny?, key: String, fallback: List<T>, parse: (JsAny) -> T?): List<T> {
    val arr = obj?.let { objFieldJs(it, key) } ?: return fallback
    val n = arrLenJs(arr)
    if (n <= 0) return fallback
    val out = ArrayList<T>(n)
    for (i in 0 until n) {
        val el = arrGetJs(arr, i) ?: return fallback
        out.add(parse(el) ?: return fallback)
    }
    return out
}

private fun jStrList(obj: JsAny?, key: String, fallback: List<String>): List<String> =
    jList(obj, key, fallback) { asStringJs(it) }

private fun jPairList(obj: JsAny?, key: String, fallback: List<Pair<String, String>>): List<Pair<String, String>> =
    jList(obj, key, fallback) { el ->
        val a = asStringJs(arrGetJs(el, 0)) ?: return@jList null
        val b = asStringJs(arrGetJs(el, 1)) ?: return@jList null
        a to b
    }

private fun jFeature(el: JsAny): FeatureText? {
    val t = asStringJs(objFieldJs(el, "title")) ?: return null
    val d = asStringJs(objFieldJs(el, "desc")) ?: return null
    return FeatureText(t, d)
}

private fun jFeatureList(obj: JsAny?, key: String, fallback: List<FeatureText>): List<FeatureText> =
    jList(obj, key, fallback, ::jFeature)

private fun jCompareList(obj: JsAny?, key: String, fallback: List<CompareRow>): List<CompareRow> =
    jList(obj, key, fallback) { el ->
        val l = asStringJs(objFieldJs(el, "label")) ?: return@jList null
        val w = asStringJs(objFieldJs(el, "web")) ?: return@jList null
        val k = asStringJs(objFieldJs(el, "kitty")) ?: return@jList null
        CompareRow(l, w, k)
    }

private fun jCategoryList(obj: JsAny?, key: String, fallback: List<CategoryText>): List<CategoryText> =
    jList(obj, key, fallback) { el ->
        val id = asStringJs(objFieldJs(el, "id")) ?: return@jList null
        val label = asStringJs(objFieldJs(el, "label")) ?: return@jList null
        val title = asStringJs(objFieldJs(el, "title")) ?: return@jList null
        val subtitle = asStringJs(objFieldJs(el, "subtitle")) ?: return@jList null
        val items = jFeatureList(el, "items", emptyList())
        CategoryText(id, label, title, subtitle, items)
    }

private fun parseLocaleBundle(raw: String): LocaleBundle {
    val root = runCatching { parseJsonJs(raw) }.getOrNull() ?: return EnglishBundle
    val en = EnglishBundle
    return LocaleBundle(
        chrome = parseChrome(objFieldJs(root, "chrome"), en.chrome),
        site = parseSite(objFieldJs(root, "site"), en.site),
        download = parseDownload(objFieldJs(root, "download"), en.download),
        listen = parseListen(objFieldJs(root, "listen"), en.listen),
    )
}

private fun parseChrome(obj: JsAny?, en: AppChromeStrings): AppChromeStrings {
    if (obj == null) return en
    return AppChromeStrings(
        navHome = jStr(obj, "navHome", en.navHome),
        navFeatures = jStr(obj, "navFeatures", en.navFeatures),
        navTogether = jStr(obj, "navTogether", en.navTogether),
        navDownload = jStr(obj, "navDownload", en.navDownload),
        changeLanguageA11y = jStr(obj, "changeLanguageA11y", en.changeLanguageA11y),
        languagePanelTitle = jStr(obj, "languagePanelTitle", en.languagePanelTitle),
        customizeThemeA11y = jStr(obj, "customizeThemeA11y", en.customizeThemeA11y),
        closeA11y = jStr(obj, "closeA11y", en.closeA11y),
        customizeTitle = jStr(obj, "customizeTitle", en.customizeTitle),
        seedColorLabel = jStr(obj, "seedColorLabel", en.seedColorLabel),
        colorBlue = jStr(obj, "colorBlue", en.colorBlue),
        colorPurple = jStr(obj, "colorPurple", en.colorPurple),
        colorTeal = jStr(obj, "colorTeal", en.colorTeal),
        colorRed = jStr(obj, "colorRed", en.colorRed),
        colorOrange = jStr(obj, "colorOrange", en.colorOrange),
        colorPink = jStr(obj, "colorPink", en.colorPink),
        colorIndigo = jStr(obj, "colorIndigo", en.colorIndigo),
        colorCyan = jStr(obj, "colorCyan", en.colorCyan),
        colorGreen = jStr(obj, "colorGreen", en.colorGreen),
        colorGold = jStr(obj, "colorGold", en.colorGold),
        paletteStyleLabel = jStr(obj, "paletteStyleLabel", en.paletteStyleLabel),
        styleVibrant = jStr(obj, "styleVibrant", en.styleVibrant),
        styleTonalSpot = jStr(obj, "styleTonalSpot", en.styleTonalSpot),
        styleExpressive = jStr(obj, "styleExpressive", en.styleExpressive),
        styleRainbow = jStr(obj, "styleRainbow", en.styleRainbow),
        styleFruitSalad = jStr(obj, "styleFruitSalad", en.styleFruitSalad),
        styleFidelity = jStr(obj, "styleFidelity", en.styleFidelity),
        styleContent = jStr(obj, "styleContent", en.styleContent),
        styleMonochrome = jStr(obj, "styleMonochrome", en.styleMonochrome),
        styleNeutral = jStr(obj, "styleNeutral", en.styleNeutral),
    )
}

private fun parseSite(obj: JsAny?, en: SiteStrings): SiteStrings {
    if (obj == null) return en
    return SiteStrings(
        getApp = jStr(obj, "getApp", en.getApp),
        themeLabel = jStr(obj, "themeLabel", en.themeLabel),
        darkLabel = jStr(obj, "darkLabel", en.darkLabel),
        lightLabel = jStr(obj, "lightLabel", en.lightLabel),
        heroEyebrow = jStr(obj, "heroEyebrow", en.heroEyebrow),
        heroLine1 = jStr(obj, "heroLine1", en.heroLine1),
        heroLine2 = jStr(obj, "heroLine2", en.heroLine2),
        heroSubtitle = jStr(obj, "heroSubtitle", en.heroSubtitle),
        ctaDownload = jStr(obj, "ctaDownload", en.ctaDownload),
        ctaSource = jStr(obj, "ctaSource", en.ctaSource),
        heroTrust = jStrList(obj, "heroTrust", en.heroTrust),
        heroDrawnNote = jStr(obj, "heroDrawnNote", en.heroDrawnNote),
        marquee = jStrList(obj, "marquee", en.marquee),
        stats = jPairList(obj, "stats", en.stats),
        platformsEyebrow = jStr(obj, "platformsEyebrow", en.platformsEyebrow),
        platformsTitle = jStr(obj, "platformsTitle", en.platformsTitle),
        platformsSubtitle = jStr(obj, "platformsSubtitle", en.platformsSubtitle),
        androidTitle = jStr(obj, "androidTitle", en.androidTitle),
        androidDesc = jStr(obj, "androidDesc", en.androidDesc),
        desktopTitle = jStr(obj, "desktopTitle", en.desktopTitle),
        desktopDesc = jStr(obj, "desktopDesc", en.desktopDesc),
        wearTitle = jStr(obj, "wearTitle", en.wearTitle),
        wearDesc = jStr(obj, "wearDesc", en.wearDesc),
        bentoEyebrow = jStr(obj, "bentoEyebrow", en.bentoEyebrow),
        bentoTitle = jStr(obj, "bentoTitle", en.bentoTitle),
        bentoSubtitle = jStr(obj, "bentoSubtitle", en.bentoSubtitle),
        lyricsTitle = jStr(obj, "lyricsTitle", en.lyricsTitle),
        lyricsDesc = jStr(obj, "lyricsDesc", en.lyricsDesc),
        fxTitle = jStr(obj, "fxTitle", en.fxTitle),
        fxDesc = jStr(obj, "fxDesc", en.fxDesc),
        shazamTitle = jStr(obj, "shazamTitle", en.shazamTitle),
        shazamDesc = jStr(obj, "shazamDesc", en.shazamDesc),
        togetherTitle = jStr(obj, "togetherTitle", en.togetherTitle),
        togetherDesc = jStr(obj, "togetherDesc", en.togetherDesc),
        colorTitle = jStr(obj, "colorTitle", en.colorTitle),
        colorDesc = jStr(obj, "colorDesc", en.colorDesc),
        stemsTitle = jStr(obj, "stemsTitle", en.stemsTitle),
        stemsDesc = jStr(obj, "stemsDesc", en.stemsDesc),
        automixTitle = jStr(obj, "automixTitle", en.automixTitle),
        automixDesc = jStr(obj, "automixDesc", en.automixDesc),
        losslessTitle = jStr(obj, "losslessTitle", en.losslessTitle),
        losslessDesc = jStr(obj, "losslessDesc", en.losslessDesc),
        passportTitle = jStr(obj, "passportTitle", en.passportTitle),
        passportDesc = jStr(obj, "passportDesc", en.passportDesc),
        petTitle = jStr(obj, "petTitle", en.petTitle),
        petDesc = jStr(obj, "petDesc", en.petDesc),
        eqTitle = jStr(obj, "eqTitle", en.eqTitle),
        eqDesc = jStr(obj, "eqDesc", en.eqDesc),
        syncTitle = jStr(obj, "syncTitle", en.syncTitle),
        syncDesc = jStr(obj, "syncDesc", en.syncDesc),
        canvasTitle = jStr(obj, "canvasTitle", en.canvasTitle),
        canvasDesc = jStr(obj, "canvasDesc", en.canvasDesc),
        demoPaletteLabel = jStr(obj, "demoPaletteLabel", en.demoPaletteLabel),
        translateTitle = jStr(obj, "translateTitle", en.translateTitle),
        translateDesc = jStr(obj, "translateDesc", en.translateDesc),
        connectTitle = jStr(obj, "connectTitle", en.connectTitle),
        connectDesc = jStr(obj, "connectDesc", en.connectDesc),
        waveTitle = jStr(obj, "waveTitle", en.waveTitle),
        waveDesc = jStr(obj, "waveDesc", en.waveDesc),
        offlineTitle = jStr(obj, "offlineTitle", en.offlineTitle),
        offlineDesc = jStr(obj, "offlineDesc", en.offlineDesc),
        demoOriginal = jStr(obj, "demoOriginal", en.demoOriginal),
        demoRomanized = jStr(obj, "demoRomanized", en.demoRomanized),
        demoTranslated = jStr(obj, "demoTranslated", en.demoTranslated),
        demoTranslatedLines = jStrList(obj, "demoTranslatedLines", en.demoTranslatedLines),
        demoPlayingOn = jStr(obj, "demoPlayingOn", en.demoPlayingOn),
        demoVibes = jStrList(obj, "demoVibes", en.demoVibes),
        demoDownloaded = jStr(obj, "demoDownloaded", en.demoDownloaded),
        demoDownloadAll = jStr(obj, "demoDownloadAll", en.demoDownloadAll),
        tryPlayer = jStr(obj, "tryPlayer", en.tryPlayer),
        tryTranslate = jStr(obj, "tryTranslate", en.tryTranslate),
        tryFx = jStr(obj, "tryFx", en.tryFx),
        tryStems = jStr(obj, "tryStems", en.tryStems),
        tryWave = jStr(obj, "tryWave", en.tryWave),
        tryOffline = jStr(obj, "tryOffline", en.tryOffline),
        tryTogether = jStr(obj, "tryTogether", en.tryTogether),
        tryConnect = jStr(obj, "tryConnect", en.tryConnect),
        tryPet = jStr(obj, "tryPet", en.tryPet),
        linuxCardTitle = jStr(obj, "linuxCardTitle", en.linuxCardTitle),
        linuxCta = jStr(obj, "linuxCta", en.linuxCta),
        bypassCardTitle = jStr(obj, "bypassCardTitle", en.bypassCardTitle),
        bypassModes = jStrList(obj, "bypassModes", en.bypassModes),
        bypassBlocked = jStr(obj, "bypassBlocked", en.bypassBlocked),
        bypassConnecting = jStr(obj, "bypassConnecting", en.bypassConnecting),
        bypassStreaming = jStr(obj, "bypassStreaming", en.bypassStreaming),
        linuxEyebrow = jStr(obj, "linuxEyebrow", en.linuxEyebrow),
        linuxCardDesc = jStr(obj, "linuxCardDesc", en.linuxCardDesc),
        linuxPerks = jFeatureList(obj, "linuxPerks", en.linuxPerks),
        linuxOthersTitle = jStr(obj, "linuxOthersTitle", en.linuxOthersTitle),
        linuxOthersDesc = jStr(obj, "linuxOthersDesc", en.linuxOthersDesc),
        blockEyebrow = jStr(obj, "blockEyebrow", en.blockEyebrow),
        bypassCardDesc = jStr(obj, "bypassCardDesc", en.bypassCardDesc),
        blockCountries = jStrList(obj, "blockCountries", en.blockCountries),
        blockNetworks = jStr(obj, "blockNetworks", en.blockNetworks),
        blockStatusBlocked = jStr(obj, "blockStatusBlocked", en.blockStatusBlocked),
        blockStatusFiltered = jStr(obj, "blockStatusFiltered", en.blockStatusFiltered),
        blockStatusUnlocked = jStr(obj, "blockStatusUnlocked", en.blockStatusUnlocked),
        blockHint = jStr(obj, "blockHint", en.blockHint),
        screensEyebrow = jStr(obj, "screensEyebrow", en.screensEyebrow),
        screensTitle = jStr(obj, "screensTitle", en.screensTitle),
        screensSubtitle = jStr(obj, "screensSubtitle", en.screensSubtitle),
        tabAndroid = jStr(obj, "tabAndroid", en.tabAndroid),
        tabDesktop = jStr(obj, "tabDesktop", en.tabDesktop),
        desktopShots = jStrList(obj, "desktopShots", en.desktopShots),
        compareEyebrow = jStr(obj, "compareEyebrow", en.compareEyebrow),
        compareTitle = jStr(obj, "compareTitle", en.compareTitle),
        compareWeb = jStr(obj, "compareWeb", en.compareWeb),
        compareKitty = jStr(obj, "compareKitty", en.compareKitty),
        advantagesEyebrow = jStr(obj, "advantagesEyebrow", en.advantagesEyebrow),
        advantagesTitle = jStr(obj, "advantagesTitle", en.advantagesTitle),
        advantagesSubtitle = jStr(obj, "advantagesSubtitle", en.advantagesSubtitle),
        advantages = jFeatureList(obj, "advantages", en.advantages),
        compareRows = jCompareList(obj, "compareRows", en.compareRows),
        integrationsEyebrow = jStr(obj, "integrationsEyebrow", en.integrationsEyebrow),
        integrationsTitle = jStr(obj, "integrationsTitle", en.integrationsTitle),
        integrations = jFeatureList(obj, "integrations", en.integrations),
        osShotsTitle = jStr(obj, "osShotsTitle", en.osShotsTitle),
        ctaTitle = jStr(obj, "ctaTitle", en.ctaTitle),
        ctaSubtitle = jStr(obj, "ctaSubtitle", en.ctaSubtitle),
        ctaKofi = jStr(obj, "ctaKofi", en.ctaKofi),
        footerTagline = jStr(obj, "footerTagline", en.footerTagline),
        footerProduct = jStr(obj, "footerProduct", en.footerProduct),
        footerSource = jStr(obj, "footerSource", en.footerSource),
        footerCommunity = jStr(obj, "footerCommunity", en.footerCommunity),
        footerAndroidRepo = jStr(obj, "footerAndroidRepo", en.footerAndroidRepo),
        footerDesktopRepo = jStr(obj, "footerDesktopRepo", en.footerDesktopRepo),
        footerWebsiteRepo = jStr(obj, "footerWebsiteRepo", en.footerWebsiteRepo),
        footerIssues = jStr(obj, "footerIssues", en.footerIssues),
        footerReleases = jStr(obj, "footerReleases", en.footerReleases),
        footerMade = jStr(obj, "footerMade", en.footerMade),
        demoNowPlaying = jStr(obj, "demoNowPlaying", en.demoNowPlaying),
        demoFrom = jStr(obj, "demoFrom", en.demoFrom),
        demoPause = jStr(obj, "demoPause", en.demoPause),
        demoPlay = jStr(obj, "demoPlay", en.demoPlay),
        demoListening = jStr(obj, "demoListening", en.demoListening),
        demoTapToIdentify = jStr(obj, "demoTapToIdentify", en.demoTapToIdentify),
        demoFound = jStr(obj, "demoFound", en.demoFound),
        demoListenersSuffix = jStr(obj, "demoListenersSuffix", en.demoListenersSuffix),
        demoRoom = jStr(obj, "demoRoom", en.demoRoom),
        demoSeedHint = jStr(obj, "demoSeedHint", en.demoSeedHint),
        demoStems = jStrList(obj, "demoStems", en.demoStems),
        demoHours = jStr(obj, "demoHours", en.demoHours),
        demoTopArtists = jStr(obj, "demoTopArtists", en.demoTopArtists),
        demoStreak = jStr(obj, "demoStreak", en.demoStreak),
        demoUpgraded = jStr(obj, "demoUpgraded", en.demoUpgraded),
        demoLikes = jStr(obj, "demoLikes", en.demoLikes),
        demoPlaylists = jStr(obj, "demoPlaylists", en.demoPlaylists),
        demoHistory = jStr(obj, "demoHistory", en.demoHistory),
        demoRaw = jStr(obj, "demoRaw", en.demoRaw),
        demoCorrected = jStr(obj, "demoCorrected", en.demoCorrected),
        demoMoods = jStrList(obj, "demoMoods", en.demoMoods),
        demoAudioSettings = jStr(obj, "demoAudioSettings", en.demoAudioSettings),
        demoAudioFx = jStr(obj, "demoAudioFx", en.demoAudioFx),
        demoPitch = jStr(obj, "demoPitch", en.demoPitch),
        featuresEyebrow = jStr(obj, "featuresEyebrow", en.featuresEyebrow),
        featuresTitle = jStr(obj, "featuresTitle", en.featuresTitle),
        featuresSubtitle = jStr(obj, "featuresSubtitle", en.featuresSubtitle),
        platformBoth = jStr(obj, "platformBoth", en.platformBoth),
        platformDesktop = jStr(obj, "platformDesktop", en.platformDesktop),
        platformAndroid = jStr(obj, "platformAndroid", en.platformAndroid),
        categories = jCategoryList(obj, "categories", en.categories),
    )
}

private fun parseDownload(obj: JsAny?, en: DownloadStrings): DownloadStrings {
    if (obj == null) return en
    return DownloadStrings(
        pageTitle = jStr(obj, "pageTitle", en.pageTitle),
        pageSubtitle = jStr(obj, "pageSubtitle", en.pageSubtitle),
        windowsInstallerLabel = jStr(obj, "windowsInstallerLabel", en.windowsInstallerLabel),
        windowsPortableLabel = jStr(obj, "windowsPortableLabel", en.windowsPortableLabel),
        windowsDetails = jStr(obj, "windowsDetails", en.windowsDetails),
        linuxOptAppImage = jStr(obj, "linuxOptAppImage", en.linuxOptAppImage),
        linuxOptDeb = jStr(obj, "linuxOptDeb", en.linuxOptDeb),
        linuxOptRpm = jStr(obj, "linuxOptRpm", en.linuxOptRpm),
        linuxOptArch = jStr(obj, "linuxOptArch", en.linuxOptArch),
        linuxOptNix = jStr(obj, "linuxOptNix", en.linuxOptNix),
        linuxDetails = jStr(obj, "linuxDetails", en.linuxDetails),
        androidArm64Label = jStr(obj, "androidArm64Label", en.androidArm64Label),
        androidArm32Label = jStr(obj, "androidArm32Label", en.androidArm32Label),
        androidUniversalLabel = jStr(obj, "androidUniversalLabel", en.androidUniversalLabel),
        androidDetails = jStr(obj, "androidDetails", en.androidDetails),
        macArmLabel = jStr(obj, "macArmLabel", en.macArmLabel),
        macIntelLabel = jStr(obj, "macIntelLabel", en.macIntelLabel),
        macDetails = jStr(obj, "macDetails", en.macDetails),
        gitHubPackageLabel = jStr(obj, "gitHubPackageLabel", en.gitHubPackageLabel),
        gitHubDetails = jStr(obj, "gitHubDetails", en.gitHubDetails),
        viewRepository = jStr(obj, "viewRepository", en.viewRepository),
        downloadPackage = jStrTpl(obj, "downloadPackage", en.downloadPackage),
        downloadApk = jStr(obj, "downloadApk", en.downloadApk),
        otherApkVariants = jStr(obj, "otherApkVariants", en.otherApkVariants),
        downloadDmg = jStr(obj, "downloadDmg", en.downloadDmg),
        macAppleSiliconShort = jStr(obj, "macAppleSiliconShort", en.macAppleSiliconShort),
        macIntelShort = jStr(obj, "macIntelShort", en.macIntelShort),
        otherMacArchitectures = jStr(obj, "otherMacArchitectures", en.otherMacArchitectures),
        selectArchitectureDmg = jStr(obj, "selectArchitectureDmg", en.selectArchitectureDmg),
        macAppleSiliconDesc = jStr(obj, "macAppleSiliconDesc", en.macAppleSiliconDesc),
        macIntelDesc = jStr(obj, "macIntelDesc", en.macIntelDesc),
        otherVersions = jStr(obj, "otherVersions", en.otherVersions),
        badgeUniversal = jStr(obj, "badgeUniversal", en.badgeUniversal),
        supportedLinuxDistros = jStr(obj, "supportedLinuxDistros", en.supportedLinuxDistros),
        clickHelpForInstructions = jStr(obj, "clickHelpForInstructions", en.clickHelpForInstructions),
        linuxFooterSummary = jStr(obj, "linuxFooterSummary", en.linuxFooterSummary),
        instructionsFor = jStrTpl(obj, "instructionsFor", en.instructionsFor),
        installationTitle = jStrTpl(obj, "installationTitle", en.installationTitle),
        appImageDerivatives = jStr(obj, "appImageDerivatives", en.appImageDerivatives),
        debianDerivatives = jStr(obj, "debianDerivatives", en.debianDerivatives),
        fedoraDerivatives = jStr(obj, "fedoraDerivatives", en.fedoraDerivatives),
        archDerivatives = jStr(obj, "archDerivatives", en.archDerivatives),
        nixDerivatives = jStr(obj, "nixDerivatives", en.nixDerivatives),
        appImageTip = jStr(obj, "appImageTip", en.appImageTip),
        debianTip = jStr(obj, "debianTip", en.debianTip),
        fedoraTip = jStr(obj, "fedoraTip", en.fedoraTip),
        archTip = jStr(obj, "archTip", en.archTip),
        nixTip = jStr(obj, "nixTip", en.nixTip),
        cmdFedoraDnf = jStr(obj, "cmdFedoraDnf", en.cmdFedoraDnf),
        cmdOpenSuseZypper = jStr(obj, "cmdOpenSuseZypper", en.cmdOpenSuseZypper),
        cmdArchYay = jStr(obj, "cmdArchYay", en.cmdArchYay),
        cmdArchParu = jStr(obj, "cmdArchParu", en.cmdArchParu),
        cmdNixRun = jStr(obj, "cmdNixRun", en.cmdNixRun),
        cmdNixFlakeInput = jStr(obj, "cmdNixFlakeInput", en.cmdNixFlakeInput),
        cmdAppImageLaunch = jStr(obj, "cmdAppImageLaunch", en.cmdAppImageLaunch),
        cmdTerminal = jStr(obj, "cmdTerminal", en.cmdTerminal),
        cmdAlternative = jStr(obj, "cmdAlternative", en.cmdAlternative),
        directPackageDownload = jStr(obj, "directPackageDownload", en.directPackageDownload),
        close = jStr(obj, "close", en.close),
        copy = jStr(obj, "copy", en.copy),
        copied = jStr(obj, "copied", en.copied),
        copiedBang = jStr(obj, "copiedBang", en.copiedBang),
        runFromDownloads = jStr(obj, "runFromDownloads", en.runFromDownloads),
        kofiTitle = jStr(obj, "kofiTitle", en.kofiTitle),
        kofiIconAlt = jStr(obj, "kofiIconAlt", en.kofiIconAlt),
        kofiBody = jStr(obj, "kofiBody", en.kofiBody),
        latestReleases = jStr(obj, "latestReleases", en.latestReleases),
        loadingReleaseNotes = jStr(obj, "loadingReleaseNotes", en.loadingReleaseNotes),
        channelAndroidApk = jStr(obj, "channelAndroidApk", en.channelAndroidApk),
        channelDesktop = jStr(obj, "channelDesktop", en.channelDesktop),
    )
}

private fun parseListen(obj: JsAny?, en: ListenAlongStrings): ListenAlongStrings {
    if (obj == null) return en
    return ListenAlongStrings(
        e2eeBadge = jStr(obj, "e2eeBadge", en.e2eeBadge),
        liveQueueTitle = jStr(obj, "liveQueueTitle", en.liveQueueTitle),
        upNextTab = jIntTpl(obj, "upNextTab", en.upNextTab),
        playlistTab = jIntTpl(obj, "playlistTab", en.playlistTab),
        untitledTrack = jStr(obj, "untitledTrack", en.untitledTrack),
        joinHeroTitle = jStr(obj, "joinHeroTitle", en.joinHeroTitle),
        switchSessionTitle = jStr(obj, "switchSessionTitle", en.switchSessionTitle),
        joinHeroSubtitle = jStr(obj, "joinHeroSubtitle", en.joinHeroSubtitle),
        codeInputPlaceholder = jStr(obj, "codeInputPlaceholder", en.codeInputPlaceholder),
        previewSessionButton = jStr(obj, "previewSessionButton", en.previewSessionButton),
        androidCardTitle = jStr(obj, "androidCardTitle", en.androidCardTitle),
        androidCardSubtitle = jStr(obj, "androidCardSubtitle", en.androidCardSubtitle),
        androidCardAction = jStr(obj, "androidCardAction", en.androidCardAction),
        desktopCardTitle = jStr(obj, "desktopCardTitle", en.desktopCardTitle),
        desktopCardSubtitle = jStr(obj, "desktopCardSubtitle", en.desktopCardSubtitle),
        desktopCardAction = jStr(obj, "desktopCardAction", en.desktopCardAction),
        statusLiveInSync = jStr(obj, "statusLiveInSync", en.statusLiveInSync),
        statusConnecting = jStr(obj, "statusConnecting", en.statusConnecting),
        statusSyncingSession = jStr(obj, "statusSyncingSession", en.statusSyncingSession),
        statusWaitingForHost = jStr(obj, "statusWaitingForHost", en.statusWaitingForHost),
        modeListenOnly = jStr(obj, "modeListenOnly", en.modeListenOnly),
        modeInteractive = jStr(obj, "modeInteractive", en.modeInteractive),
        inviteHeadlineWithHost = jStrTpl(obj, "inviteHeadlineWithHost", en.inviteHeadlineWithHost),
        inviteHeadlineGeneric = jStr(obj, "inviteHeadlineGeneric", en.inviteHeadlineGeneric),
        inviteBodyWithHost = jStrTpl(obj, "inviteBodyWithHost", en.inviteBodyWithHost),
        inviteBodyGeneric = jStrTpl(obj, "inviteBodyGeneric", en.inviteBodyGeneric),
        joinButtonWithHost = jStrTpl(obj, "joinButtonWithHost", en.joinButtonWithHost),
        joinButtonGeneric = jStr(obj, "joinButtonGeneric", en.joinButtonGeneric),
        joinPromptHint = jStr(obj, "joinPromptHint", en.joinPromptHint),
        downloadAppButton = jStr(obj, "downloadAppButton", en.downloadAppButton),
        mobileCopiedCode = jStrTpl(obj, "mobileCopiedCode", en.mobileCopiedCode),
        mobileCopyCode = jStrTpl(obj, "mobileCopyCode", en.mobileCopyCode),
        mobileCopiedLink = jStr(obj, "mobileCopiedLink", en.mobileCopiedLink),
        mobileShareLink = jStr(obj, "mobileShareLink", en.mobileShareLink),
        mobileGetApp = jStr(obj, "mobileGetApp", en.mobileGetApp),
        desktopCopiedCode = jStr(obj, "desktopCopiedCode", en.desktopCopiedCode),
        desktopCodeLabel = jStrTpl(obj, "desktopCodeLabel", en.desktopCodeLabel),
        desktopCopiedLink = jStr(obj, "desktopCopiedLink", en.desktopCopiedLink),
        desktopCopyLink = jStr(obj, "desktopCopyLink", en.desktopCopyLink),
        desktopDownload = jStr(obj, "desktopDownload", en.desktopDownload),
        nowPlayingInSession = jStr(obj, "nowPlayingInSession", en.nowPlayingInSession),
        defaultRoomName = jStrTpl(obj, "defaultRoomName", en.defaultRoomName),
        playingTrackFallback = jStr(obj, "playingTrackFallback", en.playingTrackFallback),
        syncingWithHost = jStr(obj, "syncingWithHost", en.syncingWithHost),
        syncingLiveTitle = jStr(obj, "syncingLiveTitle", en.syncingLiveTitle),
        syncingLiveSubtitle = jStr(obj, "syncingLiveSubtitle", en.syncingLiveSubtitle),
        relayOfflineReconnecting = jStr(obj, "relayOfflineReconnecting", en.relayOfflineReconnecting),
        waitingForTrack = jStr(obj, "waitingForTrack", en.waitingForTrack),
        waitingForTrackHint = jStr(obj, "waitingForTrackHint", en.waitingForTrackHint),
        listeningRightNow = jIntTpl(obj, "listeningRightNow", en.listeningRightNow),
        listenersHeader = jStr(obj, "listenersHeader", en.listenersHeader),
        findingConnectedListeners = jStr(obj, "findingConnectedListeners", en.findingConnectedListeners),
        beFirstToJoin = jStr(obj, "beFirstToJoin", en.beFirstToJoin),
    )
}

