package com.fivegmag.a5gmscommonlibrary.session

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * A record that resolves a host name to the IP addresses of the "5GMS AS" EAS instance that the Media Session Handler selected (clause 8.1 of TS 26.501,
 * steps 23 and 24): the Media Stream Handler resolves the host name of the Media Entry Point to these addresses, in this order, instead of asking the system.
 */
@Parcelize
data class HostRecord(
    val hostName: String,
    val addresses: ArrayList<String>
) : Parcelable
