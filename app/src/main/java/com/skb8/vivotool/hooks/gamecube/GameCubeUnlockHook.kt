package com.skb8.vivotool.hooks.gamecube

import android.app.Application
import com.skb8.vivotool.R
import com.skb8.vivotool.core.BaseHook
import com.skb8.vivotool.core.Constants
import com.skb8.vivotool.core.HookPrefs
import com.skb8.vivotool.core.XLog
import java.io.File

/**
 * Unlocks Q2 Super Resolution and 60->120 / 72->144 FPS Frame Interpolation
 * in Vivo GameCube (com.vivo.gamecube) and GameWatch (com.vivo.gamewatch)
 * for any user-selected game or emulator.
 *
 * Both apps read `/system/etc/gamecube/{FrameInter,SuperResolution}ConfigList.xml`
 * via FileInputStream. We intercept FileInputStream(File), generate a cached copy
 * with a bumped <version> and PD2425-compatible entries for the chosen packages,
 * and redirect the File argument to the cached copy.
 */
object GameCubeUnlockHook : BaseHook() {

    const val ID = "gamecube_q2_unlock"

    private const val FRAME_INTER_NAME = "FrameInterConfigList.xml"
    private const val SUPER_RES_NAME = "SuperResolutionConfigList.xml"
    private const val SYSTEM_GAMECUBE_DIR = "/system/etc/gamecube"

    private val VERSION_REGEX = Regex("<version>\\s*(\\d+)\\s*</version>")

    override val id: String = ID
    override val titleRes: Int = R.string.hook_gamecube_unlock_title
    override val descriptionRes: Int = R.string.hook_gamecube_unlock_description
    override val targetPackages: Set<String> = setOf(
        Constants.GAMECUBE_PACKAGE,
        Constants.GAMEWATCH_PACKAGE
    )
    override val enabledByDefault: Boolean = false

    @Volatile
    private var appCacheDir: File? = null

    private val inHook = ThreadLocal<Boolean>()

    override fun onHook() {
        afterApplicationCreated { app: Application ->
            appCacheDir = app.cacheDir
        }

        // FileInputStream(String) delegates to FileInputStream(File) in Android libcore,
        // so hooking FileInputStream(File) catches both String and File call sites cleanly.
        val fisClass = findClass("java.io.FileInputStream")
        val hooked = fisClass.hookConstructorBefore(File::class.java) { param ->
            if (inHook.get() == true) return@hookConstructorBefore
            val file = param.args.getOrNull(0) as? File ?: return@hookConstructorBefore
            val path = file.path
            val isFrameInter = path.endsWith("/$FRAME_INTER_NAME") && path.contains("gamecube")
            val isSuperRes = path.endsWith("/$SUPER_RES_NAME") && path.contains("gamecube")
            if (!isFrameInter && !isSuperRes) return@hookConstructorBefore

            inHook.set(true)
            try {
                val patched = if (isFrameInter) {
                    buildPatchedFrameInter(file)
                } else {
                    buildPatchedSuperRes(file)
                }
                if (patched != null && patched.exists() && patched.length() > 0L) {
                    param.setArg(0, patched)
                    XLog.i("[$id] redirected ${file.name} -> ${patched.absolutePath} in $hookedPackage")
                }
            } catch (t: Throwable) {
                XLog.e("[$id] failed to patch ${file.path}", t)
            } finally {
                inHook.set(false)
            }
        }
        if (hooked != null) {
            XLog.i("[$id] hooked FileInputStream(File) in $hookedPackage")
        }
    }

    private fun resolveCacheDir(): File? {
        appCacheDir?.let { if (it.exists() || it.mkdirs()) return it }
        val fallback = File("/data/user/0/$hookedPackage/cache")
        return if (fallback.exists() || fallback.mkdirs()) fallback else null
    }

    private fun escapeXml(value: String): String =
        value
            .replace("&", "&amp;")
            .replace("\"", "&quot;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")

    private fun bumpVersion(xml: String, rev: Int): String {
        return VERSION_REGEX.replaceFirst(xml) { match ->
            val orig = match.groupValues[1].toIntOrNull() ?: 1
            val bumped = orig + 1000 + rev.coerceAtLeast(1)
            "<version>$bumped</version>"
        }
    }

    private fun buildPatchedFrameInter(source: File): File? {
        val packages = HookPrefs.getGameCubeFrameInterApps()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .sorted()
        if (packages.isEmpty()) return null

        val original = readTextSafely(source) ?: return null
        val rev = HookPrefs.getGameCubeRevision()
        var patched = bumpVersion(original, rev)

        val additions = buildString {
            for (pkg in packages) {
                if (patched.contains("pkgName=\"$pkg\"")) continue
                val safe = escapeXml(pkg)
                appendLine()
                appendLine("""    <game pkgName="$safe" label="$safe" channel="*" index="10000" supportSDK="false">""")
                appendLine("""        <boostFrameValues>""")
                appendLine("""            <item gameFps="90" depressValue="72" frameInterValue="144"/>""")
                appendLine("""        </boostFrameValues>""")
                appendLine("""        <optiPowerValues>""")
                appendLine("""            <item gameFps="120" depressValue="60" frameInterValue="120"/>""")
                appendLine("""        </optiPowerValues>""")
                appendLine("""        <frameRateTips>""")
                appendLine("""            <item gameFps="60" tipStringName="super_high_frame_rate" tipString="高帧率"/>""")
                appendLine("""            <item gameFps="90" tipStringName="super_high" tipString="超高"/>""")
                appendLine("""            <item gameFps="120" tipStringName="highest_frame_rate" tipString="极高"/>""")
                appendLine("""            <item gameFps="144" tipStringName="highest_frame_rate" tipString="极高"/>""")
                appendLine("""        </frameRateTips>""")
                appendLine("""    </game>""")
            }
        }

        val closeIdx = patched.lastIndexOf("</games>")
        if (closeIdx < 0) return null
        patched = patched.substring(0, closeIdx) + additions + patched.substring(closeIdx)
        return writeCacheFile("vivotool_$FRAME_INTER_NAME", patched)
    }

    private fun buildPatchedSuperRes(source: File): File? {
        val packages = HookPrefs.getGameCubeSuperResApps()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .sorted()
        if (packages.isEmpty()) return null

        val original = readTextSafely(source) ?: return null
        val rev = HookPrefs.getGameCubeRevision()
        val mode = HookPrefs.getGameCubeSuperResMode()
        var patched = bumpVersion(original, rev)

        val additions = buildString {
            for (pkg in packages) {
                if (patched.contains("pkgName=\"$pkg\"")) continue
                val safe = escapeXml(pkg)
                appendLine()
                when (mode) {
                    Constants.GAMECUBE_SR_MODE_COMBO_144 -> {
                        appendLine(
                            """        <item pkgName="$safe" label="$safe" channel="*" state="2" frameDepress="72" frameInter="144" monsterFrameDepress="" monsterFrameInter="" overHeatExtremeTemperature="48" coolDownExtremeTemperature="45" ultraResolution="1.5K" index="13"/>"""
                        )
                    }
                    Constants.GAMECUBE_SR_MODE_COMBO_120 -> {
                        appendLine(
                            """        <item pkgName="$safe" label="$safe" channel="*" state="2" frameDepress="60" frameInter="120" monsterFrameDepress="" monsterFrameInter="" overHeatExtremeTemperature="48" coolDownExtremeTemperature="45" ultraResolution="1.5K" index="10"/>"""
                        )
                    }
                    else -> {
                        appendLine(
                            """        <item pkgName="$safe" label="$safe" channel="*" state="1" frameDepress="" frameInter="" monsterFrameDepress="" monsterFrameInter=""/>"""
                        )
                    }
                }
            }
        }

        val closeIdx = patched.lastIndexOf("</games>")
        if (closeIdx < 0) return null
        patched = patched.substring(0, closeIdx) + additions + patched.substring(closeIdx)
        return writeCacheFile("vivotool_$SUPER_RES_NAME", patched)
    }

    private fun readTextSafely(file: File): String? {
        val target = if (file.exists()) file else File(SYSTEM_GAMECUBE_DIR, file.name)
        if (!target.exists()) return null
        return try {
            target.readText(Charsets.UTF_8)
        } catch (t: Throwable) {
            XLog.w("[$id] failed reading ${target.path}: ${t.message}")
            null
        }
    }

    private fun writeCacheFile(name: String, content: String): File? {
        val dir = resolveCacheDir() ?: return null
        val out = File(dir, name)
        val tmp = File(dir, "$name.tmp")
        return try {
            tmp.writeText(content, Charsets.UTF_8)
            if (!tmp.renameTo(out)) {
                out.writeText(content, Charsets.UTF_8)
                tmp.delete()
            }
            out
        } catch (t: Throwable) {
            XLog.e("[$id] failed writing cache file ${out.path}", t)
            null
        }
    }
}
