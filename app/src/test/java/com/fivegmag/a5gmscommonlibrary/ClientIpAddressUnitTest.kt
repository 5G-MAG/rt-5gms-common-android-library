package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.Utils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.net.InetAddress

/**
 * The clientEndpointAddress of a consumption reporting unit (table 9.6.3.2-1 of TS 26.510) has the IP address of the endpoint of the device that
 * accessed the media. A device in a 5G network has a global IPv6 address, or an IPv4 address that is public or in the shared address space of
 * carrier-grade NAT (100.64.0.0/10), and not necessarily a private one: such an address is chosen when no private address of the version exists.
 */
class ClientIpAddressUnitTest {
    private fun addresses(vararg literals: String) = literals.map { InetAddress.getByName(it) }

    @Test
    fun aGlobalIpv6AddressIsChosenWhenThereIsNoOtherOne() {
        assertEquals("2001:db8:1:2:0:0:0:7", Utils().pickIpAddress(6, addresses("fe80::1", "::1", "2001:db8:1:2::7")))
    }

    @Test
    fun aPublicIpv4AddressIsChosenWhenThereIsNoPrivateOne() {
        assertEquals("198.51.100.23", Utils().pickIpAddress(4, addresses("127.0.0.1", "198.51.100.23")))
    }

    @Test
    fun anAddressOfTheSharedAddressSpaceOfCarrierGradeNatIsChosenWhenThereIsNoPrivateOne() {
        assertEquals("100.72.5.9", Utils().pickIpAddress(4, addresses("127.0.0.1", "100.72.5.9")))
    }

    @Test
    fun aPrivateIpv4AddressIsPreferredToAGlobalOne() {
        assertEquals("192.168.1.20", Utils().pickIpAddress(4, addresses("198.51.100.23", "192.168.1.20")))
    }

    @Test
    fun theAddressIsOfTheVersionThatIsAsked() {
        val all = addresses("192.168.1.20", "2001:db8::5")
        assertEquals("192.168.1.20", Utils().pickIpAddress(4, all))
        assertEquals("2001:db8:0:0:0:0:0:5", Utils().pickIpAddress(6, all))
    }

    @Test
    fun theLoopbackTheLinkLocalAndTheMulticastAddressesAreNeverChosen() {
        val none = addresses("127.0.0.1", "169.254.7.7", "224.0.0.251", "0.0.0.0", "::1", "fe80::2", "ff02::1", "::")
        assertNull(Utils().pickIpAddress(4, none))
        assertNull(Utils().pickIpAddress(6, none))
    }

    @Test
    fun theScopeOfAnAddressIsNotPartOfIt() {
        // the platform lists an interface address with the name of its scope after a percent sign
        val scoped = InetAddress.getByName("2001:db8::9%1")
        assertEquals("2001:db8:0:0:0:0:0:9", Utils().pickIpAddress(6, listOf(scoped)))
    }
}
