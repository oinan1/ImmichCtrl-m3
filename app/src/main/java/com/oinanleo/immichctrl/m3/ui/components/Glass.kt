package com.oinanleo.immichctrl.m3.ui.components

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 底部浮动条占据的高度。滚动界面把它加进底部内容留白，让最后一项能滚出浮动条范围。
 */
val LocalBottomClearance = compositionLocalOf { 0.dp }

/**
 * 标准 M3 浮动表面：实色 surfaceContainerHigh 圆角容器。无毛玻璃、无发光、无描边。
 * 参数保留以兼容现有调用点。
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun Modifier.glass(shape: Shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp), elevation: Dp = 0.dp, tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainerHigh): Modifier =
    this
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
