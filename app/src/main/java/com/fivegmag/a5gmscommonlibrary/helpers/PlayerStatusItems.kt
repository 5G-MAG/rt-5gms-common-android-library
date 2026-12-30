package com.fivegmag.a5gmscommonlibrary.helpers

/**
 * The status information of the Media Player that the Media Session Handler can query at reference point M11d (table 13.2.6-1 of TS 26.512), with the
 * type that each item has on the wire. The names are those of StatusInformation, in the order of the table. A decimal number is a Double, a whole number a
 * Long, text a String; the items that are arrays of objects (or arrays of arrays) travel as text of the JSON format, one text for each item.
 */
object PlayerStatusItems {
    enum class WireType { TEXT, WHOLE_NUMBER, DECIMAL_NUMBER, JSON }

    val WIRE_TYPES: Map<String, WireType> = linkedMapOf(
        StatusInformation.STATE to WireType.TEXT,
        StatusInformation.AVERAGE_THROUGHPUT to WireType.WHOLE_NUMBER,
        StatusInformation.BUFFER_LENGTH to WireType.DECIMAL_NUMBER,
        StatusInformation.LIVE_LATENCY to WireType.DECIMAL_NUMBER,
        StatusInformation.MEDIA_SETTING to WireType.JSON,
        StatusInformation.MEDIA_TIME to WireType.DECIMAL_NUMBER,
        StatusInformation.PLAYBACK_RATE to WireType.DECIMAL_NUMBER,
        StatusInformation.AVAILABLE_SERVICE_DESCRIPTIONS to WireType.JSON,
        StatusInformation.AVAILABLE_MEDIA_OPTIONS to WireType.JSON,
        StatusInformation.SERVICE_OPERATION_POINTS to WireType.JSON,
        StatusInformation.OPERATIVE_SERVICE_OPERATION_POINT to WireType.WHOLE_NUMBER,
        StatusInformation.PATH_METRICS to WireType.JSON,
        StatusInformation.TRANSPORT_CONNECTION_STATUSES to WireType.JSON
    )

    val ALL: List<String> = WIRE_TYPES.keys.toList()

    fun isKnown(name: String): Boolean = name in WIRE_TYPES

    /** The items that a query asks for: all of them when it names none, else those that it names that are items of the table, each once, in the order named */
    fun known(names: Collection<String>?): List<String> = if (names.isNullOrEmpty()) ALL else names.filter { isKnown(it) }.distinct()

    /** The names of a query that are no item of the table, each once, in the order named */
    fun unknown(names: Collection<String>?): List<String> = names.orEmpty().filter { !isKnown(it) }.distinct()
}

/**
 * The query of the status of the Media Player (GET_PLAYER_STATUS): the media delivery session that it is for (null: none is named), the items that it asks for
 * (none: all of them) and the media type that is the parameter of the items that take one (table 13.2.6-1: bufferLength, mediaSetting, availableMediaOptions).
 */
data class PlayerStatusRequest(
    val mediaDeliverySessionId: String?,
    val items: List<String> = emptyList(),
    val mediaType: String? = null
) {
    /** The entries of the message, by the keys of SessionHandlerBundleKeys; an entry without a value is left out */
    fun toPayload(): Map<String, Any?> {
        val payload = LinkedHashMap<String, Any?>()
        payload[SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER] = mediaDeliverySessionId
        if (items.isNotEmpty()) payload[SessionHandlerBundleKeys.PLAYER_STATUS_ITEMS] = ArrayList(items)
        payload[SessionHandlerBundleKeys.MEDIA_TYPE] = mediaType
        return payload.filterValues { it != null }
    }

    companion object {
        /** The request of a message, read with the accessors of its payload (the entries that it does not have are null) */
        fun read(text: (String) -> String?, texts: (String) -> List<String>?): PlayerStatusRequest = PlayerStatusRequest(
            text(SessionHandlerBundleKeys.MEDIA_DELIVERY_SESSION_IDENTIFIER),
            texts(SessionHandlerBundleKeys.PLAYER_STATUS_ITEMS).orEmpty(),
            text(SessionHandlerBundleKeys.MEDIA_TYPE)
        )
    }
}
