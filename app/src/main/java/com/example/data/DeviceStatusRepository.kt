package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import com.example.R
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

enum class TuningTipId(val key: String) {
    ANIMATION_SCALES("animation_scales"),
    STORAGE_FREE("storage_free"),
    RAM_PLUS("ram_plus"),
    SLEEPING_APPS("sleeping_apps"),
    TRIM_BACKGROUND("trim_background")
}

data class DeviceMetrics(
    val ramDisplay: String,
    val storageDisplay: String,
    val batteryDisplay: String,
    val statusMessage: String,
    val ramUsageFraction: Float?,
    val storageUsageFraction: Float?,
    val batteryFraction: Float?,
    val isLowMemory: Boolean,
    val rawAvailMemBytes: Long = 0L,
    val freeStoragePercent: Int = 0,
    val maxAnimationScale: Float? = null
)

class DeviceStatusRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun readDeviceMetrics(): DeviceMetrics {
        return try {
            val activityManager =
                context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memoryInfo = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memoryInfo)

            val ramText = context.getString(
                R.string.format_available_of,
                formatBytes(memoryInfo.availMem),
                formatBytes(memoryInfo.totalMem)
            )
            val ramUsedFraction = if (memoryInfo.totalMem > 0L) {
                (memoryInfo.availMem.toFloat() / memoryInfo.totalMem.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            }

            val statFs = StatFs(Environment.getDataDirectory().path)
            val availableBytes = statFs.availableBytes
            val totalBytes = statFs.totalBytes
            val storageText = context.getString(
                R.string.format_free_of,
                formatBytes(availableBytes),
                formatBytes(totalBytes)
            )
            val storageFreeFraction = if (totalBytes > 0L) {
                (availableBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            }
            val freeStoragePct = if (totalBytes > 0L) {
                ((availableBytes.toDouble() / totalBytes.toDouble()) * 100.0).roundToInt()
                    .coerceIn(0, 100)
            } else {
                0
            }

            val batteryManager =
                context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val pct = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            val batteryText = if (pct in 0..100) {
                "$pct%"
            } else {
                context.getString(R.string.status_unavailable)
            }
            val batteryFraction = if (pct in 0..100) pct / 100f else null

            val statusMessage = if (memoryInfo.lowMemory) {
                context.getString(R.string.status_updated_low_mem)
            } else {
                context.getString(R.string.status_updated_normal_mem)
            }

            val maxAnimScale = readMaxAnimationScale()

            DeviceMetrics(
                ramDisplay = ramText,
                storageDisplay = storageText,
                batteryDisplay = batteryText,
                statusMessage = statusMessage,
                ramUsageFraction = ramUsedFraction,
                storageUsageFraction = storageFreeFraction,
                batteryFraction = batteryFraction,
                isLowMemory = memoryInfo.lowMemory,
                rawAvailMemBytes = memoryInfo.availMem,
                freeStoragePercent = freeStoragePct,
                maxAnimationScale = maxAnimScale
            )
        } catch (_: Exception) {
            DeviceMetrics(
                ramDisplay = context.getString(R.string.status_unavailable),
                storageDisplay = context.getString(R.string.status_unavailable),
                batteryDisplay = context.getString(R.string.status_unavailable),
                statusMessage = context.getString(R.string.status_error_partial),
                ramUsageFraction = null,
                storageUsageFraction = null,
                batteryFraction = null,
                isLowMemory = false
            )
        }
    }

    fun trimAppMemoryAndCache() {
        runCatching {
            clearDirectoryContents(context.cacheDir)
            context.externalCacheDir?.let { clearDirectoryContents(it) }
            Runtime.getRuntime().gc()
        }
    }

    fun loadCompletedTips(): Set<TuningTipId> {
        val savedKeys = prefs.getStringSet(KEY_COMPLETED_TIPS, emptySet()).orEmpty()
        return TuningTipId.entries.filter { it.key in savedKeys }.toSet()
    }

    fun saveCompletedTips(tips: Set<TuningTipId>) {
        prefs.edit()
            .putStringSet(KEY_COMPLETED_TIPS, tips.map { it.key }.toSet())
            .apply()
    }

    fun formatBytes(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) {
            String.format(Locale.getDefault(), "%.2f GB", gb)
        } else {
            String.format(Locale.getDefault(), "%.0f MB", bytes / (1024.0 * 1024.0))
        }
    }

    private fun readMaxAnimationScale(): Float? {
        return runCatching {
            val resolver = context.contentResolver
            val window = Settings.Global.getFloat(resolver, Settings.Global.WINDOW_ANIMATION_SCALE)
            val transition =
                Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE)
            val animator =
                Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE)
            maxOf(window, transition, animator)
        }.getOrNull()
    }

    private fun clearDirectoryContents(dir: File?) {
        if (dir == null || !dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            runCatching { child.deleteRecursively() }
        }
    }

    private companion object {
        const val PREFS_NAME = "a32_turbo_prefs"
        const val KEY_COMPLETED_TIPS = "completed_tips"
    }
}
