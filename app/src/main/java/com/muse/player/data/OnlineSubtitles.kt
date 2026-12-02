package com.muse.player.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream

/** 在线字幕来源 */
enum class OnlineSubtitleSource(val label: String) {
    OPEN_SUBTITLES("OpenSubtitles"),
    XUNLEI("迅雷")
}

/** 在线字幕搜索结果 */
data class OnlineSubtitle(
    val fileName: String,
    val languageId: String,
    val languageName: String,
    val format: String,
    val downloadUrl: String,
    val downloads: Int,
    val source: OnlineSubtitleSource = OnlineSubtitleSource.OPEN_SUBTITLES
)

/**
 * 在线字幕搜索与下载，数据来自 OpenSubtitles 的公开接口。
 * 只做搜索与下载，选中后由播放页加载到本地文件。
 */
object OnlineSubtitles {
    private const val USER_AGENT = "MusePlayer/2.8.0"
    private const val SEARCH_URL = "https://rest.opensubtitles.org/search/"
    private const val XUNLEI_URL = "https://api-shoulei-ssl.xunlei.com/oracle/subtitle"

    // Media3 / libVLC 都能直接吃这些格式，其余格式（如 MicroDVD .sub）不展示
    private val SUPPORTED_FORMATS = setOf("srt", "ass", "ssa", "vtt")

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    /** 按标题关键词搜索字幕，languageId 为空表示不限语言（迅雷来源不支持语言筛选） */
    suspend fun search(
        query: String,
        languageId: String,
        source: OnlineSubtitleSource
    ): List<OnlineSubtitle> = when (source) {
        OnlineSubtitleSource.OPEN_SUBTITLES -> searchOpenSubtitles(query, languageId)
        OnlineSubtitleSource.XUNLEI -> searchXunlei(query)
    }

    private suspend fun searchOpenSubtitles(
        query: String,
        languageId: String
    ): List<OnlineSubtitle> = withContext(Dispatchers.IO) {
        val keyword = query.trim()
        if (keyword.isEmpty()) return@withContext emptyList()
        val language = if (languageId.isBlank()) "" else "/sublanguageid-$languageId"
        val url = SEARCH_URL + "query-" + Uri.encode(keyword) + language
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("字幕搜索失败（${response.code}）")
            }
            parse(response.body?.string().orEmpty())
        }
    }

    /** 迅雷字幕库：返回直链，不区分语言，结果里带中英文片名 */
    private suspend fun searchXunlei(query: String): List<OnlineSubtitle> =
        withContext(Dispatchers.IO) {
            val keyword = query.trim()
            if (keyword.isEmpty()) return@withContext emptyList()
            val url = "$XUNLEI_URL?gcid=&cid=&name=" + Uri.encode(keyword)
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("迅雷字幕搜索失败（${response.code}）")
                }
                parseXunlei(response.body?.string().orEmpty())
            }
        }

    /** 下载选中的字幕，解压并统一转成 UTF-8 保存到应用目录 */
    suspend fun download(context: Context, subtitle: OnlineSubtitle): File =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(subtitle.downloadUrl)
                .header("User-Agent", USER_AGENT)
                .build()
            val data = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("字幕下载失败（${response.code}）")
                }
                val raw = response.body?.bytes() ?: throw IllegalStateException("字幕下载失败")
                // OpenSubtitles 的下载地址返回 gzip，个别地址直接返回字幕原文
                if (raw.size >= 2 && raw[0] == 0x1F.toByte() && raw[1] == 0x8B.toByte()) {
                    GZIPInputStream(raw.inputStream()).use { it.readBytes() }
                } else {
                    raw
                }
            }
            val text = decodeText(data)
            if (text.isBlank()) throw IllegalStateException("字幕内容为空")
            if (!looksLikeSubtitle(text, subtitle.format)) {
                throw IllegalStateException("下载到的不是有效字幕，请换一条试试")
            }

            val dir = File(context.filesDir, "online_subtitles").apply { mkdirs() }
            val safeName = subtitle.fileName
                .replace(Regex("[\\\\/:*?\"<>|]"), "_")
                .trim()
                .take(80)
                .ifBlank { "subtitle" }
            val base = safeName.substringBeforeLast('.', safeName)
            val file = File(dir, "$base.${subtitle.format}")
            file.writeText(text, Charsets.UTF_8)
            file
        }

    /** 根据当前视频标题猜一个搜索词：去掉扩展名、分辨率、编码等发行信息 */
    fun suggestQuery(title: String): String {
        var name = title.substringAfterLast('/').substringAfterLast('\\')
        name = name.replace(Regex("\\.[A-Za-z0-9]{2,4}$"), "")
        name = name.replace(Regex("[._]"), " ")
        name = name.replace(Regex("\\[[^\\]]*\\]|\\([^)]*\\)"), " ")
        name = name.replace(
            Regex(
                "(?i)\\b(2160p|1080p|720p|480p|4k|uhd|web[- ]?dl|webrip|bluray|blu-ray|" +
                    "bdrip|hdtv|x264|x265|h\\.?264|h\\.?265|hevc|avc|aac|ac3|dts|" +
                    "ddp?\\d?(\\.\\d)?|10bit|8bit|hdr|remux|proper|repack|extended)\\b"
            ),
            " "
        )
        return name.replace(Regex("\\s+"), " ").trim()
    }

    private fun parse(body: String): List<OnlineSubtitle> {
        val array = try {
            JSONArray(body)
        } catch (_: Exception) {
            return emptyList()
        }
        val results = ArrayList<OnlineSubtitle>(array.length())
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val link = item.optString("SubDownloadLink")
            if (link.isBlank()) continue
            val format = item.optString("SubFormat").lowercase()
            if (format !in SUPPORTED_FORMATS) continue
            val languageId = item.optString("SubLanguageID").lowercase()
            results += OnlineSubtitle(
                fileName = item.optString("SubFileName").ifBlank { "subtitle.$format" },
                languageId = languageId,
                languageName = languageLabel(languageId, item.optString("LanguageName")),
                format = format,
                downloadUrl = link,
                downloads = item.optString("SubDownloadsCnt").toIntOrNull() ?: 0
            )
        }
        return results.distinctBy { it.fileName + "|" + it.languageId }
    }

    private fun parseXunlei(body: String): List<OnlineSubtitle> {
        val root = try {
            JSONObject(body)
        } catch (_: Exception) {
            return emptyList()
        }
        val data = root.optJSONArray("data") ?: return emptyList()
        val results = ArrayList<OnlineSubtitle>(data.length())
        for (i in 0 until data.length()) {
            val item = data.optJSONObject(i) ?: continue
            val link = item.text("url")
            if (link.isBlank()) continue
            val format = item.text("ext").lowercase().ifBlank { "srt" }
            if (format !in SUPPORTED_FORMATS) continue
            val name = item.text("name").ifBlank { "subtitle.$format" }
            val extra = item.text("extra_name")
            val displayName = if (extra.isBlank()) name else "$name $extra"
            results += OnlineSubtitle(
                fileName = name,
                languageId = "",
                languageName = guessLanguage(displayName),
                format = format,
                downloadUrl = link,
                downloads = 0,
                source = OnlineSubtitleSource.XUNLEI
            )
        }
        return results.distinctBy { it.downloadUrl }
    }

    /** 迅雷接口里缺失的字段会返回字符串 "null"，统一按空处理 */
    private fun JSONObject.text(key: String): String =
        optString(key).takeUnless { it == "null" }.orEmpty()

    /** 粗查内容是否像字幕，避免把错误页当成字幕加载后什么也看不到 */
    private fun looksLikeSubtitle(text: String, format: String): Boolean = when (format) {
        "ass", "ssa" -> text.contains("[Script Info]", ignoreCase = true) ||
            text.contains("Dialogue:", ignoreCase = true)
        else -> text.contains("-->")
    }

    /** 迅雷接口不返回语言字段，只能按文件名里的中英文线索猜一下 */
    private fun guessLanguage(name: String): String = when {
        Regex("(?i)(cht|big5|繁|繁體)").containsMatchIn(name) -> "繁体中文"
        Regex("(?i)(chs|chi|简|簡|中字|中文|gb)").containsMatchIn(name) -> "简体中文"
        Regex("(?i)(\\beng\\b|english)").containsMatchIn(name) -> "英文"
        Regex("(?i)(\\bjpn\\b|japanese|日语|日文)").containsMatchIn(name) -> "日文"
        else -> ""
    }

    /** 常见语言显示为中文，其余沿用接口返回的语言名 */
    private fun languageLabel(id: String, fallback: String): String = when (id) {
        "chi" -> "简体中文"
        "zht" -> "繁体中文"
        "zhe" -> "中英双语"
        "eng" -> "英文"
        "jpn" -> "日文"
        "kor" -> "韩文"
        "fre", "fra" -> "法文"
        "ger", "deu" -> "德文"
        "spa" -> "西班牙文"
        "rus" -> "俄文"
        else -> fallback.ifBlank { id.uppercase() }
    }

    /** 字幕文件常见 UTF-8 / UTF-16 / GBK，统一解码成字符串后按 UTF-8 写入 */
    private fun decodeText(data: ByteArray): String {
        val text = when {
            data.size >= 2 && data[0] == 0xFF.toByte() && data[1] == 0xFE.toByte() ->
                String(data, 2, data.size - 2, Charsets.UTF_16LE)
            data.size >= 2 && data[0] == 0xFE.toByte() && data[1] == 0xFF.toByte() ->
                String(data, 2, data.size - 2, Charsets.UTF_16BE)
            else -> try {
                val decoder = Charsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                decoder.decode(ByteBuffer.wrap(data)).toString()
            } catch (_: Exception) {
                // 国内字幕常见 GBK / GB18030，转码后再交给播放器
                String(data, Charset.forName("GB18030"))
            }
        }
        return text.removePrefix("\uFEFF")
    }
}
