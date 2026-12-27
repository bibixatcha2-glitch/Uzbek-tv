package com.example.data.parser

import com.example.data.model.MediaType
import com.example.data.model.StreamItem
import java.security.MessageDigest

object M3uParser {
    private val attrRegex = Regex("""([a-zA-Z0-9-]+)="([^"]*)"""")

    fun parse(
        rawContent: String,
        playlistName: String,
        defaultCategory: String = "Umumiy",
        defaultCountry: String = "",
        defaultLanguage: String = "",
        maxItems: Int = 2500,
    ): List<StreamItem> {
        val items = mutableListOf<StreamItem>()
        val seenUrls = HashSet<String>()

        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null
        var pendingCountry: String? = null
        var pendingLanguage: String? = null
        var pendingTvgId: String? = null
        var pendingUserAgent: String? = null
        var pendingReferrer: String? = null

        val lines = rawContent.lineSequence()
        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#EXTM3U", ignoreCase = true)) continue

            if (line.startsWith("#EXTINF", ignoreCase = true)) {
                val attrs = mutableMapOf<String, String>()
                attrRegex.findAll(line).forEach { match ->
                    attrs[match.groupValues[1].lowercase()] = match.groupValues[2].trim()
                }
                val commaIdx = line.lastIndexOf(',')
                val displayName = if (commaIdx >= 0 && commaIdx + 1 < line.length) {
                    line.substring(commaIdx + 1).trim()
                } else {
                    attrs["tvg-name"].orEmpty()
                }
                pendingName = cleanChannelName(displayName.ifBlank { attrs["tvg-name"].orEmpty() })
                pendingLogo = attrs["tvg-logo"]?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
                pendingGroup = attrs["group-title"]
                    ?.split(';', ',')
                    ?.firstOrNull()
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
                pendingCountry = attrs["tvg-country"]?.takeIf { it.isNotBlank() }
                pendingLanguage = attrs["tvg-language"]?.takeIf { it.isNotBlank() }
                pendingTvgId = attrs["tvg-id"]?.takeIf { it.isNotBlank() }
                continue
            }

            if (line.startsWith("#EXTVLCOPT:", ignoreCase = true)) {
                val opt = line.substringAfter(':').trim()
                when {
                    opt.startsWith("http-user-agent=", ignoreCase = true) -> {
                        pendingUserAgent = opt.substringAfter('=').trim().takeIf { it.isNotBlank() }
                    }
                    opt.startsWith("http-referrer=", ignoreCase = true) ||
                        opt.startsWith("http-referer=", ignoreCase = true) -> {
                        pendingReferrer = opt.substringAfter('=').trim().takeIf { it.isNotBlank() }
                    }
                }
                continue
            }

            if (line.startsWith("#")) continue

            if (isSupportedStreamUrl(line) && seenUrls.add(line)) {
                val title = pendingName?.takeIf { it.isNotBlank() }
                    ?: line.substringAfterLast('/').substringBefore('?').ifBlank { "Jonli kanal" }
                val isSetanta = title.contains("setanta", ignoreCase = true)
                val isFamous = isFamousRequestedChannel(title)
                val group = when {
                    isSetanta -> "Sport"
                    else -> normalizeCategory(pendingGroup ?: defaultCategory)
                }
                val country = (pendingCountry ?: defaultCountry).uppercase()
                val lang = (pendingLanguage ?: defaultLanguage).lowercase()
                val isUzbek = country == "UZ" ||
                    lang == "uzb" ||
                    lang == "uz" ||
                    playlistName.contains("O‘zbekiston", ignoreCase = true) ||
                    playlistName.contains("O‘zbekcha", ignoreCase = true) ||
                    playlistName.contains("Uzbek", ignoreCase = true)
                val quality = when {
                    title.contains("4K", ignoreCase = true) || title.contains("UHD", ignoreCase = true) -> "4K"
                    title.contains("FHD", ignoreCase = true) || title.contains("1080", ignoreCase = true) -> "FHD"
                    title.contains("HD", ignoreCase = true) || title.contains("720", ignoreCase = true) -> "HD"
                    else -> "JONLI"
                }

                val mediaType = if (line.endsWith(".mp4", ignoreCase = true) && group.equals("Kinolar", ignoreCase = true)) {
                    MediaType.MOVIE
                } else {
                    MediaType.LIVE_TV
                }

                val idSeed = "${pendingTvgId ?: title}|$line"
                items.add(
                    StreamItem(
                        id = "m3u_${sha1Short(idSeed)}",
                        title = title,
                        subtitle = if (isUzbek) "O‘zbekiston • $group" else "$playlistName • $group",
                        streamUrl = line,
                        logoUrl = pendingLogo,
                        category = when {
                            isSetanta -> "Sport"
                            isUzbek && defaultCategory == "O‘zbekiston" -> "O‘zbekiston"
                            isUzbek && defaultCategory == "O‘zbekcha" -> "O‘zbekcha"
                            else -> group
                        },
                        mediaType = mediaType,
                        description = if (isUzbek) {
                            "O‘zbekiston va o‘zbek tilidagi ochiq jonli telekanal efiri."
                        } else {
                            "$playlistName manbasidan jonli efir ($group)."
                        },
                        qualityBadge = quality,
                        countryCode = if (country.isBlank() && isUzbek) "UZ" else country,
                        languageCode = if (lang.isBlank() && isUzbek) "uzb" else lang,
                        playlistName = playlistName,
                        isLive = mediaType == MediaType.LIVE_TV,
                        isPinnedSports = isSetanta || isFamous,
                        userAgent = pendingUserAgent,
                        referrer = pendingReferrer,
                    )
                )

                pendingName = null
                pendingLogo = null
                pendingGroup = null
                pendingCountry = null
                pendingLanguage = null
                pendingTvgId = null
                pendingUserAgent = null
                pendingReferrer = null

                if (items.size >= maxItems) break
            }
        }
        return items
    }

    fun isSupportedStreamUrl(url: String): Boolean {
        val trimmed = url.trim()
        return (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)) &&
            trimmed.length > 10 &&
            !trimmed.contains(" ")
    }

    private fun cleanChannelName(raw: String): String {
        return raw
            .replace(Regex("""\[[^\]]*\]"""), "")
            .replace(Regex("""\((?:720p|1080p|480p|360p|Geo-blocked|Not 24/7)[^)]*\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
    }

    fun normalizeCategory(raw: String): String {
        return when {
            raw.contains("news", ignoreCase = true) || raw.contains("yangilik", ignoreCase = true) -> "Yangiliklar"
            raw.contains("movie", ignoreCase = true) || raw.contains("cinema", ignoreCase = true) || raw.contains("kino", ignoreCase = true) -> "Kinolar"
            raw.contains("sport", ignoreCase = true) || raw.contains("setanta", ignoreCase = true) -> "Sport"
            raw.contains("kid", ignoreCase = true) || raw.contains("anim", ignoreCase = true) || raw.contains("bola", ignoreCase = true) -> "Bolalar"
            raw.contains("doc", ignoreCase = true) || raw.contains("hujjat", ignoreCase = true) -> "Hujjatli"
            raw.contains("music", ignoreCase = true) || raw.contains("musiqa", ignoreCase = true) -> "Musiqa"
            raw.contains("entertain", ignoreCase = true) || raw.contains("ko‘ngil", ignoreCase = true) -> "Ko‘ngilochar"
            raw.contains("uzbek", ignoreCase = true) || raw.contains("o‘zbekiston", ignoreCase = true) -> "O‘zbekiston"
            raw.contains("o‘zbekcha", ignoreCase = true) -> "O‘zbekcha"
            raw.contains("rossiya", ignoreCase = true) || raw.contains("russia", ignoreCase = true) -> "Rossiya"
            raw.contains("turkiya", ignoreCase = true) || raw.contains("turkey", ignoreCase = true) -> "Turkiya"
            raw.contains("qozog", ignoreCase = true) || raw.contains("kazakh", ignoreCase = true) -> "Qozog‘iston"
            raw.contains("koreya", ignoreCase = true) || raw.contains("korea", ignoreCase = true) -> "Koreya"
            raw.contains("custom", ignoreCase = true) || raw.contains("shaxsiy", ignoreCase = true) -> "Shaxsiy"
            else -> "Umumiy"
        }
    }

    private val famousChannelKeywords = listOf(
        "setanta",
        "russia 1", "russia-1", "rossiya 1", "россия 1", "россия-1",
        "russia 24", "russia-24", "rossiya 24", "россия 24", "россия-24",
        "perviy", "pervy", "channel one", "первый канал", "1tv",
        "discovery",
        "cnn",
        "bbc",
        "formula 1", "formula1", "f1 tv", "sky sports f1",
        "wec", "le mans",
        "hbo",
        "netflix",
    )

    fun isFamousRequestedChannel(title: String): Boolean {
        val lower = title.lowercase()
        return famousChannelKeywords.any { lower.contains(it) }
    }

    private fun sha1Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray())
        return digest.take(6).joinToString("") { "%02x".format(it) }
    }
}
