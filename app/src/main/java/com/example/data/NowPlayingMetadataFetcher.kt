package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.nio.charset.Charset
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/**
 * Lector real de metadatos en vivo para transmisiones de radio:
 * 1. Endpoint JSON personalizado (si se configura): AzuraCast, Icecast, Shoutcast o JSON genérico.
 * 2. Lectura directa inline de cabeceras ICY (`Icy-MetaData: 1`) desde el stream de audio.
 * 3. Respaldo automático en `status-json.xsl` (Icecast) o `stats?json=1` (Shoutcast).
 */
class NowPlayingMetadataFetcher(
    private val client: OkHttpClient = defaultClient(),
) {
    suspend fun fetchMetadata(
        streamUrl: String,
        customMetadataUrl: String = "",
    ): Result<NowPlayingMetadata> = withContext(Dispatchers.IO) {
        val cleanCustomUrl = customMetadataUrl.trim()
        val cleanStreamUrl = streamUrl.trim()

        if (cleanCustomUrl.isNotEmpty() && isValidHttpUrl(cleanCustomUrl)) {
            val customResult = fetchFromJsonEndpoint(cleanCustomUrl, MetadataSource.JSON_ENDPOINT)
            if (customResult != null) return@withContext Result.success(customResult)
        }

        if (cleanStreamUrl.isEmpty() || !isValidHttpUrl(cleanStreamUrl)) {
            return@withContext Result.failure(IllegalArgumentException("URL de transmisión no válida"))
        }

        // Intento principal: metadatos inline ICY (Icy-MetaData: 1)
        val icyResult = fetchIcyInlineMetadata(cleanStreamUrl)
        if (icyResult != null && icyResult.songTitle.isNotBlank()) {
            return@withContext Result.success(icyResult)
        }

        // Respaldo automático: endpoints comunes Icecast / Shoutcast
        val parsed = cleanStreamUrl.toHttpUrlOrNull()
        if (parsed != null) {
            val baseOrigin = "${parsed.scheme}://${parsed.host}" +
                if ((parsed.scheme == "http" && parsed.port == 80) || (parsed.scheme == "https" && parsed.port == 443)) {
                    ""
                } else {
                    ":${parsed.port}"
                }

            val icecastStatus = fetchFromJsonEndpoint(
                "$baseOrigin/status-json.xsl",
                MetadataSource.ICECAST_STATUS,
                preferredMount = parsed.encodedPath.trimStart('/'),
            )
            if (icecastStatus != null) return@withContext Result.success(icecastStatus)

            val shoutcastStats = fetchFromJsonEndpoint(
                "$baseOrigin/stats?json=1",
                MetadataSource.SHOUTCAST_STATS,
            )
            if (shoutcastStats != null) return@withContext Result.success(shoutcastStats)
        }

        Result.failure(NoSuchElementException("El servidor no expone metadatos de canción"))
    }

    private fun fetchIcyInlineMetadata(streamUrl: String): NowPlayingMetadata? {
        return try {
            val request = Request.Builder()
                .url(streamUrl)
                .header("Icy-MetaData", "1")
                .header("User-Agent", "BenjiRadioAndroid/1.0")
                .header("Accept", "*/*")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null

                val stationName = response.header("icy-name")?.trim()?.takeIf { it.isNotEmpty() }
                val genre = response.header("icy-genre")?.trim()?.takeIf { it.isNotEmpty() }
                val bitrate = response.header("icy-br")?.trim()?.toIntOrNull()
                val metaInt = response.header("icy-metaint")?.trim()?.toIntOrNull() ?: return null

                if (metaInt <= 0 || metaInt > MAX_META_INT_BYTES) return null

                val inputStream = response.body?.byteStream() ?: return null
                // Salta exactamente los bytes de audio antes del bloque de metadatos ICY
                if (!skipExactBytes(inputStream, metaInt)) return null

                val lengthByte = inputStream.read()
                if (lengthByte <= 0) return null

                val metaLength = lengthByte * 16
                if (metaLength <= 0 || metaLength > MAX_METADATA_BLOCK_BYTES) return null

                val metaBytes = ByteArray(metaLength)
                val readCount = readExactBytes(inputStream, metaBytes)
                if (readCount <= 0) return null

                val rawMetaString = decodeIcyBytes(metaBytes, readCount)
                val streamTitle = extractStreamTitle(rawMetaString) ?: return null
                val (artist, songTitle) = parseArtistAndTitle(streamTitle)

                if (songTitle.isBlank()) return null

                NowPlayingMetadata(
                    songTitle = songTitle,
                    artist = artist,
                    rawTitle = streamTitle,
                    bitrateKbps = bitrate,
                    stationName = stationName,
                    genre = genre,
                    updatedAtMillis = System.currentTimeMillis(),
                    source = MetadataSource.ICY,
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchFromJsonEndpoint(
        url: String,
        source: MetadataSource,
        preferredMount: String = "",
    ): NowPlayingMetadata? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json, text/plain, */*")
                .header("User-Agent", "BenjiRadioAndroid/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val bodyString = response.body?.string()?.trim() ?: return null
                if (!bodyString.startsWith("{")) return null

                val json = JSONObject(bodyString)
                parseJsonMetadata(json, source, preferredMount)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseJsonMetadata(
        json: JSONObject,
        source: MetadataSource,
        preferredMount: String,
    ): NowPlayingMetadata? {
        // 1. AzuraCast: { "now_playing": { "song": { "title": "...", "artist": "..." } } }
        json.optJSONObject("now_playing")?.optJSONObject("song")?.let { song ->
            val title = song.optString("title").trim()
            val artist = song.optString("artist").trim()
            val text = song.optString("text").trim()
            if (title.isNotEmpty() || text.isNotEmpty()) {
                val (parsedArtist, parsedTitle) = if (title.isNotEmpty()) {
                    artist to title
                } else {
                    parseArtistAndTitle(text)
                }
                val bitrate = json.optJSONObject("station")
                    ?.optJSONArray("mounts")
                    ?.optJSONObject(0)
                    ?.optInt("bitrate")
                    ?.takeIf { it > 0 }
                return NowPlayingMetadata(
                    songTitle = parsedTitle,
                    artist = parsedArtist,
                    rawTitle = text.ifEmpty { if (parsedArtist.isNotEmpty()) "$parsedArtist - $parsedTitle" else parsedTitle },
                    bitrateKbps = bitrate,
                    stationName = json.optJSONObject("station")?.optString("name")?.takeIf { it.isNotBlank() },
                    genre = json.optJSONObject("station")?.optString("genre")?.takeIf { it.isNotBlank() },
                    updatedAtMillis = System.currentTimeMillis(),
                    source = source,
                )
            }
        }

        // 2. Icecast status-json.xsl: { "icestats": { "source": { ... } | [ ... ] } }
        json.optJSONObject("icestats")?.let { icestats ->
            val sourceObj = selectIcecastSource(icestats, preferredMount) ?: return null
            val rawTitle = sourceObj.optString("title")
                .ifBlank { sourceObj.optString("yp_currently_playing") }
                .trim()
            val explicitArtist = sourceObj.optString("artist").trim()
            if (rawTitle.isEmpty()) return null
            val (parsedArtist, parsedTitle) = if (explicitArtist.isNotEmpty()) {
                explicitArtist to rawTitle
            } else {
                parseArtistAndTitle(rawTitle)
            }
            return NowPlayingMetadata(
                songTitle = parsedTitle,
                artist = parsedArtist,
                rawTitle = rawTitle,
                bitrateKbps = sourceObj.optInt("bitrate").takeIf { it > 0 },
                stationName = sourceObj.optString("server_name").takeIf { it.isNotBlank() },
                genre = sourceObj.optString("genre").takeIf { it.isNotBlank() },
                updatedAtMillis = System.currentTimeMillis(),
                source = source,
            )
        }

        // 3. Shoutcast stats?json=1: { "songtitle": "Artist - Song", "bitrate": 128, ... }
        val shoutcastTitle = json.optString("songtitle").trim()
        if (shoutcastTitle.isNotEmpty()) {
            val (artist, title) = parseArtistAndTitle(shoutcastTitle)
            return NowPlayingMetadata(
                songTitle = title,
                artist = artist,
                rawTitle = shoutcastTitle,
                bitrateKbps = json.optInt("bitrate").takeIf { it > 0 },
                stationName = json.optString("servertitle").takeIf { it.isNotBlank() },
                genre = json.optString("servergenre").takeIf { it.isNotBlank() },
                updatedAtMillis = System.currentTimeMillis(),
                source = source,
            )
        }

        // 4. JSON genérico: { "title": "...", "artist": "..." } o { "song": "..." }
        val genericTitle = json.optString("title")
            .ifBlank { json.optString("song") }
            .ifBlank { json.optString("current_track") }
            .trim()
        val genericArtist = json.optString("artist").trim()
        if (genericTitle.isNotEmpty()) {
            val (artist, title) = if (genericArtist.isNotEmpty()) {
                genericArtist to genericTitle
            } else {
                parseArtistAndTitle(genericTitle)
            }
            return NowPlayingMetadata(
                songTitle = title,
                artist = artist,
                rawTitle = if (artist.isNotEmpty()) "$artist - $title" else title,
                bitrateKbps = json.optInt("bitrate").takeIf { it > 0 },
                stationName = json.optString("station").takeIf { it.isNotBlank() },
                genre = json.optString("genre").takeIf { it.isNotBlank() },
                updatedAtMillis = System.currentTimeMillis(),
                source = source,
            )
        }

        return null
    }

    private fun selectIcecastSource(icestats: JSONObject, preferredMount: String): JSONObject? {
        val single = icestats.optJSONObject("source")
        if (single != null) return single

        val array: JSONArray = icestats.optJSONArray("source") ?: return null
        if (array.length() == 0) return null

        if (preferredMount.isNotEmpty()) {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val listenUrl = obj.optString("listenurl")
                if (listenUrl.endsWith("/$preferredMount")) return obj
            }
        }
        return array.optJSONObject(0)
    }

    private fun skipExactBytes(inputStream: InputStream, count: Int): Boolean {
        val buffer = ByteArray(4096)
        var remaining = count
        while (remaining > 0) {
            val toRead = minOf(buffer.size, remaining)
            val read = inputStream.read(buffer, 0, toRead)
            if (read == -1) return false
            remaining -= read
        }
        return true
    }

    private fun readExactBytes(inputStream: InputStream, target: ByteArray): Int {
        var total = 0
        while (total < target.size) {
            val read = inputStream.read(target, total, target.size - total)
            if (read == -1) break
            total += read
        }
        return total
    }

    private fun decodeIcyBytes(bytes: ByteArray, length: Int): String {
        val utf8 = String(bytes, 0, length, Charsets.UTF_8)
        return if (utf8.contains('\uFFFD')) {
            String(bytes, 0, length, Charset.forName("ISO-8859-1"))
        } else {
            utf8
        }.trimEnd('\u0000')
    }

    companion object {
        private const val MAX_META_INT_BYTES = 262_144
        private const val MAX_METADATA_BLOCK_BYTES = 4_080
        private val STREAM_TITLE_PATTERN: Pattern =
            Pattern.compile("StreamTitle='(.*?)';", Pattern.DOTALL)

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

        fun isValidHttpUrl(url: String): Boolean {
            val trimmed = url.trim()
            return (trimmed.startsWith("http://") || trimmed.startsWith("https://")) &&
                trimmed.toHttpUrlOrNull() != null
        }

        fun extractStreamTitle(rawMetadata: String): String? {
            val matcher = STREAM_TITLE_PATTERN.matcher(rawMetadata)
            if (matcher.find()) {
                val found = matcher.group(1)?.trim().orEmpty()
                if (found.isNotEmpty()) return found
            }
            return null
        }

        fun parseArtistAndTitle(raw: String): Pair<String, String> {
            val cleaned = raw.trim().replace(Regex("\\s+"), " ")
            if (cleaned.isEmpty()) return "" to ""
            val separators = listOf(" - ", " – ", " — ", " | ")
            for (sep in separators) {
                val idx = cleaned.indexOf(sep)
                if (idx > 0 && idx + sep.length < cleaned.length) {
                    val left = cleaned.substring(0, idx).trim()
                    val right = cleaned.substring(idx + sep.length).trim()
                    if (left.isNotEmpty() && right.isNotEmpty()) {
                        return left to right
                    }
                }
            }
            return "" to cleaned
        }
    }
}
