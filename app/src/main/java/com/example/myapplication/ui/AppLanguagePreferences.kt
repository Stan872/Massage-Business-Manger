package com.example.myapplication.ui

import android.content.Context

enum class AppLanguageMode(val preferenceValue: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    THAI("th");

    companion object {
        fun fromPreference(value: String?): AppLanguageMode {
            return entries.firstOrNull { it.preferenceValue == value } ?: SYSTEM
        }
    }
}

object AppLanguagePreferences {
    private const val PREF_FILE = "tilly_preferences"
    private const val KEY_LANGUAGE_MODE = "language_mode"
    private const val KEY_CURRENCY = "currency_code"
    const val DEFAULT_CURRENCY = "THB"

    // ISO 4217 codes offered in Settings. First entry is the default.
    val SUPPORTED_CURRENCIES = listOf(
        "THB", "USD", "EUR", "GBP", "JPY", "AUD", "CAD",
        "SGD", "INR", "CNY", "VND", "MYR", "PHP", "IDR",
    )

    fun getLanguageMode(context: Context): AppLanguageMode {
        val prefs = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
        return AppLanguageMode.fromPreference(prefs.getString(KEY_LANGUAGE_MODE, AppLanguageMode.SYSTEM.preferenceValue))
    }

    fun setLanguageMode(context: Context, mode: AppLanguageMode) {
        val prefs = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE_MODE, mode.preferenceValue).apply()
    }

    fun getCurrency(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CURRENCY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
    }

    fun setCurrency(context: Context, currencyCode: String) {
        val prefs = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CURRENCY, currencyCode).apply()
    }

    // User-defined season types (e.g. High/Low, or Weekday/Weekend, or whatever
    // the business uses). Falls back to sensible defaults on first run.
    private const val KEY_SEASON_TYPES = "season_types"
    private const val SEASON_DELIM = "||"
    val DEFAULT_SEASON_TYPES = listOf("High", "Shoulder", "Low")

    fun getSeasonTypes(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SEASON_TYPES, null)
        if (raw.isNullOrBlank()) return DEFAULT_SEASON_TYPES
        return raw.split(SEASON_DELIM)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .ifEmpty { DEFAULT_SEASON_TYPES }
    }

    fun setSeasonTypes(context: Context, types: List<String>) {
        val prefs = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SEASON_TYPES, types.joinToString(SEASON_DELIM)).apply()
    }
}

