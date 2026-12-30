package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.Utils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * The real time of a QoE metric (the attributes t, start and reportTime of the QoE report) is an xs:dateTime: a Gregorian date in ASCII digits,
 * whatever the language and the calendar that the device is set to. The date of the consumption reporting units (formatDateToOpenAPIFormat) has the
 * same rule, and its own test in UtilsUnitTest.
 */
class QoeTimestampLocaleUnitTest {
    // 2026-11-19T10:00:00.250Z
    private val instant = 1795082400250L

    private fun <T> inLocale(tag: String, body: () -> T): T {
        val saved = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag(tag))
            return body()
        } finally {
            Locale.setDefault(saved)
        }
    }

    // th-TH: Buddhist era (year 2569); ar-EG and fa-IR: Arabic-Indic and Persian digits; ja-JP with the Japanese calendar: era year 8
    private val locales = listOf("en-US", "th-TH", "ar-EG", "fa-IR", "hi-IN-u-nu-deva", "ja-JP-u-ca-japanese")

    @Test
    fun theTimestampOfAQoeMetricIsGregorianWithAsciiDigitsInEveryLocale() {
        for (tag in locales) {
            assertEquals(tag, "2026-11-19T10:00:00.250Z", inLocale(tag) { Utils().convertTimestampToXsDateTime(instant) })
        }
    }

    @Test
    fun theCurrentTimestampOfAQoeMetricIsAnXsDateTimeInEveryLocale() {
        val xsDateTime = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\\.[0-9]{3}Z$")
        for (tag in locales) {
            val now = inLocale(tag) { Utils().getCurrentXsDateTime() }
            assertTrue("$tag: $now", xsDateTime.matches(now))
        }
    }
}
