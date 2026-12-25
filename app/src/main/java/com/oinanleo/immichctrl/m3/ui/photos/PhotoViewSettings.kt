package com.oinanleo.immichctrl.m3.ui.photos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oinanleo.immichctrl.m3.R
import com.oinanleo.immichctrl.m3.Strings
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.settings.AppSettings
import com.oinanleo.immichctrl.m3.data.settings.PhotoLayout
import com.oinanleo.immichctrl.m3.ui.components.GroupChoice
import com.oinanleo.immichctrl.m3.ui.components.GroupSwitch
import com.oinanleo.immichctrl.m3.ui.components.ScreenTopBar
import com.oinanleo.immichctrl.m3.ui.theme.Gutter
import kotlinx.coroutines.launch
import java.time.DayOfWeek

private fun weekdayCn(d: DayOfWeek): String = when (d) {
    DayOfWeek.MONDAY -> "星期一"
    DayOfWeek.TUESDAY -> "星期二"
    DayOfWeek.WEDNESDAY -> "星期三"
    DayOfWeek.THURSDAY -> "星期四"
    DayOfWeek.FRIDAY -> "星期五"
    DayOfWeek.SATURDAY -> "星期六"
    DayOfWeek.SUNDAY -> "星期日"
}

private fun joinLocations(list: List<String>): String = when (list.size) {
    0 -> ""
    1 -> list[0]
    2 -> list[0] + "和" + list[1]
    else -> list.joinToString("、")
}

/** 悬浮在照片网格顶部的深色胶囊：第一行日期，第二行地点。点击选中/取消该分组。 */
@Composable
fun DateLocationPill(
    section: GridSection,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val dateText = section.date?.let {
        "${it.year}年${it.monthValue}月${it.dayOfMonth}日${weekdayCn(it.dayOfWeek)}"
    } ?: "${section.year}年${section.month}月"
    val location = joinLocations(section.cities)
    AnimatedContent(
        targetState = dateText to location,
        transitionSpec = {
            (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 2 })
                .togetherWith(fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 2 })
        },
        label = "date-location-pill",
        modifier = modifier,
    ) { (d, l) ->
        Column(
            Modifier
                .clip(CircleShape)
                .background(if (selected) Color(0xE63A3A3C) else Color(0xCC1C1B1F))
                .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(d, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            if (l.isNotEmpty()) {
                Text(
                    l,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 右侧三个点按钮，进入照片视图设置。 */
@Composable
fun MoreOptionsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0xCC1C1B1F))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.MoreVert, stringResource(R.string.more), tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

/** 照片视图设置页：布局 + 5 个开关。 */
@Composable
fun PhotoViewSettingsScreen(onBack: () -> Unit) {
    val c = LocalContext.current.container
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    fun set(f: (AppSettings) -> AppSettings) = scope.launch { c.settings.update(f) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenTopBar(
            stringResource(R.string.photo_view),
            showBack = false,
            actions = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
            },
        )
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 8.dp)) {
            GroupChoice(
                title = stringResource(R.string.layout),
                options = PhotoLayout.entries.map { it to it.label },
                selected = settings.photoLayout,
                onPick = { set { s -> s.copy(photoLayout = it) } },
            )
            GroupSwitch(stringResource(R.string.stack_similar), checked = settings.stackSimilar) { set { s -> s.copy(stackSimilar = it) } }
            GroupSwitch(stringResource(R.string.show_grid_dates), checked = settings.showGridDates) { set { s -> s.copy(showGridDates = it) } }
            GroupSwitch(stringResource(R.string.highlight_photos), checked = settings.highlightPhotos) { set { s -> s.copy(highlightPhotos = it) } }
            GroupSwitch(stringResource(R.string.show_shimmer), checked = settings.showShimmer) { set { s -> s.copy(showShimmer = it) } }
            GroupSwitch(stringResource(R.string.dynamic_preview), checked = settings.dynamicPreview) { set { s -> s.copy(dynamicPreview = it) } }
        }
    }
}
