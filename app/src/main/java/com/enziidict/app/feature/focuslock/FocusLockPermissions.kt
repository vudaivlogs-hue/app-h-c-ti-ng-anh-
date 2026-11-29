package com.enziidict.app.feature.focuslock

import android.annotation.SuppressLint
import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import com.enziidict.app.core.database.FocusLockPolicyEvaluator

data class InstalledAppInfo(
    val packageName: String,
    val label: String
)

object FocusLockPermissions {

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        if (EnziiAppLockAccessibilityService.isRunning.get()) return true

        val enabledFlag = runCatching {
            Settings.Secure.getInt(
                context.contentResolver,
                Settings.Secure.ACCESSIBILITY_ENABLED,
                0
            )
        }.getOrDefault(0)
        if (enabledFlag != 1) return false

        val enabledServices = runCatching {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
        }.getOrNull().orEmpty()

        return isAccessibilityEnabledInSettingString(
            enabledServices = enabledServices,
            packageName = context.packageName,
            serviceClassName = EnziiAppLockAccessibilityService::class.java.name
        )
    }

    internal fun isAccessibilityEnabledInSettingString(
        enabledServices: String,
        packageName: String,
        serviceClassName: String
    ): Boolean {
        if (enabledServices.isBlank()) return false
        val expectedFull = "$packageName/$serviceClassName"
        val shortSuffix = if (serviceClassName.startsWith(packageName)) {
            serviceClassName.removePrefix(packageName)
        } else {
            null
        }
        val expectedShort = shortSuffix?.let { "$packageName/$it" }

        return enabledServices.split(':')
            .map { it.trim() }
            .any { entry ->
                if (entry.equals(expectedFull, ignoreCase = true) ||
                    (expectedShort != null && entry.equals(expectedShort, ignoreCase = true))
                ) {
                    true
                } else {
                    val parsed = ComponentName.unflattenFromString(entry)
                    parsed != null &&
                        parsed.packageName == packageName &&
                        parsed.className == serviceClassName
                }
            }
    }

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun hasOverlayPermission(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            openAppDetailsSettings(context)
        }
    }

    fun openUsageStatsSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            openAppDetailsSettings(context)
        }
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            openAppDetailsSettings(context)
        }
    }

    @SuppressLint("BatteryLife")
    fun openBatteryOptimizationSettings(context: Context) {
        val requestIntent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(requestIntent) }.onFailure {
            val listIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(listIntent) }.onFailure {
                openAppDetailsSettings(context)
            }
        }
    }

    fun openOemAutostartSettings(context: Context) {
        val candidates = listOf(
            ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity"
            ),
            ComponentName(
                "com.coloros.safecenter",
                "com.coloros.safecenter.permission.startup.StartupAppListActivity"
            ),
            ComponentName(
                "com.coloros.safecenter",
                "com.coloros.safecenter.startupapp.StartupAppListActivity"
            ),
            ComponentName(
                "com.oplus.safecenter",
                "com.oplus.safecenter.permission.startup.StartupAppListActivity"
            ),
            ComponentName(
                "com.iqoo.secure",
                "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"
            ),
            ComponentName(
                "com.samsung.android.lool",
                "com.samsung.android.sm.battery.ui.BatteryActivity"
            ),
            ComponentName(
                "com.huawei.systemmanager",
                "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"
            )
        )
        for (component in candidates) {
            val intent = Intent().apply {
                this.component = component
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(intent) }.isSuccess) {
                return
            }
        }
        openAppDetailsSettings(context)
    }

    fun openAppDetailsSettings(context: Context) {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(fallback) }
    }

    fun getOemAutostartGuide(manufacturer: String = Build.MANUFACTURER.orEmpty()): String {
        val oem = manufacturer.trim().lowercase()
        return when {
            oem.contains("xiaomi") || oem.contains("redmi") || oem.contains("poco") ->
                "Xiaomi / HyperOS: Bật \"Tự khởi chạy\" (Autostart), chọn Pin = \"Không hạn chế\" và kéo khóa app trong màn hình Đa nhiệm."
            oem.contains("oppo") || oem.contains("realme") || oem.contains("oneplus") ->
                "OPPO / ColorOS: Bật \"Tự khởi chạy\" (Auto-launch), cho phép hoạt động nền trong Quản lý pin và khóa app ở Đa nhiệm."
            oem.contains("samsung") ->
                "Samsung One UI: Vào Pin → Giới hạn sử dụng nền → thêm Enzii Dict vào \"Ứng dụng không bao giờ ngủ\" và đặt Pin = Không hạn chế."
            else ->
                "Bật \"Tự khởi chạy\" (Autostart) & đặt Pin = \"Không hạn chế\" trong Thông tin ứng dụng để máy không tự tắt dịch vụ khi dọn RAM."
        }
    }

    fun loadInstalledLaunchableApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val seen = LinkedHashMap<String, InstalledAppInfo>()
        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (FocusLockPolicyEvaluator.isProtectedSystemPackage(pkg, context.packageName)) continue
            if (pkg !in seen) {
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                    .trim()
                    .ifEmpty { pkg }
                seen[pkg] = InstalledAppInfo(packageName = pkg, label = label)
            }
        }
        return seen.values.sortedBy { it.label.lowercase() }
    }
}
