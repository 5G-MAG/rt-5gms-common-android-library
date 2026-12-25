package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting.QoeMetricsRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * TS 26.510 V19.2.0 clause 5.6.3: "The format of the configuration shall be according to clause L.2 of [8], but only the metrics attribute in the
 * configuration shall be used for this purpose." (cases ddd125c4ae38 of ProjectTrackers issue 72 and 3d62c869471e of issue 131). The request that the
 * Media Session Handler sends to the Media Stream Handler for a metrics collection job of the RAN-based metrics reporting carries that document.
 */
class QoeMetricsRequestJobConfigurationUnitTest {
    private val job = """<QmcConfiguration xmlns="urn:3GPP:ns:PSS:DASH:QMC14" metrics="BufferLevel(1000) AvgThroughput"/>"""

    @Test
    fun case_ddd125c4ae38_aRequestWithoutAJobConfigurationHasNone() {
        assertNull(QoeMetricsRequest(scheme = "s", samplingPeriod = 1).jobConfiguration)
    }

    @Test
    fun case_3d62c869471e_aRequestCarriesTheJobConfigurationAsADocumentOfClauseL2() {
        val request = QoeMetricsRequest(scheme = "s", samplingPeriod = 1, metricsReportingConfigurationId = "ran-nr-7", jobConfiguration = job)
        assertEquals(job, request.jobConfiguration)
        assertEquals(job, request.copy(reportingInterval = 30).jobConfiguration)
    }
}
