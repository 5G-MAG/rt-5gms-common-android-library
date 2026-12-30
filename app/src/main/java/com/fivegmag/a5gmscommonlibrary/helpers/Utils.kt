/*
License: 5G-MAG Public License (v1.0)
Author: Daniel Silhavy
Copyright: (C) 2023 Fraunhofer FOKUS
For full license terms please see the LICENSE file distributed with this
program. If this file is missing then the license can be retrieved from
https://drive.google.com/file/d/1cinCiA778IErENZ3JN52VFW-1ffHpx7Z/view
*/

package com.fivegmag.a5gmscommonlibrary.helpers

import android.content.res.AssetManager
import java.util.Properties
import com.fivegmag.a5gmscommonlibrary.models.EndpointAddress
import com.fivegmag.a5gmscommonlibrary.models.HostInfo
import java.text.SimpleDateFormat
import java.time.Duration
import java.util.Collections
import java.util.Date
import java.util.Random
import java.util.TimeZone
import okhttp3.Headers
import java.io.InputStream
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.URL
import java.time.Instant
import java.util.Locale
import java.util.UUID

class Utils {

    fun getCurrentTimestamp(): Long {
        return System.currentTimeMillis()
    }

    fun convertTimestampToXsDateTime(timestampInMillis: Long): String {
        // Create a Date object using the provided timestamp
        val date = Date(timestampInMillis)

        // Create a SimpleDateFormat object to format the date
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT)
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")

        // Format the date to xs:datetime string
        return dateFormat.format(date)
    }

    fun generateUuidToHexBinary(): String {
        val uuid = this.generateUUID()
        return uuid.replace("-", "")
    }

    fun generateUUID(): String {
        val uuid = UUID.randomUUID()
        return uuid.toString()
    }

    // DateTime of the OpenAPI files is RFC 3339 (TS 29.571 clause 5.2.2): the literal Z means UTC, so the date is written in UTC whatever
    // time zone and language the device is set to
    fun formatDateToOpenAPIFormat(date: Date): String {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT)
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(date)
    }

    fun calculateTimestampDifferenceInSeconds(timestamp1: String, timestamp2: String): Long {
        val instant1 = Instant.parse(timestamp1)
        val instant2 = Instant.parse(timestamp2)
        val duration = Duration.between(instant1, instant2)
        return duration.seconds
    }

    fun getCurrentXsDateTime(): String {
        val currentTimestamp = getCurrentTimestamp()

        return convertTimestampToXsDateTime(currentTimestamp)
    }

    fun millisecondsToISO8601(milliseconds: Long): String {
        // Create a Duration object from milliseconds
        val duration: Duration = Duration.ofMillis(milliseconds)

        // Extract the components from the duration
        val years: Long = duration.toDays() / 365
        val days: Long = duration.toDays() % 365
        val hours: Long = duration.toHours() % 24
        val minutes: Long = duration.toMinutes() % 60
        val seconds: Long = duration.seconds % 60

        // Construct the ISO 8601 period string
        return "P" + years + "Y" + days + "D" +
                "T" + hours + "H" + minutes + "M" + seconds + "S"
    }

    fun generateRandomFloat(): Float {
        val random = Random()
        return random.nextFloat() * 100.0f
    }

    fun addTrailingSlashIfNeeded(input: String): String {
        return if (!input.endsWith("/")) {
            "$input/"
        } else {
            input
        }
    }

    fun hasResponseChanged(
        headers: Headers,
        previousResponseHeaders: Headers?
    ): Boolean {
        if (previousResponseHeaders == null) {
            return true
        }
        val headersToValidate = arrayOf("last-modified", "etag")

        return headersToValidate.any { header ->
            hasHeaderChanged(
                headers.get(header),
                previousResponseHeaders.get(header)
            )
        }
    }

    private fun hasHeaderChanged(headerA: String?, headerB: String?): Boolean {
        return headerA == null || headerB == null || headerA != headerB
    }

    fun getIpAddress(ipVer: Int): String? {
        val addresses = ArrayList<InetAddress>()
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
        while (interfaces.hasMoreElements()) {
            addresses.addAll(Collections.list(interfaces.nextElement().inetAddresses))
        }

        return pickIpAddress(ipVer, addresses)
    }

    /**
     * The textual IP address of the given version that the client reports as its endpoint address: the first address of a private network
     * (site local) if there is one, else the first global address (a public or carrier-grade IPv4 address, or a global IPv6 address, as a
     * mobile network gives them). The loopback, link-local, multicast and unspecified addresses are never chosen. The scope of an
     * address is left out.
     */
    fun pickIpAddress(ipVer: Int, addresses: List<InetAddress>): String? {
        val ofVersion = addresses.filter {
            !it.isLoopbackAddress && !it.isLinkLocalAddress && !it.isMulticastAddress && !it.isAnyLocalAddress &&
                    ((ipVer == 4 && it is Inet4Address) || (ipVer == 6 && it is Inet6Address))
        }
        val address = ofVersion.firstOrNull { it.isSiteLocalAddress } ?: ofVersion.firstOrNull()

        return address?.hostAddress?.substringBefore('%')
    }

    fun getHostInfo(urlString: String): HostInfo? {
        try {
            val url = URL(urlString)
            val host = url.host

            // Check if it's a valid IPv4 address
            val ipv4Regex = """^\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}$""".toRegex()
            if (ipv4Regex.matches(host)) {
                return HostInfo(HostInfoTypes.IP_V4, host)
            }

            // Check if it's a valid IPv6 address
            val ipv6Regex = """^\[([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}\]$""".toRegex()
            if (ipv6Regex.matches(host)) {
                return HostInfo(HostInfoTypes.IP_V6, host)
            }

            // A name is taken as the URL gives it: www.example.com and example.com are different host names
            return HostInfo(HostInfoTypes.DOMAIN_NAME, host)
        } catch (e: Exception) {
            return null
        }
    }

    fun getPort(url: String): Int? {
        try {
            val urlInstance = URL(url)
            val port = urlInstance.port
            if (port == -1) {
                return urlInstance.defaultPort
            }

            return port
        } catch (e: Exception) {
            return null
        }
    }

    fun getEndpointAddressByRequestUrl(
        requestUrl: String
    ): EndpointAddress? {
        try {
            val hostInfo = getHostInfo(requestUrl)
            val port = getPort(requestUrl)

            if (hostInfo != null && port != null) {
                return when (hostInfo.type) {
                    HostInfoTypes.IP_V4, HostInfoTypes.IP_V6, HostInfoTypes.DOMAIN_NAME ->
                        EndpointAddress(hostInfo.host, listOf(port))
                    else -> null
                }
            }

            return null

        } catch (e: Exception) {
            return null
        }

    }

    fun loadConfiguration(assetManager: AssetManager, file: String): Properties {
        val configProperties = Properties()
        try {
            val inputStream: InputStream = assetManager.open(file)
            configProperties.loadFromXML(inputStream)
            inputStream.close()
        } catch (e: Exception) {
            print("loadConfiguration Exception: $e")
        }

        return configProperties
    }

}