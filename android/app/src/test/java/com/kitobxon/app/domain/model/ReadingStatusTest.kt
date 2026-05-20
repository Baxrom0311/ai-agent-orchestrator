package com.kitobxon.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingStatusTest {
    @Test
    fun `fromWire maps every known wire string back to its enum`() {
        assertEquals(ReadingStatus.WantToRead, ReadingStatus.fromWire("want_to_read"))
        assertEquals(ReadingStatus.Unread, ReadingStatus.fromWire("unread"))
        assertEquals(ReadingStatus.Reading, ReadingStatus.fromWire("reading"))
        assertEquals(ReadingStatus.Completed, ReadingStatus.fromWire("completed"))
    }

    @Test
    fun `fromWire defaults to Unread for unknown or null values`() {
        assertEquals(ReadingStatus.Unread, ReadingStatus.fromWire(null))
        assertEquals(ReadingStatus.Unread, ReadingStatus.fromWire(""))
        assertEquals(ReadingStatus.Unread, ReadingStatus.fromWire("not_a_status"))
    }

    @Test
    fun `wire values match the backend's snake_case contract`() {
        // Pin the exact string the backend expects on PUT /library/{id}/status.
        // If anyone changes these without updating the backend the call will 422.
        assertEquals("want_to_read", ReadingStatus.WantToRead.wire)
        assertEquals("unread", ReadingStatus.Unread.wire)
        assertEquals("reading", ReadingStatus.Reading.wire)
        assertEquals("completed", ReadingStatus.Completed.wire)
    }
}
