package com.muse.player.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MediaSourceFactory
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.SingleSampleMediaSource
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy

/**
 * 把 HLS 播放列表交给专用 HlsMediaSource：
 * - 使用自定义解析器，按跳转后的真实地址解析相对分片，源站换 CDN 也能播
 * - HLS 不走磁盘缓存，避免直播播放列表被缓存后不再刷新，导致播一会儿就停
 */
@OptIn(UnstableApi::class)
class HlsRoutingMediaSourceFactory(
    private val defaultFactory: MediaSourceFactory,
    private val hlsFactory: HlsMediaSource.Factory,
    private val dataSourceFactory: DataSource.Factory
) : MediaSourceFactory {

    override fun createMediaSource(mediaItem: MediaItem): MediaSource {
        if (!isHls(mediaItem)) return defaultFactory.createMediaSource(mediaItem)
        // 直播窗口往往很短（有的源只有 3 个分片、约 30 秒），默认按 3 个分片宽度对齐直播边缘
        // 会正好落在窗口起点，稍一卡顿就掉出窗口；这里靠近直播边缘一点
        val withLiveConfig = mediaItem.buildUpon()
            .setLiveConfiguration(LIVE_CONFIGURATION)
            .build()
        val hlsSource = hlsFactory.createMediaSource(withLiveConfig)
        // HlsMediaSource 只读播放列表，不会加载外挂字幕配置，需要自己合并进来
        val subtitles = mediaItem.localConfiguration?.subtitleConfigurations.orEmpty()
        if (subtitles.isEmpty()) return hlsSource
        val subtitleSources = subtitles.map { config ->
            SingleSampleMediaSource.Factory(dataSourceFactory)
                .createMediaSource(config, C.TIME_UNSET)
        }
        return MergingMediaSource(hlsSource, *subtitleSources.toTypedArray())
    }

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

    private companion object {
        /** 距离直播边缘保留约 10 秒（1 个分片），窗口只有 30 秒时也不至于掉出窗口 */
        val LIVE_CONFIGURATION: MediaItem.LiveConfiguration =
            MediaItem.LiveConfiguration.Builder()
                .setTargetOffsetMs(10_000)
                .setMinPlaybackSpeed(0.95f)
                .setMaxPlaybackSpeed(1.05f)
                .build()
    }
}
