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
 * The ECS configuration information that an edge-aware Application Client gives the EEC (table 8.3.2.1-1 of TS 23.558, carried by the list of ECS
 * information of the AC registration, clause 8.14.3.2). The ECS address is the endpoint information of the ECS: a URI, an FQDN or an IP address.
 * The other information elements of the table (the spatial validity conditions, the security parameters, the supported PLMNs) are not carried.
 */
@Parcelize
data class EcsConfigurationInformation(
    val ecsAddress: String,
    val ecspId: String? = null
) : Parcelable

/** An element of the UE ID list of the UE ID response (table 8.14.3.20-1 of TS 23.558): the UE ID, its type (UeIdTypes) and the EAS ID it belongs to */
@Parcelize
data class UeIdEntry(
    val ueId: String,
    val ueIdType: String,
    val easId: String
) : Parcelable
