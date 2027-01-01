package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import com.example.model.HostCapabilities
import com.example.model.RomBrand
import com.example.model.RomInspection
import com.example.model.VmInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

object MultiRomDateFormatter {
    fun currentTimeLabel(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    fun currentDateLabel(): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            else -> String.format(Locale.US, "%.0f KB", kb)
        }
    }
}

class VmRepository(private val context: Context) {

    fun saveVms(list: List<VmInstance>) {
        val arr = JSONArray()
        list.forEach { vm ->
            val obj = JSONObject()
            obj.put("id", vm.id)
            obj.put("name", vm.name)
            obj.put("brand", vm.brand.name)
            obj.put("androidVersion", vm.androidVersion)
            obj.put("ramGb", vm.ramGb)
            obj.put("storageGb", vm.storageGb)
            obj.put("romFileName", vm.romFileName)
            obj.put("romSizeText", vm.romSizeText)
            obj.put("romHashPreview", vm.romHashPreview)
            obj.put("romFormat", vm.romFormat)
            obj.put("compatibilityNote", vm.compatibilityNote)
            obj.put("darkMode", vm.darkMode)
            obj.put("notes", vm.notes)
            obj.put("createdAt", vm.createdAt)
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_VMS, arr.toString())
            .apply()
    }

    fun loadVms(): List<VmInstance> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_VMS, null)
        if (raw.isNullOrBlank()) {
            val defaults = listOf(
                VmInstance(
                    id = UUID.randomUUID().toString(),
                    name = "Xiaomi HyperOS Lab",
                    brand = RomBrand.XIAOMI,
                    androidVersion = RomBrand.XIAOMI.defaultVersion,
                    ramGb = 6,
                    storageGb = 64,
                    romFileName = "hyperos_profile_template.vm",
                    romSizeText = "Hồ sơ mẫu",
                    romHashPreview = "PROFILE-XIAOMI",
                    romFormat = "Profile UI Simulator",
                    compatibilityNote = "Chế độ mô phỏng giao diện & không gian ghi chú độc lập.",
                    darkMode = true,
                    notes = "Máy ảo cấu hình mẫu phong cách Xiaomi HyperOS.",
                    createdAt = MultiRomDateFormatter.currentDateLabel(),
                ),
                VmInstance(
                    id = UUID.randomUUID().toString(),
                    name = "OPPO ColorOS Lab",
                    brand = RomBrand.OPPO,
                    androidVersion = RomBrand.OPPO.defaultVersion,
                    ramGb = 8,
                    storageGb = 128,
                    romFileName = "coloros_profile_template.vm",
                    romSizeText = "Hồ sơ mẫu",
                    romHashPreview = "PROFILE-OPPO",
                    romFormat = "Profile UI Simulator",
                    compatibilityNote = "Chế độ mô phỏng giao diện & không gian ghi chú độc lập.",
                    darkMode = true,
                    notes = "Máy ảo cấu hình mẫu phong cách OPPO ColorOS.",
                    createdAt = MultiRomDateFormatter.currentDateLabel(),
                ),
            )
            saveVms(defaults)
            return defaults
        }

        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<VmInstance>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val brandName = obj.optString("brand", RomBrand.CUSTOM.name)
                val brand = try {
                    RomBrand.valueOf(brandName)
                } catch (_: Exception) {
                    RomBrand.CUSTOM
                }
                result.add(
                    VmInstance(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        name = obj.optString("name", brand.osName),
                        brand = brand,
                        androidVersion = obj.optString("androidVersion", brand.defaultVersion),
                        ramGb = obj.optInt("ramGb", 4),
                        storageGb = obj.optInt("storageGb", 64),
                        romFileName = obj.optString("romFileName", "profile.vm"),
                        romSizeText = obj.optString("romSizeText", "Hồ sơ mẫu"),
                        romHashPreview = obj.optString("romHashPreview", "N/A"),
                        romFormat = obj.optString("romFormat", "Profile"),
                        compatibilityNote = obj.optString("compatibilityNote", ""),
                        darkMode = obj.optBoolean("darkMode", true),
                        notes = obj.optString("notes", ""),
                        createdAt = obj.optString("createdAt", MultiRomDateFormatter.currentDateLabel()),
                    ),
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun detectHostCapabilities(): HostCapabilities {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val stat = StatFs(Environment.getDataDirectory().path)
        val kvm = File("/dev/kvm")
        val rootPaths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/app/Superuser.apk",
        )
        val avf = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.hasSystemFeature("android.software.virtualization_framework")
        } else {
            false
        }

        return HostCapabilities(
            manufacturer = Build.MANUFACTURER.uppercase(Locale.getDefault()),
            model = Build.MODEL,
            androidRelease = Build.VERSION.RELEASE ?: "?",
            sdkInt = Build.VERSION.SDK_INT,
            abis = Build.SUPPORTED_ABIS.joinToString(", "),
            totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0),
            freeRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0),
            totalStorageGb = stat.totalBytes / (1024.0 * 1024.0 * 1024.0),
            freeStorageGb = stat.availableBytes / (1024.0 * 1024.0 * 1024.0),
            kvmExists = kvm.exists(),
            kvmReadable = kvm.exists() && kvm.canRead(),
            avfSupported = avf,
            rootBinaryFound = rootPaths.any { File(it).exists() },
            termuxInstalled = isPackageInstalled("com.termux"),
            shizukuInstalled = isPackageInstalled("moe.shizuku.privileged.api"),
        )
    }

    suspend fun inspectRomUri(uri: Uri): RomInspection = withContext(Dispatchers.IO) {
        val (fileName, fileSize) = queryFileNameAndSize(uri)
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        val maxHashBytes = 16L * 1024L * 1024L
        var hashedTotal = 0L

        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                while (hashedTotal < maxHashBytes) {
                    val toRead = minOf(buffer.size.toLong(), maxHashBytes - hashedTotal).toInt()
                    val read = stream.read(buffer, 0, toRead)
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                    hashedTotal += read
                }
            }
        } catch (_: Exception) {
        }

        val shaHex = digest.digest()
            .take(8)
            .joinToString("") { "%02x".format(it) }
            .uppercase(Locale.US)

        val lowerName = fileName.lowercase(Locale.getDefault())
        val markers = mutableListOf<String>()
        var scannedEntries = 0
        var propText = ""

        val isZipCandidate = lowerName.endsWith(".zip") || lowerName.endsWith(".ozip")
        if (isZipCandidate) {
            try {
                context.contentResolver.openInputStream(uri)?.use { raw ->
                    ZipInputStream(raw).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null && scannedEntries < 400) {
                            scannedEntries++
                            val entryName = entry.name
                            val entryLower = entryName.lowercase(Locale.getDefault())
                            when {
                                entryLower == "payload.bin" -> markers.add("payload.bin (A/B OTA)")
                                entryLower.contains("updater-script") -> markers.add("updater-script (Recovery)")
                                entryLower.endsWith("system.img") -> markers.add("system.img")
                                entryLower.endsWith("super.img") -> markers.add("super.img (Dynamic Partitions)")
                                entryLower.endsWith("vendor.img") -> markers.add("vendor.img (HAL độc quyền)")
                                entryLower.endsWith("boot.img") -> markers.add("boot.img (Kernel gốc)")
                                entryLower.endsWith("vbmeta.img") -> markers.add("vbmeta.img (Verified Boot)")
                                entryLower.contains("system.new.dat") -> markers.add("system.new.dat")
                                entryLower.contains("metadata") && entryLower.contains("ota") -> markers.add("OTA metadata")
                            }
                            if (entryLower.endsWith("build.prop") && propText.isEmpty()) {
                                val out = ByteArrayOutputStream()
                                val tmp = ByteArray(4096)
                                var total = 0
                                while (total < 65536) {
                                    val r = zis.read(tmp, 0, minOf(tmp.size, 65536 - total))
                                    if (r <= 0) break
                                    out.write(tmp, 0, r)
                                    total += r
                                }
                                propText = out.toString("UTF-8")
                                markers.add("build.prop")
                            }
                            zis.closeEntry()
                            entry = zis.nextEntry
                        }
                    }
                }
            } catch (_: Exception) {
                markers.add("Không thể đọc mục ZIP (file mã hóa hoặc định dạng riêng như OZIP)")
            }
        }

        val combinedText = "$fileName\n$propText\n${markers.joinToString("\n")}"
        val detectedBrand = guessBrandFromText(combinedText)

        var detectedVersion = detectedBrand.defaultVersion
        if (propText.isNotEmpty()) {
            val lines = propText.lines()
            val androidVer = lines.firstOrNull { it.startsWith("ro.build.version.release=") }
                ?.substringAfter("=")?.trim()
            val miVer = lines.firstOrNull {
                it.startsWith("ro.mi.os.version.name=") || it.startsWith("ro.miui.ui.version.name=")
            }?.substringAfter("=")?.trim()
            val oplusVer = lines.firstOrNull {
                it.startsWith("ro.build.version.oplusrom=") || it.startsWith("ro.build.version.opporom=")
            }?.substringAfter("=")?.trim()
            if (!miVer.isNullOrBlank()) {
                detectedVersion = "$miVer • Android ${androidVer ?: "?"}"
            } else if (!oplusVer.isNullOrBlank()) {
                detectedVersion = "ColorOS $oplusVer • Android ${androidVer ?: "?"}"
            } else if (!androidVer.isNullOrBlank()) {
                detectedVersion = "${detectedBrand.osName} • Android $androidVer"
            }
        }

        val detectedFormat = when {
            lowerName.endsWith(".ozip") -> "OPPO Encrypted OZIP"
            lowerName.endsWith(".img") -> "Raw Partition Image (.img)"
            lowerName.endsWith(".tar") || lowerName.endsWith(".tar.md5") -> "Samsung Odin TAR"
            markers.any { it.contains("payload.bin") } -> "Android A/B OTA ZIP"
            markers.any { it.contains("updater-script") } -> "Recovery Flashable ZIP"
            isZipCandidate -> "ZIP Archive"
            else -> "Tệp ảnh / ROM khác"
        }

        val isStockVendor = markers.any {
            it.contains("vendor.img") || it.contains("vbmeta.img") ||
                it.contains("payload.bin") || it.contains("super.img")
        } || lowerName.endsWith(".ozip") || lowerName.endsWith(".tar.md5")

        val compatibility = if (isStockVendor) {
            "Phát hiện cấu trúc ROM gốc hãng (có vendor/boot/AVB hoặc gói mã hóa). Không thể khởi động trực tiếp như máy thật bên trong APK; app sẽ gắn thông tin ROM này vào máy ảo ${detectedBrand.osName} (UI Profile) để quản lý và chạy mô phỏng."
        } else if (lowerName.endsWith(".img")) {
            "Đã đọc tệp ảnh .img. Nếu là ảnh Android GSI ARM64 hoặc Linux ARM64 không mã hóa, bạn có thể xuất lệnh QEMU ARM64 ở mục Phần cứng để chạy thử trên Termux/AVF."
        } else {
            "Gói tệp đã được kiểm tra. App sẽ tạo hồ sơ máy ảo ${detectedBrand.osName} gắn với thông tin gói ROM này."
        }

        RomInspection(
            fileName = fileName,
            sizeBytes = fileSize,
            sizeFormatted = MultiRomDateFormatter.formatBytes(fileSize),
            sha256Prefix = shaHex,
            detectedBrand = detectedBrand,
            detectedFormat = detectedFormat,
            detectedVersion = detectedVersion,
            entryCountScanned = scannedEntries,
            keyMarkers = markers.distinct(),
            isStockVendorRom = isStockVendor,
            compatibilitySummary = compatibility,
        )
    }

    private fun isPackageInstalled(pkg: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    pkg,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(pkg, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun guessBrandFromText(text: String): RomBrand {
        val lower = text.lowercase(Locale.getDefault())
        return when {
            listOf("miui", "hyperos", "xiaomi", "redmi", "poco", "xm_").any { lower.contains(it) } ->
                RomBrand.XIAOMI
            listOf("coloros", "oppo", "oplus", "realme", "oneplus", "ozip").any { lower.contains(it) } ->
                RomBrand.OPPO
            listOf("samsung", "oneui", "sm-", "ap_", "csc_").any { lower.contains(it) } ->
                RomBrand.SAMSUNG
            listOf("pixel", "google", "aosp", "oriole", "cheetah", "husky", "tokay").any { lower.contains(it) } ->
                RomBrand.PIXEL
            else -> RomBrand.CUSTOM
        }
    }

    private fun queryFileNameAndSize(uri: Uri): Pair<String, Long> {
        var name = "rom_package"
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
            }
        }
        return name to size
    }

    companion object {
        private const val PREFS_NAME = "multirom_vm_prefs_v1"
        private const val KEY_VMS = "vm_instances"
    }
}
