package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppItem
import com.example.model.BatteryStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

class InstalledAppsRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(mainIntent, 0)
        }

        val selfPackage = context.packageName
        val seenPackages = HashSet<String>()
        val collator = Collator.getInstance(Locale.getDefault()).apply {
            strength = Collator.PRIMARY
        }

        resolveInfos
            .asSequence()
            .filter { info ->
                val pkg = info.activityInfo?.packageName
                pkg != null && pkg != selfPackage && seenPackages.add(pkg)
            }
            .map { info ->
                val activityInfo = info.activityInfo
                val label = info.loadLabel(packageManager)?.toString()?.trim()
                    .takeUnless { it.isNullOrEmpty() }
                    ?: activityInfo.packageName
                val iconBitmap = runCatching {
                    info.loadIcon(packageManager)?.toSquareImageBitmap(ICON_SIZE_PX)
                }.getOrNull()

                AppItem(
                    packageName = activityInfo.packageName,
                    activityName = activityInfo.name,
                    label = label,
                    iconBitmap = iconBitmap
                )
            }
            .sortedWith { a, b -> collator.compare(a.label, b.label) }
            .toList()
    }

    fun pickInitialSuggestedPins(apps: List<AppItem>): List<String> {
        if (apps.isEmpty()) return emptyList()
        val preferredKeywords = listOf(
            listOf("dialer", "phone", "telepon", "contacts"),
            listOf("messaging", "messages", "mms", "pesan", "whatsapp"),
            listOf("camera", "kamera"),
            listOf("chrome", "browser", "firefox", "webview"),
            listOf("settings", "pengaturan"),
            listOf("calendar", "kalender", "clock", "jam", "deskclock")
        )

        val picked = mutableListOf<String>()
        for (group in preferredKeywords) {
            if (picked.size >= 5) break
            val match = apps.firstOrNull { app ->
                app.packageName !in picked && group.any { kw ->
                    app.packageName.lowercase(Locale.ROOT).contains(kw) ||
                        app.label.lowercase(Locale.ROOT).contains(kw)
                }
            }
            if (match != null) {
                picked.add(match.packageName)
            }
        }

        if (picked.size < 5) {
            for (app in apps) {
                if (picked.size >= 5) break
                if (app.packageName !in picked) {
                    picked.add(app.packageName)
                }
            }
        }
        return picked
    }

    fun launchApp(app: AppItem): Boolean {
        val componentIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        if (startActivitySafe(componentIntent)) return true

        val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false
        return startActivitySafe(fallback)
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivitySafe(intent)
    }

    fun requestUninstall(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivitySafe(intent)
    }

    fun openDialer(): Boolean {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startActivitySafe(intent)
    }

    fun openCamera(): Boolean {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startActivitySafe(intent)
    }

    fun openHomeSettings() {
        val homeSettings = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!startActivitySafe(homeSettings)) {
            val chooser = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivitySafe(chooser)
        }
    }

    fun isDefaultHomeLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun readBatteryStatus(): BatteryStatus {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryIntent = context.registerReceiver(null, filter) ?: return BatteryStatus()
        val level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return BatteryStatus(level = pct.coerceIn(0, 100), isCharging = charging)
    }

    private fun startActivitySafe(intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun Drawable.toSquareImageBitmap(sizePx: Int): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
            val scaled = if (bitmap.width != sizePx || bitmap.height != sizePx) {
                Bitmap.createScaledBitmap(bitmap, sizePx, sizePx, true)
            } else {
                bitmap
            }
            return scaled.asImageBitmap()
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bitmap.asImageBitmap()
    }

    private companion object {
        const val ICON_SIZE_PX = 96
    }
}
