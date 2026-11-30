package com.muse.player.playback.network

import android.net.Uri
import java.util.concurrent.ConcurrentHashMap

/**
 * 记录 HTTP 请求跳转后的真实地址。
 * 播放列表刷新仍然请求原始地址（这样每次都能拿到新的临时 token），
 * 但解析列表里的相对分片时要用跳转后的地址作为基准。
 */
object PlaylistRedirects {
    private const val MAX_ENTRIES = 64
    private val resolved = ConcurrentHashMap<String, String>()

    fun record(requested: Uri, finalUri: Uri?) {
        if (finalUri == null) return
        val key = requested.toString()
        val value = finalUri.toString()
        if (key == value) return
        if (resolved.size >= MAX_ENTRIES) resolved.clear()
        resolved[key] = value
    }

    fun baseFor(requested: Uri): Uri? = resolved[requested.toString()]?.let(Uri::parse)
}
