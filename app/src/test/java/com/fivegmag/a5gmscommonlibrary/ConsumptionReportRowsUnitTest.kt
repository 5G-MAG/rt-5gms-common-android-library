package com.fivegmag.a5gmscommonlibrary

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ser.impl.SimpleBeanPropertyFilter
import com.fasterxml.jackson.databind.ser.impl.SimpleFilterProvider
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.fivegmag.a5gmscommonlibrary.consumptionReporting.ConsumptionReport
import com.fivegmag.a5gmscommonlibrary.consumptionReporting.ConsumptionReportingUnit
import com.fivegmag.a5gmscommonlibrary.models.CellIdentifierType
import com.fivegmag.a5gmscommonlibrary.models.EndpointAddress
import com.fivegmag.a5gmscommonlibrary.models.TypedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The ConsumptionReport of tables 9.6.3.1-1 and 9.6.3.2-1 of TS 26.510 as the Media Stream Handler writes it (Jackson, null properties left out,
 * the filter that leaves out the properties that the configuration does not ask for) and as the Media Session Handler reads it. The player side does
 * not know the media delivery session identifier, so the property sessionId of table 9.6.3.1-1 is added by the Media Session Handler, which is
 * not part of this library.
 */
class ConsumptionReportRowsUnitTest {
    private val mapper = jacksonObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL)
        .setFilterProvider(SimpleFilterProvider().setFailOnUnknownId(false))

    private fun json(report: ConsumptionReport): JsonNode = mapper.readTree(mapper.writeValueAsString(report))

    private fun unit(start: String = "2026-11-12T10:00:00Z", duration: Int = 3) =
        ConsumptionReportingUnit("content-1", startTime = start, duration = duration)

    private fun report(vararg units: ConsumptionReportingUnit, client: String = "msisdn-41791234567") =
        ConsumptionReport("https://m4.example/a.mpd", client, arrayListOf(*units))

    // Table 9.6.3.1-1: the root object of the report has the media player entry, the reporting client identifier and the list of units
    @Test
    fun case_20dbf89e3998_theRootObjectHasTheMediaPlayerEntryTheReportingClientIdentifierAndTheUnits() {
        val node = json(report(unit()))
        assertEquals(setOf("mediaPlayerEntry", "reportingClientId", "consumptionReportingUnits"), node.fieldNames().asSequence().toSet())
        assertEquals("https://m4.example/a.mpd", node.get("mediaPlayerEntry").asText())
        assertEquals("msisdn-41791234567", node.get("reportingClientId").asText())
        assertTrue(node.get("consumptionReportingUnits").isArray)
        // a report that carries the sessionId that the Media Session Handler adds is read whole
        val read: ConsumptionReport = mapper.readValue(
            """{"reportingClientId":"c1","sessionId":"s-1","mediaPlayerEntry":"https://m4.example/a.mpd","consumptionReportingUnits":[
               {"mediaConsumed":"content-1","startTime":"2026-11-12T10:00:00Z","duration":3}]}"""
        )
        assertEquals("c1", read.reportingClientId)
        assertEquals(3, read.consumptionReportingUnits[0].duration)
    }

    // Table 9.6.3.1-1: consumptionReportingUnits is 1..1, so it is written even without a unit, and in the order of the list
    @Test
    fun case_a6c7b8585b98_theListOfUnitsIsAlwaysWrittenAsAnArrayInTheOrderOfTheList() {
        val empty = json(report())
        assertTrue(empty.has("consumptionReportingUnits"))
        assertEquals(0, empty.get("consumptionReportingUnits").size())
        val units = json(report(unit("2026-11-12T10:00:00Z"), unit("2026-11-12T10:05:00Z"), unit("2026-11-12T10:09:30Z"))).get("consumptionReportingUnits")
        assertEquals(listOf("2026-11-12T10:00:00Z", "2026-11-12T10:05:00Z", "2026-11-12T10:09:30Z"), units.map { it.get("startTime").asText() })
    }

    // Table 9.6.3.2-1: duration is DurationSec, a whole number of seconds; less than one second is reported as 0 and the value is written as is
    @Test
    fun case_a6c866050d40_theDurationOfAUnitIsWrittenAsAWholeNumberOfSeconds() {
        for (seconds in listOf(0, 1, 59, 3600)) {
            val duration = json(report(unit(duration = seconds))).get("consumptionReportingUnits")[0].get("duration")
            assertTrue("$seconds", duration.isIntegralNumber)
            assertEquals(seconds, duration.asInt())
        }
        val read: ConsumptionReport = mapper.readValue(
            """{"reportingClientId":"c1","mediaPlayerEntry":"m","consumptionReportingUnits":[{"mediaConsumed":"x","startTime":"2026-11-12T10:00:00Z","duration":0}]}"""
        )
        assertEquals(0, read.consumptionReportingUnits[0].duration)
    }

    // Table 9.6.3.1-1: reportingClientId is a string, 1..1: a GPSI when the Media Session Handler has one, otherwise a stable unique string
    @Test
    fun case_59213de815c7_theReportingClientIdentifierIsAStringWrittenUnchanged() {
        for (id in listOf("msisdn-41791234567", "6f1c0e0a-52cb-4a5e-9d63-3a8d2f2b7c10")) {
            val node = json(report(unit(), client = id))
            assertTrue(node.get("reportingClientId").isTextual)
            assertEquals(id, node.get("reportingClientId").asText())
        }
    }

    // Clause 9.6.3.1 of TS 26.510: the consumption report comprises a time-ordered list of consumption reporting units
    @Test
    fun case_39f5e999acd2_theUnitsOfAReportAreInTheOrderInWhichTheyWereAppended() {
        val units = arrayListOf(unit("2026-11-12T10:00:00Z", 60), unit("2026-11-12T10:01:00Z", 30))
        val report = ConsumptionReport("m", "c", units)
        units.add(unit("2026-11-12T10:01:30Z", 0))
        val starts = json(report).get("consumptionReportingUnits").map { it.get("startTime").asText() }
        assertEquals(listOf("2026-11-12T10:00:00Z", "2026-11-12T10:01:00Z", "2026-11-12T10:01:30Z"), starts)
        assertEquals(starts.sorted(), starts)
    }

    // Table 9.6.3.2-1: locations is 0..1, a time-ordered array of TypedLocation; the writer leaves it out where location reporting is not enabled
    @Test
    fun case_5ef53bd644b9_theLocationsOfAUnitAreATimeOrderedArrayThatTheWriterCanLeaveOut() {
        val first = TypedLocation(CellIdentifierType.NCGI, "001-01-000000001")
        val second = TypedLocation(CellIdentifierType.NCGI, "001-01-000000002")
        val withLocations = unit().apply { locations = arrayListOf(first, second) }
        val node = json(report(withLocations)).get("consumptionReportingUnits")[0]
        assertEquals(listOf("001-01-000000001", "001-01-000000002"), node.get("locations").map { it.get("location").asText() })
        assertEquals("NCGI", node.get("locations")[0].get("locationIdentifierType").asText())
        // not known: the property is left out
        assertFalse(json(report(unit().apply { locations = null })).get("consumptionReportingUnits")[0].has("locations"))
        // location reporting is not enabled: the filter that the unit names leaves the property out although the unit holds locations
        val filtered = mapper.copy().setFilterProvider(
            SimpleFilterProvider().addFilter("consumptionReportingUnitFilter", SimpleBeanPropertyFilter.serializeAllExcept("locations"))
        )
        assertFalse(filtered.readTree(filtered.writeValueAsString(report(withLocations))).get("consumptionReportingUnits")[0].has("locations"))
    }

    // Table 9.6.3.2-1: startTime is a DateTime, 1..1
    @Test
    fun case_d2866fb6dcdd_theStartTimeOfAUnitIsWrittenAsTheDateTimeItWasGiven() {
        for (start in listOf("2026-11-12T10:00:00Z", "2026-11-12T11:00:00.250+01:00")) {
            val node = json(report(unit(start))).get("consumptionReportingUnits")[0].get("startTime")
            assertTrue(node.isTextual)
            assertEquals(start, node.asText())
        }
    }

    private val client = EndpointAddress("192.0.2.7", listOf(50123))
    private val server = EndpointAddress("as.example", listOf(443))

    // Table 9.6.3.2-1: clientEndpointAddress and serverEndpointAddress are EndpointAddress (table 7.3.3.11-1), 0..1; present only if access
    // reporting is enabled, so the writer can leave them out
    @Test
    fun case_2060189b1700_3eef0f31a849_theEndpointAddressesOfAUnitAreWrittenWhenGivenAndCanBeLeftOut() {
        val withAddresses = unit().apply { clientEndpointAddress = client; serverEndpointAddress = server }
        val node = json(report(withAddresses)).get("consumptionReportingUnits")[0]
        assertEquals("192.0.2.7", node.get("clientEndpointAddress").get("domainName").asText())
        assertEquals(listOf(50123), node.get("clientEndpointAddress").get("portNumbers").map { it.asInt() })
        assertEquals("as.example", node.get("serverEndpointAddress").get("domainName").asText())
        assertEquals(listOf(443), node.get("serverEndpointAddress").get("portNumbers").map { it.asInt() })
        val without = json(report(unit())).get("consumptionReportingUnits")[0]
        assertFalse(without.has("clientEndpointAddress"))
        assertFalse(without.has("serverEndpointAddress"))
        val filtered = mapper.copy().setFilterProvider(
            SimpleFilterProvider().addFilter(
                "consumptionReportingUnitFilter", SimpleBeanPropertyFilter.serializeAllExcept("clientEndpointAddress", "serverEndpointAddress")
            )
        )
        val node2 = filtered.readTree(filtered.writeValueAsString(report(withAddresses))).get("consumptionReportingUnits")[0]
        assertFalse(node2.has("clientEndpointAddress"))
        assertFalse(node2.has("serverEndpointAddress"))
        assertEquals("content-1", node2.get("mediaConsumed").asText())
    }
}
