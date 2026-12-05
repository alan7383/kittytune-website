package com.alananasss.kittytunewebsite.ui

data class AppChromeStrings(
    val navHome: String,
    val navFeatures: String,
    val navTogether: String,
    val navDownload: String,
    val changeLanguageA11y: String,
    val languagePanelTitle: String,
    val customizeThemeA11y: String,
    val closeA11y: String,
    val customizeTitle: String,
    val seedColorLabel: String,
    val colorBlue: String,
    val colorPurple: String,
    val colorTeal: String,
    val colorRed: String,
    val colorOrange: String,
    val colorPink: String,
    val colorIndigo: String,
    val colorCyan: String,
    val colorGreen: String,
    val colorGold: String,
    val paletteStyleLabel: String,
    val styleVibrant: String,
    val styleTonalSpot: String,
    val styleExpressive: String,
    val styleRainbow: String,
    val styleFruitSalad: String,
    val styleFidelity: String,
    val styleContent: String,
    val styleMonochrome: String,
    val styleNeutral: String,
) {
    fun colorName(key: String): String = when (key) {
        "Blue" -> colorBlue
        "Purple" -> colorPurple
        "Teal" -> colorTeal
        "Red" -> colorRed
        "Orange" -> colorOrange
        "Pink" -> colorPink
        "Indigo" -> colorIndigo
        "Cyan" -> colorCyan
        "Green" -> colorGreen
        "Gold" -> colorGold
        else -> key
    }

    fun paletteStyleName(key: String): String = when (key) {
        "Vibrant" -> styleVibrant
        "Tonal Spot" -> styleTonalSpot
        "Expressive" -> styleExpressive
        "Rainbow" -> styleRainbow
        "Fruit Salad" -> styleFruitSalad
        "Fidelity" -> styleFidelity
        "Content" -> styleContent
        "Monochrome" -> styleMonochrome
        "Neutral" -> styleNeutral
        else -> key
    }
}

fun appChromeStrings(locale: WebLocale): AppChromeStrings = localeBundle(locale).chrome

internal val AppChromeStringsEn = AppChromeStrings(
    navHome = "Home",
    navFeatures = "Features",
    navTogether = "Together",
    navDownload = "Download",
    changeLanguageA11y = "Change language",
    languagePanelTitle = "Language",
    customizeThemeA11y = "Customize theme",
    closeA11y = "Close",
    customizeTitle = "Customize",
    seedColorLabel = "Seed color",
    colorBlue = "Blue",
    colorPurple = "Purple",
    colorTeal = "Teal",
    colorRed = "Red",
    colorOrange = "Orange",
    colorPink = "Pink",
    colorIndigo = "Indigo",
    colorCyan = "Cyan",
    colorGreen = "Green",
    colorGold = "Gold",
    paletteStyleLabel = "Palette style",
    styleVibrant = "Vibrant",
    styleTonalSpot = "Tonal Spot",
    styleExpressive = "Expressive",
    styleRainbow = "Rainbow",
    styleFruitSalad = "Fruit Salad",
    styleFidelity = "Fidelity",
    styleContent = "Content",
    styleMonochrome = "Monochrome",
    styleNeutral = "Neutral",
)
