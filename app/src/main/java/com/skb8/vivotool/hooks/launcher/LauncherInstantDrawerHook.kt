package com.skb8.vivotool.hooks.launcher

import com.skb8.vivotool.R
import com.skb8.vivotool.core.BaseHook
import com.skb8.vivotool.core.Constants
import com.skb8.vivotool.core.XLog
import org.luckypray.dexkit.DexKitBridge
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/**
 * Origin Launcher (com.bbk.launcher2): removes the ~0.5-0.75s swipe-up lockout
 * after leaving Recent Apps so swiping up opens the App Drawer immediately.
 */
object LauncherInstantDrawerHook : BaseHook() {

    const val ID = "launcher_instant_drawer"

    override val id: String = ID
    override val titleRes: Int = R.string.hook_launcher_instant_drawer_title
    override val descriptionRes: Int = R.string.hook_launcher_instant_drawer_description
    override val targetPackages: Set<String> = setOf(Constants.LAUNCHER_PACKAGE)
    override val enabledByDefault: Boolean = false

    override fun onHook() {
        val directClasses = listOf(
            "com.android.launcher3.Workspace",
            "com.bbk.launcher2.Workspace"
        )
        var hookedCount = 0

        for (clsName in directClasses) {
            val clazz = findClassOrNull(clsName) ?: continue
            val methods = clazz.methodsInHierarchy(
                "checkRecentViewAnimationIfNeeded",
                Boolean::class.javaPrimitiveType
            )
            methods.forEach { method ->
                if (installGuardHook(method)) hookedCount++
            }
        }

        if (hookedCount > 0) {
            XLog.i("[$id] hooked checkRecentViewAnimationIfNeeded directly ($hookedCount method(s))")
            return
        }

        runCatching {
            System.loadLibrary("dexkit")
            DexKitBridge.create(classLoader, false).use { bridge ->
                val matches = bridge.findMethod {
                    matcher {
                        name = "checkRecentViewAnimationIfNeeded"
                        returnType = "boolean"
                    }
                }.filter { !Modifier.isAbstract(it.modifiers) && !Modifier.isStatic(it.modifiers) }

                for (mData in matches) {
                    val method = mData.getMethodInstance(classLoader)
                    if (installGuardHook(method)) hookedCount++
                }
            }
        }.onFailure {
            XLog.w("[$id] DexKit lookup failed: ${it.message}")
        }

        if (hookedCount > 0) {
            XLog.i("[$id] hooked checkRecentViewAnimationIfNeeded via DexKit ($hookedCount method(s))")
        } else {
            XLog.w("[$id] checkRecentViewAnimationIfNeeded not found in $hookedPackage")
        }
    }

    private fun installGuardHook(method: Method): Boolean {
        val unhook = method.declaringClass.hookAfter(method.name, *method.parameterTypes) { param ->
            if (param.result == true) {
                tryForceEndExitAnim(param.thisObject)
                param.result = false
            }
        }
        return unhook != null
    }

    private fun tryForceEndExitAnim(workspace: Any?) {
        if (workspace == null) return
        runCatching {
            val launcher = workspace.fieldOrNull("mLauncher")
                ?: workspace.callOrNull("getLauncher")
                ?: return
            val plugin = launcher.fieldOrNull("mRecentsPlugin")
                ?: launcher.callOrNull("getRecentsPlugin")
            plugin?.callOrNull("forceEndExitToHomeAnim")
        }
    }
}
