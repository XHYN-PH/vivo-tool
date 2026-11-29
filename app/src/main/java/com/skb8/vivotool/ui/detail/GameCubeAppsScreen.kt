package com.skb8.vivotool.ui.detail

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.skb8.vivotool.R
import com.skb8.vivotool.core.Constants
import com.skb8.vivotool.settings.AppSettings
import com.skb8.vivotool.ui.AppControl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private data class InstalledGameEntry(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val icon: ImageBitmap?
)

private enum class GameListFilter {
    USER,
    SELECTED,
    ALL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameCubeAppsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { AppSettings(context) }

    var fiApps by remember { mutableStateOf(settings.getGameCubeFrameInterApps()) }
    var srApps by remember { mutableStateOf(settings.getGameCubeSuperResApps()) }
    var srMode by remember { mutableStateOf(settings.getGameCubeSuperResMode()) }
    var query by remember { mutableStateOf("") }
    var listFilter by remember { mutableStateOf(GameListFilter.USER) }
    var showAddDialog by remember { mutableStateOf(false) }
    var customPkg by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }

    val installedApps by produceState<List<InstalledGameEntry>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { loadInstalledApps(context) }
    }

    fun saveLists(newFi: Set<String>, newSr: Set<String>) {
        fiApps = newFi
        srApps = newSr
        settings.setGameCubeFrameInterApps(newFi)
        settings.setGameCubeSuperResApps(newSr)
        settings.bumpGameCubeRevision()
    }

    fun saveMode(mode: String) {
        srMode = mode
        settings.setGameCubeSuperResMode(mode)
        settings.bumpGameCubeRevision()
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.gamecube_add_custom_title)) },
            text = {
                OutlinedTextField(
                    value = customPkg,
                    onValueChange = { customPkg = it },
                    singleLine = true,
                    placeholder = { Text("com.example.game") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = customPkg.trim()
                        if (cleaned.matches(Regex("[A-Za-z0-9._-]+"))) {
                            saveLists(fiApps + cleaned, srApps + cleaned)
                            customPkg = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.gamecube_clear_title)) },
            text = { Text(stringResource(R.string.gamecube_clear_text)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        saveLists(emptySet(), emptySet())
                        confirmClear = false
                    }
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    val allSelected = remember(fiApps, srApps) { (fiApps + srApps).sorted() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.gamecube_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.gamecube_add_custom_title)
                        )
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    AppControl.forceStop(Constants.GAMECUBE_PACKAGE)
                                }
                                Toast.makeText(
                                    context,
                                    if (ok) R.string.gamecube_restarted else R.string.force_stop_failed,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StopCircle,
                            contentDescription = stringResource(R.string.action_force_stop)
                        )
                    }
                    if (allSelected.isNotEmpty()) {
                        IconButton(onClick = { confirmClear = true }) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = stringResource(R.string.action_reset_all)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.gamecube_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear))
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = listFilter == GameListFilter.USER,
                    onClick = { listFilter = GameListFilter.USER },
                    label = { Text(stringResource(R.string.gamecube_filter_user)) }
                )
                FilterChip(
                    selected = listFilter == GameListFilter.SELECTED,
                    onClick = { listFilter = GameListFilter.SELECTED },
                    label = { Text(stringResource(R.string.gamecube_filter_selected, allSelected.size)) }
                )
                FilterChip(
                    selected = listFilter == GameListFilter.ALL,
                    onClick = { listFilter = GameListFilter.ALL },
                    label = { Text(stringResource(R.string.gamecube_filter_all)) }
                )
            }

            val loaded = installedApps
            if (loaded == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val byPkg = remember(loaded) { loaded.associateBy { it.packageName } }
                val mergedEntries = remember(loaded, allSelected) {
                    val extras = allSelected
                        .filter { it !in byPkg }
                        .map { InstalledGameEntry(it, it, isSystem = false, icon = null) }
                    extras + loaded
                }

                val visible = remember(mergedEntries, query, listFilter, fiApps, srApps) {
                    val trimmed = query.trim()
                    mergedEntries.filter { entry ->
                        val isSel = entry.packageName in fiApps || entry.packageName in srApps
                        val matchesTab = when (listFilter) {
                            GameListFilter.USER -> !entry.isSystem || isSel
                            GameListFilter.SELECTED -> isSel
                            GameListFilter.ALL -> true
                        }
                        val matchesQ = trimmed.isEmpty() ||
                            entry.label.contains(trimmed, ignoreCase = true) ||
                            entry.packageName.contains(trimmed, ignoreCase = true)
                        matchesTab && matchesQ
                    }.sortedWith(
                        compareByDescending<InstalledGameEntry> {
                            it.packageName in fiApps || it.packageName in srApps
                        }.thenBy { it.label.lowercase() }
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        GameCubeHeaderCard(
                            fiCount = fiApps.size,
                            srCount = srApps.size,
                            srMode = srMode,
                            onSelectMode = ::saveMode,
                            onSyncAndRestart = {
                                scope.launch {
                                    val msg = withContext(Dispatchers.IO) {
                                        syncSelectedAppsWithRoot(allSelected)
                                    }
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                    }

                    if (visible.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.camera_features_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    }

                    items(visible, key = { it.packageName }) { entry ->
                        val hasFi = entry.packageName in fiApps
                        val hasSr = entry.packageName in srApps
                        GameEntryRow(
                            entry = entry,
                            hasFi = hasFi,
                            hasSr = hasSr,
                            onToggleFi = {
                                val next = if (hasFi) fiApps - entry.packageName else fiApps + entry.packageName
                                saveLists(next, srApps)
                            },
                            onToggleSr = {
                                val next = if (hasSr) srApps - entry.packageName else srApps + entry.packageName
                                saveLists(fiApps, next)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCubeHeaderCard(
    fiCount: Int,
    srCount: Int,
    srMode: String,
    onSelectMode: (String) -> Unit,
    onSyncAndRestart: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.gamecube_summary, fiCount, srCount),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.gamecube_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.gamecube_sr_profile_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = srMode == Constants.GAMECUBE_SR_MODE_STANDARD,
                    onClick = { onSelectMode(Constants.GAMECUBE_SR_MODE_STANDARD) },
                    label = { Text(stringResource(R.string.gamecube_sr_standard)) }
                )
                FilterChip(
                    selected = srMode == Constants.GAMECUBE_SR_MODE_COMBO_144,
                    onClick = { onSelectMode(Constants.GAMECUBE_SR_MODE_COMBO_144) },
                    label = { Text(stringResource(R.string.gamecube_sr_combo_144)) }
                )
                FilterChip(
                    selected = srMode == Constants.GAMECUBE_SR_MODE_COMBO_120,
                    onClick = { onSelectMode(Constants.GAMECUBE_SR_MODE_COMBO_120) },
                    label = { Text(stringResource(R.string.gamecube_sr_combo_120)) }
                )
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onSyncAndRestart,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.gamecube_sync_restart_btn))
            }
        }
    }
}

@Composable
private fun GameEntryRow(
    entry: InstalledGameEntry,
    hasFi: Boolean,
    hasSr: Boolean,
    onToggleFi: () -> Unit,
    onToggleSr: () -> Unit
) {
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (entry.icon != null) {
                    Image(
                        bitmap = entry.icon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = hasFi,
                    onClick = onToggleFi,
                    label = { Text(stringResource(R.string.gamecube_chip_fi)) }
                )
                FilterChip(
                    selected = hasSr,
                    onClick = onToggleSr,
                    label = { Text(stringResource(R.string.gamecube_chip_sr)) }
                )
            }
        }
    }
}

private fun loadInstalledApps(context: Context): List<InstalledGameEntry> {
    val pm = context.packageManager
    val apps = try {
        pm.getInstalledApplications(PackageManager.GET_META_DATA)
    } catch (_: Throwable) {
        emptyList()
    }
    return apps.mapNotNull { info ->
        val isSys = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
            (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
        val label = runCatching { pm.getApplicationLabel(info).toString() }
            .getOrDefault(info.packageName)
        val icon = runCatching {
            pm.getApplicationIcon(info).toBitmap(96, 96).asImageBitmap()
        }.getOrNull()
        InstalledGameEntry(info.packageName, label, isSys, icon)
    }.sortedBy { it.label.lowercase() }
}

private fun syncSelectedAppsWithRoot(packages: List<String>): String {
    val safePkgs = packages.filter { it.matches(Regex("[A-Za-z0-9._-]+")) }
    val script = buildString {
        if (safePkgs.isNotEmpty()) {
            appendLine("CUR144=\$(settings get secure 144Game_mergelist 2>/dev/null)")
            appendLine("[ \"\$CUR144\" = \"null\" ] && CUR144=\"\"")
            for (pkg in safePkgs) {
                appendLine("case \";\$CUR144;\" in *\";$pkg;\"*) ;; *) CUR144=\"\${CUR144:+\$CUR144;}$pkg\" ;; esac")
            }
            appendLine("settings put secure 144Game_mergelist \"\$CUR144\"")
            appendLine("CURGC=\$(settings get global game_cube_apps 2>/dev/null)")
            appendLine("[ \"\$CURGC\" = \"null\" ] && CURGC=\"\"")
            for (pkg in safePkgs) {
                appendLine("case \",\$CURGC,\" in *\",$pkg,\"*) ;; *) CURGC=\"\${CURGC:+\$CURGC,}$pkg\" ;; esac")
            }
            appendLine("settings put global game_cube_apps \"\$CURGC\"")
        }
        appendLine("am force-stop ${Constants.GAMECUBE_PACKAGE}")
        appendLine("am force-stop ${Constants.GAMEWATCH_PACKAGE}")
    }
    return try {
        val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", script))
        val ok = proc.waitFor(10L, TimeUnit.SECONDS) && proc.exitValue() == 0
        if (ok) {
            "Synced ${safePkgs.size} app(s) to 144Hz list & restarted GameCube + GameWatch!"
        } else {
            "Root command failed — force-stop GameCube & GameWatch manually."
        }
    } catch (t: Throwable) {
        "Root unavailable: ${t.message}"
    }
}
