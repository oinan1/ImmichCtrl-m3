package com.oinanleo.immichctrl.m3.ui.library

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.ui.components.MessageView
import com.oinanleo.immichctrl.m3.ui.components.ScreenTopBar
import com.oinanleo.immichctrl.m3.ui.components.countLabel
import com.oinanleo.immichctrl.m3.ui.components.formatBytes
import com.oinanleo.immichctrl.m3.ui.components.toast
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.photos.SelectionContext
import com.oinanleo.immichctrl.m3.ui.photos.SourceGrid
import com.oinanleo.immichctrl.m3.ui.photos.rememberList
import com.oinanleo.immichctrl.m3.ui.theme.Gutter
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource
import com.oinanleo.immichctrl.m3.Strings
import com.oinanleo.immichctrl.m3.R

/** An album saved on the phone; works without a connection. */
@Composable
fun OfflineAlbumScreen(albumId: String) {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val albums by c.offline.albums.collectAsStateWithLifecycle()
    val album = albums.firstOrNull { it.albumId == albumId }
    val source = rememberList("offline:$albumId") { c.offline.assets(albumId) }
    LaunchedEffect(album?.updatedAt) { source.refresh(silent = true) }
    SourceGrid(
        source,
        SelectionContext.SHARED,
        selectable = false,
        topBar = {
            ScreenTopBar(album?.name ?: stringResource(R.string.offline_album)) {
                IconButton(onClick = {
                    c.offline.sync(albumId, album?.name ?: "album")
                    c.toast(Strings.str(R.string.updating_the_offline_copy))
                }) { Icon(Icons.Outlined.Sync, stringResource(R.string.update)) }
                IconButton(onClick = { c.offline.remove(albumId); nav.back() }) { Icon(Icons.Outlined.Delete, stringResource(R.string.remove_offline_copy)) }
            }
        },
        header = {
            item(key = "offline-header") {
                Text(
                    if (album == null) stringResource(R.string.not_saved) else listOfNotNull(
                        countLabel(album.count, R.plurals.count_items),
                        formatBytes(c.offline.bytes(albumId)),
                        if (album.updatedAt > 0) stringResource(R.string.offline_updated, DateTimeFormatter.ofPattern("d MMM, HH:mm").format(Instant.ofEpochMilli(album.updatedAt).atZone(ZoneId.systemDefault()))) else stringResource(R.string.saving),
                    ).joinToString(Strings.str(R.string.list_separator_wide)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Gutter, vertical = 8.dp),
                )
            }
        },
        empty = { MessageView(Icons.Outlined.CloudOff, stringResource(R.string.saving), stringResource(R.string.the_photos_appear_here_as_they)) },
    )
}
