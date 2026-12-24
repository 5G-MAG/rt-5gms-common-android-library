/*
License: 5G-MAG Public License (v1.0)
Copyright: (C) 2026 5G-MAG
For full license terms please see the LICENSE file distributed with this
program. If this file is missing then the license can be retrieved from
https://drive.google.com/file/d/1cinCiA778IErENZ3JN52VFW-1ffHpx7Z/view
*/

package com.fivegmag.a5gmscommonlibrary.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * The clientEdgeResourcesConfiguration of the Service Access Information (table 9.2.3.1-1 of TS 26.510 V19.2.0): present only for a
 * Provisioning Session with client-driven edge computing management. The eligibility criteria tell when edge resources are requested, the
 * template is what the EEC discovers a Media EAS with, the relocation requirements are what the Media EAS tolerates.
 */
@Parcelize
data class ClientEdgeResourcesConfiguration(
    val eligibilityCriteria: EdgeProcessingEligibilityCriteria? = null,
    val easDiscoveryTemplate: EasDiscoveryTemplate,
    val easRelocationRequirements: ClientEasRelocationRequirements? = null
) : Parcelable

/**
 * EdgeProcessingEligibilityCriteria (table 7.3.3.10-1 of TS 26.510 V19.2.0): all four properties are 1..1 and the sets may be empty (an empty set
 * is any flow, any location, any time). The types ApplicationFlowDescription, LocationArea5G and TimeWindow are those of the other models.
 */
@Parcelize
data class EdgeProcessingEligibilityCriteria(
    val applicationFlowDescriptions: ArrayList<ApplicationFlowDescription> = ArrayList(),
    val ueLocations: ArrayList<LocationArea5G> = ArrayList(),
    val timeWindows: ArrayList<TimeWindow> = ArrayList(),
    val appRequest: Boolean = false
) : Parcelable

/**
 * EASDiscoveryTemplate (table 9.2.3.3-1 of TS 26.510 V19.2.0): easId, easType, easProviderIds and easFeatures correspond to easId, easType,
 * easProvId and svcFeats of EasCharacteristics (clause 6.3.5.2.7 of TS 24.558). At least one of the properties is populated.
 */
@Parcelize
data class EasDiscoveryTemplate(
    val easId: String? = null,
    val easType: String? = null,
    val easProviderIds: ArrayList<String>? = null,
    val easFeatures: ArrayList<String>? = null
) : Parcelable

/** ClientEASRelocationRequirements (table 9.2.3.4-1 of TS 26.510 V19.2.0); tolerance is an EASRelocationTolerance value, the duration is in milliseconds */
@Parcelize
data class ClientEasRelocationRequirements(
    val tolerance: String,
    val maxInterruptionDuration: Long? = null
) : Parcelable
