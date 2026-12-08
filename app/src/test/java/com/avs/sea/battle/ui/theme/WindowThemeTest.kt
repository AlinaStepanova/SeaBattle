package com.avs.sea.battle.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

// The window theme is drawn before Compose, so it is checked against the Compose theme here.
class WindowThemeTest {

    // Unit tests run from the module directory, so the resources can be read directly.
    private fun elements(folder: String, file: String, tag: String): List<Element> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/$folder/$file"))
        val nodes = document.getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    private fun color(folder: String, name: String): Color {
        val hex = elements(folder, "colors.xml", "color").single { it.getAttribute("name") == name }.textContent
        return Color(hex.removePrefix("#").toLong(16))
    }

    private fun appThemeItems(): Map<String, String> =
        elements("values", "styles.xml", "style").single { it.getAttribute("name") == "AppTheme" }
            .getElementsByTagName("item")
            .let { items -> (0 until items.length).map { items.item(it) as Element } }
            .associate { it.getAttribute("name") to it.textContent.trim() }

    private fun baseThemeParent(folder: String): String =
        elements(folder, "styles.xml", "style").single { it.getAttribute("name") == "Base.AppTheme" }
            .getAttribute("parent")

    @Test
    fun launchWindowIsTheNotebookPaperSoNothingJumpsWhenTheGameAppears() {
        assertEquals("@color/paper", appThemeItems()["android:windowBackground"])
        assertEquals(LightColors.background, color("values", "paper"))
        assertEquals(DarkColors.background, color("values-night", "paper"))
    }

    // Without it the platform's teal shows up, e.g. on text selection handles in the privacy policy.
    @Test
    fun platformWidgetsUseTheNeutralTextColourAsAccent() {
        assertEquals("?android:attr/textColorPrimary", appThemeItems()["android:colorAccent"])
    }

    @Test
    fun nightModeSwitchesOnlyThePlatformThemeToDark() {
        assertEquals("android:Theme.Material.Light.NoActionBar", baseThemeParent("values"))
        assertEquals("android:Theme.Material.NoActionBar", baseThemeParent("values-night"))
    }
}
