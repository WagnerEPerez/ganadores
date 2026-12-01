package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.WinnerEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DominicanDateFormatter {
    private val dominicanLocale: Locale = Locale.forLanguageTag("es-DO")

    fun format(timestampMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("d/M/yyyy h:mm:ss a", dominicanLocale)
        return formatter.format(Date(timestampMillis))
    }
}

object CsvExporter {
    const val DEFAULT_FILE_NAME = "Ganadores_Offline.csv"
    private const val UTF8_BOM = "\uFEFF"

    fun buildCsvContent(winners: List<WinnerEntity>): String {
        val sb = StringBuilder()
        sb.append(UTF8_BOM)
        sb.append("Ultimos 5 Digitos,Fecha y Hora,Estado\n")
        winners.forEach { winner ->
            val safeDigits = escapeCsv(winner.digits)
            val safeDate = escapeCsv(winner.registeredAtText)
            sb.append("\"$safeDigits\",\"$safeDate\",\"GANADOR\"\n")
        }
        return sb.toString()
    }

    fun writeCsvToUri(
        context: Context,
        uri: Uri,
        winners: List<WinnerEntity>
    ): Result<Unit> = runCatching {
        val csvContent = buildCsvContent(winners)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(csvContent.toByteArray(Charsets.UTF_8))
            stream.flush()
        } ?: error("No se pudo abrir el destino de salida")
    }

    fun createShareCsvIntent(
        context: Context,
        winners: List<WinnerEntity>
    ): Result<Intent> = runCatching {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val csvFile = File(exportsDir, DEFAULT_FILE_NAME)
        csvFile.writeText(buildCsvContent(winners), Charsets.UTF_8)

        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            csvFile
        )

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, DEFAULT_FILE_NAME)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        Intent.createChooser(sendIntent, DEFAULT_FILE_NAME)
    }

    private fun escapeCsv(value: String): String = value.replace("\"", "\"\"")
}
