package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.AcrActions
import com.fivegmag.a5gmscommonlibrary.helpers.EdgeApplicationClientBundleKeys
import com.fivegmag.a5gmscommonlibrary.helpers.EdgeApplicationClientMessageTypes
import com.fivegmag.a5gmscommonlibrary.helpers.EecServices
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerMessageTypes
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerMessageTypes
import com.fivegmag.a5gmscommonlibrary.helpers.UeIdTypes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The EDGE-5 API of the EEC in the Media Session Handler, for the Application Client (clause 8.14.4 of TS 23.558, case 81b5b6e028a0 of
 * ProjectTrackers issue 249): the Messenger binding that this library gives to the operations of table 8.14.4.1-1. The binding is an
 * implementation choice, the specification is silent on it.
 */
class EdgeApplicationClientApiUnitTest {
    private fun numbersOf(type: Class<*>): Map<String, Int> =
        type.declaredFields.filter { it.type == Int::class.javaPrimitiveType }.associate { it.name to it.getInt(null) }

    // the operations of table 8.14.4.1-1 with a response; Eeec_Services_Notify has no output (clause 8.14.4.5.2) and so no reply
    private val operations = listOf(
        "AC_REGISTRATION_REQUEST", "AC_REGISTRATION_UPDATE", "AC_REGISTRATION_DEREGISTER", "EAS_DISCOVERY_REQUEST", "ACR_TRIGGER_REQUEST",
        "SERVICES_SUBSCRIBE", "SERVICES_UPDATE_SUBSCRIPTION", "SERVICES_UNSUBSCRIBE", "UE_ID_REQUEST"
    )

    @Test
    fun case_81b5b6e028a0_everyOperationOfTheEec5ApiHasAMessageAndAReply() {
        val names = numbersOf(EdgeApplicationClientMessageTypes::class.java)
        for (operation in operations) {
            assertTrue(operation, names.containsKey(operation))
            assertTrue(operation + "_REPLY", names.containsKey(operation + "_REPLY"))
        }
        assertTrue(names.containsKey("SERVICES_NOTIFY"))
        assertTrue(!names.containsKey("SERVICES_NOTIFY_REPLY"))
        assertEquals(operations.size * 2 + 1, names.size)
    }

    // a message type is told apart by its number on the one Messenger of the Media Session Handler
    @Test
    fun case_81b5b6e028a0_theMessageNumbersAreDistinctFromThoseOfTheOtherApis() {
        val edge = numbersOf(EdgeApplicationClientMessageTypes::class.java).values
        val others = numbersOf(SessionHandlerMessageTypes::class.java).values + numbersOf(MediaPlayerMessageTypes::class.java).values
        assertEquals(edge.size, edge.toSet().size)
        assertTrue(edge.none { it in others })
    }

    // the services of the EEC that the AC requires it to handle (clause 8.14.3.12 of TS 23.558): EAS discovery, EAS dynamic information and ACR;
    // the requested ACR action of clause 8.14.3.10 is ACR detection or ACR initiation
    @Test
    fun case_81b5b6e028a0_theEecServicesAreThoseOfTheInformationFlows() {
        assertEquals(setOf("EAS_DISCOVERY", "EAS_DYNAMIC_INFORMATION", "ACR"), setOf(EecServices.EAS_DISCOVERY, EecServices.EAS_DYNAMIC_INFORMATION, EecServices.ACR))
        assertEquals(setOf("ACR_DETECTION", "ACR_INITIATION"), setOf(AcrActions.ACR_DETECTION, AcrActions.ACR_INITIATION))
    }

    // clause 8.14.3.20: the UE ID is an Edge UE ID or a CN assigned AF-specific UE ID
    @Test
    fun case_81b5b6e028a0_aUeIdIsAnEdgeUeIdOrAnAfSpecificUeId() {
        assertEquals(setOf("EDGE_UE_ID", "AF_SPECIFIC_UE_ID"), setOf(UeIdTypes.EDGE_UE_ID, UeIdTypes.AF_SPECIFIC_UE_ID))
    }

    // every information element of the information flows of clause 8.14.3 that the Media Session Handler handles has its own key
    @Test
    fun case_81b5b6e028a0_theKeysAreDistinct() {
        val keys = EdgeApplicationClientBundleKeys::class.java.declaredFields
            .filter { it.type == String::class.java && java.lang.reflect.Modifier.isStatic(it.modifiers) && it.name != "INSTANCE" }
            .map { it.get(null) as String }
        assertEquals(keys.size, keys.toSet().size)
        assertEquals("acProfile", EdgeApplicationClientBundleKeys.AC_PROFILE)
        assertEquals("securityCredentials", EdgeApplicationClientBundleKeys.SECURITY_CREDENTIALS)
        assertEquals("registrationId", EdgeApplicationClientBundleKeys.REGISTRATION_ID)
        assertEquals("subscriptionId", EdgeApplicationClientBundleKeys.SUBSCRIPTION_ID)
        assertEquals("cause", EdgeApplicationClientBundleKeys.CAUSE)
    }

    // table 8.14.3.15-1: the EEC services subscription update request has a preferred ECSP list, which the subscription request has in its AC profile
    @Test
    fun case_81b5b6e028a0_thePreferredEcspListOfASubscriptionUpdateHasItsOwnKey() {
        assertEquals("preferredEcspList", EdgeApplicationClientBundleKeys.PREFERRED_ECSP_LIST)
    }

    // table 8.14.3.12-1: an EEC services subscription that requires the EAS dynamic information service has a list of EAS dynamic information filters
    // (the filters of table 8.5.3.4-2), and table 8.14.3.14-1: a notification that relates to EAS dynamic information has its own list of EAS profiles
    @Test
    fun case_81b5b6e028a0_theEasDynamicInformationFiltersAndProfilesHaveTheirOwnKeys() {
        assertEquals("easDynamicInformationFilters", EdgeApplicationClientBundleKeys.EAS_DYNAMIC_INFORMATION_FILTERS)
        assertEquals("easDynamicInformationProfiles", EdgeApplicationClientBundleKeys.EAS_DYNAMIC_INFORMATION_PROFILES)
    }
}
