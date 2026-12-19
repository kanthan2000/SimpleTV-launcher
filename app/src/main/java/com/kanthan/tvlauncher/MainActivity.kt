package com.kanthan.tvlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.kanthan.tvlauncher.data.AppRepository
import com.kanthan.tvlauncher.domain.AppInfo
import com.kanthan.tvlauncher.domain.LauncherApps
import com.kanthan.tvlauncher.utils.AppLauncher
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(11, 16, 32)
        window.navigationBarColor = android.graphics.Color.rgb(11, 16, 32)
        setContent { MaterialTheme { LauncherHome() } }
    }
}

@Composable
private fun LauncherHome() {
    val context = LocalContext.current
    var apps by remember { mutableStateOf(LauncherApps(null, null)) }
    var appsLoaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { AppRepository(context).findSupportedApps() }
        appsLoaded = true
    }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(30_000)
        }
    }
    val youtubeFocus = remember { FocusRequester() }
    val hotstarFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { youtubeFocus.requestFocus() }
    fun openApp(app: AppInfo?, fallbackName: String) {
        if (app == null) {
            message = "$fallbackName isn't installed"
        } else if (!AppLauncher.launch(context, app.packageName)) {
            message = "Couldn't open ${app.name}. Try again."
        } else {
            message = null
        }
    }
    val time = now.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0B1020)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 72.dp, vertical = 42.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text("Welcome!", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Your favourite apps, all in one place", color = Color(0xFFABB4C8), fontSize = 18.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(time, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Medium)
                    Text(date, color = Color(0xFFABB4C8), fontSize = 16.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(30.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppCard(
                    "YouTube", apps.youtube, "▶", Color(0xFFFF3434),
                    Modifier.focusRequester(youtubeFocus), { openApp(apps.youtube, "YouTube") }, appsLoaded
                )
                AppCard(
                    "JioHotstar", apps.hotstar, "✦", Color(0xFF326BFF),
                    Modifier.focusRequester(hotstarFocus), { openApp(apps.hotstar, "JioHotstar") }, appsLoaded
                )
            }

            Text(
                message ?: if (!appsLoaded) "Checking installed apps…" else "Use your remote to select an app",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color(0xFFABB4C8), fontSize = 17.sp
            )
        }
    }
}

@Composable
private fun AppCard(
    fallbackName: String,
    app: AppInfo?,
    symbol: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    appsLoaded: Boolean
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.045f else 1f, label = "cardScale")
    val borderColor by animateColorAsState(if (focused) Color.White else Color(0xFF29334A), label = "cardBorder")
    Column(
        modifier = modifier.width(350.dp).height(245.dp).scale(scale)
            .onFocusChanged { focused = it.isFocused }
            .border(BorderStroke(if (focused) 3.dp else 1.dp, borderColor), RoundedCornerShape(26.dp))
            .background(Color(0xFF171F32), RoundedCornerShape(26.dp))
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .padding(26.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.size(72.dp).background(accent, RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
            if (app != null) {
                Image(app.icon.asImageBitmap(), contentDescription = "${app.name} icon", modifier = Modifier.fillMaxSize())
            } else {
                Text(symbol, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column {
            Text(app?.name ?: fallbackName, color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
            Text(
                when {
                    !appsLoaded -> "Checking availability…"
                    app == null -> "Not installed"
                    else -> "Press OK to open"
                },
                color = if (appsLoaded && app == null) Color(0xFFFFB4A9) else Color(0xFFABB4C8),
                fontSize = 16.sp
            )
        }
    }
}
