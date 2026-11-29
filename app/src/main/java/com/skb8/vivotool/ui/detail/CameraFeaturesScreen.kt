package com.skb8.vivotool.ui.detail

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.skb8.vivotool.R
import com.skb8.vivotool.hooks.camera.CameraFeatureConfigHook
import com.skb8.vivotool.hooks.camera.CameraFeatureConfigHook.Source
import com.skb8.vivotool.settings.AppSettings
import com.skb8.vivotool.settings.CameraFeature
import com.skb8.vivotool.settings.CameraFeatureCatalog
import com.skb8.vivotool.settings.CameraFeatureInfo
import com.skb8.vivotool.settings.CameraFeatureLoader
import com.skb8.vivotool.settings.FeatureInfo
import com.skb8.vivotool.settings.FeatureSafety
import com.skb8.vivotool.ui.AppControl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


private data class CameraPresetPack(
    val id: String,
    val labelRes: Int,
    val flags: Map<String, Boolean>
)

private val CAMERA_PRESETS = listOf(
    CameraPresetPack(
        id = "pro_video",
        labelRes = R.string.camera_preset_pro_video,
        flags = mapOf(
            "isSupportLogVideo" to true,
            "isSupportVideoLog" to true,
            "isSupportProVideo" to true,
            "isSupportFocusPeaking" to true,
            "isSupportHistogram" to true,
            "isSupportZebra" to true,
            "isSupportLutImport" to true,
            "isSupportAudioZoom" to true,
            "isSupportAudioFocus" to true,
            "isSupportWindNoiseReduction" to true,
            "isSupportSwitchInVideoRecording" to true,
            "isSupportAdvancedVideoAudioParam" to true
        )
    ),
    CameraPresetPack(
        id = "portrait_studio",
        labelRes = R.string.camera_preset_portrait,
        flags = mapOf(
            "isSupportPortraitZeiss" to true,
            "isZEISSBlurLight" to true,
            "isNewPortraitLight" to true,
            "isSupport3DLight" to true,
            "isRefocusAllModels" to true,
            "isSupportTexturedPortrait" to true,
            "isSupportPortraitModeBlurLevel" to true,
            "isSupportEyeAF" to true
        )
    ),
    CameraPresetPack(
        id = "lowlight_astro",
        labelRes = R.string.camera_preset_lowlight,
        flags = mapOf(
            "isSupportPreviewNightNR" to true,
            "isSupportNightAndVIF" to true,
            "isSupportNightSkyEnhance" to true,
            "isSupportCaptureAbortInExtremeNight" to true,
            "isSupportAstro" to true,
            "isSupportStarrySky" to true,
            "isSupportFrontNight" to true
        )
    ),
    CameraPresetPack(
        id = "utility_3rd",
        labelRes = R.string.camera_preset_utility,
        flags = mapOf(
            "isSupport3rd60AF" to true,
            "isSupportShutterMute" to true,
            "isSupportMuteShutter" to true,
            "isSupportDocumentDemoire" to true,
            "isSupportDocumentV3" to true,
            "isSupportLongTouchLockAEAF" to true,
            "isSupportDisableOis" to true,
            "isPhotoStyleSupportLivePhoto" to true,
            "isSupportLevelLine" to true
        )
    )
)

private enum class SafetyFilter {
    ALL,
    SAFE,
    HARDWARE,
    INTERNAL,
    CHANGED
}

/**
 * Настройки твика «Изменение доступных фич»: поиск по списку и описаниям фич камеры,
 * метки безопасности, значение из прошивки под каждой и выбор из трёх состояний.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraFeaturesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { AppSettings(context) }
    val overrides = remember {
        mutableStateMapOf<String, Boolean>().apply {
            Source.entries.forEach { source ->
                settings.booleanEntriesWithPrefix(source.keyPrefix).forEach { (key, value) ->
                    val feature = CameraFeatureConfigHook.featureName(source, key)
                    put("${source.name}:$feature", value)
                }
            }
        }
    }
    var query by remember { mutableStateOf("") }
    var sourceFilter by remember { mutableStateOf<Source?>(null) }
    var safetyFilter by remember { mutableStateOf(SafetyFilter.ALL) }
    var confirmReset by remember { mutableStateOf(false) }
    var inspectFeature by remember { mutableStateOf<CameraFeature?>(null) }

    val catalog by produceState<CameraFeatureCatalog?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { CameraFeatureLoader.load(context) }
    }

    fun applyOverride(feature: CameraFeature, value: Boolean?) {
        val key = CameraFeatureConfigHook.settingsKey(feature.source, feature.name)
        if (value == null) {
            settings.remove(key)
            overrides.remove(feature.key)
        } else {
            settings.setBoolean(key, value)
            overrides[feature.key] = value
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(stringResource(R.string.reset_features_title)) },
            text = { Text(stringResource(R.string.reset_features_text, overrides.size)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        Source.entries.forEach { settings.removeWithPrefix(it.keyPrefix) }
                        overrides.clear()
                        confirmReset = false
                    }
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    val currentInspect = inspectFeature
    if (currentInspect != null) {
        val info = remember(currentInspect.name) { CameraFeatureInfo.describe(currentInspect.name) }
        FeatureDetailDialog(
            feature = currentInspect,
            info = info,
            override = overrides[currentInspect.key],
            onSelect = { applyOverride(currentInspect, it) },
            onDismiss = { inspectFeature = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.camera_features_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                AppControl.stopAndReport(
                                    context,
                                    CameraFeatureConfigHook.CAMERA_PACKAGE
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StopCircle,
                            contentDescription = stringResource(R.string.action_force_stop)
                        )
                    }
                    if (overrides.isNotEmpty()) {
                        IconButton(onClick = { confirmReset = true }) {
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
                placeholder = { Text(stringResource(R.string.camera_features_search)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_clear)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp)
            )

            val loaded = catalog
            when {
                loaded == null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                loaded.error != null -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    ErrorCard(loaded)
                }

                else -> {
                    val infoByKey = remember(loaded) {
                        loaded.features.associate { it.key to CameraFeatureInfo.describe(it.name) }
                    }
                    val sourceScoped = remember(loaded, sourceFilter) {
                        if (sourceFilter == null) {
                            loaded.features
                        } else {
                            loaded.features.filter { it.source == sourceFilter }
                        }
                    }
                    val overrideKeys = overrides.keys.toSet()
                    val visible = remember(sourceScoped, infoByKey, query, safetyFilter, overrideKeys) {
                        val trimmed = query.trim()
                        sourceScoped.filter { feature ->
                            val info = infoByKey.getValue(feature.key)
                            val matchesSafety = when (safetyFilter) {
                                SafetyFilter.ALL -> true
                                SafetyFilter.SAFE -> info.safety == FeatureSafety.SAFE
                                SafetyFilter.HARDWARE -> info.safety == FeatureSafety.HARDWARE
                                SafetyFilter.INTERNAL -> info.safety == FeatureSafety.INTERNAL
                                SafetyFilter.CHANGED -> feature.key in overrideKeys
                            }
                            val matchesQuery = trimmed.isEmpty() ||
                                feature.name.contains(trimmed, ignoreCase = true) ||
                                info.summary.contains(trimmed, ignoreCase = true) ||
                                info.safety.name.contains(trimmed, ignoreCase = true)
                            matchesSafety && matchesQuery
                        }
                    }

                    SourceFilterRow(
                        catalog = loaded,
                        selected = sourceFilter,
                        onSelect = { sourceFilter = it }
                    )

                    SafetyFilterRow(
                        features = sourceScoped,
                        infoByKey = infoByKey,
                        overrideKeys = overrideKeys,
                        selected = safetyFilter,
                        onSelect = { safetyFilter = it }
                    )

                    PresetPackRow(
                        catalog = loaded,
                        onApplyPack = { pack ->
                            var applied = 0
                            loaded.features.forEach { feature ->
                                val target = pack.flags[feature.name]
                                if (target != null) {
                                    applyOverride(feature, target)
                                    applied++
                                }
                            }
                            Toast.makeText(
                                context,
                                context.getString(R.string.camera_preset_applied, applied),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { CatalogHeader(loaded, overrides.size) }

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

                        items(visible, key = { it.key }) { feature ->
                            val info = infoByKey.getValue(feature.key)
                            FeatureRow(
                                feature = feature,
                                info = info,
                                override = overrides[feature.key],
                                onInspect = { inspectFeature = feature },
                                onSelect = { value -> applyOverride(feature, value) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Фильтр по источнику фич: класс модели или FeatureManager. */
@Composable
private fun SourceFilterRow(
    catalog: CameraFeatureCatalog,
    selected: Source?,
    onSelect: (Source?) -> Unit
) {
    if (catalog.resolved.size < 2) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = {
                Text(
                    stringResource(
                        R.string.camera_features_filter_all,
                        catalog.features.size
                    )
                )
            }
        )
        catalog.resolved.forEach { (source, className) ->
            FilterChip(
                selected = selected == source,
                onClick = { onSelect(source) },
                label = {
                    Text(
                        stringResource(
                            R.string.camera_features_filter_source,
                            className.substringAfterLast('.'),
                            catalog.features.count { it.source == source }
                        )
                    )
                }
            )
        }
    }
}

/** Фильтр по уровню безопасности и изменённым фичам. */
@Composable
private fun SafetyFilterRow(
    features: List<CameraFeature>,
    infoByKey: Map<String, FeatureInfo>,
    overrideKeys: Set<String>,
    selected: SafetyFilter,
    onSelect: (SafetyFilter) -> Unit
) {
    val safeCount = remember(features, infoByKey) {
        features.count { infoByKey.getValue(it.key).safety == FeatureSafety.SAFE }
    }
    val hwCount = remember(features, infoByKey) {
        features.count { infoByKey.getValue(it.key).safety == FeatureSafety.HARDWARE }
    }
    val internalCount = remember(features, infoByKey) {
        features.count { infoByKey.getValue(it.key).safety == FeatureSafety.INTERNAL }
    }
    val changedCount = remember(features, overrideKeys) {
        features.count { it.key in overrideKeys }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selected == SafetyFilter.ALL,
            onClick = { onSelect(SafetyFilter.ALL) },
            label = { Text(stringResource(R.string.feature_filter_safety_all)) }
        )
        FilterChip(
            selected = selected == SafetyFilter.SAFE,
            onClick = { onSelect(SafetyFilter.SAFE) },
            label = { Text(stringResource(R.string.feature_filter_safe_count, safeCount)) }
        )
        FilterChip(
            selected = selected == SafetyFilter.HARDWARE,
            onClick = { onSelect(SafetyFilter.HARDWARE) },
            label = { Text(stringResource(R.string.feature_filter_hardware_count, hwCount)) }
        )
        FilterChip(
            selected = selected == SafetyFilter.INTERNAL,
            onClick = { onSelect(SafetyFilter.INTERNAL) },
            label = { Text(stringResource(R.string.feature_filter_internal_count, internalCount)) }
        )
        FilterChip(
            selected = selected == SafetyFilter.CHANGED,
            onClick = { onSelect(SafetyFilter.CHANGED) },
            label = { Text(stringResource(R.string.feature_filter_changed_count, changedCount)) }
        )
    }
}

@Composable
private fun CatalogHeader(catalog: CameraFeatureCatalog, changed: Int) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = if (changed > 0) {
                    stringResource(
                        R.string.camera_features_summary_changed,
                        catalog.features.size,
                        changed
                    )
                } else {
                    stringResource(R.string.camera_features_summary, catalog.features.size)
                },
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(6.dp))
            catalog.resolved.values.forEach { className ->
                Text(
                    text = className,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            if (catalog.notFound.isNotEmpty()) {
                Text(
                    text = stringResource(
                        R.string.camera_features_source_missing,
                        catalog.notFound.joinToString()
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.camera_features_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorCard(catalog: CameraFeatureCatalog) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(Modifier.padding(16.dp)) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.camera_features_error_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = catalog.error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.camera_features_product, catalog.product),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun SafetyBadge(safety: FeatureSafety) {
    val dark = isSystemInDarkTheme()
    val (bg, fg, labelRes) = when (safety) {
        FeatureSafety.SAFE -> Triple(
            if (dark) Color(0xFF133822) else Color(0xFFDCFCE7),
            if (dark) Color(0xFF86EFAC) else Color(0xFF166534),
            R.string.feature_safety_safe
        )

        FeatureSafety.HARDWARE -> Triple(
            if (dark) Color(0xFF3E2B0C) else Color(0xFFFEF3C7),
            if (dark) Color(0xFFFCD34D) else Color(0xFF92400E),
            R.string.feature_safety_hardware
        )

        FeatureSafety.INTERNAL -> Triple(
            if (dark) Color(0xFF3F1619) else Color(0xFFFEE2E2),
            if (dark) Color(0xFFFCA5A5) else Color(0xFF991B1B),
            R.string.feature_safety_internal
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun FeatureRow(
    feature: CameraFeature,
    info: FeatureInfo,
    override: Boolean?,
    onInspect: () -> Unit,
    onSelect: (Boolean?) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Card(
        onClick = onInspect,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = feature.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SafetyBadge(info.safety)
                    Text(
                        text = feature.declaredIn,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = info.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = defaultText(feature),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                if (override != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.feature_override, override.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.feature_value_menu)
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    MenuChoice(stringResource(R.string.feature_value_default), override == null) {
                        onSelect(null)
                        menuOpen = false
                    }
                    MenuChoice("true", override == true) {
                        onSelect(true)
                        menuOpen = false
                    }
                    MenuChoice("false", override == false) {
                        onSelect(false)
                        menuOpen = false
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureDetailDialog(
    feature: CameraFeature,
    info: FeatureInfo,
    override: Boolean?,
    onSelect: (Boolean?) -> Unit,
    onDismiss: () -> Unit
) {
    val adviceRes = when (info.safety) {
        FeatureSafety.SAFE -> R.string.feature_advice_safe
        FeatureSafety.HARDWARE -> R.string.feature_advice_hardware
        FeatureSafety.INTERNAL -> R.string.feature_advice_internal
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = feature.name,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Monospace
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SafetyBadge(info.safety)
                    Text(
                        text = stringResource(
                            if (info.curated) R.string.feature_info_curated
                            else R.string.feature_info_auto
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Text(
                    text = info.summary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = stringResource(adviceRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${feature.declaredIn} · ${defaultText(feature)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.outline
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = override == null,
                        onClick = { onSelect(null) },
                        label = { Text(stringResource(R.string.feature_value_default)) }
                    )
                    FilterChip(
                        selected = override == true,
                        onClick = { onSelect(true) },
                        label = { Text("true") }
                    )
                    FilterChip(
                        selected = override == false,
                        onClick = { onSelect(false) },
                        label = { Text("false") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}

@Composable
private fun MenuChoice(text: String, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onClick,
        leadingIcon = {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    )
}

@Composable
private fun defaultText(feature: CameraFeature): String = when {
    feature.parameterized && feature.overloads > 1 ->
        stringResource(R.string.feature_default_args_overloads, feature.overloads)

    feature.parameterized -> stringResource(R.string.feature_default_args)
    feature.defaultValue != null ->
        stringResource(R.string.feature_default_value, feature.defaultValue.toString())

    else -> stringResource(R.string.feature_default_unknown)
}

@Composable
private fun PresetPackRow(
    catalog: CameraFeatureCatalog,
    onApplyPack: (CameraPresetPack) -> Unit
) {
    val availableNames = remember(catalog) { catalog.features.map { it.name }.toSet() }
    val matchingPacks = remember(availableNames) {
        CAMERA_PRESETS.filter { pack -> pack.flags.keys.any { it in availableNames } }
    }
    if (matchingPacks.isEmpty()) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        matchingPacks.forEach { pack ->
            val count = pack.flags.keys.count { it in availableNames }
            FilterChip(
                selected = false,
                onClick = { onApplyPack(pack) },
                label = { Text("+ ${stringResource(pack.labelRes)} ($count)") }
            )
        }
    }
}
