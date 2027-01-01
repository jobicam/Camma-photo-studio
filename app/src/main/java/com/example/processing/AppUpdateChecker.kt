package com.example.processing

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.core.content.pm.PackageInfoCompat
import com.example.BuildConfig
import com.example.model.UpdateManifest
import com.example.model.UpdateStatus
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.concurrent.TimeUnit

object AppUpdateChecker {

    const val DEFAULT_UPDATE_FEED_URL = "https://github.com/jobicam/Camma-photo-studio"

    fun isCustomLinkEnabled(versionName: String = BuildConfig.VERSION_NAME): Boolean =
        !versionName.contains("beta.1", ignoreCase = true)

    fun isOfficialUpdateFeedUrl(rawUrl: String): Boolean {
        val normalized = normalizeFeedUrl(rawUrl).trimEnd('/')
        if (normalized.isEmpty()) return false
        val officialApi = normalizeFeedUrl(DEFAULT_UPDATE_FEED_URL).trimEnd('/')
        return normalized.equals(officialApi, ignoreCase = true) ||
            normalized.equals(DEFAULT_UPDATE_FEED_URL, ignoreCase = true) ||
            normalized.startsWith("https://api.github.com/repos/jobicam/Camma-photo-studio/", ignoreCase = true) ||
            normalized.startsWith("https://raw.githubusercontent.com/jobicam/Camma-photo-studio/", ignoreCase = true) ||
            normalized.startsWith("https://github.com/jobicam/Camma-photo-studio/", ignoreCase = true)
    }

    fun resolveEffectiveFeedUrl(
        requestedFeedUrl: String,
        versionName: String = BuildConfig.VERSION_NAME
    ): String {
        if (!isCustomLinkEnabled(versionName)) {
            return DEFAULT_UPDATE_FEED_URL
        }
        val candidate = requestedFeedUrl.trim()
        if (candidate.isBlank()) return DEFAULT_UPDATE_FEED_URL
        val normalized = normalizeFeedUrl(candidate)
        return if (isSafePublicHttpsUrl(normalized)) candidate else DEFAULT_UPDATE_FEED_URL
    }

    fun isSafePublicHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || containsTemplatePlaceholder(trimmed)) return false
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (!uri.userInfo.isNullOrBlank()) return false
        val host = uri.host?.trim()?.lowercase()?.trimEnd('.') ?: return false
        if (host.isEmpty()) return false
        if (host == "localhost" ||
            host.endsWith(".localhost") ||
            host.endsWith(".local") ||
            host.endsWith(".internal")
        ) {
            return false
        }
        if (isPrivateOrLocalIpLiteral(host)) return false
        return true
    }

    private fun isPrivateOrLocalIpLiteral(rawHost: String): Boolean {
        val host = rawHost.removePrefix("[").removeSuffix("]")
        val ipv4Match = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$").matchEntire(host)
        if (ipv4Match != null) {
            val octets = (1..4).mapNotNull { ipv4Match.groupValues[it].toIntOrNull() }
            if (octets.size != 4 || octets.any { it !in 0..255 }) return true
            val (a, b, _, _) = octets
            return when {
                a == 0 || a == 10 || a == 127 -> true
                a == 169 && b == 254 -> true
                a == 172 && b in 16..31 -> true
                a == 192 && b == 168 -> true
                a == 100 && b in 64..127 -> true // Carrier-grade NAT
                a >= 224 -> true
                else -> false
            }
        }
        if (host.contains(':')) {
            val lower = host.lowercase()
            return lower == "::1" ||
                lower == "::" ||
                lower.startsWith("fe80:") ||
                lower.startsWith("fc") ||
                lower.startsWith("fd") ||
                lower.startsWith("::ffff:")
        }
        return false
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        Any::class.java
    )

    private val listType = Types.newParameterizedType(
        List::class.java,
        mapType
    )

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .addNetworkInterceptor { chain ->
                val reqUrl = chain.request().url.toString()
                if (!isSafePublicHttpsUrl(reqUrl)) {
                    throw SecurityException("Blocked non-HTTPS or unsafe update endpoint")
                }
                chain.proceed(chain.request())
            }
            .build()
    }

    /**
     * Normalizes common GitHub web repo/releases URLs to the GitHub Releases API endpoint
     * while preserving raw JSON/version.json URLs as-is.
     */
    fun normalizeFeedUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return trimmed
        }

        // Convert GitHub file viewer URL (.../blob/branch/path) to raw.githubusercontent.com
        val githubBlobRegex = Regex(
            "^https://(?:www\\.)?github\\.com/([A-Za-z0-9._-]+)/([A-Za-z0-9._-]+)/blob/([A-Za-z0-9._/-]+)/(.+)$",
            RegexOption.IGNORE_CASE
        )
        githubBlobRegex.matchEntire(trimmed)?.let { blobMatch ->
            val owner = blobMatch.groupValues[1]
            val repo = blobMatch.groupValues[2]
            val branch = blobMatch.groupValues[3]
            val path = blobMatch.groupValues[4]
            return "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"
        }

        val githubRepoRegex = Regex(
            "^https://(?:www\\.)?github\\.com/([A-Za-z0-9._-]+)/([A-Za-z0-9._-]+?)(?:\\.git)?(?:/(?:releases(?:/latest|/tag/[^/]+)?|tags))?/?$",
            RegexOption.IGNORE_CASE
        )
        val match = githubRepoRegex.matchEntire(trimmed)
        if (match != null) {
            val owner = match.groupValues[1]
            val repo = match.groupValues[2]
            return "https://api.github.com/repos/$owner/$repo/releases/latest"
        }
        return trimmed
    }

    fun containsTemplatePlaceholder(url: String): Boolean {
        val lower = url.lowercase()
        return url.contains('<') ||
            url.contains('>') ||
            lower.contains("{owner}") ||
            lower.contains("{repo}") ||
            lower.contains("your_username") ||
            lower.contains("your_repo")
    }

    /**
     * Parses either a custom update manifest JSON:
     * { "versionCode": 11, "versionName": "2.5.0", "releaseNotes": "...", "downloadUrl": "...", "mandatory": false }
     * or a GitHub Releases / Tags API JSON object or array payload.
     */
    fun parseManifestJson(json: String, fallbackReleaseUrl: String = ""): UpdateManifest? {
        val trimmed = json.trim()
        if (trimmed.isEmpty()) return null
        return try {
            val map: Map<String, Any?> = if (trimmed.startsWith("[")) {
                val listAdapter = moshi.adapter<List<Map<String, Any?>>>(listType)
                listAdapter.fromJson(trimmed)?.firstOrNull() ?: return null
            } else {
                val adapter = moshi.adapter<Map<String, Any?>>(mapType)
                adapter.fromJson(trimmed) ?: return null
            }

            val rawVersionCode = (map["versionCode"] as? Number)?.toLong()
                ?: (map["latestVersionCode"] as? Number)?.toLong()
                ?: (map["version_code"] as? Number)?.toLong()
                ?: 0L

            val rawVersionName = (map["versionName"] as? String)
                ?: (map["latestVersionName"] as? String)
                ?: (map["version_name"] as? String)
                ?: (map["tag_name"] as? String)
                ?: (map["name"] as? String)
                ?: (map["version"] as? String)
                ?: ""

            val normalizedName = rawVersionName.trim().removePrefix("v").removePrefix("V")
            if (rawVersionCode <= 0L && normalizedName.isBlank()) return null

            val notes = (map["releaseNotes"] as? String)
                ?: (map["release_notes"] as? String)
                ?: (map["body"] as? String)
                ?: (map["notes"] as? String)
                ?: ""

            val rawAssets = map["assets"] as? List<*>
            val apkAssetUrl = rawAssets?.asSequence()
                ?.mapNotNull { it as? Map<*, *> }
                ?.mapNotNull { asset ->
                    val assetUrl = (asset["browser_download_url"] as? String)?.trim().orEmpty()
                    val cleanAssetUrl = assetUrl.substringBefore('?').substringBefore('#')
                    val assetName = (asset["name"] as? String).orEmpty()
                    if (assetUrl.isNotBlank() &&
                        (assetName.endsWith(".apk", ignoreCase = true) ||
                            cleanAssetUrl.endsWith(".apk", ignoreCase = true))
                    ) {
                        assetUrl
                    } else {
                        null
                    }
                }
                ?.firstOrNull()

            val downloadUrl = apkAssetUrl
                ?: (map["downloadUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: (map["download_url"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: (map["releaseUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: (map["html_url"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: fallbackReleaseUrl.trim().takeIf { it.isNotEmpty() }
                ?: (map["url"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: ""

            val mandatory = (map["mandatory"] as? Boolean)
                ?: (map["isMandatory"] as? Boolean)
                ?: (map["forceUpdate"] as? Boolean)
                ?: false

            UpdateManifest(
                versionCode = rawVersionCode,
                versionName = normalizedName,
                releaseNotes = notes.trim(),
                downloadUrl = downloadUrl.trim(),
                isMandatory = mandatory
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Serializes a valid version.json manifest for hosting on GitHub/CDN so older installs
     * (e.g. v2.4.0) can detect and update to the latest build.
     */
    fun buildVersionManifestJson(
        versionCode: Long = BuildConfig.VERSION_CODE.toLong(),
        versionName: String = BuildConfig.VERSION_NAME,
        releaseNotes: String = "Added Motion Blur (Scene/Background/Subject), optical Depth Lens Bokeh Blur, 3-way Colour Grade tonal wheels, and custom Presets & 3D .cube LUT import/sharing.",
        downloadUrl: String = ""
    ): String {
        val adapter = moshi.adapter<Map<String, Any>>(mapType).indent("  ")
        val payload = linkedMapOf<String, Any>(
            "versionCode" to versionCode,
            "versionName" to versionName,
            "releaseNotes" to releaseNotes,
            "downloadUrl" to downloadUrl,
            "mandatory" to false
        )
        return adapter.toJson(payload)
    }

    /**
     * Compares two semantic version strings (e.g. "2.4.0" vs "2.3.1", "3.0.0-beta.2" vs "3.0.0-beta.1",
     * "3.0.0" vs "3.0.0-beta.2").
     * Returns > 0 if candidate > current, < 0 if candidate < current, 0 if equal.
     */
    fun compareSemanticVersions(candidate: String, current: String): Int {
        val (aCore, aPre) = splitVersionAndPreRelease(candidate)
        val (bCore, bPre) = splitVersionAndPreRelease(current)
        val maxLen = maxOf(aCore.size, bCore.size)
        for (i in 0 until maxLen) {
            val av = aCore.getOrElse(i) { 0 }
            val bv = bCore.getOrElse(i) { 0 }
            if (av != bv) return av.compareTo(bv)
        }
        // Core versions equal: stable (empty pre-release) > pre-release
        if (aPre.isEmpty() && bPre.isEmpty()) return 0
        if (aPre.isEmpty()) return 1
        if (bPre.isEmpty()) return -1

        val preMax = maxOf(aPre.size, bPre.size)
        for (i in 0 until preMax) {
            val ap = aPre.getOrNull(i) ?: return -1
            val bp = bPre.getOrNull(i) ?: return 1
            val aNum = ap.toIntOrNull()
            val bNum = bp.toIntOrNull()
            val cmp = when {
                aNum != null && bNum != null -> aNum.compareTo(bNum)
                aNum != null -> -1 // SemVer 2.0: numeric identifiers have lower precedence than non-numeric
                bNum != null -> 1
                else -> preReleaseRank(ap).compareTo(preReleaseRank(bp)).let { rankCmp ->
                    if (rankCmp != 0) rankCmp else ap.compareTo(bp, ignoreCase = true)
                }
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    private fun preReleaseRank(token: String): Int = when (token.lowercase()) {
        "dev", "snapshot" -> 0
        "alpha", "a" -> 1
        "beta", "b" -> 2
        "pre", "preview" -> 3
        "rc" -> 4
        else -> 2
    }

    private fun splitVersionAndPreRelease(raw: String): Pair<List<Int>, List<String>> {
        val clean = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('+')
        if (clean.isEmpty()) return listOf(0) to emptyList()

        val match = Regex("""\d+(?:\.\d+)*""").find(clean)
            ?: return listOf(0) to emptyList()

        val coreParts = match.value.split('.').map { it.toIntOrNull() ?: 0 }
        val remainder = clean.substring(match.range.last + 1)
        val preRaw = if (remainder.startsWith("-")) remainder.substring(1) else ""

        val preParts = if (preRaw.isBlank()) {
            emptyList()
        } else {
            Regex("""[A-Za-z]+|\d+""").findAll(preRaw).map { it.value }.toList()
        }
        return coreParts to preParts
    }

    fun isPreRelease(versionName: String): Boolean {
        return splitVersionAndPreRelease(versionName).second.isNotEmpty()
    }

    fun isUpdateAvailable(
        currentVersionCode: Long,
        currentVersionName: String,
        manifest: UpdateManifest
    ): Boolean {
        if (currentVersionName.isNotBlank() &&
            !isPreRelease(currentVersionName) &&
            isPreRelease(manifest.versionName)
        ) {
            return false
        }
        if (manifest.versionCode > 0L) {
            if (manifest.versionCode > currentVersionCode) {
                return true
            }
            if (manifest.versionCode <= currentVersionCode) {
                return false
            }
        }
        if (manifest.versionName.isNotBlank() &&
            compareSemanticVersions(manifest.versionName, currentVersionName) > 0
        ) {
            return true
        }
        return false
    }

    fun getInstalledVersion(context: Context): Pair<String, Long> {
        return try {
            val pkgInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = PackageInfoCompat.getLongVersionCode(pkgInfo)
            val name = pkgInfo.versionName ?: BuildConfig.VERSION_NAME
            name to code
        } catch (_: Exception) {
            BuildConfig.VERSION_NAME to BuildConfig.VERSION_CODE.toLong()
        }
    }

    @Suppress("DEPRECATION")
    fun isNetworkAvailable(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Checks for an app update.
     * - When [feedUrl] is configured (https/http JSON endpoint or GitHub Releases API), fetches the
     *   remote manifest via OkHttp, parses it with Moshi, and compares versions against the installed APK.
     * - When [feedUrl] is empty, verifies the installed APK version via PackageManager and reports
     *   up-to-date status along with local build verification details.
     */
    fun checkForUpdate(context: Context, feedUrl: String = DEFAULT_UPDATE_FEED_URL): UpdateStatus {
        val now = System.currentTimeMillis()
        val (currentName, currentCode) = getInstalledVersion(context)
        val trimmedUrl = normalizeFeedUrl(feedUrl)

        if (trimmedUrl.isEmpty()) {
            return UpdateStatus.UpToDate(
                currentVersionName = currentName,
                currentVersionCode = currentCode,
                checkedAtMillis = now,
                sourceLabel = "On-Device Build Verification"
            )
        }

        if (containsTemplatePlaceholder(trimmedUrl)) {
            return UpdateStatus.Error(
                message = "Invalid update feed configuration.",
                checkedAtMillis = now
            )
        }

        if (!isSafePublicHttpsUrl(trimmedUrl)) {
            return UpdateStatus.Error(
                message = "Update feed URL must use a valid public https:// address.",
                checkedAtMillis = now
            )
        }

        if (!isCustomLinkEnabled() && !isOfficialUpdateFeedUrl(trimmedUrl)) {
            return UpdateStatus.Error(
                message = "Custom update links are disabled in Beta 1. Using the built-in official channel only.",
                checkedAtMillis = now
            )
        }

        if (!isNetworkAvailable(context)) {
            return UpdateStatus.Error(
                message = "No internet connection detected",
                checkedAtMillis = now
            )
        }

        return try {
            val primaryResult = runCatching { fetchManifest(trimmedUrl, currentName) }.getOrNull()
            var usedFallback = false
            val resolvedManifest = when {
                primaryResult == null -> {
                    // Transient network/timeout failure on primary endpoint: try non-API CDN mirrors first
                    val fallback = tryGitHubFallback(trimmedUrl, currentName, skipApiEndpoints = true)
                    if (fallback != null) {
                        usedFallback = true
                        fallback
                    } else {
                        return UpdateStatus.Error(
                            message = buildFriendlyHttpErrorMessage(trimmedUrl, 503),
                            checkedAtMillis = now
                        )
                    }
                }
                primaryResult.httpCode == 404 -> {
                    val fallback = tryGitHubFallback(trimmedUrl, currentName, skipApiEndpoints = false)
                    if (fallback != null) {
                        usedFallback = true
                        fallback
                    } else {
                        val repoAccessible = checkGitHubRepoAccessible(trimmedUrl, currentName)
                        return UpdateStatus.Error(
                            message = buildFriendly404Message(trimmedUrl, repoAccessible),
                            checkedAtMillis = now
                        )
                    }
                }
                isFallbackEligibleHttpCode(primaryResult.httpCode) -> {
                    // On HTTP 503/5xx/429/403 from api.github.com, bypass the API and read version.json from CDN
                    val fallback = tryGitHubFallback(trimmedUrl, currentName, skipApiEndpoints = true)
                    if (fallback != null) {
                        usedFallback = true
                        fallback
                    } else {
                        return UpdateStatus.Error(
                            message = buildFriendlyHttpErrorMessage(trimmedUrl, primaryResult.httpCode),
                            checkedAtMillis = now
                        )
                    }
                }
                !primaryResult.isSuccessful -> {
                    return UpdateStatus.Error(
                        message = buildFriendlyHttpErrorMessage(trimmedUrl, primaryResult.httpCode),
                        checkedAtMillis = now
                    )
                }
                else -> {
                    val parsed = parseManifestJson(primaryResult.body)
                        ?: return UpdateStatus.Error(
                            message = "Invalid update manifest format",
                            checkedAtMillis = now
                        )
                    // If running a pre-release channel (e.g. 3.0.0-beta.1) and GitHub /releases/latest returned
                    // an older stable release (e.g. 2.12.4), also check recent releases so beta.2 is discovered.
                    if (currentName.contains('-') && !isUpdateAvailable(currentCode, currentName, parsed)) {
                        tryGitHubFallback(trimmedUrl, currentName, skipApiEndpoints = false)?.takeIf {
                            isUpdateAvailable(currentCode, currentName, it)
                        } ?: parsed
                    } else {
                        parsed
                    }
                }
            }

            if (isUpdateAvailable(currentCode, currentName, resolvedManifest)) {
                UpdateStatus.UpdateAvailable(
                    currentVersionName = currentName,
                    currentVersionCode = currentCode,
                    latestVersionName = resolvedManifest.versionName.ifBlank { currentName },
                    latestVersionCode = resolvedManifest.versionCode,
                    releaseNotes = resolvedManifest.releaseNotes,
                    downloadUrl = resolvedManifest.downloadUrl,
                    isMandatory = resolvedManifest.isMandatory,
                    checkedAtMillis = now
                )
            } else {
                UpdateStatus.UpToDate(
                    currentVersionName = currentName,
                    currentVersionCode = currentCode,
                    checkedAtMillis = now,
                    sourceLabel = if (usedFallback) "Mirror Manifest Verified" else "Remote Manifest Verified"
                )
            }
        } catch (e: Exception) {
            UpdateStatus.Error(
                message = e.localizedMessage ?: "Unable to reach update server",
                checkedAtMillis = now
            )
        }
    }

    private data class HttpFetchResult(
        val httpCode: Int,
        val isSuccessful: Boolean,
        val body: String
    )

    private fun fetchManifest(url: String, currentName: String): HttpFetchResult {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json, text/plain;q=0.8")
            .header("Cache-Control", "no-cache")
            .header("User-Agent", "Camma/$currentName")
            .get()
            .build()

        return client.newCall(request).execute().use { response ->
            HttpFetchResult(
                httpCode = response.code,
                isSuccessful = response.isSuccessful,
                body = response.body?.string().orEmpty()
            )
        }
    }

    internal fun isFallbackEligibleHttpCode(httpCode: Int): Boolean =
        httpCode == 404 || httpCode == 403 || httpCode == 429 || httpCode in 500..599

    internal fun buildGitHubFallbackCandidates(
        url: String,
        skipApiEndpoints: Boolean
    ): Pair<String, List<String>>? {
        val ghLatestRegex = Regex(
            "^https://api\\.github\\.com/repos/([A-Za-z0-9._-]+)/([A-Za-z0-9._-]+)/releases/latest/?$",
            RegexOption.IGNORE_CASE
        )
        val match = ghLatestRegex.matchEntire(url) ?: return null
        val owner = match.groupValues[1]
        val repo = match.groupValues[2]
        val releasesPageUrl = "https://github.com/$owner/$repo/releases"
        val candidates = buildList {
            if (!skipApiEndpoints) {
                add("https://api.github.com/repos/$owner/$repo/releases?per_page=1")
                add("https://api.github.com/repos/$owner/$repo/tags?per_page=1")
            }
            // Non-API GitHub CDN mirrors bypass api.github.com 503 outages and rate limits
            add("https://github.com/$owner/$repo/releases/latest/download/version.json")
            add("https://raw.githubusercontent.com/$owner/$repo/HEAD/version.json")
            add("https://raw.githubusercontent.com/$owner/$repo/main/version.json")
            add("https://raw.githubusercontent.com/$owner/$repo/master/version.json")
        }
        return releasesPageUrl to candidates
    }

    private fun tryGitHubFallback(
        url: String,
        currentName: String,
        skipApiEndpoints: Boolean
    ): UpdateManifest? {
        val (releasesPageUrl, candidates) = buildGitHubFallbackCandidates(url, skipApiEndpoints) ?: return null
        for (candidateUrl in candidates) {
            val res = runCatching { fetchManifest(candidateUrl, currentName) }.getOrNull() ?: continue
            if (res.isSuccessful) {
                parseManifestJson(res.body, fallbackReleaseUrl = releasesPageUrl)?.let { return it }
            }
        }
        return null
    }

    internal fun buildFriendlyHttpErrorMessage(url: String, httpCode: Int): String {
        val isGitHub = url.contains("github.com", ignoreCase = true) ||
            url.contains("githubusercontent.com", ignoreCase = true)
        return when {
            httpCode in 500..599 -> if (isGitHub) {
                "GitHub update service is temporarily unavailable (HTTP $httpCode). Please try again shortly or open the Releases page."
            } else {
                "Update server is temporarily unavailable (HTTP $httpCode). Please try again shortly."
            }
            httpCode == 429 -> "Too many update requests (HTTP 429). Please wait a few minutes and try again."
            httpCode == 403 && isGitHub ->
                "GitHub API rate limit reached (HTTP 403). Please try again later or open the Releases page."
            else -> "Update server returned HTTP $httpCode"
        }
    }

    private fun checkGitHubRepoAccessible(url: String, currentName: String): Boolean? {
        val ghRepoRegex = Regex(
            "^https://api\\.github\\.com/repos/([A-Za-z0-9._-]+)/([A-Za-z0-9._-]+)/.*$",
            RegexOption.IGNORE_CASE
        )
        val match = ghRepoRegex.matchEntire(url) ?: return null
        val owner = match.groupValues[1]
        val repo = match.groupValues[2]
        return runCatching {
            fetchManifest("https://api.github.com/repos/$owner/$repo", currentName).isSuccessful
        }.getOrNull()
    }

    internal fun buildFriendly404Message(url: String, repoAccessible: Boolean? = null): String {
        val ghRepoRegex = Regex(
            "^https://(?:api\\.github\\.com/repos|raw\\.githubusercontent\\.com)/([A-Za-z0-9._-]+)/([A-Za-z0-9._-]+)/.*$",
            RegexOption.IGNORE_CASE
        )
        val match = ghRepoRegex.matchEntire(url)
        return if (match != null) {
            val owner = match.groupValues[1]
            val repo = match.groupValues[2]
            when (repoAccessible) {
                true -> "Repository $owner/$repo is public, but no GitHub Release, tag, or version.json is published yet (HTTP 404). Run the release workflow or publish a Release on GitHub."
                false -> "Repository $owner/$repo is Private or not found (HTTP 404). Make the GitHub repository Public so the app can check releases without login."
                null -> "No published GitHub release found for $owner/$repo (HTTP 404). Make sure the repository is Public and has a published Release."
            }
        } else {
            "Update manifest not found at the configured release feed (HTTP 404)."
        }
    }

    fun resolveExternalReleaseUrl(updateManifestUrl: String): String {
        val trimmed = updateManifestUrl.trim()
        if (isSafePublicHttpsUrl(trimmed)) {
            return trimmed
        }
        return "$DEFAULT_UPDATE_FEED_URL/releases"
    }

    fun createOpenReleasePageIntent(url: String): Intent {
        val safeUrl = resolveExternalReleaseUrl(url)
        return Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
