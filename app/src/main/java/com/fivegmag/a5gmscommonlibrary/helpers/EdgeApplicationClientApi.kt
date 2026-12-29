/*
License: 5G-MAG Public License (v1.0)
Copyright: (C) 2026 5G-MAG
For full license terms please see the LICENSE file distributed with this
program. If this file is missing then the license can be retrieved from
https://drive.google.com/file/d/1cinCiA778IErENZ3JN52VFW-1ffHpx7Z/view
*/

package com.fivegmag.a5gmscommonlibrary.helpers

/**
 * The EDGE-5 API that the Edge Enabler Client (EEC) of an edge-enabled Media Session Handler exposes to the Application Client (clause 4.5.2 of
 * TS 26.501, clause 8.14 of TS 23.558). The operations, their inputs and their outputs are those of clause 8.14.4 of TS 23.558 with the
 * information flows of clause 8.14.3. What that clause does not give is the binding to the platform, which is this one (an implementation choice,
 * the specification is silent):
 * - the Application Client is the 5GMS-Aware Application that registered with the Messenger of the Media Session Handler (REGISTER_CLIENT);
 * - an operation is a message of that Messenger, and the output of the operation is the message of the same name with _REPLY, sent to the
 *   Messenger that the message names in replyTo; the Media Session Handler sends the notification of Eeec_Services_Notify to the same place;
 * - an information element of an information flow is an entry of the bundle, under the key of [EdgeApplicationClientBundleKeys];
 * - a structured information element that other specifications define as a data type (the AC profile, the EAS characteristics, the EAS profile) is
 *   the JSON of that data type of TS 24.558, as a string; the ECS configuration information and the UE IDs are the models of this library;
 * - a reply has SessionHandlerBundleKeys.SUCCEEDED; the failure response has CAUSE, a text, because the clause gives no values for the cause.
 * The numbers are in a range of their own, because the numbers below 100 are those of the other APIs of the Media Session Handler.
 */
object EdgeApplicationClientMessageTypes {
    // Eeec_ACRegistration (clauses 8.14.4.2.1 to 8.14.4.2.3)
    const val AC_REGISTRATION_REQUEST = 100
    const val AC_REGISTRATION_REQUEST_REPLY = 101
    const val AC_REGISTRATION_UPDATE = 102
    const val AC_REGISTRATION_UPDATE_REPLY = 103
    const val AC_REGISTRATION_DEREGISTER = 104
    const val AC_REGISTRATION_DEREGISTER_REPLY = 105

    // Eeec_EASDiscovery_Request (clause 8.14.4.3.1)
    const val EAS_DISCOVERY_REQUEST = 106
    const val EAS_DISCOVERY_REQUEST_REPLY = 107

    // Eeec_ACRTrigger_Request (clause 8.14.4.4.1)
    const val ACR_TRIGGER_REQUEST = 108
    const val ACR_TRIGGER_REQUEST_REPLY = 109

    // Eeec_Services (clauses 8.14.4.5.1 to 8.14.4.5.4); the notification has no output, so no reply
    const val SERVICES_SUBSCRIBE = 110
    const val SERVICES_SUBSCRIBE_REPLY = 111
    const val SERVICES_NOTIFY = 112
    const val SERVICES_UPDATE_SUBSCRIPTION = 113
    const val SERVICES_UPDATE_SUBSCRIPTION_REPLY = 114
    const val SERVICES_UNSUBSCRIBE = 115
    const val SERVICES_UNSUBSCRIBE_REPLY = 116

    // Eeec_UEId_Request (clause 8.14.4.6.1)
    const val UE_ID_REQUEST = 117
    const val UE_ID_REQUEST_REPLY = 118
}

/** The keys of the bundles of the EDGE-5 API: one per information element of the information flows of clause 8.14.3 of TS 23.558 */
object EdgeApplicationClientBundleKeys {
    // the AC profile (table 8.2.2-1): the JSON of ACProfile of TS 24.558, a string
    const val AC_PROFILE = "acProfile"

    // the security credentials of the AC, a string
    const val SECURITY_CREDENTIALS = "securityCredentials"

    // the list of EAS characteristics (table 8.5.3.2-2): the JSON array of EasCharacteristics of TS 24.558, a string
    const val EAS_CHARACTERISTICS = "easCharacteristics"

    // the list of EEC services that the AC requires the EEC to handle: strings of EecServices
    const val REQUESTED_EEC_SERVICES = "requestedEecServices"

    // the list of ECS information (table 8.3.2.1-1): a list of EcsConfigurationInformation
    const val ECS_INFORMATION = "ecsInformation"

    // the identifier of the AC registration, in the response and in the update and deregistration requests
    const val REGISTRATION_ID = "registrationId"

    // the list of EEC services that the AC is authorized for: strings of EecServices
    const val ALLOWED_EEC_SERVICES = "allowedEecServices"

    // the expiration time of a registration or subscription: a date and time as TS 29.122 writes DateTime, a string
    const val EXPIRATION_TIME = "expirationTime"

    // the cause of a failure response, a text
    const val CAUSE = "cause"

    // the discovered EAS list (table 8.14.3.9-1): the JSON array of DiscoveredEas of TS 24.558, each with its eas (the EAS profile) and its lifeTime, a string
    const val DISCOVERED_EAS = "discoveredEas"

    // the identifier of an EEC services subscription, in the response, in the notification and in the update and unsubscribe requests
    const val SUBSCRIPTION_ID = "subscriptionId"

    // the list of EEC services that the EEC confirms to handle: strings of EecServices
    const val CONFIRMED_EEC_SERVICES = "confirmedEecServices"

    // the list of EAS profiles of a notification (table 8.14.3.14-1): the JSON array of DiscoveredEas of TS 24.558 (eas and lifeTime), a string;
    // a notification that has it relates to EAS discovery
    const val EAS_PROFILES = "easProfiles"

    // the list of EAS dynamic information filters of the EAS dynamic information service, in the EEC services subscription request (table 8.14.3.12-1)
    // and in the update request (table 8.14.3.15-1): the JSON array of EasDynamicInfoFilterData of TS 24.558, one per EAS (its identifier is the one
    // required attribute, which the OpenAPI file names eecId), a string
    const val EAS_DYNAMIC_INFORMATION_FILTERS = "easDynamicInformationFilters"

    // the list of EAS profiles of a notification that relates to EAS dynamic information (table 8.14.3.14-1): the JSON array of DiscoveredEas of
    // TS 24.558 (eas and lifeTime), a string; the notification of EAS discovery has its list under EAS_PROFILES
    const val EAS_DYNAMIC_INFORMATION_PROFILES = "easDynamicInformationProfiles"

    // the preferred ECSP list of an EEC services subscription update request (table 8.14.3.15-1): the identifiers of the ECSPs, strings; the
    // subscription request has it in its AC profile (prefEcsps)
    const val PREFERRED_ECSP_LIST = "preferredEcspList"

    // the requested ACR action and the S-EAS information of an ACR trigger request (table 8.14.3.10-1): the action is a string of AcrActions,
    // the S-EAS information is the identifier of the EAS
    const val REQUESTED_ACR_ACTION = "requestedAcrAction"
    const val S_EAS_INFORMATION = "sEasInformation"

    // the EAS ID list of a UE ID request (table 8.14.3.19-1): strings; the UE ID list of the response (table 8.14.3.20-1): a list of UeIdEntry
    const val EAS_IDS = "easIds"
    const val UE_IDS = "ueIds"
}

/** The EEC services of the information flows (clauses 8.14.3.2, 8.14.3.12 and 8.14.3.13 of TS 23.558) as the strings of the bundle */
object EecServices {
    const val EAS_DISCOVERY = "EAS_DISCOVERY"
    const val EAS_DYNAMIC_INFORMATION = "EAS_DYNAMIC_INFORMATION"
    const val ACR = "ACR"
}

/** The requested ACR action of table 8.14.3.10-1: ACR detection or ACR initiation */
object AcrActions {
    const val ACR_DETECTION = "ACR_DETECTION"
    const val ACR_INITIATION = "ACR_INITIATION"
}

/** The UE ID type of table 8.14.3.20-1: a CN assigned AF-specific UE ID or an Edge UE ID */
object UeIdTypes {
    const val AF_SPECIFIC_UE_ID = "AF_SPECIFIC_UE_ID"
    const val EDGE_UE_ID = "EDGE_UE_ID"
}
