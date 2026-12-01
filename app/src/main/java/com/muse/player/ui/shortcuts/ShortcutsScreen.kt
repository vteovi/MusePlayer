package com.muse.player.ui.shortcuts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val GROUPS = listOf(
    "画面" to listOf(
        "左右滑动" to "调节播放进度（直播不可用）",
        "双击中央" to "暂停 / 继续播放",
        "双击两侧" to "快退 / 快进，秒数可在设置中调整（直播不可用）",
        "左侧上下滑动" to "调节亮度",
        "右侧上下滑动" to "调节音量",
        "双指缩放" to "放大 / 缩小画面",
        "长按画面上下滑动" to "临时加速 / 减速播放（需在设置中开启，默认关闭）"
    ),
    "播放控制按钮" to listOf(
        "倍速按钮（1x）" to "长按后左右滑动，增减播放速度",
        "画面比例按钮" to "长按后上滑，逐个切换画面比例",
        "字幕按钮" to "长按后左右滑动，调节字幕延迟",
        "音轨按钮" to "长按后上滑，切换音轨",
        "旋转按钮" to "点按切换屏幕方向；长按交换宽高（仅旋转画面）",
        "锁定按钮" to "锁定屏幕控件，并冻结当前画面方向"
    ),
    "列表" to listOf(
        "长按视频 / 文件夹" to "打开更多操作菜单",
        "长按历史记录" to "复制播放地址"
    )
)

/** 快捷操作说明列表，设置页与播放页共用同一份内容 */
@Composable
fun ShortcutsContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        GROUPS.forEachIndexed { index, (title, items) ->
            if (index > 0) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            items.forEach { (name, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortcutsScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                title = { Text("长按与手势快捷操作") }
            )
        }
    ) { innerPadding ->
        ShortcutsContent(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        )
    }
}

/** 播放页内使用的底部弹窗版本 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortcutsSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            text = "长按与手势快捷操作",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        ShortcutsContent(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = 8.dp)
        )
    }
}
