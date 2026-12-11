package com.android.systemui.statusbar.hooks

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam
import java.util.Collections
import java.util.WeakHashMap

class NetworkTrafficHook : IXposedHookLoadPackage {

    companion object {
        private const val SYSTEMUI_PKG = "com.android.systemui"
        private const val SETTING_KEY = "network_traffic_position" // 0: Kiri (Jam), 1: Kanan (Ikon)
        private val registeredObservers =
            Collections.newSetFromMap(WeakHashMap<Context, Boolean>())
    }

    private var lastTrafficView: View? = null

    override fun handleLoadPackage(lpparam: LoadPackageParam) {
        if (lpparam.packageName != SYSTEMUI_PKG) return

        try {
            XposedHelpers.findAndHookMethod(
                "com.android.systemui.statusbar.NetworkTraffic",
                lpparam.classLoader,
                "fromContext",
                Context::class.java,
                String::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val createdView = param.result as? View ?: return
                        lastTrafficView = createdView
                        val ctx = createdView.context ?: return
                        ensureObserver(ctx, createdView)
                        applyFromRoot(createdView.rootView, createdView, ctx)
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("NetworkTrafficHook: hook fromContext gagal -> ${t.message}")
        }

        try {
            XposedHelpers.findAndHookMethod(
                "com.android.systemui.statusbar.phone.PhoneStatusBarView",
                lpparam.classLoader,
                "onFinishInflate",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val statusBarView = param.thisObject as? ViewGroup ?: return
                        val ctx = statusBarView.context ?: return
                        val traffic = lastTrafficView ?: findNetworkTrafficView(statusBarView) ?: return
                        lastTrafficView = traffic
                        ensureObserver(ctx, traffic)
                        applyFromRoot(statusBarView.rootView, traffic, ctx)
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("NetworkTrafficHook: hook PhoneStatusBarView gagal -> ${t.message}")
        }
    }

    private fun ensureObserver(context: Context, trafficView: View) {
        val appCtx = context.applicationContext ?: context
        synchronized(registeredObservers) {
            if (registeredObservers.contains(appCtx)) return
            registeredObservers.add(appCtx)
        }

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                val target = lastTrafficView ?: trafficView
                val root = target.rootView ?: return
                applyFromRoot(root, target, appCtx)
            }
        }

        try {
            appCtx.contentResolver.registerContentObserver(
                Settings.System.getUriFor(SETTING_KEY),
                false,
                observer
            )
        } catch (t: Throwable) {
            XposedBridge.log("NetworkTrafficHook: registerContentObserver gagal -> ${t.message}")
        }
    }

    private fun applyFromRoot(root: View, trafficView: View, context: Context) {
        val clockId = context.resources.getIdentifier("clock", "id", SYSTEMUI_PKG)
        val iconsId = context.resources.getIdentifier("system_icons", "id", SYSTEMUI_PKG)

        val clockView = if (clockId != 0) root.findViewById<View>(clockId) else null
        val systemIcons = if (iconsId != 0) root.findViewById<ViewGroup>(iconsId) else null

        if (clockView == null && systemIcons == null) return

        val pos = try {
            Settings.System.getInt(context.contentResolver, SETTING_KEY, 0)
        } catch (_: Throwable) {
            0
        }

        updateTrafficPosition(trafficView, clockView, systemIcons, pos)
    }

    private fun findNetworkTrafficView(root: View): View? {
        if (root.javaClass.name.contains("NetworkTraffic")) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                val found = findNetworkTrafficView(root.getChildAt(i))
                if (found != null) return found
            }
        }
        return null
    }

    private fun updateTrafficPosition(
        trafficView: View,
        clockView: View?,
        systemIcons: ViewGroup?,
        position: Int
    ) {
        val currentParent = trafficView.parent as? ViewGroup

        if (position == 0 && clockView != null) {
            val clockParent = clockView.parent as? ViewGroup ?: return
            if (currentParent === clockParent) return
            currentParent?.removeView(trafficView)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).apply {
                marginStart = 8
                marginEnd = 8
            }

            val clockIndex = clockParent.indexOfChild(clockView)
            val insertIndex = (clockIndex + 1).coerceAtMost(clockParent.childCount)
            clockParent.addView(trafficView, insertIndex, params)
            trafficView.requestLayout()
        } else if (position != 0 && systemIcons != null) {
            if (currentParent === systemIcons) return
            currentParent?.removeView(trafficView)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).apply {
                marginStart = 8
                marginEnd = 8
            }

            systemIcons.addView(trafficView, 0, params)
            trafficView.requestLayout()
        }
    }
}
