package com.example.data

import java.util.Calendar
import java.util.TimeZone

/**
 * URL fija predeterminada de transmisión en vivo de Benji Radio Tendencia Digital.
 */
object RadioConfig {
    const val DEFAULT_STREAM_URL: String = "https://stream.zeno.fm/w2fyww9lyfetv"
    const val DEFAULT_METADATA_URL: String = ""
    const val DEFAULT_POLL_INTERVAL_SECONDS: Int = 10
    const val DEFAULT_WHATSAPP_NUMBER: String = ""

    const val FACEBOOK_URL: String = "https://facebook.com/BenjiRadioTD"
    const val INSTAGRAM_URL: String = "https://instagram.com/benjiradiotd"
    const val X_URL: String = "https://x.com/benji_radio"
    const val YOUTUBE_URL: String = "https://youtube.com/@benjiradio60"
    const val THREADS_URL: String = "https://threads.com/@benjiradiotd"
    const val WEBSITE_URL: String = "https://benjiradiotd.github.io"
    const val ZENO_URL: String = "https://zeno.fm/radio/benjiradiotd/"

    val CDMX_TIMEZONE: TimeZone = TimeZone.getTimeZone("America/Mexico_City")
    val POLL_INTERVAL_OPTIONS: List<Int> = listOf(5, 10, 15, 30)
}

enum class PlaybackStatus {
    UNCONFIGURED,
    IDLE,
    CONNECTING,
    PLAYING,
    PAUSED,
    OFFLINE,
}

enum class MetadataSource(val label: String) {
    ICY("ICY Stream"),
    JSON_ENDPOINT("JSON en vivo"),
    ICECAST_STATUS("Icecast JSON"),
    SHOUTCAST_STATS("Shoutcast Stats"),
}

data class NowPlayingMetadata(
    val songTitle: String,
    val artist: String,
    val rawTitle: String,
    val bitrateKbps: Int? = null,
    val stationName: String? = null,
    val genre: String? = null,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val source: MetadataSource = MetadataSource.ICY,
)

sealed interface MetadataFetchState {
    data object Idle : MetadataFetchState
    data object WaitingStream : MetadataFetchState
    data object Loading : MetadataFetchState
    data class Available(val metadata: NowPlayingMetadata) : MetadataFetchState
    data class Unavailable(val reason: String, val checkedAtMillis: Long = System.currentTimeMillis()) : MetadataFetchState
}

data class RadioSettings(
    val streamUrl: String = RadioConfig.DEFAULT_STREAM_URL,
    val metadataUrl: String = RadioConfig.DEFAULT_METADATA_URL,
    val pollIntervalSeconds: Int = RadioConfig.DEFAULT_POLL_INTERVAL_SECONDS,
    val whatsappNumber: String = RadioConfig.DEFAULT_WHATSAPP_NUMBER,
    val volume: Float = 0.85f,
    val isMuted: Boolean = false,
)

data class RadioProgram(
    val id: String,
    val title: String,
    val host: String,
    val startHour: Int,
    val endHour: Int,
    val genreTag: String,
    val description: String,
) {
    val scheduleLabel: String
        get() = "%02d:00 – %02d:00".format(startHour, if (endHour == 24) 0 else endHour)

    fun isActiveAt(hour24: Int): Boolean {
        return hour24 in startHour until endHour
    }
}

object RadioScheduleRepository {
    val dailyPrograms: List<RadioProgram> = listOf(
        RadioProgram(
            id = "madrugada_dorada",
            title = "Madrugada Dorada",
            host = "Selección Continua",
            startHour = 0,
            endHour = 6,
            genreTag = "Baladas & Boleros",
            description = "Acordes suaves, boleros eternos y nostalgia nocturna para acompañar la ciudad dormida.",
        ),
        RadioProgram(
            id = "cafe_centro",
            title = "Café en el Centro",
            host = "Cabina Matutina",
            startHour = 6,
            endHour = 9,
            genreTag = "Clásicos Suaves",
            description = "Arranca la mañana desde el Centro Histórico con los grandes éxitos de ayer y hoy.",
        ),
        RadioProgram(
            id = "clasicos_inmortales",
            title = "Clásicos Inmortales",
            host = "Benji en Cabina",
            startHour = 9,
            endHour = 13,
            genreTag = "Éxitos 70s, 80s & 90s",
            description = "Las joyas musicales que marcaron generaciones y siguen vivas en cada transmisión.",
        ),
        RadioProgram(
            id = "sobremesa_retro",
            title = "Sobremesa Retro",
            host = "Tendencia Digital",
            startHour = 13,
            endHour = 16,
            genreTag = "Pop & Rock en Español",
            description = "Un recorrido vibrante por los himnos del rock y pop en español que nunca pasan de moda.",
        ),
        RadioProgram(
            id = "atardecer_capitalino",
            title = "Atardecer Capitalino",
            host = "Benji en Cabina",
            startHour = 16,
            endHour = 19,
            genreTag = "Disco & Oldies",
            description = "Energía dorada, clásicos disco y tus saludos en vivo mientras cae la tarde en CDMX.",
        ),
        RadioProgram(
            id = "noches_de_vinilo",
            title = "Noches de Vinilo",
            host = "Sesión Estelar",
            startHour = 19,
            endHour = 22,
            genreTag = "Vinilos de Colección",
            description = "Versiones legendarias, historias detrás de cada disco y el sonido cálido de antaño.",
        ),
        RadioProgram(
            id = "bohemia_digital",
            title = "Bohemia Digital",
            host = "Cabina Nocturna",
            startHour = 22,
            endHour = 24,
            genreTag = "Románticas & Clásicos",
            description = "Cierra el día con canciones inolvidables, dedicatorias y buena compañía hasta medianoche.",
        ),
    )

    fun currentCdmxHour(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance(RadioConfig.CDMX_TIMEZONE)
        cal.timeInMillis = nowMillis
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    fun formatCdmxClock(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(RadioConfig.CDMX_TIMEZONE)
        cal.timeInMillis = nowMillis
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        return "%02d:%02d".format(h, m)
    }

    fun currentProgram(nowMillis: Long = System.currentTimeMillis()): RadioProgram {
        val hour = currentCdmxHour(nowMillis)
        return dailyPrograms.firstOrNull { it.isActiveAt(hour) } ?: dailyPrograms[2]
    }

    fun nextProgram(nowMillis: Long = System.currentTimeMillis()): RadioProgram {
        val current = currentProgram(nowMillis)
        val index = dailyPrograms.indexOf(current)
        return dailyPrograms[(index + 1) % dailyPrograms.size]
    }
}
