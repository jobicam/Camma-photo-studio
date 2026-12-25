package com.example.processing

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.model.AdjustmentState
import com.example.model.ColorGradeState
import com.example.model.CurvesState
import com.example.model.CustomPreset
import com.example.model.HslState
import com.example.model.Lut3D
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.util.UUID

sealed class PresetLutImportResult {
    data class ImportedPreset(val preset: CustomPreset, val embeddedLut: Lut3D? = null) : PresetLutImportResult()
    data class ImportedPresetPack(
        val packName: String,
        val importedPresets: List<CustomPreset>,
        val importedLuts: List<Lut3D>,
        val skippedDuplicates: Int
    ) : PresetLutImportResult()
    data class ImportedLut(val lut: Lut3D) : PresetLutImportResult()
    data class Error(val message: String) : PresetLutImportResult()
}

data class PortablePresetBundle(
    val formatVersion: Int = 1,
    val app: String = "CammaPhotoStudio",
    val preset: CustomPreset,
    val embeddedLutCubeText: String? = null,
    val embeddedLutName: String? = null
)

data class PortablePresetPack(
    val formatVersion: Int = 1,
    val app: String = "CammaPhotoStudio",
    val packName: String = "Camma Preset Pack",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val presets: List<PortablePresetBundle> = emptyList()
)

data class PresetPackPreview(
    val pack: PortablePresetPack,
    val totalCount: Int,
    val duplicateNames: List<String>
)

object PresetLutRepository {

    private const val PRESETS_DIR = "camma_presets"
    private const val PRESETS_FILE = "custom_presets.json"
    private const val LUTS_DIR = "camma_luts"
    private const val SHARE_CACHE_DIR = "shared_presets"
    private const val STALE_SHARE_MAX_AGE_MS = 24L * 60L * 60L * 1000L

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val presetListType by lazy {
        Types.newParameterizedType(List::class.java, CustomPreset::class.java)
    }

    private val presetListAdapter by lazy {
        moshi.adapter<List<CustomPreset>>(presetListType)
    }

    private val bundleAdapter by lazy {
        moshi.adapter(PortablePresetBundle::class.java)
    }

    private val packAdapter by lazy {
        moshi.adapter(PortablePresetPack::class.java)
    }

    private val singlePresetAdapter by lazy {
        moshi.adapter(CustomPreset::class.java)
    }

    private const val MAX_PACK_BYTES = 5 * 1024 * 1024
    private const val MAX_PACK_PRESETS = 50

    fun loadCustomPresets(context: Context): List<CustomPreset> {
        return try {
            val file = File(File(context.filesDir, PRESETS_DIR), PRESETS_FILE)
            if (!file.exists()) return emptyList()
            val json = file.readText()
            presetListAdapter.fromJson(json).orEmpty().sortedByDescending { it.createdAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomPreset(context: Context, preset: CustomPreset): List<CustomPreset> {
        val existing = loadCustomPresets(context).filterNot { it.id == preset.id }
        val updated = listOf(preset) + existing
        persistCustomPresets(context, updated)
        return updated
    }

    fun deleteCustomPreset(context: Context, presetId: String): List<CustomPreset> {
        val updated = loadCustomPresets(context).filterNot { it.id == presetId }
        persistCustomPresets(context, updated)
        return updated
    }

    private fun persistCustomPresets(context: Context, presets: List<CustomPreset>) {
        val dir = File(context.filesDir, PRESETS_DIR).apply { mkdirs() }
        val file = File(dir, PRESETS_FILE)
        file.writeText(presetListAdapter.toJson(presets))
    }

    fun loadAllLuts(context: Context): List<Lut3D> {
        val customDir = File(context.filesDir, LUTS_DIR)
        val customLuts = if (customDir.exists()) {
            customDir.listFiles()
                ?.filter { it.isFile && it.extension.equals("cube", ignoreCase = true) }
                ?.sortedByDescending { it.lastModified() }
                ?.mapNotNull { file ->
                    try {
                        val id = file.nameWithoutExtension
                        CubeLutParser.parseCubeLut(
                            id = id,
                            fallbackName = file.nameWithoutExtension.removePrefix("lut_"),
                            content = file.readText(),
                            isBuiltIn = false
                        )
                    } catch (_: Exception) {
                        null
                    }
                }
                .orEmpty()
        } else {
            emptyList()
        }
        return customLuts + BuiltInLuts.ALL
    }

    fun saveCustomLut(context: Context, lut: Lut3D): Lut3D {
        val dir = File(context.filesDir, LUTS_DIR).apply { mkdirs() }
        val file = File(dir, "${lut.id}.cube")
        file.writeText(CubeLutParser.serializeCubeLut(lut))
        return lut
    }

    fun deleteCustomLut(context: Context, lutId: String): List<Lut3D> {
        val file = File(File(context.filesDir, LUTS_DIR), "$lutId.cube")
        if (file.exists()) file.delete()
        return loadAllLuts(context)
    }

    fun readTextFromUriSafely(context: Context, uri: Uri): Pair<String, String>? {
        val displayName = resolveDisplayName(context, uri) ?: "Imported"
        val text = context.contentResolver.openInputStream(uri)?.use { stream ->
            val buf = ByteArray(8192)
            val out = java.io.ByteArrayOutputStream()
            var total = 0
            while (true) {
                val read = stream.read(buf)
                if (read <= 0) break
                total += read
                if (total > MAX_PACK_BYTES) return null
                out.write(buf, 0, read)
            }
            out.toString(Charsets.UTF_8.name())
        } ?: return null
        return displayName to text
    }

    fun importFromUri(context: Context, uri: Uri): PresetLutImportResult {
        return try {
            val (displayName, content) = readTextFromUriSafely(context, uri)
                ?: return PresetLutImportResult.Error("Unable to read selected file (or exceeds 5 MB limit)")

            importFromText(context, displayName, content)
        } catch (e: Exception) {
            PresetLutImportResult.Error(e.message ?: "Import failed")
        }
    }

    fun importFromText(context: Context, fileName: String, content: String): PresetLutImportResult {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            return PresetLutImportResult.Error("Selected file is empty")
        }

        val lowerName = fileName.lowercase()
        val isJsonFile = lowerName.endsWith(".json") || trimmed.startsWith("{")
        val looksLikeCube = !isJsonFile && (
            lowerName.endsWith(".cube") ||
                trimmed.contains("LUT_3D_SIZE", ignoreCase = true)
            )

        if (looksLikeCube) {
            val cleanName = fileName.substringBeforeLast('.').ifBlank { "Imported 3D LUT" }
            val lutId = "custom_${UUID.randomUUID().toString().take(8)}"
            val parsed = CubeLutParser.parseCubeLut(
                id = lutId,
                fallbackName = cleanName,
                content = trimmed,
                isBuiltIn = false
            )
            saveCustomLut(context, parsed)
            return PresetLutImportResult.ImportedLut(parsed)
        }

        // Try multi-preset pack format first
        if (trimmed.contains("\"presets\"")) {
            val pack = parsePresetPackFromText(trimmed)
            if (pack != null) {
                return importPresetPack(context, pack, skipDuplicates = false)
            }
        }

        // Otherwise attempt JSON preset bundle or plain CustomPreset JSON
        val bundle = try {
            bundleAdapter.fromJson(trimmed)
        } catch (_: Exception) {
            null
        }
        if (bundle != null) {
            var importedLut: Lut3D? = null
            var targetLutId = bundle.preset.lutId
            if (!bundle.embeddedLutCubeText.isNullOrBlank()) {
                val newLutId = "custom_${UUID.randomUUID().toString().take(8)}"
                val lutName = bundle.embeddedLutName
                    ?: "${bundle.preset.name} LUT"
                val parsedLut = CubeLutParser.parseCubeLut(
                    id = newLutId,
                    fallbackName = lutName,
                    content = bundle.embeddedLutCubeText,
                    isBuiltIn = false
                )
                saveCustomLut(context, parsedLut)
                importedLut = parsedLut
                targetLutId = parsedLut.id
            }

            val importedPreset = bundle.preset.copy(
                id = "preset_${UUID.randomUUID().toString().take(8)}",
                createdAtMillis = System.currentTimeMillis(),
                lutId = targetLutId
            )
            saveCustomPreset(context, importedPreset)
            return PresetLutImportResult.ImportedPreset(importedPreset, importedLut)
        }

        val single = try {
            singlePresetAdapter.fromJson(trimmed)
        } catch (_: Exception) {
            null
        }
        if (single != null) {
            val importedPreset = single.copy(
                id = "preset_${UUID.randomUUID().toString().take(8)}",
                createdAtMillis = System.currentTimeMillis()
            )
            saveCustomPreset(context, importedPreset)
            return PresetLutImportResult.ImportedPreset(importedPreset)
        }

        return PresetLutImportResult.Error("Unsupported file format. Choose a .cube 3D LUT, .json preset, or .camma-pack.json pack.")
    }

    fun parsePresetPackFromText(content: String): PortablePresetPack? {
        val trimmed = content.trim()
        if (trimmed.isEmpty() || trimmed.toByteArray(Charsets.UTF_8).size > MAX_PACK_BYTES) return null
        return try {
            val pack = packAdapter.fromJson(trimmed) ?: return null
            if (pack.formatVersion !in 1..2 || pack.presets.isEmpty() || pack.presets.size > MAX_PACK_PRESETS) {
                return null
            }
            pack
        } catch (_: Exception) {
            null
        }
    }

    fun previewPresetPack(context: Context, content: String): PresetPackPreview? {
        val pack = parsePresetPackFromText(content) ?: return null
        val existingNames = loadCustomPresets(context).map { it.name.trim().lowercase() }.toSet()
        val duplicates = pack.presets
            .map { it.preset.name.trim() }
            .filter { it.lowercase() in existingNames }
            .distinct()
        return PresetPackPreview(
            pack = pack,
            totalCount = pack.presets.size,
            duplicateNames = duplicates
        )
    }

    fun importPresetPack(
        context: Context,
        pack: PortablePresetPack,
        skipDuplicates: Boolean
    ): PresetLutImportResult {
        val existingList = loadCustomPresets(context)
        val usedNames = existingList.map { it.name.trim().lowercase() }.toMutableSet()
        val importedPresets = mutableListOf<CustomPreset>()
        val importedLuts = mutableListOf<Lut3D>()
        var skipped = 0

        for (bundle in pack.presets.take(MAX_PACK_PRESETS)) {
            val baseName = bundle.preset.name.trim().ifBlank { "Imported Look" }
            val isDuplicate = baseName.lowercase() in usedNames
            if (isDuplicate && skipDuplicates) {
                skipped++
                continue
            }
            val finalName = if (!isDuplicate) {
                baseName
            } else {
                var idx = 2
                var candidate = "$baseName ($idx)"
                while (candidate.lowercase() in usedNames) {
                    idx++
                    candidate = "$baseName ($idx)"
                }
                candidate
            }
            usedNames.add(finalName.lowercase())

            var targetLutId = bundle.preset.lutId
            if (!bundle.embeddedLutCubeText.isNullOrBlank()) {
                val parsedLut = runCatching {
                    CubeLutParser.parseCubeLut(
                        id = "custom_${UUID.randomUUID().toString().take(8)}",
                        fallbackName = bundle.embeddedLutName ?: "$finalName LUT",
                        content = bundle.embeddedLutCubeText,
                        isBuiltIn = false
                    )
                }.getOrNull()
                if (parsedLut != null) {
                    saveCustomLut(context, parsedLut)
                    importedLuts.add(parsedLut)
                    targetLutId = parsedLut.id
                }
            }

            val importedPreset = bundle.preset.copy(
                id = "preset_${UUID.randomUUID().toString().take(8)}",
                name = finalName,
                createdAtMillis = System.currentTimeMillis(),
                lutId = targetLutId
            )
            importedPresets.add(importedPreset)
        }

        if (importedPresets.isNotEmpty()) {
            persistCustomPresets(context, importedPresets.reversed() + existingList)
        }
        return PresetLutImportResult.ImportedPresetPack(
            packName = pack.packName,
            importedPresets = importedPresets,
            importedLuts = importedLuts,
            skippedDuplicates = skipped
        )
    }

    fun exportPresetToJson(preset: CustomPreset, activeLut: Lut3D?): String {
        val cubeText = if (activeLut != null && !activeLut.isBuiltIn) {
            CubeLutParser.serializeCubeLut(activeLut)
        } else {
            null
        }
        val bundle = PortablePresetBundle(
            preset = preset,
            embeddedLutCubeText = cubeText,
            embeddedLutName = activeLut?.name
        )
        return bundleAdapter.toJson(bundle)
    }

    fun exportPresetPackToJson(
        packName: String,
        presets: List<CustomPreset>,
        allLuts: List<Lut3D>
    ): String {
        val bundles = presets.take(MAX_PACK_PRESETS).map { preset ->
            val assocLut = preset.lutId?.let { id -> allLuts.firstOrNull { it.id == id } }
            val cubeText = if (assocLut != null && !assocLut.isBuiltIn) {
                CubeLutParser.serializeCubeLut(assocLut)
            } else {
                null
            }
            PortablePresetBundle(
                preset = preset,
                embeddedLutCubeText = cubeText,
                embeddedLutName = assocLut?.name
            )
        }
        val pack = PortablePresetPack(
            packName = packName.trim().ifBlank { "Camma Preset Pack" },
            createdAtMillis = System.currentTimeMillis(),
            presets = bundles
        )
        return packAdapter.toJson(pack)
    }

    fun createSharePresetPackIntent(
        context: Context,
        packName: String,
        presets: List<CustomPreset>,
        allLuts: List<Lut3D>
    ): Intent {
        pruneStaleShareFiles(context)
        val shareDir = File(context.cacheDir, SHARE_CACHE_DIR).apply { mkdirs() }
        val safeName = sanitizeFilename(packName).ifBlank { "CammaPack" }
        val outFile = File(shareDir, "$safeName.camma-pack.json")
        outFile.writeText(exportPresetPackToJson(packName, presets, allLuts))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Camma Preset Pack: $packName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share Preset Pack: $packName")
    }

    fun createSharePresetIntent(
        context: Context,
        preset: CustomPreset,
        allLuts: List<Lut3D>
    ): Intent {
        pruneStaleShareFiles(context)
        val shareDir = File(context.cacheDir, SHARE_CACHE_DIR).apply { mkdirs() }
        val safeName = sanitizeFilename(preset.name).ifBlank { "CammaPreset" }
        val outFile = File(shareDir, "${safeName}.camma.json")
        val associatedLut = preset.lutId?.let { id -> allLuts.firstOrNull { it.id == id } }
        outFile.writeText(exportPresetToJson(preset, associatedLut))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Camma Preset: ${preset.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share Preset: ${preset.name}")
    }

    fun createShareLutIntent(context: Context, lut: Lut3D): Intent {
        pruneStaleShareFiles(context)
        val shareDir = File(context.cacheDir, SHARE_CACHE_DIR).apply { mkdirs() }
        val safeName = sanitizeFilename(lut.name).ifBlank { "CammaLUT" }
        val outFile = File(shareDir, "${safeName}.cube")
        outFile.writeText(CubeLutParser.serializeCubeLut(lut))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Camma 3D LUT: ${lut.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share 3D LUT: ${lut.name}")
    }

    private fun pruneStaleShareFiles(context: Context) {
        val shareDir = File(context.cacheDir, SHARE_CACHE_DIR)
        if (!shareDir.exists()) return
        val cutoff = System.currentTimeMillis() - STALE_SHARE_MAX_AGE_MS
        shareDir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < cutoff) {
                file.delete()
            }
        }
    }

    private fun sanitizeFilename(raw: String): String =
        raw.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(40)

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: uri.lastPathSegment
        } catch (_: Exception) {
            uri.lastPathSegment
        }
    }

    fun buildPresetFromState(
        name: String,
        adjustments: AdjustmentState,
        filterId: String,
        filterIntensity: Float,
        colorGrade: ColorGradeState,
        curves: CurvesState,
        hsl: HslState,
        lutId: String?,
        lutIntensity: Float
    ): CustomPreset {
        return CustomPreset(
            id = "preset_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().ifBlank { "Custom Look" },
            createdAtMillis = System.currentTimeMillis(),
            adjustments = adjustments,
            filterId = filterId,
            filterIntensity = filterIntensity,
            colorGrade = colorGrade,
            curves = curves,
            hsl = hsl,
            lutId = lutId,
            lutIntensity = lutIntensity
        )
    }
}
