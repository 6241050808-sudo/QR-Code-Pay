package com.example

import com.example.data.PromptPayIdType
import com.example.data.PromptPayPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun crc16CcittFalse_matchesStandardCheckValue() {
        assertEquals("29B1", PromptPayPayload.crc16Ccitt("123456789"))
    }

    @Test
    fun mobilePromptPayPayload_matchesEmvCoSpec() {
        val payload = PromptPayPayload.generate("081-234-5678", 100.0)
        val expectedPrefix = "00020101021229370016A000000677010111011300668123456785802TH53037645406100.006304"
        assertTrue("Expected payload to start with EMVCo structure", payload.startsWith(expectedPrefix))
        val crc = payload.takeLast(4)
        assertEquals(PromptPayPayload.crc16Ccitt(expectedPrefix), crc)
    }

    @Test
    fun nationalIdPromptPayPayload_usesSubTag02() {
        val payload = PromptPayPayload.generate("1234567890123", 35.5)
        assertTrue(payload.contains("29370016A00000067701011102131234567890123"))
        assertTrue(payload.contains("540535.50"))
        assertTrue(payload.contains("5802TH5303764"))
        assertEquals(4, payload.substringAfter("6304").length)
    }

    @Test
    fun idDetectionAndFormatting_worksForAllTypes() {
        assertEquals(PromptPayIdType.MOBILE, PromptPayPayload.detectType("0812345678"))
        assertEquals("081-234-5678", PromptPayPayload.formatDisplayId("0812345678"))
        assertEquals(PromptPayIdType.NATIONAL_ID, PromptPayPayload.detectType("1234567890123"))
        assertEquals("1-2345-67890-12-3", PromptPayPayload.formatDisplayId("1234567890123"))
        assertEquals(PromptPayIdType.EWALLET, PromptPayPayload.detectType("123456789012345"))
        assertFalse(PromptPayPayload.isValidId("08123"))
        assertFalse(PromptPayPayload.isValidId("9912345678"))
    }

    @Test
    fun staticPromptPayPayload_omitsAmountTag54() {
        val payload = PromptPayPayload.generate("0812345678", 0.0)
        assertTrue(payload.startsWith("000201010211"))
        assertFalse(payload.contains("540"))
    }
}
