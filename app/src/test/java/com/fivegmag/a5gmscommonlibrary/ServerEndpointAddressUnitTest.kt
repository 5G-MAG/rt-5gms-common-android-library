package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.Utils
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The serverEndpointAddress of a consumption reporting unit (table 9.6.3.2-1 of TS 26.510) names the host of the request URL at M4d, as the
 * Media Stream Handler takes it from the URL of the request of the player
 */
class ServerEndpointAddressUnitTest {
    @Test
    fun theHostNameKeepsALeadingWww() {
        val address = Utils().getEndpointAddressByRequestUrl("https://www.5gms.example/live/manifest.mpd")
        assertEquals("www.5gms.example", address?.domainName)
        assertEquals(listOf(443), address?.portNumbers)
    }

    @Test
    fun theHostNameKeepsALeadingWwwWhateverTheOtherPartsOfTheUrl() {
        val address = Utils().getEndpointAddressByRequestUrl("http://user@www.5gms.example:8080/a.mpd?x=1")
        assertEquals("www.5gms.example", address?.domainName)
        assertEquals(listOf(8080), address?.portNumbers)
    }

    @Test
    fun aHostNameWithoutWwwIsUnchanged() {
        val address = Utils().getEndpointAddressByRequestUrl("https://as.5gms.example/a.mpd")
        assertEquals("as.5gms.example", address?.domainName)
    }
}
