package com.fivegmag.a5gmscommonlibrary

import com.fasterxml.jackson.dataformat.xml.XmlMapper
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.Delimiter
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.LocationsAndDelimiter
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.QoeMetricsRequest
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.QoeReport
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.UserLocations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ProjectTrackers issue 379, case 1d53ffba0d42: a QoE report carries the UE location (the element Locations of the supplemental event exposure
 * reporting fields, TS 26.247 clause 10.6.2) between the third and the fourth delimiter of the report, the place of the fields in the schema
 */
class QoeReportLocationsUnitTest {
    private val mapper = XmlMapper()

    @Test
    fun case_1d53ffba0d42_theLocationsStandBetweenTheThirdAndTheFourthDelimiter() {
        val report = QoeReport()
        report.delimiters = arrayListOf(Delimiter(), Delimiter(), Delimiter())
        report.locationsAndDelimiter = LocationsAndDelimiter(UserLocations(ncgi = arrayListOf("001-001-0000000ABC")))
        val xml = mapper.writeValueAsString(report)
        val d = "<sv:delimiter>0</sv:delimiter>"
        assertTrue(xml, xml.contains("$d$d$d<evex:Locations><evex:NCGI>001-001-0000000ABC</evex:NCGI></evex:Locations>$d"))
    }

    @Test
    fun case_1d53ffba0d42_aReportWithoutLocationsHasTheFourDelimitersTogether() {
        val report = QoeReport()
        report.delimiters = arrayListOf(Delimiter(), Delimiter(), Delimiter(), Delimiter())
        val xml = mapper.writeValueAsString(report)
        assertFalse(xml.contains("Locations"))
        val d = "<sv:delimiter>0</sv:delimiter>"
        assertTrue(xml, xml.contains("$d$d$d$d"))
    }

    @Test
    fun case_1d53ffba0d42_everyKindOfCellIsAnElementOfItsOwn() {
        val xml = mapper.writeValueAsString(UserLocations(cgi = arrayListOf("001-001-00AB-00CD"), ecgi = arrayListOf("001-001-0000ABC"), ncgi = arrayListOf("001-001-0000000ABC", "001-001-0000000ABD")))
        assertEquals(
            "<UserLocations><evex:CGI>001-001-00AB-00CD</evex:CGI><evex:ECGI>001-001-0000ABC</evex:ECGI><evex:NCGI>001-001-0000000ABC</evex:NCGI><evex:NCGI>001-001-0000000ABD</evex:NCGI></UserLocations>",
            xml
        )
    }

    @Test
    fun case_1d53ffba0d42_aQoeMetricsRequestSaysWhetherTheLocationIsReported() {
        assertFalse(QoeMetricsRequest(samplingPeriod = 1).locationReporting)
        assertTrue(QoeMetricsRequest(samplingPeriod = 1, locationReporting = true).locationReporting)
    }
}
