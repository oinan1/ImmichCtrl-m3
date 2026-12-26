package com.oinanleo.immichctrl.m3.ui.components

import com.oinanleo.immichctrl.m3.ui.components.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.ui.text.font.FontWeight
import com.oinanleo.immichctrl.m3.ui.theme.CtrlColors
import com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.nav.YouRoute
import com.oinanleo.immichctrl.m3.ui.theme.Gutter
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.fillMaxSize
import com.oinanleo.immichctrl.m3.R

// ---------- Top bars ----------

/** Top bar for pushed screens: the square back button and a title in the system font. No fill. */
@Composable
fun ScreenTopBar(
    title: String,
    showBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val nav = LocalNavigator.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .statusBarsPadding()
            .padding(start = Gutter, end = 8.dp, top = 8.dp, bottom = 8.dp)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val openRail = LocalOpenRail.current
        if (LocalIsTopLevel.current) {
            // 顶级页面（滑轨目的地）：只显示汉堡，不显示返回键；导航栏展开时汉堡在导航栏顶部，此处留空。
            if (openRail != null) {
                CtrlSquareButton(Icons.Outlined.Menu, stringResource(R.string.menu), onClick = openRail)
                Spacer(Modifier.width(14.dp))
            }
        } else if (showBack) {
            // 二级详情页：返回键，正常返回所属顶级页面。
            CtrlSquareButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), onClick = nav::back)
            Spacer(Modifier.width(14.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

/** 打开侧边栏轨道的回调；非 null 表示当前用侧边栏导航（标题栏左侧显示菜单按钮）。 */
val LocalOpenRail = compositionLocalOf<(() -> Unit)?> { null }

/** 平板横屏常驻导航模式：为 true 时内容区右上角不显示头像/云同步（这些入口已进左侧导航栏）。 */
val LocalWideRail = compositionLocalOf { false }

/** 当前页面是否是滑轨中的顶级目的地：为 true 时标题栏不显示返回键（用汉堡切换），false 时显示返回键（二级详情页）。 */
val LocalIsTopLevel = compositionLocalOf { false }

/** A main tab's header: the IMMICH/CTRL wordmark with your profile picture, then the tab's big title. */
@Composable
fun TabTitle(
    title: String,
    modifier: Modifier = Modifier,
    padded: Boolean = true,
    showProfile: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val openRail = LocalOpenRail.current
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(start = if (padded) Gutter else 0.dp, end = if (padded) Gutter else 0.dp, top = 12.dp, bottom = 8.dp)) {
        CtrlTopBar(
            title = title,
            titleStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
            titleColor = MaterialTheme.colorScheme.onSurface,
            trailing = {
                trailing()
                if (openRail == null && !LocalWideRail.current && showProfile) ProfileButton()
            },
        )
    }
}

/**
 * The signed-in user's Immich picture in the series' square profile button: the picture when there is one,
 * otherwise the initial. Tapping it opens the You page (not in read-only mode).
 */
@Composable
fun ProfileButton() {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val session by c.sessions.active.collectAsStateWithLifecycle()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val acc = session?.account
    if (acc == null) {
        // Photos on this phone without a server: the picture opens Settings (there is no account page).
        if (settings.phoneOnly) {
            CtrlAvatarButton(stringResource(R.string.settings), onClick = { nav.navigate(com.oinanleo.immichctrl.m3.ui.nav.SettingsRoute) }) {
                Box(Modifier.fillMaxSize().background(CtrlColors.Surface), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.PhoneAndroid, null, Modifier.size(22.dp), tint = CtrlColors.Text)
                }
            }
        }
        return
    }
    CtrlAvatarButton(stringResource(R.string.you), onClick = { if (!settings.readOnly) nav.navigate(YouRoute) }) {
        ProfileAvatar(acc.userId, acc.name)
    }
}

/** The series profile picture: the Immich picture over the initial, filling its (square) parent. */
@Composable
fun ProfileAvatar(userId: String, name: String, modifier: Modifier = Modifier.fillMaxSize()) {
    val c = LocalContext.current.container
    Box(modifier.background(CtrlColors.Surface), contentAlignment = Alignment.Center) {
        val initial = name.trim().take(2).uppercase()
        if (initial.isEmpty()) {
            Icon(Icons.Outlined.AccountCircle, null, Modifier.size(22.dp), tint = CtrlColors.Text)
        } else {
            Text(initial, style = MaterialTheme.typography.labelLarge, color = CtrlColors.Text)
        }
        AsyncImage(
            model = c.api.profileImageUrl(userId, null),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

// ---------- Grouped lists (settings, profile, admin) ----------

/**
 * A card of related rows with a mono section label above it. Rows draw a hairline at their top; the first one
 * sits under the card's own border.
 */
private val CardGroupCorner = 20.dp
private val CardGroupInnerCorner = 4.dp
private val CardGroupItemSpacing = 2.dp

/** 列表行前带圆形底色的图标（照搬 RikkaHub CardGroupIcon）。 */
@Composable
fun CardGroupIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    val animatedContainerColor by animateColorAsState(containerColor, label = "icon-bg")
    val animatedContentColor by animateColorAsState(contentColor, label = "icon-fg")
    Box(modifier.size(40.dp).background(animatedContainerColor, CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(20.dp), tint = animatedContentColor)
    }
}

@Composable
fun Group(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    padded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 照搬 RikkaHub CardGroup：行自带背景、2dp 间距，首尾行被父级 20dp 圆角裁剪
    Column(modifier.fillMaxWidth().padding(horizontal = if (padded) Gutter else 0.dp, vertical = 8.dp)) {
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(CardGroupCorner)),
            verticalArrangement = Arrangement.spacedBy(CardGroupItemSpacing),
            content = content,
        )
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
            )
        }
    }
}


@Composable
fun GroupRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = CtrlColors.Muted,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    subtitleMaxLines: Int = 3,
    trailing: (@Composable () -> Unit)? = null,
) {
    // 照搬 RikkaHub CardGroup 行：按压时圆角从 4dp 涨到 20dp，行「浮」起来
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(if (isPressed) CardGroupCorner else CardGroupInnerCorner, label = "row-corner")
    ListItem(
        headlineContent = { Text(title, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        supportingContent = if (!subtitle.isNullOrBlank()) {
            {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else null,
        leadingContent = if (icon != null) {
            {
                CardGroupIcon(
                    icon,
                    contentColor = if (iconTint == CtrlColors.Muted) MaterialTheme.colorScheme.onSecondaryContainer else iconTint,
                )
            }
        } else null,
        trailingContent = trailing ?: if (showChevron) {
            { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else null,
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceBright,
            headlineColor = titleColor,
            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(corner))
            .then(
                if (onClick != null) Modifier.clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onClick)
                else Modifier
            ),
    )
}


@Composable
fun GroupSwitch(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    GroupRow(title, subtitle, icon, onClick = if (enabled) ({ onChange(!checked) }) else null, subtitleMaxLines = Int.MAX_VALUE) {
        CtrlSwitch(checked, onCheckedChange = onChange, enabled = enabled)
    }
}

/** 连成一排、铺满整行的按钮组（多选一/多选多通用）；未选中灰底、选中主色，与背景区分。 */
@Composable
fun ConnectedButtonGroup(
    options: List<Pair<String, Boolean>>,
    modifier: Modifier = Modifier,
    onPick: (Int) -> Unit,
) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, (label, checked) ->
            ToggleButton(
                checked = checked,
                onCheckedChange = { onPick(index) },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.weight(1f),
            ) { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
fun <T> GroupChoice(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    icon: ImageVector? = null,
    fallbackLabel: String = "",
    onPick: (T) -> Unit,
) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, title, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.height(10.dp))
        ConnectedButtonGroup(options.map { it.second to (it.first == selected) }) { index ->
            onPick(options[index].first)
        }
    }
}

@Composable
fun <T> ChoiceSheet(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    onDismiss: () -> Unit,
    onPick: (T) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = CtrlColors.Surface, shape = CtrlShapes.Sheet) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
        LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(options, key = { it.second }) { (value, label) ->
                val isSel = value == selected
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(value) }.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (isSel) Icon(Icons.Outlined.Check, stringResource(R.string.selected), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

// ---------- Buttons ----------

/** The one main action on a screen. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    // 照官方 ButtonWithAnimatedShapeSample / ButtonWithIconSample：AnimatedShape 胶囊 + 官方图标尺寸与间距
    Button(onClick = onClick, enabled = enabled, modifier = modifier, shapes = ButtonDefaults.shapes()) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.iconSizeFor(ButtonDefaults.MinHeight)),
            )
            Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(ButtonDefaults.MinHeight)))
        }
        Text(text)
    }
}

/** Circular secondary action with a short label underneath. */
@Composable
fun RoundAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.widthIn(min = 64.dp).clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CtrlShapes.Button)
                .background(if (active) CtrlColors.Accent else CtrlColors.Surface)
                .border(1.dp, if (active) CtrlColors.Accent else CtrlColors.ControlBorder, CtrlShapes.Button),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, label, Modifier.size(20.dp), tint = if (active) CtrlColors.OnAccent else CtrlColors.Text)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) CtrlColors.AccentText else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

// ---------- Text helpers ----------

/** Facts about an item laid out with space between them instead of separator characters. */
@Composable
fun MetaRow(parts: List<String>, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    val visible = parts.filter { it.isNotBlank() }
    if (visible.isEmpty()) return
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        visible.forEach { Text(it, style = MaterialTheme.typography.labelLarge, color = color) }
    }
}
