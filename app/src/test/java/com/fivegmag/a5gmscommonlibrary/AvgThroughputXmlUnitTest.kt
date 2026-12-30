package com.fivegmag.a5gmscommonlibrary

import com.fasterxml.jackson.dataformat.xml.XmlMapper
import com.fivegmag.a5gmscommonlibrary.helpers.ignoreParcelableStability
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.AvgThroughput
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.InactivityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The AvgThroughput metric of a QoE report is written with the names of the quality reporting schema of TS 26.247 (listing 10.6.2-1, AvgThroughputType:
 * the attributes numBytes, activityTime, t, duration, accessbearer and inactivityType, the last of the simple type InactivityType)
 */
class AvgThroughputXmlUnitTest {
    private val mapper = XmlMapper().ignoreParcelableStability()

    private fun avgThroughput(accessBearer: String? = null, inactivityType: InactivityType? = null) =
        AvgThroughput(numBytes = 125000, activityTime = 900, t = "2026-11-19T10:00:00.000Z", duration = 1000, accessBearer = accessBearer, inactivityType = inactivityType)

    @Test
    fun theAccessBearerIsTheAttributeAccessbearer() {
        val xml = mapper.writeValueAsString(avgThroughput(accessBearer = "NR"))
        assertTrue(xml, xml.contains(" accessbearer=\"NR\""))
        assertFalse(xml, xml.contains("accessBearer"))
    }

    @Test
    fun theThreeReasonsOfInactivityAreWrittenAsTheEnumerationOfTheSchema() {
        val written = InactivityType.values().map {
            Regex(" inactivityType=\"([^\"]*)\"").find(mapper.writeValueAsString(avgThroughput(inactivityType = it)))?.groupValues?.get(1)
        }
        assertEquals(listOf("Pause", "BufferControl", "Error"), written)
        assertEquals(listOf("USER_REQUEST", "CLIENT_MEASURE", "ERROR"), InactivityType.values().map { it.name })
    }

    @Test
    fun theOtherAttributesAreThoseOfTheSchema() {
        val xml = mapper.writeValueAsString(avgThroughput())
        for (attribute in listOf("numBytes=\"125000\"", "activityTime=\"900\"", "t=\"2026-11-19T10:00:00.000Z\"", "duration=\"1000\"")) {
            assertTrue("$attribute in $xml", xml.contains(" $attribute"))
        }
    }
}
