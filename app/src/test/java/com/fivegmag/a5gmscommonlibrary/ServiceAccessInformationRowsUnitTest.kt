package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.CmcdSchemes
import com.fivegmag.a5gmscommonlibrary.helpers.MetricReportingSchemes
import com.fivegmag.a5gmscommonlibrary.models.ServiceAccessInformation
import com.google.gson.Gson
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

/**
 * The Service Access Information of table 9.2.3.1-1 of TS 26.510 as the Media AF writes it (the bodies follow the OpenAPI of the
 * Maf_SessionHandling service) and as the Media Session Handler reads it with Gson: what each row of the audit asks of the data model.
 */
class ServiceAccessInformationRowsUnitTest {
    private val gson = Gson()
    private val head = """"provisioningSessionId":"ps1","provisioningSessionType":"MS_DOWNLINK","locationReporting":false"""

    private fun sai(json: String) = gson.fromJson(json, ServiceAccessInformation::class.java)

    private val twoEntryPoints = """{$head,"streamingAccess":{"entryPoints":[
        {"locator":"https://m4.example/a.mpd","contentType":"application/dash+xml","profiles":["urn:mpeg:dash:profile:isoff-live:2011","urn:mpeg:dash:profile:cmaf:2019"]},
        {"locator":"https://m4.example/b.mpd","contentType":"application/dash+xml"}]}}"""

    // Table 8.8.3.1-1 and table 9.2.3.1-1: profiles is 0..1; the Media Client selects among entry points with it
    @Test
    fun case_aa83401d7401_theProfilesOfAnEntryPointAreAnOptionalListOfUrisKeptInTheOrderGiven() {
        val entryPoints = sai(twoEntryPoints).streamingAccess!!.entryPoints!!
        assertEquals(listOf("urn:mpeg:dash:profile:isoff-live:2011", "urn:mpeg:dash:profile:cmaf:2019"), entryPoints[0].profiles)
        assertNull(entryPoints[1].profiles)
        // written back as the Media Client hands it on: present as an array of URIs when given, left out when absent
        val first = gson.toJsonTree(entryPoints[0]).asJsonObject
        assertEquals(2, first.getAsJsonArray("profiles").size())
        assertEquals("urn:mpeg:dash:profile:cmaf:2019", first.getAsJsonArray("profiles")[1].asString)
        assertFalse(gson.toJsonTree(entryPoints[1]).asJsonObject.has("profiles"))
    }

    // Table 8.8.3.1-1: the contentType is the MIME content type of the Media Entry Point; table 9.2.3.1-1 makes it exclusive with protocol
    @Test
    fun case_f3a6e3cb71de_theContentTypeOfAnEntryPointIsTheMimeTypeOfItsLocator() {
        val entryPoints = sai(
            """{$head,"streamingAccess":{"entryPoints":[
              {"locator":"https://m4.example/a.mpd","contentType":"application/dash+xml"},
              {"locator":"https://m4.example/b.m3u8","contentType":"application/vnd.apple.mpegurl"},
              {"locator":"https://m4.example/c","protocol":"urn:3gpp:5gms:content-protocol:http-pull"}]}}"""
        ).streamingAccess!!.entryPoints!!
        assertEquals("application/dash+xml", entryPoints[0].contentType)
        assertEquals("application/vnd.apple.mpegurl", entryPoints[1].contentType)
        assertNull(entryPoints[2].contentType)
        assertEquals("urn:3gpp:5gms:content-protocol:http-pull", entryPoints[2].protocol)
        assertEquals("application/dash+xml", gson.toJsonTree(entryPoints[0]).asJsonObject["contentType"].asString)
        assertFalse(gson.toJsonTree(entryPoints[2]).asJsonObject.has("contentType"))
    }

    // Table 4.2.3-1a of TS 26.501: each member of the set of Media Entry Points specifies the content type and the profile indicators that aid
    // selection by the 5GMS Client, and precedence. The data model has no property for precedence (implementation choice, the specification is
    // silent): the order of the list is kept as the Media AF wrote it, so that it expresses the precedence.
    @Test
    fun case_1c2181dec001_theEntryPointsKeepTheirOrderAndEachCarriesItsContentTypeAndProfiles() {
        val entryPoints = sai(
            """{$head,"streamingAccess":{"entryPoints":[
              {"locator":"https://m4.example/hd.mpd","contentType":"application/dash+xml","profiles":["urn:mpeg:dash:profile:cmaf:2019"]},
              {"locator":"https://m4.example/sd.mpd","contentType":"application/dash+xml","profiles":["urn:mpeg:dash:profile:isoff-live:2011"]},
              {"locator":"https://m4.example/hd.m3u8","contentType":"application/vnd.apple.mpegurl"}]}}"""
        ).streamingAccess!!.entryPoints!!
        assertEquals(listOf("https://m4.example/hd.mpd", "https://m4.example/sd.mpd", "https://m4.example/hd.m3u8"), entryPoints.map { it.locator })
        assertEquals(listOf("application/dash+xml", "application/dash+xml", "application/vnd.apple.mpegurl"), entryPoints.map { it.contentType })
        assertEquals(listOf(listOf("urn:mpeg:dash:profile:cmaf:2019"), listOf("urn:mpeg:dash:profile:isoff-live:2011"), null), entryPoints.map { it.profiles })
    }

    // Clause 4.10 of TS 26.512: multiple alternative entry points of the same media streaming service may be provided. The Service Access Information
    // carries them as the list entryPoints (table 9.2.3.1-1 of TS 26.510): all of them are read with their fields, in the order given, and are
    // written back whole (a field that the model drops makes the written body differ from the body that was read).
    @Test
    fun case_5784bd764bdb_severalAlternativeEntryPointsOfOneServiceAreAllKept() {
        val streamingAccess = """{"entryPoints":[
              {"locator":"https://m4.example/a.mpd","contentType":"application/dash+xml","profiles":["urn:mpeg:dash:profile:isoff-live:2011"]},
              {"locator":"https://m4.example/a.m3u8","contentType":"application/vnd.apple.mpegurl"},
              {"locator":"https://m4-alt.example/a.mpd","contentType":"application/dash+xml","profiles":["urn:mpeg:dash:profile:cmaf:2019","urn:mpeg:dash:profile:isoff-live:2011"]}]}"""
        val sai = sai("""{$head,"streamingAccess":$streamingAccess}""")
        val entryPoints = sai.streamingAccess!!.entryPoints!!
        assertEquals(3, entryPoints.size)
        assertEquals(listOf("https://m4.example/a.mpd", "https://m4.example/a.m3u8", "https://m4-alt.example/a.mpd"), entryPoints.map { it.locator })
        assertEquals(listOf("application/dash+xml", "application/vnd.apple.mpegurl", "application/dash+xml"), entryPoints.map { it.contentType })
        assertEquals(
            listOf(listOf("urn:mpeg:dash:profile:isoff-live:2011"), null, listOf("urn:mpeg:dash:profile:cmaf:2019", "urn:mpeg:dash:profile:isoff-live:2011")),
            entryPoints.map { it.profiles }
        )
        val written = gson.toJsonTree(sai).asJsonObject.getAsJsonObject("streamingAccess")
        assertEquals(3, written.getAsJsonArray("entryPoints").size())
        assertEquals(JsonParser.parseString(streamingAccess), written)
    }

    private val configurations = """{$head,"locationReporting":true,
      "clientConsumptionReportingConfiguration":{"reportingInterval":10,"serverAddresses":["https://af.example/3gpp-maf-session-handling/v1/"],"accessReporting":true,"samplePercentage":50.0},
      "dynamicPolicyInvocationConfiguration":{"serverAddresses":["https://af.example/3gpp-maf-session-handling/v1/"],
        "policyTemplateBindings":[{"externalReference":"HD_Premium","policyTemplateId":"pt1"}],"sdfMethods":["5_TUPLE"]},
      "clientMetricsReportingConfigurations":[
        {"metricsReportingConfigurationId":"m1","serverAddresses":["https://af.example/3gpp-maf-session-handling/v1/"],"scheme":"urn:3GPP:ns:PSS:DASH:QM10",
         "samplePercentage":100.0,"urlFilters":[],"samplingPeriod":5,"metrics":["urn:3GPP:ns:PSS:DASH:QM10#BufferLevel"]},
        {"metricsReportingConfigurationId":"m2","serverAddresses":["https://af.example/3gpp-maf-session-handling/v1/"],
         "scheme":"urn:3gpp:5gms:metrics:common-media-client-data:session","samplePercentage":100.0,"urlFilters":[],"samplingPeriod":10}],
      "networkAssistanceConfiguration":{"serverAddresses":["https://af.example/3gpp-maf-session-handling/v1/"]}}"""

    // Clause 4.7.2 of TS 26.512: the Service Access Information also holds the configuration for dynamic policy, consumption reporting, metrics
    // reporting and network assistance
    @Test
    fun case_25351de3c4b4_theServiceAccessInformationCarriesTheConfigurationsOfFourProcedures() {
        val sai = sai(configurations)
        assertEquals("HD_Premium", sai.dynamicPolicyInvocationConfiguration!!.policyTemplateBindings[0].externalReference)
        assertEquals(listOf("5_TUPLE"), sai.dynamicPolicyInvocationConfiguration!!.sdfMethods)
        assertEquals(true, sai.clientConsumptionReportingConfiguration!!.accessReporting)
        assertEquals(10, sai.clientConsumptionReportingConfiguration!!.reportingInterval)
        assertEquals(2, sai.clientMetricsReportingConfigurations!!.size)
        assertEquals(listOf("https://af.example/3gpp-maf-session-handling/v1/"), sai.networkAssistanceConfiguration!!.serverAddresses)
    }

    // Clause 9.5 of TS 26.510 and clause 4.7.5 of TS 26.512: the metrics reporting procedure is configured by the Service Access Information, one or
    // more Client Metrics Reporting Configurations, each with its scheme
    @Test
    fun case_b581246c8cb9_86be629665c2_everyMetricsReportingConfigurationOfTheServiceAccessInformationIsKeptWithItsScheme() {
        val configs = sai(configurations).clientMetricsReportingConfigurations!!
        assertEquals(listOf("m1", "m2"), configs.map { it.metricsReportingConfigurationId })
        assertEquals(listOf("urn:3GPP:ns:PSS:DASH:QM10", "urn:3gpp:5gms:metrics:common-media-client-data:session"), configs.map { it.scheme })
        assertEquals(listOf("urn:3GPP:ns:PSS:DASH:QM10#BufferLevel"), configs[0].metrics)
        assertEquals(5L, configs[0].samplingPeriod)
        assertNull(sai("""{$head}""").clientMetricsReportingConfigurations)
    }

    // Table 9.2.3.1-1: every property of the resource is a property of the model; a body that carries all of them is read and written back whole.
    // The properties of the excluded areas (RTC, eMBMS, MBS) are left out of the body.
    @Test
    fun case_fffa1eeb11cc_everyPropertyOfTheServiceAccessInformationResourceIsAPropertyOfTheModel() {
        val full = """{"provisioningSessionId":"ps1","provisioningSessionType":"MS_DOWNLINK","locationReporting":true,
          "notificationURL":"mqtt://af.example:1883/notify",
          "streamingAccess":{"entryPoints":[{"locator":"https://m4.example/a.mpd","contentType":"application/dash+xml","profiles":["urn:p"]}]},
          "clientConsumptionReportingConfiguration":{"reportingInterval":10,"serverAddresses":["https://af.example/v1/"],"accessReporting":true,"samplePercentage":50.0},
          "dynamicPolicyInvocationConfiguration":{"serverAddresses":["https://af.example/v1/"],
            "policyTemplateBindings":[{"externalReference":"HD","policyTemplateId":"pt1"}],"sdfMethods":["5_TUPLE"]},
          "clientMetricsReportingConfigurations":[{"metricsReportingConfigurationId":"m1","serverAddresses":["https://af.example/v1/"],
            "scheme":"urn:3GPP:ns:PSS:DASH:QM10","samplePercentage":100.0,"urlFilters":[],"samplingPeriod":5}],
          "networkAssistanceConfiguration":{"serverAddresses":["https://af.example/v1/"]},
          "clientEdgeResourcesConfiguration":{"easDiscoveryTemplate":{"easId":"e1"}}}"""
        val written = gson.toJsonTree(sai(full)).asJsonObject
        assertEquals(
            setOf(
                "provisioningSessionId", "provisioningSessionType", "locationReporting", "notificationURL", "streamingAccess",
                "clientConsumptionReportingConfiguration", "dynamicPolicyInvocationConfiguration", "clientMetricsReportingConfigurations",
                "networkAssistanceConfiguration", "clientEdgeResourcesConfiguration"
            ),
            written.keySet()
        )
        assertEquals(setOf("entryPoints"), written.getAsJsonObject("streamingAccess").keySet())
        assertEquals(setOf("locator", "contentType", "profiles"), written.getAsJsonObject("streamingAccess").getAsJsonArray("entryPoints")[0].asJsonObject.keySet())
        assertEquals(setOf("reportingInterval", "serverAddresses", "accessReporting", "samplePercentage"), written.getAsJsonObject("clientConsumptionReportingConfiguration").keySet())
    }

    // Table 9.2.3.1-1: locationReporting is 1..1, true when the Media AF requires UE location data; the Media Session Handler reads it as sent
    @Test
    fun case_ba951f4fcc1c_theLocationReportingRequirementIsReadAsSentAndIsFalseWhenTheResourceOmitsIt() {
        assertTrue(sai("""{"provisioningSessionId":"p","provisioningSessionType":"MS_DOWNLINK","locationReporting":true}""").locationReporting)
        assertFalse(sai("""{"provisioningSessionId":"p","provisioningSessionType":"MS_DOWNLINK","locationReporting":false}""").locationReporting)
        assertFalse(sai("""{"provisioningSessionId":"p","provisioningSessionType":"MS_DOWNLINK"}""").locationReporting)
        // written back, the value is always present
        assertTrue(gson.toJsonTree(sai("""{"provisioningSessionId":"p","provisioningSessionType":"MS_DOWNLINK","locationReporting":true}""")).asJsonObject["locationReporting"].asBoolean)
    }

    // Table 4.2.3-4 of TS 26.501 and table 13.2.4-3 of TS 26.512: the sample percentage is the proportion of streaming sessions that shall report
    // metrics, a floating-point value between 0.0 and 100.0; if it is not specified, reports shall be sent for all sessions
    @Test
    fun case_03a4e38d545f_theSamplePercentageOfAMetricsConfigurationIsAFloatingPointValueAndMayBeAbsent() {
        fun config(percentage: String?) = sai(
            """{$head,"clientMetricsReportingConfigurations":[{"metricsReportingConfigurationId":"m1","serverAddresses":["https://af.example/v1/"],
               "scheme":"urn:3GPP:ns:PSS:DASH:QM10",${if (percentage != null) "\"samplePercentage\":$percentage," else ""}"urlFilters":[],"samplingPeriod":5}]}"""
        ).clientMetricsReportingConfigurations!![0]
        assertEquals(12.5f, config("12.5").samplePercentage!!, 0.0f)
        assertEquals(0.1f, config("0.1").samplePercentage!!, 0.0f)
        assertEquals(100.0f, config("100.0").samplePercentage!!, 0.0f)
        assertNull(config(null).samplePercentage)
        assertEquals(12.5, gson.toJsonTree(config("12.5")).asJsonObject["samplePercentage"].asDouble, 0.0)
    }

    // Table 4.2.3-4 of TS 26.501: a scheme may be associated with 3GPP or with a non-3GPP entity; it is carried as the URI it is, unchanged
    @Test
    fun case_35ce43ac0fc1_aMetricsConfigurationCarriesTheSchemeOfA3gppOrOfANon3gppEntityUnchanged() {
        val schemes = listOf(
            "urn:3GPP:ns:PSS:DASH:QM10", "urn:3gpp:metadata:2020:VR:metrics", "urn:5gmag:exoplayer:combined", "https://metrics.example.com/scheme/v2"
        )
        val body = schemes.mapIndexed { i, s ->
            """{"metricsReportingConfigurationId":"m$i","serverAddresses":["https://af.example/v1/"],"scheme":"$s","samplePercentage":100.0,"urlFilters":[],"samplingPeriod":5}"""
        }.joinToString(",")
        val configs = sai("""{$head,"clientMetricsReportingConfigurations":[$body]}""").clientMetricsReportingConfigurations!!
        assertEquals(schemes, configs.map { it.scheme })
        // the library names both families: the 3GPP schemes carry the name space of 3GPP, the scheme of the exoplayer statistics does not
        assertEquals("urn:3GPP:ns:PSS:DASH:QM10", MetricReportingSchemes.THREE_GPP_DASH_METRIC_REPORTING)
        assertEquals("urn:5gmag:exoplayer:combined", MetricReportingSchemes.FIVE_G_MAG_EXOPLAYER_COMBINED_PLAYBACK_STATS)
    }

    // Table 4.2.3-4 of TS 26.501: metrics schemes shall be uniquely identified by URIs; the schemes that the library names are distinct URIs, and
    // the scheme of a configuration is read as a URI
    @Test
    fun case_73f5ea58a7e4_theMetricsSchemesThatTheLibraryNamesAreDistinctUris() {
        val named = listOf(
            MetricReportingSchemes.THREE_GPP_DASH_METRIC_REPORTING, MetricReportingSchemes.THREE_GPP_VR_METRIC_REPORTING,
            MetricReportingSchemes.FIVE_G_MAG_EXOPLAYER_COMBINED_PLAYBACK_STATS,
            CmcdSchemes.SESSION, CmcdSchemes.OBJECT, CmcdSchemes.REQUEST, CmcdSchemes.STATUS
        )
        assertEquals(named.size, named.toSet().size)
        for (scheme in named) assertEquals(scheme, "urn", URI(scheme).scheme)
        val config = sai(
            """{$head,"clientMetricsReportingConfigurations":[{"metricsReportingConfigurationId":"m1","serverAddresses":["https://af.example/v1/"],
               "scheme":"${CmcdSchemes.OBJECT}","samplePercentage":100.0,"urlFilters":[],"samplingPeriod":5}]}"""
        ).clientMetricsReportingConfigurations!![0]
        assertEquals(URI(CmcdSchemes.OBJECT), URI(config.scheme!!))
    }
}
