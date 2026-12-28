package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.models.ClientPolicySpecification
import com.fivegmag.a5gmscommonlibrary.models.UnidirectionalBitRateSpecification
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The ClientPolicySpecification of table 7.3.3.6-1 of TS 26.510: the three boolean properties that a policy request and a bit rate
 * recommendation carry, read and written with the names of the table (the bodies follow the OpenAPI of the Maf_SessionHandling service).
 */
class ClientPolicySpecificationRowsUnitTest {
    private val gson = Gson()
    private val rates = """"downlinkBitRates":{"maximumRequestedBitRate":"5 Mbps","minimumDesiredBitRate":"2 Mbps","minimumRequestedBitRate":"1 Mbps"},
        "uplinkBitRates":{"maximumRequestedBitRate":"5 Mbps","minimumDesiredBitRate":"2 Mbps","minimumRequestedBitRate":"1 Mbps"}"""

    private fun spec(extra: String?) =
        gson.fromJson("{$rates${if (extra != null) ",$extra" else ""}}", ClientPolicySpecification::class.java)

    private fun bitRates() = UnidirectionalBitRateSpecification("5 Mbps", "2 Mbps", "1 Mbps")

    // Table 7.3.3.6-1: l4SRequired is a boolean, 0..1: the requirement to enable ECN marking for L4S functionality
    @Test
    fun case_8d2a82618799_theRequirementToEnableL4sIsABooleanThatMayBeAbsent() {
        assertEquals(true, spec("\"l4SRequired\":true").l4SRequired)
        assertEquals(false, spec("\"l4SRequired\":false").l4SRequired)
        assertNull(spec(null).l4SRequired)
        val written = gson.toJsonTree(ClientPolicySpecification(bitRates(), bitRates(), l4SRequired = true)).asJsonObject
        assertTrue(written["l4SRequired"].asBoolean)
        assertFalse(gson.toJsonTree(ClientPolicySpecification(bitRates(), bitRates())).asJsonObject.has("l4SRequired"))
    }

    // Table 7.3.3.6-1: qoSMonitoringRequired is a boolean, 0..1: the requirement to enable QoS monitoring functionality
    @Test
    fun case_1e1170147e32_theRequirementToEnableQosMonitoringIsABooleanThatMayBeAbsent() {
        assertEquals(true, spec("\"qoSMonitoringRequired\":true").qoSMonitoringRequired)
        assertEquals(false, spec("\"qoSMonitoringRequired\":false").qoSMonitoringRequired)
        assertNull(spec(null).qoSMonitoringRequired)
        val written = gson.toJsonTree(ClientPolicySpecification(bitRates(), bitRates(), qoSMonitoringRequired = true)).asJsonObject
        assertTrue(written["qoSMonitoringRequired"].asBoolean)
        assertFalse(gson.toJsonTree(ClientPolicySpecification(bitRates(), bitRates())).asJsonObject.has("qoSMonitoringRequired"))
    }

    // Table 7.3.3.6-1: downlinkExpeditedTransferIndication is a boolean, 0..1, false when omitted: an explicit false is kept as written, and a
    // specification that omits it is read as not indicated
    @Test
    fun case_2090de91f218_theExpeditedTransferIndicationIsABooleanWhoseAbsenceMeansFalse() {
        val indicated = spec("\"downlinkExpeditedTransferIndication\":true")
        assertEquals(true, indicated.downlinkExpeditedTransferIndication)
        assertEquals(false, spec("\"downlinkExpeditedTransferIndication\":false").downlinkExpeditedTransferIndication)
        assertTrue(spec(null).downlinkExpeditedTransferIndication != true)
        val written = gson.toJsonTree(ClientPolicySpecification(bitRates(), bitRates(), downlinkExpeditedTransferIndication = false)).asJsonObject
        assertEquals(false, written["downlinkExpeditedTransferIndication"].asBoolean)
        assertFalse(gson.toJsonTree(ClientPolicySpecification(bitRates(), bitRates())).asJsonObject.has("downlinkExpeditedTransferIndication"))
    }
}
