package com.skb8.vivotool.hooks.camera

import android.annotation.SuppressLint
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.params.StreamConfigurationMap
import android.os.Build
import android.util.Size
import com.skb8.vivotool.R
import com.skb8.vivotool.core.BaseHook
import com.skb8.vivotool.core.Constants
import com.skb8.vivotool.core.XLog
import java.util.WeakHashMap

/**
 * Exposes full-resolution (50MP) Quad Bayer sizes to third-party Camera2 apps
 * (Open Camera & PhotonCamera) when paired with CamX `exposeFullSizeForQCFA=TRUE`
 * (available in Neo10 Tweak Hub v2.0).
 */
object ThirdPartyFullResHook : BaseHook() {

    const val ID = "camera_third_party_fullres"

    override val id: String = ID
    override val titleRes: Int = R.string.hook_camera_fullres_title
    override val descriptionRes: Int = R.string.hook_camera_fullres_description
    override val targetPackages: Set<String> = setOf(
        Constants.OPEN_CAMERA_PACKAGE,
        Constants.PHOTON_CAMERA_PACKAGE
    )
    override val enabledByDefault: Boolean = false
    override val minSdk: Int = Build.VERSION_CODES.S

    private val maxMapByDefault = WeakHashMap<StreamConfigurationMap, StreamConfigurationMap>()

    @SuppressLint("NewApi")
    override fun onHook() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val ccClass = CameraCharacteristics::class.java
        ccClass.hookAfter("get", CameraCharacteristics.Key::class.java) { param ->
            val key = param.args.getOrNull(0) as? CameraCharacteristics.Key<*> ?: return@hookAfter
            if (key != CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP) return@hookAfter
            val stdMap = param.result as? StreamConfigurationMap ?: return@hookAfter
            val self = param.thisObject as? CameraCharacteristics ?: return@hookAfter

            runCatching {
                val maxMap = self.get(
                    CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP_MAXIMUM_RESOLUTION
                )
                if (maxMap != null) {
                    synchronized(maxMapByDefault) {
                        maxMapByDefault[stdMap] = maxMap
                    }
                }
            }
        }

        val scmClass = StreamConfigurationMap::class.java
        scmClass.hookAfter("getHighResolutionOutputSizes", Int::class.javaPrimitiveType) { param ->
            val format = param.args.getOrNull(0) as? Int ?: return@hookAfter
            if (format != ImageFormat.JPEG && format != ImageFormat.RAW_SENSOR) return@hookAfter
            val stdMap = param.thisObject as? StreamConfigurationMap ?: return@hookAfter
            val maxMap = synchronized(maxMapByDefault) { maxMapByDefault[stdMap] } ?: return@hookAfter

            val maxSizes = runCatching { maxMap.getOutputSizes(format) }.getOrNull()
            if (maxSizes.isNullOrEmpty()) return@hookAfter

            @Suppress("UNCHECKED_CAST")
            val existing = (param.result as? Array<Size>)?.toList().orEmpty()
            val merged = (existing + maxSizes.toList())
                .distinctBy { "${it.width}x${it.height}" }
                .sortedByDescending { it.width.toLong() * it.height.toLong() }
                .toTypedArray()
            param.result = merged
        }

        val builderClass = CaptureRequest.Builder::class.java
        builderClass.hookBefore("build") { param ->
            val builder = param.thisObject as? CaptureRequest.Builder ?: return@hookBefore
            runCatching {
                val existingMode = builder.get(CaptureRequest.SENSOR_PIXEL_MODE)
                if (existingMode == CameraMetadata.SENSOR_PIXEL_MODE_MAXIMUM_RESOLUTION) {
                    return@runCatching
                }
                val targets = builder.fieldOrNull("mSurfaceSet") as? Collection<*> ?: return@runCatching
                val hasFullResSurface = targets.any { surf ->
                    val s = surf?.toString().orEmpty()
                    s.contains("8192") || s.contains("8160") || s.contains("6144")
                }
                if (hasFullResSurface) {
                    builder.set(
                        CaptureRequest.SENSOR_PIXEL_MODE,
                        CameraCharacteristics.SENSOR_PIXEL_MODE_MAXIMUM_RESOLUTION
                    )
                }
            }
        }

        XLog.i("[$id] installed Camera2 50MP helper hooks in $hookedPackage")
    }
}
