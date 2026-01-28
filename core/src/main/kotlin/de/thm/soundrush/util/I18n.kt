package de.thm.soundrush.util

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.I18NBundle
import java.util.Locale

object I18n {
    private var bundle: I18NBundle? = null
    private var version: Int = 0

    fun load(locale: Locale) {
        Locale.setDefault(locale)
        val baseFile = Gdx.files.internal("i18n/strings")
        bundle = I18NBundle.createBundle(baseFile, locale)
        version++
    }

    fun t(key: String, vararg args: Any): String {
        val current = bundle
        if (current == null) return key
        return if (args.isEmpty()) current.get(key) else current.format(key, *args)
    }

    fun has(key: String): Boolean {
        val current = bundle ?: return false
        return try {
            current.get(key)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun instrument(name: String): String {
        val key = "instrument.$name"
        return if (has(key)) t(key) else name.replace("_", " ")
    }

    fun getVersion(): Int = version
}
