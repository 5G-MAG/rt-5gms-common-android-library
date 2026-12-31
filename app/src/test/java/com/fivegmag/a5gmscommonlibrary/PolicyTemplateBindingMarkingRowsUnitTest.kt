package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.models.PolicyTemplateBinding
import com.fivegmag.a5gmscommonlibrary.models.ServiceAccessInformation
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The packet marking flags that a Policy Template Binding of the Service Access Information carries (table 9.2.3.1-1; the same flags
 * are the properties of PolicyConstraints, table 7.3.3.4-1). The library is the data model that the Media Session Handler reads the
 * Service Access Information into with Gson: what it owns of these rows is that each flag is read under the name of the specification,
 * is a boolean that is false when it is omitted, belongs to its own binding and is not mixed up with the other flags. The marking of the
 * packets at reference point M4 is not done in this library.
 */
class PolicyTemplateBindingMarkingRowsUnitTest {
    private val gson = Gson()

    private fun bindings(json: String): List<PolicyTemplateBinding> = gson.fromJson(
        """{"provisioningSessionId":"ps1","provisioningSessionType":"MS_DOWNLINK","locationReporting":false,
           "dynamicPolicyInvocationConfiguration":{"serverAddresses":["https://af.example/v1/"],"policyTemplateBindings":[$json]}}""",
        ServiceAccessInformation::class.java
    ).dynamicPolicyInvocationConfiguration!!.policyTemplateBindings

    private fun flags(binding: PolicyTemplateBinding) = listOf(
        binding.pduSetMarking, binding.downlinkDataBurstSizeMarkingRequired, binding.downlinkTimeToNextBurstMarkingRequired,
        binding.downlinkExpeditedTransferIndicationMarkingRequired
    )

    // pduSetMarking: boolean, 0..1, "Default value false if omitted"
    @Test
    fun case_31ae4adb161b_thePduSetMarkingOfAPolicyTemplateBindingIsReadAsTrueOrFalseAndIsFalseWhenOmitted() {
        val read = bindings(
            """{"externalReference":"a","policyTemplateId":"t1","pduSetMarking":true},
               {"externalReference":"b","policyTemplateId":"t2","pduSetMarking":false},
               {"externalReference":"c","policyTemplateId":"t3"}"""
        )
        // true only for the binding that says so, and only this flag of it: the other marking flags are not set by it
        assertEquals(listOf(true, false, false, false), flags(read[0]))
        assertEquals(listOf(false, false, false, false), flags(read[1]))
        assertEquals(listOf(false, false, false, false), flags(read[2]))
        assertEquals("t3", read[2].policyTemplateId)
        // a binding that the library builds without the flag has it false, and the flag is written under its property name
        assertFalse(PolicyTemplateBinding("a", "t1").pduSetMarking)
        val written = gson.toJsonTree(read[0]).asJsonObject
        assertTrue(written["pduSetMarking"].asBoolean)
        assertFalse(written["downlinkDataBurstSizeMarkingRequired"].asBoolean)
        assertFalse(written["downlinkTimeToNextBurstMarkingRequired"].asBoolean)
    }

    // downlinkTimeToNextBurstMarkingRequired: boolean, 0..1, "Default value false if omitted"
    @Test
    fun case_15ee2f3d3b45_theDownlinkTimeToNextBurstMarkingOfAPolicyTemplateBindingIsReadAsTrueOrFalseAndIsFalseWhenOmitted() {
        val read = bindings(
            """{"externalReference":"a","policyTemplateId":"t1","downlinkTimeToNextBurstMarkingRequired":true},
               {"externalReference":"b","policyTemplateId":"t2","downlinkTimeToNextBurstMarkingRequired":false},
               {"externalReference":"c","policyTemplateId":"t3"}"""
        )
        assertEquals(listOf(false, false, true, false), flags(read[0]))
        assertEquals(listOf(false, false, false, false), flags(read[1]))
        assertEquals(listOf(false, false, false, false), flags(read[2]))
        assertFalse(PolicyTemplateBinding("a", "t1").downlinkTimeToNextBurstMarkingRequired)
        val written = gson.toJsonTree(read[0]).asJsonObject
        assertTrue(written["downlinkTimeToNextBurstMarkingRequired"].asBoolean)
        assertFalse(written["pduSetMarking"].asBoolean)
        assertFalse(written["downlinkDataBurstSizeMarkingRequired"].asBoolean)
    }

    // downlinkDataBurstSizeMarkingRequired: boolean, 0..1, "Default value false if omitted"
    @Test
    fun case_59b09f29e72d_theDownlinkDataBurstSizeMarkingOfAPolicyTemplateBindingIsReadAsTrueOrFalseAndIsFalseWhenOmitted() {
        val read = bindings(
            """{"externalReference":"a","policyTemplateId":"t1","downlinkDataBurstSizeMarkingRequired":true},
               {"externalReference":"b","policyTemplateId":"t2","downlinkDataBurstSizeMarkingRequired":false},
               {"externalReference":"c","policyTemplateId":"t3"}"""
        )
        assertEquals(listOf(false, true, false, false), flags(read[0]))
        assertEquals(listOf(false, false, false, false), flags(read[1]))
        assertEquals(listOf(false, false, false, false), flags(read[2]))
        assertFalse(PolicyTemplateBinding("a", "t1").downlinkDataBurstSizeMarkingRequired)
        val written = gson.toJsonTree(read[0]).asJsonObject
        assertTrue(written["downlinkDataBurstSizeMarkingRequired"].asBoolean)
        assertFalse(written["pduSetMarking"].asBoolean)
        assertFalse(written["downlinkTimeToNextBurstMarkingRequired"].asBoolean)
    }
}
