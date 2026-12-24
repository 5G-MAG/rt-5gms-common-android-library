package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.ProvisioningSessionTypes
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerBundleKeys
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerMessageTypes
import com.fivegmag.a5gmscommonlibrary.models.DynamicPolicyInvocationConfiguration
import com.fivegmag.a5gmscommonlibrary.models.EntryPoint
import com.fivegmag.a5gmscommonlibrary.models.NetworkAssistanceConfiguration
import com.fivegmag.a5gmscommonlibrary.models.PolicyTemplateBinding
import com.fivegmag.a5gmscommonlibrary.models.ServiceAccessInformation
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.QoeMetricsRequest
import com.fivegmag.a5gmscommonlibrary.session.StreamingRequest
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ProjectTrackers issues 186, 191, 340, 443 and 20 (uplink media streaming): what the Media Session Handler hands to the Media Streamer when it
 * triggers uplink media streaming (cases 815be317ebdc, 94053c7ead2b, 59708a4fe75a), and the Service Access Information of an uplink Provisioning
 * Session that it is read from (cases 50c6a7b846e5, 953abbfb8fd9).
 */
class StreamingRequestUnitTest {
    private val ingest = EntryPoint("https://m4u.example/ingest/", null, arrayListOf("urn:example:profile"), "http://dashif.org/ingest/v1.2/interface-1")

    // TS 26.510 V19.2.0 table 7.3.4.3-1
    @Test
    fun case_c014327fc5c9_theProvisioningSessionTypesAreThoseOfTheSpecification() {
        assertEquals("MS_DOWNLINK", ProvisioningSessionTypes.MS_DOWNLINK)
        assertEquals("MS_UPLINK", ProvisioningSessionTypes.MS_UPLINK)
        assertEquals("RTC", ProvisioningSessionTypes.RTC)
    }

    // TS 26.512 V19.3.0 clause 5.1: "the Media Session Handler triggers the Media Streamer to begin uplink media streaming"
    @Test
    fun case_815be317ebdc_theTriggerOfTheMediaStreamerIsAMessageOfItsOwn() {
        assertNotEquals(SessionHandlerMessageTypes.TRIGGER_PLAYBACK, SessionHandlerMessageTypes.TRIGGER_STREAMING)
        assertEquals("streamingRequest", SessionHandlerBundleKeys.STREAMING_REQUEST)
    }

    // TS 26.501 V19.4.0 clause 4.1.3: the media delivery session identifier is included as a parameter when initialising the Media Stream Handler
    @Test
    fun case_815be317ebdc_aStreamingRequestCarriesTheMediaStreamerEntriesAndTheMediaDeliverySessionIdentifier() {
        val request = StreamingRequest(arrayListOf(ingest), "8bf9f090-82fd-4686-aa4a-39e6a9381b76", "camera-1")
        assertEquals(listOf(ingest), request.entryPoints)
        assertEquals("8bf9f090-82fd-4686-aa4a-39e6a9381b76", request.mediaDeliverySessionIdentifier)
        assertEquals("camera-1", request.contentIdentifier)
        assertEquals(request, request.copy())
    }

    // TS 26.512 V19.3.0 clause 5.1: uplink metrics reporting, QoS policy and AF-based network assistance information is passed on to the Media Streamer
    @Test
    fun case_94053c7ead2b_aStreamingRequestCarriesTheMetricsConfigurationsOfTheServiceAccessInformation() {
        val metrics = QoeMetricsRequest(scheme = "urn:example:scheme", samplingPeriod = 1000, metricsReportingConfigurationId = "mrc1")
        val request = StreamingRequest(arrayListOf(ingest), "s", qoeMetricsRequests = arrayListOf(metrics))
        assertEquals("mrc1", request.qoeMetricsRequests.single().metricsReportingConfigurationId)
        assertEquals(emptyList<QoeMetricsRequest>(), StreamingRequest(arrayListOf(ingest), "s").qoeMetricsRequests)
    }

    // TS 26.512 V19.3.0 clause 5.1: QoS policy and support for AF-based network assistance accessed over M5u are further passed to the Media Streamer
    @Test
    fun case_94053c7ead2b_aStreamingRequestCarriesThePolicyAndNetworkAssistanceConfigurationsOfTheServiceAccessInformation() {
        val policy = DynamicPolicyInvocationConfiguration(
            arrayListOf("https://maf.example/3gpp-maf-dynamic-policies/v1/"),
            arrayListOf(PolicyTemplateBinding("gold", "pt1")),
            arrayListOf("SDF_METHOD_5_TUPLE")
        )
        val assistance = NetworkAssistanceConfiguration(arrayListOf("https://maf.example/3gpp-maf-network-assistance/v1/"))
        val request = StreamingRequest(arrayListOf(ingest), "s", dynamicPolicyInvocationConfiguration = policy, networkAssistanceConfiguration = assistance)
        assertEquals("pt1", request.dynamicPolicyInvocationConfiguration!!.policyTemplateBindings.single().policyTemplateId)
        assertEquals(listOf("https://maf.example/3gpp-maf-network-assistance/v1/"), request.networkAssistanceConfiguration!!.serverAddresses)
        // a Provisioning Session without the features leaves them out
        val plain = StreamingRequest(arrayListOf(ingest), "s")
        assertNull(plain.dynamicPolicyInvocationConfiguration)
        assertNull(plain.networkAssistanceConfiguration)
    }

    // TS 26.512 V19.3.0 clause 5.9.2: a desired content delivery configuration is optional
    @Test
    fun case_59708a4fe75a_withoutADesiredContentDeliveryConfigurationTheFieldsAreNull() {
        val request = StreamingRequest(arrayListOf(ingest), "s")
        assertNull(request.deliveryProtocols)
        assertNull(request.multipathMode)
        assertNull(request.contentIdentifier)
        val given = StreamingRequest(arrayListOf(ingest), "s", deliveryProtocols = arrayListOf("DELIVERY_PROTOCOL_HTTP_2"), multipathMode = "MULTIPATH_PREFERRED")
        assertEquals(listOf("DELIVERY_PROTOCOL_HTTP_2"), given.deliveryProtocols)
        assertEquals("MULTIPATH_PREFERRED", given.multipathMode)
    }

    // TS 26.510 V19.2.0 table 9.2.3.1-1: the Service Access Information of an MS_UPLINK Provisioning Session has Media Entry Points with a contentType or
    // a protocol, and optional profiles
    @Test
    fun case_50c6a7b846e5_theServiceAccessInformationOfAnUplinkProvisioningSessionHasEntryPointsWithAContentTypeOrAProtocol() {
        val json = """
        {"provisioningSessionId": "ps1", "provisioningSessionType": "MS_UPLINK",
         "streamingAccess": {"entryPoints": [
           {"locator": "https://m4u.example/doc.mpd", "contentType": "application/dash+xml", "profiles": ["urn:p1", "urn:p2"]},
           {"locator": "https://m4u.example/ingest/", "protocol": "http://dashif.org/ingest/v1.2/interface-1"}]}}
        """
        val information = Gson().fromJson(json, ServiceAccessInformation::class.java)
        assertEquals(ProvisioningSessionTypes.MS_UPLINK, information.provisioningSessionType)
        val entries = information.streamingAccess!!.entryPoints!!
        assertEquals("application/dash+xml", entries[0].contentType)
        assertNull(entries[0].protocol)
        assertEquals("http://dashif.org/ingest/v1.2/interface-1", entries[1].protocol)
        assertNull(entries[1].contentType)
    }

    @Test
    fun case_953abbfb8fd9_theProfilesOfAnEntryPointAreKeptForTheSelection() {
        val json = """{"provisioningSessionId": "ps1", "provisioningSessionType": "MS_UPLINK",
         "streamingAccess": {"entryPoints": [{"locator": "https://m4u.example/doc.mpd", "contentType": "application/dash+xml", "profiles": ["urn:p1", "urn:p2"]}]}}"""
        val entry = Gson().fromJson(json, ServiceAccessInformation::class.java).streamingAccess!!.entryPoints!!.single()
        assertEquals(listOf("urn:p1", "urn:p2"), entry.profiles)
        assertNotNull(entry.locator)
        assertTrue(entry.profiles!!.isNotEmpty())
    }
}
