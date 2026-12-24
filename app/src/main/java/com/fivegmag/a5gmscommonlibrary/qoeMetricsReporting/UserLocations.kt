package com.fivegmag.a5gmscommonlibrary.qoeMetricsReporting

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonPropertyOrder
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty

/**
 * The element Locations of the supplemental event exposure reporting fields of a QoE report (UserLocationsType, name space
 * urn:3gpp:metadata:2024:PSS:SupplementalEventExposureReportingFields of TS 26.247 clause 10.6.2): a set of UE locations, each a Cell Global
 * Identification (CGI), an E-UTRAN CGI (ECGI) or an NR CGI (NCGI) written as hyphen separated codes as the documentation of the schema says
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder("cgi", "ecgi", "ncgi")
data class UserLocations(
    @field:JacksonXmlElementWrapper(useWrapping = false)
    @field:JacksonXmlProperty(localName = "evex:CGI")
    var cgi: ArrayList<String>? = null,

    @field:JacksonXmlElementWrapper(useWrapping = false)
    @field:JacksonXmlProperty(localName = "evex:ECGI")
    var ecgi: ArrayList<String>? = null,

    @field:JacksonXmlElementWrapper(useWrapping = false)
    @field:JacksonXmlProperty(localName = "evex:NCGI")
    var ncgi: ArrayList<String>? = null,
) {
    @get:JsonIgnore
    val isEmpty: Boolean get() = cgi.isNullOrEmpty() && ecgi.isNullOrEmpty() && ncgi.isNullOrEmpty()
}

/** The UE location and the delimiter that closes the group of the supplemental event exposure reporting fields (see QoeReport) */
@JsonPropertyOrder("locations", "delimiter")
data class LocationsAndDelimiter(
    @field:JacksonXmlProperty(localName = "evex:Locations")
    var locations: UserLocations,

    @field:JacksonXmlProperty(localName = "sv:delimiter")
    var delimiter: Delimiter = Delimiter(),
)
