package com.oinanleo.immichctrl.m3.ui.components
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.sp
import com.oinanleo.immichctrl.m3.R
import com.oinanleo.immichctrl.m3.ui.components.glass

import androidx.compose.ui.draw.shadow
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.oinanleo.immichctrl.m3.ui.nav.TabItem
import com.oinanleo.immichctrl.m3.ui.theme.CtrlColors
import com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes
import com.oinanleo.immichctrl.m3.ui.theme.CtrlType

// Ctrl / Signal building blocks, shared by every screen.

/** "IMMICH/CTRL": the series wordmark, the slash in the accent. */
@Composable
fun CtrlWordmark(name: String = "IMMICH", modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(name.lowercase().replaceFirstChar { it.uppercase() } + "Ctrl", modifier = modifier, style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** A section label: JetBrains Mono, uppercase, wide tracking, muted. */
@Composable
fun CtrlLabel(text: String, modifier: Modifier = Modifier, color: Color = CtrlColors.Muted) {
    Text(text, style = CtrlType.Label, color = color, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** The main-screen top bar: wordmark on the left, optional [title] right of it, [trailing] controls on the right. */
@Composable
fun CtrlTopBar(
    title: String? = null,
    modifier: Modifier = Modifier,
    titleStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleSmall,
    titleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    leading: @Composable RowScope.() -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val openRail = LocalOpenRail.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 统一汉堡按钮：所有一级主页面（照片/搜索/相册/收藏…）共用同一个菜单按钮，
        // 位置、尺寸、间距完全一致；由根布局的 LocalOpenRail 决定是否显示。
        if (openRail != null) {
            CtrlSquareButton(Icons.Outlined.Menu, stringResource(R.string.menu), onClick = openRail, accent = true)
        }
        leading()
        if (title != null) {
            Text(
                title,
                style = titleStyle,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

/** 44dp square control (back, close, quick actions): surface fill, 14dp corners, hairline border. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CtrlSquareButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    accent: Boolean = false,
    content: (@Composable () -> Unit)? = null,
) {
    if (accent) {
        // 导航按钮（汉堡/返回/退出）：用主题色 primary 填充，图标 onPrimary。
        FilledTonalIconButton(
            onClick = onClick,
            modifier = modifier.size(44.dp),
            enabled = enabled,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            if (content != null) content() else Icon(icon, contentDescription, Modifier.size(24.dp))
        }
    } else {
        // 官方 FilledTonalIconButton 默认配色（去掉自定 tint/container）
        FilledTonalIconButton(
            onClick = onClick,
            modifier = modifier.size(44.dp),
            enabled = enabled,
        ) {
            if (content != null) content() else Icon(icon, contentDescription, Modifier.size(24.dp))
        }
    }
}


/**
 * The 44dp square profile button: the picture (or [initials]) on the surface, a hairline border and a
 * 10dp accent square in the corner while signed in.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CtrlAvatarButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    connected: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    picture: @Composable () -> Unit,
) {
    Box(modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .combinedClickable(role = Role.Button, onClick = onClick, onLongClick = onLongClick)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) { picture() }
        if (connected) {
            Badge(
                modifier = Modifier.align(Alignment.TopEnd).offset(x = (-2).dp, y = 2.dp),
                containerColor = CtrlColors.Accent,
            ) {}
        }
    }
}


/** A secondary card: surface, 1dp border, 22dp corners. */
@Composable
fun CtrlCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(vertical = 18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = CtrlShapes.Card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}


/** The one most important thing on a main screen: accent fill, near-black content, mono label row, giant number. */
@Composable
fun CtrlHeroCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    unit: String? = null,
    footer: String? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = CtrlType.Label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = CtrlColors.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (trailingLabel != null) {
                Text(trailingLabel, style = CtrlType.Label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, letterSpacing = 0.1.em), color = CtrlColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Text(
            buildAnnotatedString {
                append(value)
                if (unit != null) withStyle(SpanStyle(fontSize = CtrlType.Readout.fontSize * 0.44f)) { append(unit) }
            },
            style = CtrlType.Readout,
            color = CtrlColors.Text,
            maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = CtrlType.Readout.fontSize * 0.6f, maxFontSize = CtrlType.Readout.fontSize, stepSize = 1.sp),
        )
        if (footer != null) Text(footer, style = CtrlType.Mono, color = CtrlColors.Text.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** An 8dp square status dot with 2dp corners. */
@Composable
fun CtrlDot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(8.dp).clip(CtrlShapes.Dot).background(color))
}

/**
 * The series switch: a 52x32 rounded rectangle with a 24dp knob. On: accent track, near-black knob.
 * Off: dark track, grey knob. Announced as a switch.
 */
@Composable
fun CtrlSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = SwitchDefaults.colors()
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Filled.Check else Icons.Filled.Clear,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize),
                tint = if (checked) colors.checkedIconColor else colors.uncheckedIconColor,
            )
        },
    )
}


/** Wavy progress bar (Material 3 Expressive). Light fill by default; [accent] for the primary metric. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CtrlProgress(progress: () -> Float, modifier: Modifier = Modifier, accent: Boolean = false) {
    LinearWavyProgressIndicator(
        progress = progress,
        modifier = modifier.height(6.dp),
        color = if (accent) CtrlColors.Accent else CtrlColors.Text,
        trackColor = CtrlColors.ProgressTrack,
    )
}

/** Indeterminate version of [CtrlProgress]. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CtrlProgress(modifier: Modifier = Modifier, accent: Boolean = true) {
    LinearWavyProgressIndicator(
        modifier = modifier.height(6.dp),
        color = if (accent) CtrlColors.Accent else CtrlColors.Text,
        trackColor = CtrlColors.ProgressTrack,
    )
}

/** Text field colours: surface fill, hairline border, accent border and cursor when focused. Use with [OutlinedTextFieldDefaults.roundedShape]. */
@Composable
fun ctrlFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = CtrlColors.Surface,
    unfocusedContainerColor = CtrlColors.Surface,
    disabledContainerColor = CtrlColors.Surface,
    errorContainerColor = CtrlColors.Surface,
    focusedBorderColor = CtrlColors.AccentText,
    unfocusedBorderColor = CtrlColors.ControlBorder,
    disabledBorderColor = CtrlColors.CardBorder,
    cursorColor = CtrlColors.AccentText,
    focusedLabelColor = CtrlColors.AccentText,
    unfocusedLabelColor = CtrlColors.Muted,
    focusedLeadingIconColor = CtrlColors.Muted,
    unfocusedLeadingIconColor = CtrlColors.Muted,
    focusedTrailingIconColor = CtrlColors.Muted,
    unfocusedTrailingIconColor = CtrlColors.Muted,
    focusedPlaceholderColor = CtrlColors.Muted,
    unfocusedPlaceholderColor = CtrlColors.Muted,
)

/** A plain list row: 52dp min, 1dp top divider, leading mono meta, title, trailing mono status with a square dot. */
@Composable
fun CtrlListRow(
    title: String,
    modifier: Modifier = Modifier,
    meta: String? = null,
    status: String? = null,
    active: Boolean = true,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth()) {
        if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(CtrlColors.Divider))
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (meta != null) Text(meta, style = CtrlType.Mono, color = CtrlColors.Muted)
            Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (status != null) {
                val color = if (active) CtrlColors.AccentText else CtrlColors.Stopped
                Text(status.uppercase(), style = CtrlType.Label.copy(letterSpacing = 0.1.em), color = color)
                CtrlDot(color)
            }
        }
    }
}

/**
 * The floating bottom navigation: 64dp tall, 22dp corners, surface at 92%, hairline border.
 * The selected tab is an accent rectangle with icon and label; the others are muted icons.
 */
@Composable
fun CtrlBottomBar(
    items: List<TabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { i, item ->
            NavigationBarItem(
                selected = i == selectedIndex,
                onClick = { onSelect(i) },
                icon = { Icon(if (i == selectedIndex) item.selectedIcon else item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
            )
        }
    }
}


/** Space a floating [CtrlBottomBar] needs from the screen bottom, before the navigation bar inset. */
val CtrlBottomBarMargin: Dp = 12.dp

/** A hairline divider in the list colour. */
@Composable
fun CtrlDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(CtrlColors.Divider))
}

/** Square-ish placeholder fill for full-size boxes. */
@Composable
fun CtrlFill(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(CtrlColors.Surface))
}

/** Material's AlertDialog in the series style: card surface, 26dp corners, hairline border. Same parameters. */
@Composable
fun CtrlAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier,
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = CtrlShapes.Hero,
        containerColor = CtrlColors.Surface,
        iconContentColor = CtrlColors.AccentText,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
        tonalElevation = 0.dp,
    )
}

/**
 * Popup menu in the series style: flat card surface, 16dp corners, 1dp border, no shadow or tonal tint (Material's
 * shadow draws as a grey box inside the popup window). Same parameters as material3's DropdownMenu.
 */
@Composable
fun CtrlDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: androidx.compose.ui.unit.DpOffset = androidx.compose.ui.unit.DpOffset(0.dp, 0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.compose.material3.DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        shape = RoundedCornerShape(16.dp),
        containerColor = CtrlColors.Surface,
        tonalElevation = 3.dp,
        content = content,
    )
}


/** Menu item colours from the current palette: text, muted icons, disabled grey. */
@Composable
fun ctrlMenuItemColors(): androidx.compose.material3.MenuItemColors = androidx.compose.material3.MenuDefaults.itemColors(
    textColor = CtrlColors.Text,
    leadingIconColor = CtrlColors.Muted,
    trailingIconColor = CtrlColors.Muted,
    disabledTextColor = CtrlColors.Stopped,
    disabledLeadingIconColor = CtrlColors.Stopped,
    disabledTrailingIconColor = CtrlColors.Stopped,
)
