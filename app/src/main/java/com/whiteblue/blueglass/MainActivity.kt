package com.whiteblue.blueglass

import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF070B14)
private val Panel = Color(0xFF111A2B)
private val Blue = Color(0xFF4D8DFF)
private val Soft = Color(0xFFB9C9E8)

data class LaunchableApp(
    val label: String,
    val packageName: String,
    val className: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launchIntent, 0)
            .mapNotNull { info: ResolveInfo ->
                val activity = info.activityInfo ?: return@mapNotNull null
                if (activity.packageName == packageName) return@mapNotNull null
                LaunchableApp(
                    label = info.loadLabel(packageManager).toString(),
                    packageName = activity.packageName,
                    className = activity.name
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Night,
                    surface = Panel,
                    primary = Blue,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                BlueGlassHome(
                    apps = apps,
                    onLaunch = { app ->
                        val intent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_LAUNCHER)
                            setClassName(app.packageName, app.className)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { startActivity(intent) }
                    },
                    onSettings = {
                        runCatching {
                            startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BlueGlassHome(
    apps: List<LaunchableApp>,
    onLaunch: (LaunchableApp) -> Unit,
    onSettings: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val visibleApps = remember(apps, search) {
        apps.filter { it.label.contains(search, ignoreCase = true) }
    }
    val dockApps = apps.take(5)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Night)
            .padding(horizontal = 28.dp, vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("BLUE GLASS", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Your space.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${apps.size} apps", color = Soft, fontSize = 13.sp)
                    Spacer(Modifier.width(14.dp))
                    Surface(
                        color = Panel,
                        shape = CircleShape,
                        modifier = Modifier.size(42.dp).clickable { onSettings() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("⚙", color = Blue, fontSize = 21.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(0.55f),
                singleLine = true,
                placeholder = { Text("Search apps", color = Soft) },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Blue,
                    unfocusedBorderColor = Color(0xFF263653),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Blue
                )
            )

            Spacer(Modifier.height(14.dp))

            Text("APPLICATIONS", color = Soft, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 105.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visibleApps, key = { it.packageName }) { app ->
                    AppTile(app = app, onClick = { onLaunch(app) })
                }
            }

            // Floating-dock-inspired first version
            Surface(
                color = Color(0xE6192944),
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 8.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        Surface(
                            color = Color(0xFF203B65),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp).clickable { onLaunch(app) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(app.label.take(1).uppercase(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppTile(app: LaunchableApp, onClick: () -> Unit) {
    Surface(
        color = Panel,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().height(76.dp).clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = Color(0xFF203B65), shape = RoundedCornerShape(13.dp), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(app.label.take(1).uppercase(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                app.label,
                color = Color.White,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
