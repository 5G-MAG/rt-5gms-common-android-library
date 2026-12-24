package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.models.ServiceAccessInformation
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The streaming access of the Service Access Information has the eMBMS Service Announcement Locator (table 9.2.3.1-1 of TS 26.510, 0..1): a
 * pointer to an eMBMS User Service Announcement document (cases 44b7f7e7d09f and 08f88f9ddb0d of ProjectTrackers issue 96).
 */
class StreamingAccessEmbmsUnitTest {
    private fun parse(streamingAccess: String) = Gson().fromJson(
        """{"provisioningSessionId":"ps1","provisioningSessionType":"MS_DOWNLINK","streamingAccess":$streamingAccess}""",
        ServiceAccessInformation::class.java
    )

    @Test
    fun theLocatorOfTheServiceAnnouncementIsRead() {
        val sai = parse("""{"entryPoints":[{"locator":"https://as.example/m.mpd","contentType":"application/dash+xml"}],"eMBMSServiceAnnouncementLocator":"https://bmsc.example/usd.xml"}""")
        assertEquals("https://bmsc.example/usd.xml", sai.streamingAccess!!.eMBMSServiceAnnouncementLocator)
        assertEquals(1, sai.streamingAccess!!.entryPoints!!.size)
    }

    @Test
    fun aStreamingAccessWithoutTheLocatorHasNone() {
        assertNull(parse("""{"entryPoints":[{"locator":"https://as.example/m.mpd","contentType":"application/dash+xml"}]}""").streamingAccess!!.eMBMSServiceAnnouncementLocator)
    }
}
