package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.models.ServiceAccessInformation
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The clientEdgeResourcesConfiguration of the Service Access Information (table 9.2.3.1-1 of TS 26.510): the Media Session Handler needs it
 * to determine whether a media streaming session is eligible for edge resources and what the EEC asks the EES for.
 */
class ClientEdgeResourcesConfigurationUnitTest {

    private fun sai(edge: String?) = Gson().fromJson(
        """{"provisioningSessionId":"ps1","provisioningSessionType":"MS_DOWNLINK","locationReporting":false
            ${if (edge != null) ",\"clientEdgeResourcesConfiguration\": $edge" else ""}}""",
        ServiceAccessInformation::class.java
    )

    @Test
    fun case_f2178a6ba04f_everyPropertyOfTheConfigurationIsKept() {
        val edge = sai(
            """{
              "eligibilityCriteria": {
                "applicationFlowDescriptions": [{"filterMethod": "DOMAIN_NAME", "domainName": "media.example"}],
                "ueLocations": [{"nwAreaInfo": {"tais": [{"plmnId": {"mcc": "001", "mnc": "01"}, "tac": "0001"}]}}],
                "timeWindows": [{"startTime": "2026-12-24T08:00:00Z", "stopTime": "2026-12-24T20:00:00Z"}],
                "appRequest": true
              },
              "easDiscoveryTemplate": {"easId": "com.example.media", "easType": "media", "easProviderIds": ["p1", "p2"], "easFeatures": ["f1"]},
              "easRelocationRequirements": {"tolerance": "RELOCATION_TOLERANT", "maxInterruptionDuration": 500}
            }"""
        ).clientEdgeResourcesConfiguration
        assertNotNull(edge)
        val criteria = edge!!.eligibilityCriteria!!
        assertEquals("media.example", criteria.applicationFlowDescriptions[0].domainName)
        assertEquals("0001", criteria.ueLocations[0].nwAreaInfo!!.tais!![0].tac)
        assertEquals("2026-12-24T08:00:00Z", criteria.timeWindows[0].startTime)
        assertTrue(criteria.appRequest)
        assertEquals("com.example.media", edge.easDiscoveryTemplate.easId)
        assertEquals("media", edge.easDiscoveryTemplate.easType)
        assertEquals(listOf("p1", "p2"), edge.easDiscoveryTemplate.easProviderIds)
        assertEquals(listOf("f1"), edge.easDiscoveryTemplate.easFeatures)
        assertEquals("RELOCATION_TOLERANT", edge.easRelocationRequirements!!.tolerance)
        assertEquals(500L, edge.easRelocationRequirements!!.maxInterruptionDuration)
    }

    // eligibilityCriteria and easRelocationRequirements are 0..1, only the template is 1..1
    @Test
    fun aConfigurationWithOnlyTheTemplateParses() {
        val edge = sai("""{"easDiscoveryTemplate": {"easType": "media"}}""").clientEdgeResourcesConfiguration!!
        assertNull(edge.eligibilityCriteria)
        assertNull(edge.easRelocationRequirements)
        assertEquals("media", edge.easDiscoveryTemplate.easType)
        assertNull(edge.easDiscoveryTemplate.easId)
        assertNull(edge.easDiscoveryTemplate.easProviderIds)
    }

    // the four properties of the criteria are 1..1 and the sets may be empty: an empty set is any flow, location or time
    @Test
    fun theSetsOfTheCriteriaMayBeEmpty() {
        val criteria = sai(
            """{"eligibilityCriteria": {"applicationFlowDescriptions": [], "ueLocations": [], "timeWindows": [], "appRequest": false},
                "easDiscoveryTemplate": {"easId": "e"}}"""
        ).clientEdgeResourcesConfiguration!!.eligibilityCriteria!!
        assertTrue(criteria.applicationFlowDescriptions.isEmpty())
        assertTrue(criteria.ueLocations.isEmpty())
        assertTrue(criteria.timeWindows.isEmpty())
        assertFalse(criteria.appRequest)
    }

    // present only for client-driven management: a Provisioning Session without it has none
    @Test
    fun aResourceWithoutTheConfigurationHasNone() {
        assertNull(sai(null).clientEdgeResourcesConfiguration)
    }
}
