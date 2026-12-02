package com.muse.player.util

import java.net.URI

/**
 * 解析 M3U / M3U8 播放列表文件。
 *
 * 需要区分两种完全不同的东西：
 * - HLS 切片清单（含 #EXT-X-* 标签）：应当整体交给播放器播放，不能展开成队列；
 * - 普通播放列表（一条条媒体地址）：展开成播放队列，逐条播放。
 */
object M3uPlaylist {

    data class Item(val uri: String, val title: String)

    /** 是否带 HLS 标签，带标签说明是切片清单而不是普通播放列表 */
    fun isHls(content: String): Boolean =
        content.lineSequence().any { it.trim().startsWith("#EXT-X-", ignoreCase = true) }

    /** 解析出列表中的媒体地址；相对路径按列表文件所在位置补全 */
    fun parse(content: String, baseUri: String): List<Item> {
        val items = mutableListOf<Item>()
        var pendingTitle: String? = null
        content.lineSequence().forEach { raw ->
            val line = raw.trim()
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    // #EXTINF:123,标题
                    pendingTitle = line.substringAfter(',', "").trim().ifBlank { null }
                }
                line.startsWith("#") -> Unit
                else -> {
                    resolve(baseUri, line)?.let { items += Item(it, pendingTitle.orEmpty()) }
                    pendingTitle = null
                }
            }
        }
        return items
    }

    private fun resolve(baseUri: String, line: String): String? {
        val path = line.substringBefore('#').trim()
        if (path.isEmpty()) return null
        return try {
            when {
                path.startsWith("http", ignoreCase = true) -> path
                path.startsWith("rtsp", ignoreCase = true) -> path
                path.startsWith("rtmp", ignoreCase = true) -> path
                path.startsWith("content://") -> path
                path.startsWith("file://") -> path
                path.startsWith("/") -> "file://$path"
                // Windows 绝对路径（C:\...）在手机上无法使用，直接跳过
                Regex("^[A-Za-z]:[\\\\/].*").matches(path) -> null
                baseUri.startsWith("http", ignoreCase = true) -> URI(baseUri).resolve(path).toString()
                else -> {
                    val basePath = if (baseUri.startsWith("file://")) {
                        URI(baseUri).path
                    } else {
                        baseUri
                    } ?: return null
                    val parent = basePath.substringBeforeLast('/', "")
                    "file://$parent/$path"
                }
            }
        } catch (_: Throwable) {
            null
        }
    }
}
