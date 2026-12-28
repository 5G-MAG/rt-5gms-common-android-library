package com.fivegmag.a5gmscommonlibrary

import com.fasterxml.jackson.dataformat.xml.XmlMapper
import com.fivegmag.a5gmscommonlibrary.consumptionReporting.ConsumptionRequest
import com.fivegmag.a5gmscommonlibrary.helpers.ContentTypes
import com.fivegmag.a5gmscommonlibrary.helpers.DeliveryProtocols
import com.fivegmag.a5gmscommonlibrary.helpers.MetricReportingSchemes
import com.fivegmag.a5gmscommonlibrary.helpers.Metrics
import com.fivegmag.a5gmscommonlibrary.helpers.MultipathModes
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerBundleKeys
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerEvents
import com.fivegmag.a5gmscommonlibrary.helpers.UserAgentTokens
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.BufferLevel
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.BufferLevelEntry
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.InitialPlayoutDelay
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.QoeReport
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.ReceptionReport
import com.fivegmag.a5gmscommonlibrary.session.PlaybackRequest
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The names that the client API of TS 26.510 (clause 11) and of TS 26.512 (clauses 6.2.3.2 and 13.2.4) give to events, payload items,
 * enumeration values and tokens, and the metric terms of TS 26.247, as the library offers them to the Media Session Handler, the Media Stream
 * Handler and the applications. The strings are written here as the clauses write them. The keys of the payloads are strings of the library
 * (the clauses name the items of the payload, not the keys of a Bundle).
 */
class ClientApiVocabularyRowsUnitTest {
    private fun strings(type: Class<*>) =
        type.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }.toSet()

    // Table 11.2.3-2: the notification events of the general client API with their payloads. The event of the RTC Client configuration (an
    // excluded area) is left out here; the older tests of the RTC models and of its event name carry the row id.
    @Test
    fun case_14c318c476ac_theGeneralNotificationEventsAndTheirPayloadItemsAreThoseOfTable11_2_3_2() {
        val events = strings(SessionHandlerEvents.Notification::class.java) - "RTC_CLIENT_CONFIGURATION_UPDATED"
        assertEquals(setOf("SESSION_HANDLING_ACTIVATED", "SESSION_HANDLING_TERMINATED", "STREAMING_ACCESS_UPDATED"), events)
        // payloads: the media delivery session identifier, the Media Entry Point URL, the streaming access
        assertEquals("mediaDeliverySessionIdentifier", SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER)
        assertEquals("mediaEntryPointUrl", SessionHandlerBundleKeys.MEDIA_ENTRY_POINT_URL)
        assertEquals("streamingAccess", SessionHandlerBundleKeys.STREAMING_ACCESS)
        val keys = listOf(
            SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER, SessionHandlerBundleKeys.MEDIA_ENTRY_POINT_URL,
            SessionHandlerBundleKeys.STREAMING_ACCESS
        )
        assertEquals(3, keys.toSet().size)
    }

    // Table 11.2.3-3: the general error event, with the media delivery session identifier as its payload
    @Test
    fun case_5577d06adc9a_theGeneralErrorEventIsErrorSessionHandlingWithTheMediaDeliverySessionIdentifier() {
        assertEquals("ERROR_SESSION_HANDLING", SessionHandlerEvents.Error.ERROR_SESSION_HANDLING)
        assertEquals("mediaDeliverySessionIdentifier", SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER)
        assertTrue(strings(SessionHandlerEvents.Error::class.java).contains("ERROR_SESSION_HANDLING"))
    }

    // Table 11.6.2-2: the notification events of metrics reporting; the payload of each is the media delivery session identifier
    @Test
    fun case_be3c41d71628_theNotificationEventsOfMetricsReportingAreThoseOfTable11_6_2_2() {
        assertEquals(
            setOf("METRICS_REPORTING_ACTIVATED", "METRICS_REPORTING_STOPPED", "NEW_METRICS_REPORT"),
            strings(SessionHandlerEvents.MetricsReporting::class.java)
        )
        assertEquals("mediaDeliverySessionIdentifier", SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER)
    }

    // Table 11.6.2-3: the error event of metrics reporting with its payload: the media delivery session identifier, the Provisioning Session id, the
    // server address, the metrics reporting configuration id, the HTTP response code and the error message. Table 11.6.2-1 names the Provisioning
    // Session identifier provisioningSessionId and the configuration identifier metricsReportingConfigurationId.
    @Test
    fun case_d8842f6dd596_theErrorEventOfMetricsReportingHasTheSixItemsOfItsPayloadAsKeys() {
        assertEquals("ERROR_METRICS_REPORTING", SessionHandlerEvents.Error.ERROR_METRICS_REPORTING)
        val payload = listOf(
            SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER, SessionHandlerBundleKeys.PROVISIONING_SESSION_ID,
            SessionHandlerBundleKeys.SERVER_ADDRESS, SessionHandlerBundleKeys.METRICS_REPORTING_CONFIGURATION_ID,
            SessionHandlerBundleKeys.HTTP_RESPONSE_CODE, SessionHandlerBundleKeys.ERROR_MESSAGE
        )
        assertEquals(
            listOf("mediaDeliverySessionIdentifier", "provisioningSessionId", "serverAddress", "metricsReportingConfigurationId", "httpResponseCode", "errorMessage"),
            payload
        )
        assertEquals(6, payload.toSet().size)
    }

    // Table 13.2.4-4: the content delivery protocols, listed in decreasing order of preference in desiredContentDeliveryConfiguration
    // (deliveryProtocols); the Media Session Handler gives the list to the Media Player in the playback request
    @Test
    fun case_3e46f03896ed_thePlaybackRequestCarriesTheContentDeliveryProtocolsInTheOrderOfPreference() {
        assertEquals(
            setOf("DELIVERY_PROTOCOL_HTTP_1_1", "DELIVERY_PROTOCOL_HTTP_2", "DELIVERY_PROTOCOL_HTTP_3"),
            strings(DeliveryProtocols::class.java)
        )
        val request = PlaybackRequest(
            ArrayList(), ConsumptionRequest(), ArrayList(), "s",
            deliveryProtocols = arrayListOf(DeliveryProtocols.HTTP_3, DeliveryProtocols.HTTP_2, DeliveryProtocols.HTTP_1_1)
        )
        val read = Gson().fromJson(Gson().toJson(request), PlaybackRequest::class.java)
        assertEquals(listOf("DELIVERY_PROTOCOL_HTTP_3", "DELIVERY_PROTOCOL_HTTP_2", "DELIVERY_PROTOCOL_HTTP_1_1"), read.deliveryProtocols)
    }

    // Clause 13.2.4: the desiredContentDeliveryConfiguration is the list of delivery protocols and the multipath mode of table 13.2.4-5;
    // a playback request without them has none
    @Test
    fun case_1d5a506b1a79_thePlaybackRequestCarriesTheDesiredContentDeliveryConfiguration() {
        assertEquals(setOf("MULTIPATH_PREFERRED", "MULTIPATH_NOT_PREFERRED"), strings(MultipathModes::class.java))
        val request = PlaybackRequest(
            ArrayList(), ConsumptionRequest(), ArrayList(), "s",
            deliveryProtocols = arrayListOf(DeliveryProtocols.HTTP_2), multipathMode = MultipathModes.NOT_PREFERRED
        )
        val read = Gson().fromJson(Gson().toJson(request), PlaybackRequest::class.java)
        assertEquals(listOf("DELIVERY_PROTOCOL_HTTP_2"), read.deliveryProtocols)
        assertEquals("MULTIPATH_NOT_PREFERRED", read.multipathMode)
        val none = PlaybackRequest(ArrayList(), ConsumptionRequest(), ArrayList(), "s")
        assertNull(none.deliveryProtocols)
        assertNull(none.multipathMode)
    }

    // Table 4.2.3-4 of TS 26.501: the metrics of the 3GPP scheme for DASH correspond to the metrics of clause 10.4 of TS 26.247; their term
    // identifiers are the key names of clause 10.2 of TS 26.247 below the name space of the vocabulary (clause E.2.1 of TS 26.512)
    @Test
    fun case_24411dc193a7_theMetricsOfTheDashSchemeAreTheQualityMetricsOfClause10_4() {
        val keys = setOf(
            "RepSwitchList", "AvgThroughput", "InitialPlayoutDelay", "BufferLevel", "PlayList", "MPDInformation", "PlayoutDelayforMediaStartup",
            "DeviceInformationList"
        )
        assertEquals(keys.map { "urn:3GPP:ns:PSS:DASH:QM10#$it" }.toSet(), strings(Metrics::class.java))
        assertTrue(strings(Metrics::class.java).all { it.startsWith(MetricReportingSchemes.THREE_GPP_DASH_METRIC_REPORTING + "#") })
    }

    // Table 4.2.3-4 and clause 10.6.1 of TS 26.247: the metrics of the DASH scheme are reported in the XML format of the quality reporting protocol,
    // with the MIME type application/3gpdash-qoe-report+xml; the report is a ReceptionReport of QoeReport elements whose QoeMetric holds the metrics
    @Test
    fun case_50bc392cb964_theDashSchemeIsReportedAsAnXmlReceptionReportOfTheQualityReportingProtocol() {
        assertEquals("urn:3GPP:ns:PSS:DASH:QM10", MetricReportingSchemes.THREE_GPP_DASH_METRIC_REPORTING)
        assertEquals("application/3gpdash-qoe-report+xml", ContentTypes.QOE_REPORT_XML)
        val qoe = QoeReport(
            bufferLevel = arrayListOf(BufferLevel(arrayListOf(BufferLevelEntry("2026-11-12T10:00:00Z", 8000)))),
            initialPlayoutDelay = arrayListOf(InitialPlayoutDelay(450)),
            periodId = "p1", reportTime = "2026-11-12T10:00:10Z", reportPeriod = 10
        )
        val xml = XmlMapper().writeValueAsString(ReceptionReport(qoeReport = qoe, contentUri = "https://m4.example/a.mpd", clientId = "c1"))
        assertTrue(xml, xml.startsWith("<ReceptionReport "))
        assertTrue(xml, xml.contains("contentURI=\"https://m4.example/a.mpd\""))
        assertTrue(xml, xml.contains("clientID=\"c1\""))
        assertTrue(xml, xml.contains("<QoeReport "))
        assertTrue(xml, xml.contains("periodID=\"p1\""))
        assertTrue(xml, xml.contains("reportTime=\"2026-11-12T10:00:10Z\""))
        assertTrue(xml, xml.contains("reportPeriod=\"10\""))
        assertTrue(xml, xml.contains("<QoeMetric><BufferLevel><BufferLevelEntry t=\"2026-11-12T10:00:00Z\" level=\"8000\"/></BufferLevel></QoeMetric>"))
        assertTrue(xml, xml.contains("<QoeMetric><InitialPlayoutDelay>450</InitialPlayoutDelay></QoeMetric>"))
    }

    // Clause 6.2.3.2.1 of TS 26.512: if the product token 5GMSMediaStreamHandler is supplied, the optional product-version suffix shall be present
    @Test
    fun case_77166aa7eee7_theProductTokenOfTheMediaStreamHandlerAlwaysCarriesAVersionSuffix() {
        val token = UserAgentTokens.FIVE_G_MS_MEDIA_STREAM_HANDLER
        assertTrue(token, token.startsWith("5GMSMediaStreamHandler/"))
        assertTrue(token, Regex("^5GMSMediaStreamHandler/[0-9]+(\\.[0-9]+){0,2}$").matches(token))
    }

    // Clause 6.2.3.2.1 of TS 26.512: the suffix should be the version number of the specification (without the leading V) that the implementation
    // complies with and shall at minimum indicate the 3GPP release number; the suffix of the constant is the version that the library complies with
    @Test
    fun case_ac69b9537cfa_theVersionSuffixIsTheVersionOfTheSpecificationWithoutTheLeadingVAndNamesTheRelease() {
        val suffix = UserAgentTokens.FIVE_G_MS_MEDIA_STREAM_HANDLER.substringAfter("/")
        assertEquals("19.3.0", suffix)
        assertEquals("19", suffix.substringBefore("."))
        assertTrue(suffix, !suffix.startsWith("V"))
    }
}
