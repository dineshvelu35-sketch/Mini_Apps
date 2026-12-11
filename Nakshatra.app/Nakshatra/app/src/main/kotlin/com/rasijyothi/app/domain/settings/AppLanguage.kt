// pure-kotlin: no Android imports; compiled and tested in the sandbox (tools/sandbox/run_jvm_tests.sh).
package com.rasijyothi.app.domain.settings

/** Writing systems the app bundles a Noto font for. */
enum class Script { LATIN, TAMIL, TELUGU, DEVANAGARI, MALAYALAM, KANNADA }

/**
 * The six UI languages. [tag] is the BCP-47 language subtag used for Android per-app locales;
 * [nativeName] is how the language names itself (shown in the language picker, never translated).
 */
enum class AppLanguage(val tag: String, val nativeName: String, val script: Script) {
    TAMIL("ta", "தமிழ்", Script.TAMIL),
    ENGLISH("en", "English", Script.LATIN),
    TELUGU("te", "తెలుగు", Script.TELUGU),
    HINDI("hi", "हिन्दी", Script.DEVANAGARI),
    MALAYALAM("ml", "മലയാളം", Script.MALAYALAM),
    KANNADA("kn", "ಕನ್ನಡ", Script.KANNADA);

    companion object {
        /** Language applied on the very first launch (locked decision: Tamil-first). */
        val DEFAULT: AppLanguage = TAMIL

        /**
         * Matches a locale tag such as "ta", "ta-IN" or "hi_IN" to a supported language.
         * Returns null for unsupported or blank tags.
         */
        fun fromTag(tag: String?): AppLanguage? {
            if (tag.isNullOrBlank()) return null
            val primary = tag.trim().replace('_', '-').substringBefore('-').lowercase()
            return entries.firstOrNull { it.tag == primary }
        }

        /**
         * The language whose strings Android actually shows for [tag]. Unsupported locales fall
         * back to the unqualified `values/` resources, which are English.
         */
        fun effective(tag: String?): AppLanguage = fromTag(tag) ?: ENGLISH
    }
}
