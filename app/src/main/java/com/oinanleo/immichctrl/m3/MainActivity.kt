package com.oinanleo.immichctrl.m3

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import android.window.BackEvent
import android.window.OnBackAnimationCallback
import android.window.OnBackInvokedDispatcher
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import com.oinanleo.immichctrl.m3.data.settings.ThemeChoice
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.core.content.IntentCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.oinanleo.immichctrl.m3.data.backup.DeviceActions
import com.oinanleo.immichctrl.m3.data.security.ScreenGuard
import com.oinanleo.immichctrl.m3.data.security.ScreenPrivacy
import com.oinanleo.immichctrl.m3.data.security.isForeignContentUri
import com.oinanleo.immichctrl.m3.ui.nav.AppRoot
import com.oinanleo.immichctrl.m3.ui.theme.ImmichCtrlTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * 预测返回手势进度（0..1）。由 MainActivity 注册的系统 OnBackAnimationCallback 观察者更新：
 * 只观察、不处理（onBackInvoked 为空实现），返回动作仍由 Navigation 的 NavHost 完成。
 * 页面用它给「前景页」加随手的圆角（Google Photos 式）。
 */
object BackGesture {
    var progress by mutableFloatStateOf(0f)
    /** 手势来源边缘：LEFT（默认，从左往右拖）或 RIGHT（Android 15 起右边缘）。 */
    var rightEdge by mutableStateOf(false)
    /** 手指当前位置与起始位置的纵向差（供页面纵向位移照搬 AOSP crossActivityYShift）。 */
    var touchDy by mutableFloatStateOf(0f)
    /** 这次手势是被取消（回弹）还是完成（页面退出，圆角直接归位不弹）。 */
    var cancelled by mutableStateOf(false)
    private var initialY = Float.NaN

    internal fun start(touchY: Float) {
        initialY = touchY
        touchDy = 0f
    }

    internal fun move(touchY: Float) {
        if (initialY.isNaN()) initialY = touchY
        touchDy = touchY - initialY
    }
}

class MainActivity : FragmentActivity() {

    /** The system dialog for deleting or trashing photos on the phone. */
    private var pendingDevice: DeviceActions.Request? = null
    private val deviceRequest = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        pendingDevice?.onResult?.invoke(result.resultCode == Activity.RESULT_OK)
        pendingDevice = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 预测返回手势进度观察者：低优先级、不处理返回（返回由 Navigation 完成），
        // 只把进度喂给 BackGesture，供页面圆角跟手。
        if (Build.VERSION.SDK_INT >= 33) {
            window.onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                object : OnBackAnimationCallback {
                    override fun onBackStarted(backEvent: BackEvent) {
                        BackGesture.progress = backEvent.progress
                        BackGesture.cancelled = false
                        if (Build.VERSION.SDK_INT >= 34) {
                            BackGesture.start(backEvent.touchY)
                            BackGesture.rightEdge = backEvent.swipeEdge == BackEvent.EDGE_RIGHT
                        }
                    }
                    override fun onBackProgressed(backEvent: BackEvent) {
                        BackGesture.progress = backEvent.progress
                        if (Build.VERSION.SDK_INT >= 34) {
                            BackGesture.rightEdge = backEvent.swipeEdge == BackEvent.EDGE_RIGHT
                            BackGesture.move(backEvent.touchY)
                        }
                    }
                    override fun onBackCancelled() { BackGesture.cancelled = true; BackGesture.progress = 0f }
                    override fun onBackInvoked() { BackGesture.progress = 0f }
                },
            )
        }
        val c = container
        setContent {
            val settings by c.settings.settings.collectAsStateWithLifecycle()
            // FLAG_SECURE with "Hide in screenshots", and always while sign-in, Networking, the locked folder,
            // the lock screen or a PIN screen is showing.
            val secure = settings.hideScreenshots || ScreenPrivacy.secure
            // "Hide in recent apps", and always with the app lock on: a blank card instead of a snapshot.
            val blankRecents = settings.hideRecents || settings.appLock || c.vault.enabled
            LaunchedEffect(blankRecents) {
                if (android.os.Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(!blankRecents)
            }
            LaunchedEffect(secure) {
                if (secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
            // Lock, PIN and confirmation screens only: no other app's floating window over them, and on lock and
            // PIN screens no reading by apps that aren't accessibility tools (Android 14+). Everywhere else,
            // including the photo viewer and video player, overlays keep working.
            val hideOverlays = ScreenGuard.noOverlays > 0
            LaunchedEffect(hideOverlays) { runCatching { window.setHideOverlayWindows(hideOverlays) } }
            val sensitive = ScreenGuard.sensitive > 0
            LaunchedEffect(sensitive) {
                runCatching {
                    window.decorView.setAccessibilityDataSensitive(
                        if (sensitive) View.ACCESSIBILITY_DATA_SENSITIVE_YES else View.ACCESSIBILITY_DATA_SENSITIVE_AUTO,
                    )
                }
            }
            // 跟随应用主题：深色用浅色栏图标，浅色用深色栏图标。
            val dark = when (settings.theme) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.DARK, ThemeChoice.BLACK -> true
                ThemeChoice.LIGHT -> false
            }
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                window.decorView.setBackgroundColor(if (dark) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                onDispose { }
            }
            ImmichCtrlTheme(settings.theme, settings.dynamicColor) {
                AppRoot()
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                c.device.requests.collect { req ->
                    pendingDevice = req
                    com.oinanleo.immichctrl.m3.data.security.expectAppReturn(this@MainActivity)
                    runCatching { deviceRequest.launch(IntentSenderRequest.Builder(req.sender).build()) }
                        .onFailure { req.onResult(false); pendingDevice = null }
                }
            }
        }
        handledIntents = savedInstanceState?.getStringArrayList("handled_intents").orEmpty()
        if (savedInstanceState == null || isNewIntent(intent)) {
            markHandled(intent)
            handleIntent(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        markHandled(intent)
        handleIntent(intent)
    }

    // Intents already taken, kept across process death: a task whose process Android ended in the background comes
    // back with the intent that reopened it (a notification, a shortcut, a link) as its own, and that one must be
    // taken; one taken before the process ended must not be taken twice. Only a hash of each is kept.
    private var handledIntents: List<String> = emptyList()

    private fun intentKey(i: android.content.Intent): String {
        val raw = listOf(i.action, i.dataString, i.type, i.extras?.keySet()?.sorted()?.joinToString(",") { k -> "$k=${i.extras?.get(k)}" })
            .joinToString("|")
        return java.security.MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private fun isNewIntent(i: android.content.Intent?): Boolean =
        i != null && ((i.action != null && i.action != android.content.Intent.ACTION_MAIN) || i.hasExtra(EXTRA_OPEN)) && intentKey(i) !in handledIntents

    private fun markHandled(i: android.content.Intent?) {
        if (i != null) handledIntents = (handledIntents - intentKey(i) + intentKey(i)).takeLast(10)
    }

    override fun onSaveInstanceState(outState: android.os.Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList("handled_intents", ArrayList(handledIntents))
    }

    private fun handleIntent(intent: Intent?) {
        intent ?: return
        val c = container
        // Any app can start this screen: only accept the requests the app's own notifications send.
        intent.getStringExtra(EXTRA_OPEN)?.takeIf { OPEN_REQUEST.matches(it) }?.let { c.openRequests.value = it }
        val data = intent.data
        when {
            // Back from the browser after an OAuth sign-in.
            intent.action == Intent.ACTION_VIEW && data?.scheme == "app.immich" -> c.sessions.completeOAuth(data)
            // "Open with ImmichCtrl": look at it first, then upload if wanted.
            intent.action == Intent.ACTION_VIEW && data != null -> {
                if (isForeignContentUri(this, data)) c.externalUris.value = listOf(data)
            }
            // "Share to ImmichCtrl": ask before uploading, so another app can't upload photos on its own.
            intent.action == Intent.ACTION_SEND -> {
                IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.let { askUpload(listOf(it)) }
            }
            intent.action == Intent.ACTION_SEND_MULTIPLE -> {
                IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.let { askUpload(it) }
            }
        }
    }

    private fun askUpload(uris: List<Uri>) {
        val safe = uris.filter { isForeignContentUri(this, it) }.distinct()
        if (safe.isEmpty()) return
        container.pendingUploads.value = safe
    }

    /** Photos shared to ImmichCtrl from another app are uploaded to the signed-in account. */
    fun uploadShared(uris: List<Uri>, albumId: String? = null) {
        @Suppress("NAME_SHADOWING")
        val uris = uris.filter { isForeignContentUri(this, it) }
        if (uris.isEmpty()) return
        val c = container
        lifecycleScope.launch {
            c.sessions.ready.first { it }
            if (c.sessions.active.value == null) {
                Toast.makeText(this@MainActivity, Strings.str(R.string.sign_in_to_an_immich_server_first), Toast.LENGTH_LONG).show()
                return@launch
            }
            if (c.settings.current().readOnly) {
                Toast.makeText(this@MainActivity, Strings.str(R.string.uploading_is_off_in_read_only_mode), Toast.LENGTH_LONG).show()
                return@launch
            }
            val n = c.backup.uploadShared(uris, albumId)
            val msg = if (n == 0) Strings.str(R.string.couldn_t_read_what_was_shared) else Strings.plural(R.plurals.uploading_to_immich, n, n)
            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        /** Intent extra: what to open ("memory:<id>", "asset:<id>", "admin"). */
        const val EXTRA_OPEN = "open"

        /** "memory:<id>" or "asset:<id>" with a plain server id, "admin" or "backup". */
        private val OPEN_REQUEST = Regex("^((memory|asset):[A-Za-z0-9-]{1,64}|admin|backup)$")
    }
}
