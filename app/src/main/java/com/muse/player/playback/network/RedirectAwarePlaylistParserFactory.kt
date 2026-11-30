package com.muse.player.playback.network

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.hls.playlist.HlsMediaPlaylist
import androidx.media3.exoplayer.hls.playlist.HlsMultivariantPlaylist
import androidx.media3.exoplayer.hls.playlist.HlsPlaylist
import androidx.media3.exoplayer.hls.playlist.HlsPlaylistParser
import androidx.media3.exoplayer.hls.playlist.HlsPlaylistParserFactory
import androidx.media3.exoplayer.upstream.ParsingLoadable
import java.io.InputStream

/**
 * HLS 播放列表解析器：源站经常把播放列表 302 到其它 CDN，而列表里的分片是相对路径。
 * 播放器默认按请求地址解析相对路径，跳转后就会拼到错误域名上；
 * 这里在解析前把相对分片改写成跳转后的绝对地址。
 */
@OptIn(UnstableApi::class)
class RedirectAwarePlaylistParserFactory : HlsPlaylistParserFactory {

    override fun createPlaylistParser(): ParsingLoadable.Parser<HlsPlaylist> =
        RedirectAwarePlaylistParser(HlsPlaylistParser())

    override fun createPlaylistParser(
        multivariantPlaylist: HlsMultivariantPlaylist,
        mediaPlaylist: HlsMediaPlaylist?
    ): ParsingLoadable.Parser<HlsPlaylist> =
        RedirectAwarePlaylistParser(HlsPlaylistParser(multivariantPlaylist, mediaPlaylist))
}

@OptIn(UnstableApi::class)
private class RedirectAwarePlaylistParser(
    private val delegate: HlsPlaylistParser
) : ParsingLoadable.Parser<HlsPlaylist> {

    override fun parse(uri: Uri, inputStream: InputStream): HlsPlaylist {
        val text = inputStream.bufferedReader().use { it.readText() }
        val base = PlaylistRedirects.baseFor(uri)
        // 只改写媒体播放列表（分片）；主列表保持相对地址，让每个变体请求都重新跳转拿新 token
        val body = if (base != null && !text.contains("#EXT-X-STREAM-INF")) {
            rewriteRelativeUris(text, base)
        } else {
            text
        }
        return delegate.parse(uri, body.byteInputStream())
    }
}

private val URI_ATTRIBUTE = Regex("URI=\"([^\"]*)\"")

private fun rewriteRelativeUris(text: String, base: Uri): String {
    val builder = StringBuilder(text.length + 256)
    text.lineSequence().forEach { rawLine ->
        val line = rawLine.trim()
        if (line.isEmpty()) return@forEach
        if (line.startsWith("#")) {
            builder.append(
                URI_ATTRIBUTE.replace(line) { match ->
                    val value = match.groupValues[1]
                    "URI=\"${resolveAgainst(base, value) ?: value}\""
                }
            )
        } else {
            builder.append(resolveAgainst(base, line) ?: line)
        }
        builder.append('\n')
    }
    return builder.toString()
}

/** 把相对地址解析成绝对地址，已经是绝对地址或无法解析时返回 null */
private fun resolveAgainst(base: Uri, value: String): String? {
    if (Uri.parse(value).isAbsolute) return null
    val scheme = base.scheme ?: return null
    val authority = base.authority ?: return null
    val suffixIndex = value.indexOfFirst { it == '?' || it == '#' }
    val refPath = if (suffixIndex >= 0) value.substring(0, suffixIndex) else value
    val suffix = if (suffixIndex >= 0) value.substring(suffixIndex) else ""
    val dir = (base.path ?: "").substringBeforeLast('/', "")
    val path = if (refPath.startsWith("/")) refPath else "$dir/$refPath"
    return "$scheme://$authority$path$suffix"
}
