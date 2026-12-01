package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.WinnerEntity
import com.example.util.CsvExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Ganadores", appName)
    }

    @Test
    fun `csv export includes header and winner rows`() {
        val winners = listOf(
            WinnerEntity(digits = "12345", registeredAtText = "1/12/2026 12:30:00 p. m.", createdAtMillis = 1L),
            WinnerEntity(digits = "00421", registeredAtText = "1/12/2026 12:31:00 p. m.", createdAtMillis = 2L)
        )
        val csv = CsvExporter.buildCsvContent(winners)
        assertTrue(csv.contains("Ultimos 5 Digitos,Fecha y Hora,Estado\n"))
        assertTrue(csv.contains("\"12345\",\"1/12/2026 12:30:00 p. m.\",\"GANADOR\"\n"))
        assertTrue(csv.contains("\"00421\",\"1/12/2026 12:31:00 p. m.\",\"GANADOR\"\n"))
    }
}
