package com.fivegmag.a5gmscommonlibrary.session

import android.os.Parcelable
import com.fivegmag.a5gmscommonlibrary.consumptionReporting.ConsumptionRequest
import com.fivegmag.a5gmscommonlibrary.models.EntryPoint
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.QoeMetricsRequest
import kotlinx.parcelize.Parcelize

@Parcelize
data class PlaybackRequest(
    val entryPoints: ArrayList<EntryPoint>,
    val consumptionRequest: ConsumptionRequest,
    val qoeMetricsRequests: ArrayList<QoeMetricsRequest>,
    val mediaStreamingSessionIdentifier: String,
    /** The media delivery session identifier (TS 26.510 V19.2.0 clause 7.3.2): the CMCD sid key (TS 26.512 V19.3.0 clause 10.5.1) */
    val mediaDeliverySessionIdentifier: String? = null,
    /** The content identifier of the media being consumed, if the application gave one: the CMCD cid key */
    val contentIdentifier: String? = null,
    /** The content delivery protocols (DeliveryProtocols), most preferred first, and the multipath preference (MultipathModes) that the 3GPP Service URL
     *  of an implicit launch gave: desiredContentDeliveryConfiguration of the Media Player (TS 26.512 V19.3.0 clause 4.9.1A); null if it gave none */
    val deliveryProtocols: ArrayList<String>? = null,
    val multipathMode: String? = null,
    /** The mode of in-band client data reporting that the 3GPP Service URL gave (ClientDataReportingModes, TS 26.512 V19.3.0 table 12.4-1); null if it gave none */
    val clientDataReportingMode: String? = null,
    /** The client data reporting for CMCD that the Media Player Entry (the manifest) declares; null if it declares none */
    val clientDataReporting: ArrayList<ClientDataReportingEntry>? = null,
    /** What the player needs of the Media Player Entry (the manifest) to apply the service description settings of the application; null if it is not a DASH manifest */
    val mediaPlayerEntryContext: MediaPlayerEntryContext? = null,
    /** The records that resolve the host name of the Media Entry Point to the address of the "5GMS AS" EAS instance that the Media Session Handler selected
     *  (TS 26.501 V19.4.0 clause 8.1, steps 23 and 24); null if no EAS instance was selected or the Media Entry Point has no host name */
    val hostRecords: ArrayList<HostRecord>? = null
) : Parcelable
