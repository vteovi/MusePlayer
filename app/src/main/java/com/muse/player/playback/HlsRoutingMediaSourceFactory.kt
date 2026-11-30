package com.muse.player.playback

import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MediaSourceFactory
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy

/**
 * 把 HLS 播放列表交给专用 HlsMediaSource：
 * - 使用自定义解析器，按跳转后的真实地址解析相对分片，源站换 CDN 也能播
 * - HLS 不走磁盘缓存，避免直播播放列表被缓存后不再刷新，导致播一会儿就停
 */
@OptIn(UnstableApi::class)
class HlsRoutingMediaSourceFactory(
    private val defaultFactory: MediaSourceFactory,
    private val hlsFactory: HlsMediaSource.Factory
) : MediaSourceFactory {

    override fun createMediaSource(mediaItem: MediaItem): MediaSource =
        if (isHls(mediaItem)) hlsFactory.createMediaSource(mediaItem)
        else defaultFactory.createMediaSource(mediaItem)

    override fun setDrmSessionManagerProvider(provider: DrmSessionManagerProvider): MediaSourceFactory {
        defaultFactory.setDrmSessionManagerProvider(provider)
        hlsFactory.setDrmSessionManagerProvider(provider)
        return this
    }

    override fun setLoadErrorHandlingPolicy(policy: LoadErrorHandlingPolicy): MediaSourceFactory {
        defaultFactory.setLoadErrorHandlingPolicy(policy)
        hlsFactory.setLoadErrorHandlingPolicy(policy)
        return this
    }

    override fun getSupportedTypes(): IntArray = defaultFactory.supportedTypes

    private fun isHls(mediaItem: MediaItem): Boolean {
        val configuration = mediaItem.localConfiguration ?: return false
        if (configuration.mimeType == MimeTypes.APPLICATION_M3U8) return true
        val path = configuration.uri.path?.lowercase() ?: return false
        return path.endsWith(".m3u8") || path.endsWith(".m3u")
    }
}
