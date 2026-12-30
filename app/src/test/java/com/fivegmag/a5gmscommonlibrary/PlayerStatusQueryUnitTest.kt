package com.fivegmag.a5gmscommonlibrary

import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerMediaTypes
import com.fivegmag.a5gmscommonlibrary.helpers.MediaPlayerMessageTypes
import com.fivegmag.a5gmscommonlibrary.helpers.PlayerStatusItems
import com.fivegmag.a5gmscommonlibrary.helpers.PlayerStatusRequest
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerBundleKeys
import com.fivegmag.a5gmscommonlibrary.helpers.SessionHandlerMessageTypes
import com.fivegmag.a5gmscommonlibrary.helpers.StatusInformation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The status of the Media Player that the Media Session Handler can query at reference point M11d (TS 26.512 clause 12.2.1, item 1: "The ability to query
 * the status of the Media Player at reference point M11d."; clause 13.2.6: the information of table 13.2.6-1 "can be obtained from the Media Player via
 * reference point M7d or M11d"). Clause 13.1 leaves the language binding to the implementation, so the messages, the keys and the encoding of the items
 * are those of this library.
 */
class PlayerStatusQueryUnitTest {
    // the status information of table 13.2.6-1, in the order of the table
    private val table = listOf(
        "state", "averageThroughput", "bufferLength", "liveLatency", "mediaSetting", "mediaTime", "playbackRate", "availableServiceDescriptions",
        "availableMediaOptions", "serviceOperationPoints", "operativeServiceOperationPoint", "pathmetrics", "transportConnectionStatuses"
    )

    private fun payloadOf(request: PlayerStatusRequest): PlayerStatusRequest {
        val payload = request.toPayload()
        @Suppress("UNCHECKED_CAST")
        return PlayerStatusRequest.read({ payload[it] as String? }, { payload[it] as List<String>? })
    }

    // the query and its reply are two messages of their own, told apart from every other message of M11d by their numbers
    @Test
    fun case_4dd725b75a64_theQueryAndItsReplyAreMessagesOfTheirOwn() {
        val numbers = SessionHandlerMessageTypes::class.java.declaredFields.filter { it.type == Int::class.javaPrimitiveType }.map { it.getInt(null) }
        assertEquals(1, numbers.count { it == SessionHandlerMessageTypes.GET_PLAYER_STATUS })
        assertEquals(1, numbers.count { it == SessionHandlerMessageTypes.GET_PLAYER_STATUS_REPLY })
        assertTrue(SessionHandlerMessageTypes.GET_PLAYER_STATUS != SessionHandlerMessageTypes.GET_PLAYER_STATUS_REPLY)
        assertFalse(MediaPlayerMessageTypes.MEDIA_PLAYER_NOTIFICATION in listOf(SessionHandlerMessageTypes.GET_PLAYER_STATUS, SessionHandlerMessageTypes.GET_PLAYER_STATUS_REPLY))
    }

    // table 13.2.6-1: the names of the items are those of the table, in the order of the table, and every item of the existing list of names is among them
    @Test
    fun case_4dd725b75a64_theItemsAreThoseOfTable13261InItsOrder() {
        assertEquals(table, PlayerStatusItems.ALL)
        val declared = StatusInformation::class.java.declaredFields.filter { it.type == String::class.java }.map { it.get(null) as String }
        assertEquals(declared.toSet(), PlayerStatusItems.ALL.toSet())
    }

    // each item has one wire type, and the structured items (the arrays of objects) travel as text of the JSON format
    @Test
    fun case_4dd725b75a64_eachItemHasOneWireType() {
        assertEquals(PlayerStatusItems.ALL.toSet(), PlayerStatusItems.WIRE_TYPES.keys)
        assertEquals(PlayerStatusItems.WireType.TEXT, PlayerStatusItems.WIRE_TYPES.getValue(StatusInformation.STATE))
        assertEquals(PlayerStatusItems.WireType.WHOLE_NUMBER, PlayerStatusItems.WIRE_TYPES.getValue(StatusInformation.AVERAGE_THROUGHPUT))
        assertEquals(PlayerStatusItems.WireType.WHOLE_NUMBER, PlayerStatusItems.WIRE_TYPES.getValue(StatusInformation.OPERATIVE_SERVICE_OPERATION_POINT))
        for (name in listOf(StatusInformation.BUFFER_LENGTH, StatusInformation.LIVE_LATENCY, StatusInformation.MEDIA_TIME, StatusInformation.PLAYBACK_RATE)) {
            assertEquals(name, PlayerStatusItems.WireType.DECIMAL_NUMBER, PlayerStatusItems.WIRE_TYPES.getValue(name))
        }
        for (name in listOf(
            StatusInformation.MEDIA_SETTING, StatusInformation.AVAILABLE_SERVICE_DESCRIPTIONS, StatusInformation.AVAILABLE_MEDIA_OPTIONS,
            StatusInformation.SERVICE_OPERATION_POINTS, StatusInformation.PATH_METRICS, StatusInformation.TRANSPORT_CONNECTION_STATUSES
        )) {
            assertEquals(name, PlayerStatusItems.WireType.JSON, PlayerStatusItems.WIRE_TYPES.getValue(name))
        }
    }

    // a query that names no item asks for all of them
    @Test
    fun case_4dd725b75a64_aQueryThatNamesNoItemAsksForAllOfThem() {
        assertEquals(table, PlayerStatusItems.known(null))
        assertEquals(table, PlayerStatusItems.known(emptyList()))
        assertEquals(emptyList<String>(), PlayerStatusItems.unknown(null))
    }

    // a query that names items asks for those, each once, in the order that it names them
    @Test
    fun case_4dd725b75a64_aQueryThatNamesItemsAsksForThoseEachOnceInTheOrderOfTheQuery() {
        assertEquals(listOf("mediaTime", "state"), PlayerStatusItems.known(listOf("mediaTime", "state", "mediaTime")))
        assertEquals(emptyList<String>(), PlayerStatusItems.unknown(listOf("mediaTime", "state", "mediaTime")))
    }

    // a name that is not an item of the table is unknown; a query that names only such names does not ask for all items
    @Test
    fun case_4dd725b75a64_aNameThatIsNoItemOfTheTableIsUnknown() {
        assertEquals(listOf("state"), PlayerStatusItems.known(listOf("bufferlength", "state", "")))
        assertEquals(listOf("bufferlength", ""), PlayerStatusItems.unknown(listOf("bufferlength", "state", "")))
        assertEquals(emptyList<String>(), PlayerStatusItems.known(listOf("nothing")))
        assertEquals(listOf("nothing"), PlayerStatusItems.unknown(listOf("nothing")))
        assertFalse(PlayerStatusItems.isKnown("STATE"))
        assertTrue(PlayerStatusItems.isKnown("state"))
    }

    // the request names the media delivery session, the items and, for the items that take one, the media type (table 13.2.6-1, column Parameter)
    @Test
    fun case_4dd725b75a64_theRequestIsReadAsItWasWritten() {
        val request = PlayerStatusRequest("mds-1", listOf("bufferLength", "mediaSetting"), MediaPlayerMediaTypes.VIDEO)
        assertEquals(request, payloadOf(request))
        val payload = request.toPayload()
        assertEquals("mds-1", payload[SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER])
        assertEquals(listOf("bufferLength", "mediaSetting"), payload[SessionHandlerBundleKeys.PLAYER_STATUS_ITEMS])
        assertEquals("video", payload[SessionHandlerBundleKeys.MEDIA_TYPE])
    }

    // a request without items and without a media type carries neither, and is read as asking for all items
    @Test
    fun case_4dd725b75a64_aRequestWithoutItemsCarriesNoItemsAndAsksForAll() {
        val request = PlayerStatusRequest("mds-1")
        val payload = request.toPayload()
        assertFalse(payload.containsKey(SessionHandlerBundleKeys.PLAYER_STATUS_ITEMS))
        assertFalse(payload.containsKey(SessionHandlerBundleKeys.MEDIA_TYPE))
        val read = payloadOf(request)
        assertEquals(request, read)
        assertEquals(table, PlayerStatusItems.known(read.items))
        assertNull(read.mediaType)
    }

    // a request that names no media delivery session is read with none: the one that answers decides what that means
    @Test
    fun case_4dd725b75a64_aRequestWithoutASessionIsReadWithoutOne() {
        val read = PlayerStatusRequest.read({ null }, { null })
        assertNull(read.mediaDeliverySessionId)
        assertEquals(emptyList<String>(), read.items)
    }

    // the keys of the reply are told apart from the keys of the other messages of M11d
    @Test
    fun case_4dd725b75a64_theKeysOfTheStatusQueryAreNamed() {
        assertEquals("playerStatusItems", SessionHandlerBundleKeys.PLAYER_STATUS_ITEMS)
        assertEquals("playerStatus", SessionHandlerBundleKeys.PLAYER_STATUS)
        assertEquals("playerStatusUnavailableItems", SessionHandlerBundleKeys.PLAYER_STATUS_UNAVAILABLE_ITEMS)
    }
}
