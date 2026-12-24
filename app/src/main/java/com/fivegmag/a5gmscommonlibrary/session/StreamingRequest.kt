package com.fivegmag.a5gmscommonlibrary.session

import android.os.Parcelable
import com.fivegmag.a5gmscommonlibrary.models.DynamicPolicyInvocationConfiguration
import com.fivegmag.a5gmscommonlibrary.models.EntryPoint
import com.fivegmag.a5gmscommonlibrary.models.NetworkAssistanceConfiguration
import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.QoeMetricsRequest
import kotlinx.parcelize.Parcelize

/**
 * What the Media Session Handler hands to the Media Streamer when it triggers uplink media streaming (TS 26.512 V19.3.0 clause 5.1: "Upon
 * successful session establishment, the Media Session Handler triggers the Media Streamer to begin uplink media streaming"): the counterpart of
 * [PlaybackRequest] for a Provisioning Session of type MS_UPLINK.
 */
@Parcelize
data class StreamingRequest(
    /** The Media Streamer Entries of the Service Access Information (streamingAccess.entryPoints) that the Media Session Handler leaves the Media Streamer to choose from, in its order of preference */
    val entryPoints: ArrayList<EntryPoint>,
    /** The media delivery session identifier (TS 26.501 V19.4.0 clause 4.1.3: assigned by the Media Session Handler and included when initialising the Media Stream Handler) */
    val mediaDeliverySessionIdentifier: String,
    /** The content identifier of the media being contributed, if the application gave one */
    val contentIdentifier: String? = null,
    /** The client metrics reporting configurations of the Service Access Information: "uplink metrics reporting" is passed on to the Media Streamer (clause 5.1) */
    val qoeMetricsRequests: ArrayList<QoeMetricsRequest> = ArrayList(),
    /** The content delivery protocols (DeliveryProtocols), most preferred first, and the multipath preference (MultipathModes) of the 3GPP Service URL; null if it gave none */
    val deliveryProtocols: ArrayList<String>? = null,
    val multipathMode: String? = null,
    /** The dynamic policy invocation configuration of the Service Access Information: the "QoS policy" that is passed on to the Media Streamer (clause 5.1); null if the Provisioning Session has none */
    val dynamicPolicyInvocationConfiguration: DynamicPolicyInvocationConfiguration? = null,
    /** The network assistance configuration of the Service Access Information: the "support for AF-based network assistance" that is passed on to the Media Streamer (clause 5.1); null if the Provisioning Session has none */
    val networkAssistanceConfiguration: NetworkAssistanceConfiguration? = null
) : Parcelable
