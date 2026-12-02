package com.muse.player.util

import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

/**
 * 从网页中解析真正的视频地址。
 * 不少站点（DPlayer / Video.js 之类的网页播放器）把 m3u8、mp4 地址写在脚本或标签里，
 * 复制页面链接本身播放器无法直接播放，这里尝试把内部地址找出来。
 */
object WebMediaExtractor {

    private const val MAX_HTML_BYTES = 512 * 1024

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/120.0.0.0 Mobile Safari/537.36"

    // 常见媒体后缀，顺序即优先级
    private val extensions = listOf(
        "m3u8", "mpd", "mp4", "flv", "ts", "m4v", "mov", "webm", "mkv", "avi",
        "mp3", "m4a", "aac", "ogg", "opus", "wav"
    )

    private val extensionPattern = extensions.joinToString("|")

    /** 带媒体后缀的完整地址，可出现在脚本、JSON 或引号内的任意位置 */
    private val absoluteUrlRegex = Regex(
        "(?i)((?:https?:)?//[^\\s\"'<>\\\\()]+\\.(?:$extensionPattern)" +
            "(?:\\?[^\\s\"'<>\\\\()]*)?)"
    )

    /** <video src> / <source src> / <audio src>，优先级最高 */
    private val mediaTagSrcRegex = Regex(
        "(?i)<(?:video|source|audio)[^>]*?\\ssrc\\s*=\\s*[\"']([^\"']+)[\"']"
    )

    /** 播放器配置里的地址字段，可能没有后缀，交给调用方再探测 */
    private val configUrlRegex = Regex(
        "(?i)[\"'](?:url|src|play_url|playUrl|video_url|videoUrl|file)[\"']\\s*[:=]\\s*[\"']([^\"']+)[\"']"
    )

    private val iframeRegex = Regex("(?i)<iframe[^>]*?\\ssrc\\s*=\\s*[\"']([^\"']+)[\"']")

    /** 解析入口；depth 控制跟随 iframe 的层数，避免死循环 */
    fun extract(pageUrl: String, depth: Int = 2): String? {
        val html = fetchText(pageUrl) ?: return null
        bestCandidate(html, pageUrl)?.let { return it }
        if (depth <= 0) return null
        iframeRegex.findAll(html).forEach { match ->
            val frameUrl = resolve(pageUrl, match.groupValues[1]) ?: return@forEach
            extract(frameUrl, depth - 1)?.let { return it }
        }
        return null
    }

    private fun bestCandidate(html: String, base: String): String? {
        var best: String? = null
        var bestScore = Int.MAX_VALUE
        fun offer(candidate: String?, extraScore: Int) {
            val url = resolve(base, candidate) ?: return
            val score = extraScore + extensionScore(url)
            if (score < bestScore) {
                bestScore = score
                best = url
            }
        }
        mediaTagSrcRegex.findAll(html).forEach { offer(it.groupValues[1], -1) }
        absoluteUrlRegex.findAll(html).forEach { offer(it.groupValues[1], 0) }
        return best ?: configUrlRegex.findAll(html)
            .mapNotNull { resolve(base, it.groupValues[1]) }
            .firstOrNull()
    }

    private fun extensionScore(url: String): Int {
        val extension = url.substringBefore('?').substringAfterLast('.', "").lowercase()
        val index = extensions.indexOf(extension)
        return if (index < 0) extensions.size + 1 else index
    }

    private fun resolve(base: String, candidate: String?): String? {
        if (candidate.isNullOrBlank()) return null
        return try {
            val resolved = URI(base).resolve(candidate.trim()).toString()
            resolved.takeIf { it.startsWith("http", ignoreCase = true) }
        } catch (_: Throwable) {
            null
        }
    }

    private fun fetchText(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 6000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "text/html,application/xhtml+xml,*/*")
                setRequestProperty("Accept-Encoding", "identity")
            }
            if (connection.responseCode !in 200..399) return null
            val bytes = connection.inputStream.use { input ->
                val buffer = ByteArray(MAX_HTML_BYTES)
                var length = 0
                while (length < buffer.size) {
                    val read = input.read(buffer, length, buffer.size - length)
                    if (read <= 0) break
                    length += read
                }
                buffer.copyOf(length)
            }
            String(bytes, Charsets.UTF_8)
        } catch (_: Throwable) {
            null
        } finally {
            try {
                connection?.disconnect()
            } catch (_: Throwable) {
            }
        }
    }
}
