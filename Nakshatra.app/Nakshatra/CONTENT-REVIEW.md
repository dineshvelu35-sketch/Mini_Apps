# Content review register

Everything listed here was **AI-drafted, needs native/astrologer review** before release.
Mark a row "Reviewed by <name>, <date>" when done; never ship a row marked NOT REVIEWED.

## UI strings (M1)

| File | Keys | Status | Notes for the reviewer |
|------|------|--------|------------------------|
| `app/src/main/res/values/strings.xml` (English) | 29 | NOT REVIEWED | Source text. |
| `values-ta/strings.xml` (Tamil, default) | 29 | NOT REVIEWED | Check app name நட்சத்திரா (alternative: நக்ஷத்ரா); theme words ஒளி / இருள்; "கட்டத்தில் வருகிறது" for "Coming in". |
| `values-te/strings.xml` (Telugu) | 29 | NOT REVIEWED | App name నక్షత్ర; English loanwords (హోమ్, లైట్, డార్క్) vs native terms. |
| `values-hi/strings.xml` (Hindi) | 29 | NOT REVIEWED | "कुंडली" used for the Jathagam tab; check register (आप-form). |
| `values-ml/strings.xml` (Malayalam) | 29 | NOT REVIEWED | App name നക്ഷത്ര; "%1$s-ൽ വരുന്നു" with a Latin milestone code. |
| `values-kn/strings.xml` (Kannada) | 29 | NOT REVIEWED | "ರಾಶಿ ಭವಿಷ್ಯ" for the Horoscope tab. |

Highest priority: `disclaimer_body` in every language. It must say clearly that the content is
traditional belief, not scientifically established, and not a substitute for professional advice.

## Other text

| Where | What | Status |
|-------|------|--------|
| `domain/settings/AppLanguage.kt` | Language self-names (தமிழ், తెలుగు, हिन्दी, മലയാളം, ಕನ್ನಡ) | NOT REVIEWED |

## How to check
`python3 tools/validate_translations.py` proves completeness and format (keys, placeholders,
script), not meaning. Review on a phone in each language: More → Language.
