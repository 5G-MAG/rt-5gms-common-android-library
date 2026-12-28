package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.DeliveryNetworkPreferences
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerCapabilities
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerErrorReasons
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerMediaTypes
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerMessageTypes
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerNotificationEvents
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerStates
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerBundleKeys
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerEvents
import com.fivegmag.a5gmscommonlibrary.helpers.ServiceOperationPointModes
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerMessageTypes
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlingStates
import com.fivegmag.a5gmscommonlibrary.helpers.StatusInformation
import com.fivegmag.a5gmscommonlibrary.helpers.TransportProtocols
import com.fivegmag.a5gmscommonlibrary.helpers.UserAgentTokens
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionHandlerApiConstantsUnitTest {
    // Every message type is told apart by its number
    @Test
    fun messageTypesAreDistinct() {
        val numbers = SessionHandlerMessageTypes::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .map { it.getInt(null) }
        assertEquals(numbers.size, numbers.toSet().size)
    }

    // TS 26.510 V19.2.0 tables 11.2.3-1, 11.2.3-2 and 11.2.3-3: the names are those of the specification
    @Test
    fun namesAreThoseOfTheSpecification() {
        assertEquals("ACTIVE", SessionHandlingStates.ACTIVE)
        assertEquals("ERRORED", SessionHandlingStates.ERRORED)
        assertEquals("SESSION_HANDLING_ACTIVATED", SessionHandlerEvents.Notification.SESSION_HANDLING_ACTIVATED)
        assertEquals("SESSION_HANDLING_TERMINATED", SessionHandlerEvents.Notification.SESSION_HANDLING_TERMINATED)
        assertEquals("STREAMING_ACCESS_UPDATED", SessionHandlerEvents.Notification.STREAMING_ACCESS_UPDATED)
        assertEquals("ERROR_SESSION_HANDLING", SessionHandlerEvents.Error.ERROR_SESSION_HANDLING)
        assertEquals("CONSUMPTION_REPORTING_ACTIVATED", SessionHandlerEvents.ConsumptionReporting.CONSUMPTION_REPORTING_ACTIVATED)
        assertEquals("CONSUMPTION_REPORTING_STOPPED", SessionHandlerEvents.ConsumptionReporting.CONSUMPTION_REPORTING_STOPPED)
        assertEquals("NEW_CONSUMPTION_REPORT", SessionHandlerEvents.ConsumptionReporting.NEW_CONSUMPTION_REPORT)
        assertEquals("ERROR_CONSUMPTION_REPORTING", SessionHandlerEvents.Error.ERROR_CONSUMPTION_REPORTING)
        assertEquals("METRICS_REPORTING_ACTIVATED", SessionHandlerEvents.MetricsReporting.METRICS_REPORTING_ACTIVATED)
        assertEquals("METRICS_REPORTING_STOPPED", SessionHandlerEvents.MetricsReporting.METRICS_REPORTING_STOPPED)
        assertEquals("NEW_METRICS_REPORT", SessionHandlerEvents.MetricsReporting.NEW_METRICS_REPORT)
        assertEquals("ERROR_METRICS_REPORTING", SessionHandlerEvents.Error.ERROR_METRICS_REPORTING)
    }

    // TS 26.510 V19.2.0 table 11.2.3-2: the event of an update of the RTC Client configuration, with the key of its payload
    @Test
    fun case_14c318c476ac_theRtcClientConfigurationEventIsNamedAsTheTable() {
        assertEquals("RTC_CLIENT_CONFIGURATION_UPDATED", SessionHandlerEvents.Notification.RTC_CLIENT_CONFIGURATION_UPDATED)
        assertEquals("rtcClientConfiguration", SessionHandlerBundleKeys.RTC_CLIENT_CONFIGURATION)
    }

    // TS 26.510 V19.2.0 tables 11.3.2-2 and 11.3.2-3: the names of the Dynamic Policy events and error events
    @Test
    fun dynamicPolicyNamesAreThoseOfTheSpecification() {
        assertEquals("POLICY_ACTIVATED", SessionHandlerEvents.DynamicPolicy.POLICY_ACTIVATED)
        assertEquals("POLICY_DEACTIVATED", SessionHandlerEvents.DynamicPolicy.POLICY_DEACTIVATED)
        assertEquals("BACKGROUND_DATA_TRANSFER_OPPORTUNITY", SessionHandlerEvents.DynamicPolicy.BACKGROUND_DATA_TRANSFER_OPPORTUNITY)
        assertEquals("L4S_ENABLED", SessionHandlerEvents.DynamicPolicy.L4S_ENABLED)
        assertEquals("QOS_MONITORING_ENABLED", SessionHandlerEvents.DynamicPolicy.QOS_MONITORING_ENABLED)
        assertEquals("QOS_MONITORING_RESULTS", SessionHandlerEvents.DynamicPolicy.QOS_MONITORING_RESULTS)
        assertEquals("ERROR_INVALID_SERVICE_OPERATION_POINT", SessionHandlerEvents.Error.ERROR_INVALID_SERVICE_OPERATION_POINT)
        assertEquals("ERROR_UNAUTHORISED", SessionHandlerEvents.Error.ERROR_UNAUTHORISED)
        assertEquals("ERROR_BACKGROUND_DATA_TRANSFER", SessionHandlerEvents.Error.ERROR_BACKGROUND_DATA_TRANSFER)
    }

    // Tables 11.4.2-2 and 11.4.2-3
    @Test
    fun networkAssistanceNamesAreThoseOfTheSpecification() {
        assertEquals("BIT_RATE_RECOMMENDATION", SessionHandlerEvents.NetworkAssistance.BIT_RATE_RECOMMENDATION)
        assertEquals("ERROR_BIT_RATE_RECOMMENDATION", SessionHandlerEvents.Error.ERROR_BIT_RATE_RECOMMENDATION)
        assertEquals("ERROR_DELIVERY_BOOST", SessionHandlerEvents.Error.ERROR_DELIVERY_BOOST)
    }

    // Every method of clauses 11.3.1 and 11.4.1 has a message and a reply
    @Test
    fun everyMethodHasAMessageAndAReply() {
        val names = SessionHandlerMessageTypes::class.java.declaredFields.filter { it.type == Int::class.javaPrimitiveType }.map { it.name }.toSet()
        for (method in listOf("GET_BDT_INFO", "ACTIVATE_POLICY", "DEACTIVATE_POLICY", "GET_DYNAMIC_POLICY_STATUS",
            "REQUEST_BIT_RATE_RECOMMENDATION", "REQUEST_DELIVERY_BOOST", "GET_SERVICE_OPERATION_POINTS")) {
            assertEquals("$method", true, names.contains(method))
            assertEquals("${method}_REPLY", true, names.contains(method + "_REPLY"))
        }
    }

    @Test
    fun targetBitRateKeysAreDistinctFromTheReturnedOnes() {
        assertEquals("targetDownlinkBitRate", SessionHandlerBundleKeys.TARGET_DOWNLINK_BIT_RATE)
        assertEquals("targetUplinkBitRate", SessionHandlerBundleKeys.TARGET_UPLINK_BIT_RATE)
        assertEquals(false, SessionHandlerBundleKeys.TARGET_DOWNLINK_BIT_RATE == SessionHandlerBundleKeys.RECOMMENDED_DOWNLINK_BIT_RATE)
    }

    // TS 26.512 V19.3.0 clauses 6.2.3.2.2 and 6.2.3.2.3: the product token names the Handler and carries the version of the specification
    @Test
    fun userAgentTokensCarryTheReleaseOfTheSpecification() {
        assertEquals("5GMSMediaSessionHandler/19.3.0", UserAgentTokens.FIVE_G_MS_MEDIA_SESSION_HANDLER)
        assertEquals("5GMSMediaStreamHandler/19.3.0", UserAgentTokens.FIVE_G_MS_MEDIA_STREAM_HANDLER)
    }

    // TS 26.510 V19.2.0 clause 5.3.5.1: a changed client metrics reporting configuration reaches the Media Stream Handler by its own message
    @Test
    fun aCmcdConfigurationUpdateHasItsOwnMessageAndKey() {
        assertEquals(44, SessionHandlerMessageTypes.CMCD_CONFIGURATION_UPDATE)
        assertEquals(false, SessionHandlerMessageTypes.CMCD_CONFIGURATION_UPDATE == SessionHandlerMessageTypes.CMCD_LOCATION_UPDATE)
        assertEquals("cmcdConfigurations", SessionHandlerBundleKeys.CMCD_CONFIGURATIONS)
    }

    // TS 26.510 V19.2.0 clause 5.6.3 and TS 26.512 V19.3.0 clause 4.9.2: the Media Session Handler deletes the metrics collection job when the
    // media delivery session is finished; the job is named by the metrics reporting configuration identifier that the Media Session Handler gave
    // (cases d58859a2de07 and 707d52791c38)
    @Test
    fun case_d58859a2de07_707d52791c38_theDestroyOfAMetricsCollectionJobHasItsOwnMessage() {
        assertEquals(50, SessionHandlerMessageTypes.DESTROY_METRICS_COLLECTION_JOB)
        assertEquals("metricsReportingConfigurationId", SessionHandlerBundleKeys.METRICS_REPORTING_CONFIGURATION_ID)
    }

    // TS 26.512 V19.3.0 clause 4.14: whether the manifest request goes to the Media Server in the MBSTF Client or to the 5GMSd AS depends on whether the
    // service is currently available as an MBS User Service, so the Media Session Handler tells the Media Stream Handler where the manifest is now
    // (cases df4767aa0e95 and ec02de0295f3)
    @Test
    fun case_df4767aa0e95_ec02de0295f3_theLocationOfTheManifestHasItsOwnMessageAndKeys() {
        assertEquals(52, SessionHandlerMessageTypes.UPDATE_MANIFEST_LOCATION)
        assertEquals("manifestUrl", SessionHandlerBundleKeys.MANIFEST_URL)
        assertEquals("hostedManifestUrl", SessionHandlerBundleKeys.HOSTED_MANIFEST_URL)
        assertEquals(false, SessionHandlerMessageTypes.UPDATE_MANIFEST_LOCATION == SessionHandlerMessageTypes.TRIGGER_STREAMING)
    }

    // TS 26.512 V19.3.0 table 13.2.4-2: the names of the capabilities are those of the specification; the interrogation has a message and a reply
    @Test
    fun theCapabilitiesAreNamedAsInTable13_2_4_2() {
        assertEquals("CAPABILITY_L4S", MediaPlayerCapabilities.CAPABILITY_L4S)
        assertEquals("CAPABILITY_QOS", MediaPlayerCapabilities.CAPABILITY_QOS)
        assertEquals("capabilities", SessionHandlerBundleKeys.CAPABILITIES)
        assertEquals(45, SessionHandlerMessageTypes.GET_PLAYER_CAPABILITIES)
        assertEquals(46, SessionHandlerMessageTypes.GET_PLAYER_CAPABILITIES_REPLY)
    }

    // TS 26.512 V19.3.0 table 13.2.6-1: the status information is named averageThroughput, bufferLength and liveLatency
    @Test
    fun theStatusInformationIsNamedAsInTable13_2_6_1() {
        assertEquals("averageThroughput", StatusInformation.AVERAGE_THROUGHPUT)
        assertEquals("bufferLength", StatusInformation.BUFFER_LENGTH)
        assertEquals("liveLatency", StatusInformation.LIVE_LATENCY)
        assertEquals("state", StatusInformation.STATE)
        assertEquals("mediaTime", StatusInformation.MEDIA_TIME)
        assertEquals("playbackRate", StatusInformation.PLAYBACK_RATE)
    }

    // TS 26.512 V19.3.0 table 13.2.2-1: the states of the Media Player
    @Test
    fun case_51caa4b89a83_theMediaPlayerStatesAreThoseOfTable13_2_2_1() {
        val states = MediaPlayerStates::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(setOf("IDLE", "INITIALIZED", "READY", "PRELOADED", "PLAYING", "DOWNLOADING", "PAUSED"), states.toSet())
    }

    // Tables 13.2.5-1 and 13.2.5-2: the names of the notification events and of the error reasons
    @Test
    fun case_4cab501c778e_eea760fc1335_fbf33b7a4eb4_theMediaPlayerNotificationsAndErrorReasonsAreNamedAsInTable13_2_5() {
        val events = MediaPlayerNotificationEvents::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(
            setOf(
                "AST_IN_FUTURE", "AVAILABLE_MEDIA_CHANGED", "BUFFER_EMPTY", "BUFFER_LOADED", "CAN_PLAY", "CMCD_DATA_GENERATED", "MANIFEST_LOADED",
                "METRIC_ADDED", "METRIC_CHANGED", "METRIC_UPDATED", "METRICS_CHANGED", "OPERATION_POINT_CHANGED", "PLAYBACK_ENDED", "PLAYBACK_ERROR",
                "PLAYBACK_PAUSED", "PLAYBACK_PLAYING", "PLAYBACK_SEEKED", "PLAYBACK_SEEKING", "PLAYBACK_STALLED", "PLAYBACK_STARTED", "PLAYBACK_WAITING",
                "SERVICE_DESCRIPTION_SELECTED", "SERVICE_DESCRIPTION_CHANGED", "SERVICE_DESCRIPTION_VIOLATED", "SOURCE_INITIALIZED",
                "DOWNLOAD_STARTED", "DOWNLOAD_COMPLETED", "DOWNLOAD_ERROR", "TRANSPORT_CONNECTION_STATUS_CHANGED"
            ),
            events.toSet()
        )
        val reasons = MediaPlayerErrorReasons::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(
            setOf(
                "ERROR_MEDIA_ENTRY_NOT_FOUND", "ERROR_CONTENT_NOT_FOUND", "ERROR_MEDIA_PLAYBACK", "ERROR_INVALID_MEDIA_ENTRY", "ERROR_INACCESSIBLE_MEDIA_TIME",
                "ERROR_UNSUPPORTED_PROFILE", "ERROR_DOWNLOAD_DEADLINE_MISSED", "ERROR_UNSUPPORTED_METRICS_SCHEME"
            ),
            reasons.toSet()
        )
    }

    // TS 26.512 V19.3.0 table 13.2.5-1: the notification of a change of the Service Operation Point has a message of its own
    @Test
    fun aChangeOfTheServiceOperationPointHasAMessage() {
        assertEquals(47, SessionHandlerMessageTypes.OPERATION_POINT_CHANGED)
    }

    // TS 26.512 V19.3.0 table 13.2.6-1: all thirteen parameters of the dynamic status information are named
    @Test
    fun case_9188a682b348_allTheStatusInformationOfTable13_2_6_1IsNamed() {
        val names = StatusInformation::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(
            setOf(
                "state", "averageThroughput", "bufferLength", "liveLatency", "mediaSetting", "mediaTime", "playbackRate", "availableServiceDescriptions",
                "availableMediaOptions", "serviceOperationPoints", "operativeServiceOperationPoint", "pathmetrics", "transportConnectionStatuses"
            ),
            names.toSet()
        )
    }

    // TS 26.512 V19.3.0 table 13.2.6-4: the transport protocols of a transport connection, and the media types of tables 13.2.5-1 and 13.2.6-1
    @Test
    fun case_4cab501c778e_90dd7e47ac56_theTransportProtocolsAndTheMediaTypesAreNamedAsInTheSpecification() {
        val protocols = TransportProtocols::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(setOf("TRANSPORT_PROTOCOL_TCP", "TRANSPORT_PROTOCOL_QUIC", "TRANSPORT_PROTOCOL_MPTCP", "TRANSPORT_PROTOCOL_MPQUIC"), protocols.toSet())
        val mediaTypes = MediaPlayerMediaTypes::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(setOf("video", "audio", "subtitle", "all"), mediaTypes.toSet())
        val modes = ServiceOperationPointModes::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(setOf("live", "vod"), modes.toSet())
    }

    // The payload of the notification message is named as the specification names it: table 13.2.6-3 for the transport connection status, table
    // 13.2.5-1 for the rest
    @Test
    fun case_4cab501c778e_90dd7e47ac56_fbf33b7a4eb4_thePayloadOfTheMediaPlayerNotificationIsNamedAsInTheSpecification() {
        assertEquals("componentIds", SessionHandlerBundleKeys.COMPONENT_IDS)
        assertEquals("transportProtocol", SessionHandlerBundleKeys.TRANSPORT_PROTOCOL)
        assertEquals("numberOfActivePaths", SessionHandlerBundleKeys.NUMBER_OF_ACTIVE_PATHS)
        assertEquals("mediaType", SessionHandlerBundleKeys.MEDIA_TYPE)
        assertEquals("timeBeforePlaybackMs", SessionHandlerBundleKeys.TIME_BEFORE_PLAYBACK_MS)
        assertEquals("metricIdentifier", SessionHandlerBundleKeys.METRIC_IDENTIFIER)
        assertEquals("unmetParameters", SessionHandlerBundleKeys.UNMET_PARAMETERS)
        val keys = SessionHandlerBundleKeys::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(keys.size, keys.toSet().size)
    }

    // The notifications of the Media Player reach the Media Session Handler at M11d as one message (TS 26.512 V19.3.0 clause 13.2.5); its number is
    // not one of the session handler messages
    @Test
    fun case_4cab501c778e_eea760fc1335_theMediaPlayerNotificationMessageHasANumberOfItsOwn() {
        assertEquals(60, MediaPlayerMessageTypes.MEDIA_PLAYER_NOTIFICATION)
        val sessionHandlerNumbers = SessionHandlerMessageTypes::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }.map { it.getInt(null) }
        assertEquals(false, sessionHandlerNumbers.contains(MediaPlayerMessageTypes.MEDIA_PLAYER_NOTIFICATION))
    }

    // Clause 5.12.4.1 of TS 26.501 V19.4.0 has the delivery network chosen "according to reception conditions, user preferences or other policies", and clause 4.14 of
    // TS 26.512 V19.3.0 leaves the execution to the implementation: implementation choice (the specification is silent), the user preference reaches the Media
    // Session Handler with a message of its own, SET_DELIVERY_NETWORK_PREFERENCE, with the value in DELIVERY_NETWORK_PREFERENCE
    @Test
    fun case_a4ea9cd507fb_theDeliveryNetworkPreferenceHasAMessageOfItsOwn() {
        assertEquals(53, SessionHandlerMessageTypes.SET_DELIVERY_NETWORK_PREFERENCE)
        assertEquals("deliveryNetworkPreference", SessionHandlerBundleKeys.DELIVERY_NETWORK_PREFERENCE)
        assertEquals("AUTOMATIC", DeliveryNetworkPreferences.AUTOMATIC)
        assertEquals("UNICAST", DeliveryNetworkPreferences.UNICAST)
        assertEquals(setOf("AUTOMATIC", "UNICAST"), DeliveryNetworkPreferences.ALL)
    }

    // Clause 5.12.3 of TS 26.501 V19.4.0, step 2: "The Media Player transmits consumption reporting user preferences to the Media Session Handler." No
    // clause defines the preferences: implementation choice (the specification is silent), the user preference is whether consumption reports may be
    // sent, in the message SET_CONSUMPTION_REPORTING_PREFERENCES with the boolean CONSUMPTION_REPORTING_ENABLED
    @Test
    fun case_86f3a98240fb_theConsumptionReportingPreferencesHaveAMessageOfTheirOwn() {
        assertEquals(54, SessionHandlerMessageTypes.SET_CONSUMPTION_REPORTING_PREFERENCES)
        assertEquals("consumptionReportingEnabled", SessionHandlerBundleKeys.CONSUMPTION_REPORTING_ENABLED)
    }

    // Clause 5.1 of TS 26.512 V19.3.0: "if the 5GMSu-Aware Application has already acquired all necessary Service Access Information via private means at
    // reference point M8, this may be supplied directly to the Media Session Handler at reference point M6u as additional parameters". No clause names the
    // parameter: implementation choice (the specification is silent), the key SERVICE_ACCESS_INFORMATION of the message CREATE_MEDIA_DELIVERY_SESSION
    @Test
    fun case_e8c4e2ff9a2a_theServiceAccessInformationThatTheApplicationSuppliesHasAKey() {
        assertEquals("serviceAccessInformation", SessionHandlerBundleKeys.SERVICE_ACCESS_INFORMATION)
    }

    // Clause 5.3.3.2 of TS 26.510 V19.2.0: "the Dynamic Policy invoker shall also populate the mediaTransportParameters property with the media transport
    // protocol parameters": the invoker of activatePolicy() is the application, which hands the parameters over in this key (implementation choice, the
    // specification is silent about the name and the type of the additional parameter of table 11.3.1.2-1)
    @Test
    fun case_c275ce8dcf46_theMediaTransportParametersOfActivatePolicyHaveAKey() {
        assertEquals("mediaTransportParameters", SessionHandlerBundleKeys.MEDIA_TRANSPORT_PARAMETERS)
    }

    // Clause 6.3.3.3 of TS 26.501 V19.4.0 (step 3 of the authorisation flow): "The 5GMSu AF sends a redirect to the Media Session Handler, which is forwarded to the
    // 5GMSu-Aware Application." No clause names the event or the payload: implementation choice (the specification is silent), ERROR_SESSION_HANDLING
    // (table 11.2.3-3 of TS 26.510) with the additional payload AUTHORISATION_REDIRECT_URL
    @Test
    fun case_6528f37e0c1e_theRedirectOfTheAuthorisationHasAKey() {
        assertEquals("authorisationRedirectUrl", SessionHandlerBundleKeys.AUTHORISATION_REDIRECT_URL)
    }
}
