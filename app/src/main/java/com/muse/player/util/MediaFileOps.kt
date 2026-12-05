package com.muse.player.util

import android.app.RecoverableSecurityException
import android.content.ContentValues
import android.content.Context
import android.content.IntentSender
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.muse.player.data.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** 文件操作结果：已完成、失败，或需要用户在弹出的系统对话框里授权后再重试 */
sealed interface MediaOpResult {
    data class Done(val message: String) : MediaOpResult
    data class Failed(val message: String) : MediaOpResult

    /** [sender] 交给系统的授权对话框，用户在系统界面同意后执行 [retry] */
    data class NeedConsent(
        val sender: IntentSender,
        val retry: suspend () -> MediaOpResult
    ) : MediaOpResult
}

/**
 * 本地视频与文件夹的重命名 / 删除。
 * MediaStore 管理的文件走 ContentResolver，删除和修改非本应用创建的文件时
 * 系统会要求授权，此时返回 [MediaOpResult.NeedConsent] 由界面拉起系统对话框。
 */
object MediaFileOps {

    suspend fun renameVideo(context: Context, video: VideoItem, newName: String): MediaOpResult =
        withContext(Dispatchers.IO) {
            if (video.uri.scheme == "file") {
                // 系统隐藏目录里的视频不进 MediaStore，直接改文件
                val file = video.path?.let(::File)
                    ?: return@withContext MediaOpResult.Failed("找不到文件路径")
                renameFile(file, newName)
            } else {
                updateDisplayName(context, video.uri, newName)
            }
        }

    suspend fun deleteVideo(context: Context, video: VideoItem): MediaOpResult =
        withContext(Dispatchers.IO) {
            if (video.uri.scheme == "file") {
                val file = video.path?.let(::File)
                    ?: return@withContext MediaOpResult.Failed("找不到文件路径")
                deleteFile(file)
            } else {
                deleteMedia(context, video.uri)
            }
        }

    /** 重命名文件夹：文件系统操作，Android 11 起需要「所有文件访问权限」 */
    suspend fun renameFolder(
        context: Context,
        dirPath: String,
        newName: String,
        videoPaths: List<String>
    ): MediaOpResult = withContext(Dispatchers.IO) {
        val dir = File(dirPath)
        val target = dir.parentFile?.let { File(it, newName) }
            ?: return@withContext MediaOpResult.Failed("找不到文件夹路径")
        when {
            !dir.isDirectory -> MediaOpResult.Failed("文件夹不存在")
            target.exists() -> MediaOpResult.Failed("同名文件夹已存在")
            !dir.renameTo(target) ->
                MediaOpResult.Failed("重命名失败，请在设置中授予「所有文件访问权限」后重试")
            else -> {
                // 旧路径已不存在（扫描会移除记录），新路径重新加入媒体库
                val moved = videoPaths.map { path ->
                    target.absolutePath + path.removePrefix(dirPath)
                }
                rescan(context, videoPaths + moved)
                MediaOpResult.Done("文件夹已重命名为 $newName")
            }
        }
    }

    /** 删除文件夹及其全部内容：文件系统操作，Android 11 起需要「所有文件访问权限」 */
    suspend fun deleteFolder(
        context: Context,
        dirPath: String,
        videoPaths: List<String>
    ): MediaOpResult = withContext(Dispatchers.IO) {
        val dir = File(dirPath)
        if (!dir.exists()) return@withContext MediaOpResult.Failed("文件夹不存在")
        if (!dir.deleteRecursively()) {
            return@withContext MediaOpResult.Failed("删除失败，请在设置中授予「所有文件访问权限」后重试")
        }
        rescan(context, videoPaths)
        MediaOpResult.Done("文件夹已删除")
    }

    private fun renameFile(file: File, newName: String): MediaOpResult {
        if (!file.exists()) return MediaOpResult.Failed("文件不存在")
        val target = File(file.parentFile, newName)
        if (target.exists()) return MediaOpResult.Failed("同名文件已存在")
        if (!file.renameTo(target)) {
            return MediaOpResult.Failed("重命名失败，请在设置中授予「所有文件访问权限」后重试")
        }
        return MediaOpResult.Done("已重命名为 $newName")
    }

    private fun deleteFile(file: File): MediaOpResult {
        if (!file.exists()) return MediaOpResult.Failed("文件不存在")
        if (!file.delete()) {
            return MediaOpResult.Failed("删除失败，请在设置中授予「所有文件访问权限」后重试")
        }
        return MediaOpResult.Done("已删除")
    }

    private fun updateDisplayName(context: Context, uri: Uri, newName: String): MediaOpResult {
        return try {
            val rows = context.contentResolver.update(
                uri,
                ContentValues().apply { put(MediaStore.MediaColumns.DISPLAY_NAME, newName) },
                null,
                null
            )
            if (rows > 0) {
                MediaOpResult.Done("已重命名为 $newName")
            } else {
                MediaOpResult.Failed("重命名失败，文件可能已不存在")
            }
        } catch (e: SecurityException) {
            consentOrFail(e, "重命名") { updateDisplayName(context, uri, newName) }
        } catch (e: Exception) {
            MediaOpResult.Failed("重命名失败：${e.message ?: "未知错误"}")
        }
    }

    private fun deleteMedia(context: Context, uri: Uri): MediaOpResult {
        return try {
            val rows = context.contentResolver.delete(uri, null, null)
            if (rows > 0) MediaOpResult.Done("已删除") else MediaOpResult.Failed("删除失败，文件可能已不存在")
        } catch (e: SecurityException) {
            consentOrFail(e, "删除") { deleteMedia(context, uri) }
        } catch (e: Exception) {
            MediaOpResult.Failed("删除失败：${e.message ?: "未知错误"}")
        }
    }

    /** 系统抛出可恢复的权限异常时转成「等用户授权后重试」 */
    private fun consentOrFail(
        error: SecurityException,
        action: String,
        retry: suspend () -> MediaOpResult
    ): MediaOpResult {
        val sender = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (error as? RecoverableSecurityException)?.userAction?.actionIntent?.intentSender
        } else {
            null
        }
        return if (sender != null) {
            MediaOpResult.NeedConsent(sender, retry)
        } else {
            MediaOpResult.Failed("$action 需要「所有文件访问权限」，请在设置中开启后重试")
        }
    }

    private fun rescan(context: Context, paths: List<String>) {
        val valid = paths.filter { it.isNotBlank() }
        if (valid.isEmpty()) return
        try {
            MediaScannerConnection.scanFile(context, valid.toTypedArray(), null, null)
        } catch (_: Exception) {
            // 重新索引失败不影响文件本身已完成的修改
        }
    }
}
