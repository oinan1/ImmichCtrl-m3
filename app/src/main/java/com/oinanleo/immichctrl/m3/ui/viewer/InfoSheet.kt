package com.oinanleo.immichctrl.m3.ui.viewer

import androidx.compose.ui.text.style.TextOverflow
import com.oinanleo.immichctrl.m3.ui.components.ctrlFieldColors
import com.oinanleo.immichctrl.m3.ui.theme.CtrlShapes
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoAlbum
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.oinanleo.immichctrl.m3.container
import com.oinanleo.immichctrl.m3.data.api.Asset
import com.oinanleo.immichctrl.m3.data.api.AssetDto
import com.oinanleo.immichctrl.m3.data.api.Null
import com.oinanleo.immichctrl.m3.data.api.albums
import com.oinanleo.immichctrl.m3.data.api.asset
import com.oinanleo.immichctrl.m3.data.api.updateAsset
import com.oinanleo.immichctrl.m3.ui.components.ErrorView
import com.oinanleo.immichctrl.m3.ui.components.Load
import com.oinanleo.immichctrl.m3.ui.components.PersonFace
import com.oinanleo.immichctrl.m3.ui.components.SheetTitle
import com.oinanleo.immichctrl.m3.ui.components.formatBytes
import com.oinanleo.immichctrl.m3.ui.components.longDate
import com.oinanleo.immichctrl.m3.ui.components.rememberLoader
import com.oinanleo.immichctrl.m3.ui.components.runTask
import com.oinanleo.immichctrl.m3.ui.nav.LocalNavigator
import com.oinanleo.immichctrl.m3.ui.nav.TagRoute
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.oinanleo.immichctrl.m3.Strings
import com.oinanleo.immichctrl.m3.R

/** Everything Immich knows about a photo, with the description and rating editable by the owner. */
@Composable
fun InfoSheet(asset: Asset, onDismiss: () -> Unit, onEditDate: () -> Unit = {}, onEditLocation: () -> Unit = {}) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 600.dp) {
            // 平板：右侧信息栏，照片往左推、无遮罩（照片仍可交互）；栏内带关闭按钮
            Surface(
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.42f),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp),
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, stringResource(R.string.close), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    Box(Modifier.weight(1f)) { InfoSheetBody(asset, onDismiss, onEditDate, onEditLocation) }
                }
            }
        } else {
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                shape = CtrlShapes.Sheet,
            ) {
                InfoSheetBody(asset, onDismiss, onEditDate, onEditLocation)
            }
        }
    }
}

@Composable
private fun InfoSheetBody(asset: Asset, onDismiss: () -> Unit, onEditDate: () -> Unit, onEditLocation: () -> Unit) {
    val c = LocalContext.current.container
    if (asset.isLocalOnly || asset.id.startsWith("external:")) {
        LocalInfo(asset)
        return
    }
    val details = rememberLoader("info:${asset.id}") { c.api.asset(asset.id) }
    val albums = rememberLoader("info-albums:${asset.id}") { c.api.albums(assetId = asset.id) }
    when (val s = details.state) {
        is Load.Loading -> Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { CircularWavyProgressIndicator() }
        is Load.Err -> ErrorView(s.message) { details.reload() }
        is Load.Ok -> InfoContent(asset, s.value, albums.value.orEmpty().map { it.id to it.albumName }, onDismiss, onEditDate, onEditLocation)
    }
}

/** What's known about a photo that's only on this phone. */
@Composable
private fun LocalInfo(asset: Asset) {
    Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
        SheetTitle(stringResource(R.string.details), stringResource(R.string.only_on_this_phone_not_backed_up))
        val local = asset.localDateTime
        InfoRow(Icons.Outlined.CalendarToday, longDate(local.toLocalDate()), local.format(DateTimeFormatter.ofPattern("HH:mm")))
        InfoRow(
            Icons.Outlined.Image,
            asset.fileName ?: stringResource(R.string.photo),
            listOfNotNull(asset.fileSize?.let { formatBytes(it) }, asset.durationMs?.let { com.oinanleo.immichctrl.m3.ui.components.formatClock(it) }).joinToString(Strings.str(R.string.list_separator_wide)),
        )
    }
}

@Composable
private fun InfoContent(
    asset: Asset,
    d: AssetDto,
    albums: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onEditDate: () -> Unit,
    onEditLocation: () -> Unit,
) {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val focus = LocalFocusManager.current
    val mine = d.ownerId == c.me
    // Read-only mode: show details, offer no edits.
    val canEdit = mine && !c.settings.settings.value.readOnly
    val exif = d.exifInfo
    var description by remember(d.id) { mutableStateOf(exif?.description.orEmpty()) }
    var rating by remember(d.id) { mutableStateOf(exif?.rating ?: 0) }
    val original = exif?.description.orEmpty()

    fun saveDescription() {
        if (description == original) return
        c.runTask(Strings.str(R.string.description_saved)) { c.api.updateAsset(d.id, "description" to description) }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp)) {
        SheetTitle(stringResource(R.string.details), if (!mine) d.owner?.name?.let { Strings.str(R.string.shared_by, it) } else null)

        if (canEdit) {
            OutlinedTextField(
                description, { description = it },
                label = { Text(stringResource(R.string.description)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { saveDescription(); focus.clearFocus() }),
                maxLines = 4,
                shape = OutlinedTextFieldDefaults.roundedShape,
                colors = ctrlFieldColors(),
            )
            if (description != original) {
                Text(
                    stringResource(R.string.save),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp).clickable { saveDescription(); focus.clearFocus() },
                )
            }
            // Star rating, tap the same star again to clear.
            Row(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                for (i in 1..5) {
                    Icon(
                        if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        pluralStringResource(R.plurals.stars, i, i),
                        tint = if (i <= rating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp).padding(4.dp).clickable {
                            val next = if (rating == i) 0 else i
                            rating = next
                            c.runTask { c.api.updateAsset(d.id, "rating" to if (next != 0) next else if (c.api.serverMajor < 3) 0 else Null) }
                        },
                    )
                }
            }
        } else if (!exif?.description.isNullOrBlank()) {
            Text(exif?.description.orEmpty(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
        }

        val local = asset.localDateTime
        InfoRow(
            Icons.Outlined.CalendarToday,
            longDate(local.toLocalDate()),
            listOfNotNull(local.format(DateTimeFormatter.ofPattern("HH:mm")), exif?.timeZone, if (canEdit) Strings.str(R.string.tap_to_change) else null).joinToString(Strings.str(R.string.list_separator_wide)),
            onClick = if (canEdit) onEditDate else null,
        )
        InfoRow(
            Icons.Outlined.Image,
            d.originalFileName,
            listOfNotNull(
                exif?.fileSizeInByte?.let { formatBytes(it) },
                if (exif?.exifImageWidth != null && exif.exifImageHeight != null) "${exif.exifImageWidth} × ${exif.exifImageHeight}" else null,
                exif?.exifImageWidth?.let { w -> exif.exifImageHeight?.let { h -> "%.1f MP".format(Locale.US, w * h / 1_000_000.0) } },
            ).joinToString(Strings.str(R.string.list_separator_wide)),
        )
        if (exif != null && (exif.make != null || exif.model != null)) {
            InfoRow(
                Icons.Outlined.CameraAlt,
                listOfNotNull(exif.make, exif.model).joinToString(" "),
                listOfNotNull(
                    exif.lensModel,
                    exif.fNumber?.let { "ƒ/%.1f".format(Locale.US, it) },
                    exif.exposureTime?.let { "${it}s" },
                    exif.focalLength?.let { "%.0f mm".format(Locale.US, it) },
                    exif.iso?.let { Strings.str(R.string.iso, it) },
                ).joinToString(Strings.str(R.string.list_separator_wide)),
            )
        }
        val lat = exif?.latitude
        val lon = exif?.longitude
        if (canEdit && lat == null) {
            InfoRow(Icons.Outlined.Place, stringResource(R.string.no_location), stringResource(R.string.tap_to_add_one), onClick = onEditLocation)
        }
        if (lat != null && lon != null) {
            MiniMap(lat, lon, Modifier.padding(horizontal = 24.dp, vertical = 8.dp).fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.medium))
        }
        if (canEdit && lat != null) {
            Text(
                stringResource(R.string.change_location),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 2.dp).clickable(onClick = onEditLocation),
            )
        }
        if (exif?.city != null || lat != null) {
            InfoRow(
                Icons.Outlined.Place,
                listOfNotNull(exif?.city, exif?.state, exif?.country).joinToString(", ").ifBlank { Strings.str(R.string.location) },
                if (lat != null && lon != null) Strings.str(R.string.coords_open_in_maps, "%.5f".format(Locale.US, lat), "%.5f".format(Locale.US, lon)) else null,
                onClick = if (lat != null && lon != null) {
                    {
                        runCatching {
                            com.oinanleo.immichctrl.m3.data.security.expectAppReturn(context)
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lon?q=$lat,$lon")))
                        }
                    }
                } else null,
            )
        }

        val people = d.people.orEmpty().filter { !it.isHidden }
        if (people.isNotEmpty()) {
            Section(stringResource(R.string.people))
            FlowRow(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                people.forEach { p ->
                    Column(
                        Modifier.width(72.dp).clickable { onDismiss(); nav.person(p.id) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PersonFace(p.id, p.updatedAt, Modifier.size(56.dp))
                        Text(p.name.ifBlank { Strings.str(R.string.unnamed) }, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (albums.isNotEmpty()) {
            Section(stringResource(R.string.in_albums))
            FlowRow(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                albums.forEach { (id, name) ->
                    AssistChip(onClick = { onDismiss(); nav.album(id) }, label = { Text(name) }, leadingIcon = { Icon(Icons.Outlined.PhotoAlbum, null, Modifier.size(18.dp)) })
                }
            }
        }
        val tags = d.tags.orEmpty()
        if (tags.isNotEmpty()) {
            Section(stringResource(R.string.tags))
            FlowRow(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.forEach { t ->
                    AssistChip(onClick = { onDismiss(); nav.navigate(TagRoute(t.id, t.value)) }, label = { Text(t.value) }, leadingIcon = { Icon(Icons.Outlined.Sell, null, Modifier.size(18.dp)) })
                }
            }
        }
        if (d.owner != null || !mine) {
            InfoRow(Icons.Outlined.Person, if (mine) stringResource(R.string.you) else d.owner?.name ?: stringResource(R.string.someone_else), if (mine) stringResource(R.string.owner) else listOfNotNull(Strings.str(R.string.owner), d.owner?.email).joinToString(Strings.str(R.string.list_separator_wide)))
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun InfoRow(icon: ImageVector, title: String, subtitle: String?, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
