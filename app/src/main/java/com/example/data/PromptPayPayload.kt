package com.example.data

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.util.Locale

enum class PromptPayIdType(val label: String) {
    MOBILE("เบอร์มือถือ 10 หลัก"),
    NATIONAL_ID("เลขบัตรประชาชน / นิติบุคคล 13 หลัก"),
    EWALLET("e-Wallet ID 15 หลัก"),
    INVALID("รูปแบบไม่ถูกต้อง"),
}

object PromptPayPayload {

    private const val PROMPTPAY_AID = "A000000677010111"

    fun digitsOnly(input: String): String = input.filter { it.isDigit() }

    fun detectType(rawId: String): PromptPayIdType {
        val digits = digitsOnly(rawId)
        return when {
            digits.length == 10 && digits.startsWith("0") -> PromptPayIdType.MOBILE
            digits.length == 13 -> PromptPayIdType.NATIONAL_ID
            digits.length == 15 -> PromptPayIdType.EWALLET
            else -> PromptPayIdType.INVALID
        }
    }

    fun isValidId(rawId: String): Boolean = detectType(rawId) != PromptPayIdType.INVALID

    fun formatDisplayId(rawId: String): String {
        val digits = digitsOnly(rawId)
        return when (detectType(digits)) {
            PromptPayIdType.MOBILE ->
                "${digits.substring(0, 3)}-${digits.substring(3, 6)}-${digits.substring(6)}"
            PromptPayIdType.NATIONAL_ID ->
                "${digits.substring(0, 1)}-${digits.substring(1, 5)}-${digits.substring(5, 10)}-${digits.substring(10, 12)}-${digits.substring(12)}"
            PromptPayIdType.EWALLET ->
                digits.chunked(5).joinToString("-")
            PromptPayIdType.INVALID -> rawId.trim()
        }
    }

    /**
     * Generates a Thai PromptPay EMVCo QR Code payload string with CRC16-CCITT (False).
     * Works with all Thai banking apps.
     */
    fun generate(rawId: String, amountBaht: Double): String {
        val digits = digitsOnly(rawId)
        val type = detectType(digits)
        require(type != PromptPayIdType.INVALID) {
            "เลขพร้อมเพย์ไม่ถูกต้อง กรุณากรอกเบอร์มือถือ 10 หลัก หรือเลขบัตรประชาชน 13 หลัก"
        }

        val targetTag = when (type) {
            PromptPayIdType.MOBILE -> {
                val formattedMobile = "0066" + digits.substring(1)
                tlv("01", formattedMobile)
            }
            PromptPayIdType.NATIONAL_ID -> tlv("02", digits)
            PromptPayIdType.EWALLET -> tlv("03", digits)
            PromptPayIdType.INVALID -> error("unreachable")
        }

        val merchantInfo = tlv("00", PROMPTPAY_AID) + targetTag
        val hasAmount = amountBaht > 0.0

        val body = buildString {
            append(tlv("00", "01")) // Payload Format Indicator
            append(tlv("01", if (hasAmount) "12" else "11")) // 12 = Dynamic, 11 = Static
            append(tlv("29", merchantInfo)) // Merchant Account Info (PromptPay)
            append(tlv("58", "TH")) // Country Code
            append(tlv("53", "764")) // Currency Code (THB)
            if (hasAmount) {
                val amountStr = String.format(Locale.US, "%.2f", amountBaht)
                append(tlv("54", amountStr))
            }
            append("6304") // CRC tag & length placeholder
        }

        val crc = crc16Ccitt(body)
        return body + crc
    }

    private fun tlv(tag: String, value: String): String {
        val length = value.length.toString().padStart(2, '0')
        return "$tag$length$value"
    }

    /**
     * Standard CRC16-CCITT (False): Polynomial 0x1021, Initial value 0xFFFF, no final XOR.
     */
    fun crc16Ccitt(input: String): String {
        var crc = 0xFFFF
        for (ch in input) {
            crc = crc xor (ch.code shl 8)
            for (bit in 0 until 8) {
                crc = if ((crc and 0x8000) != 0) {
                    ((crc shl 1) xor 0x1021) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }
        return crc.toString(16).uppercase(Locale.US).padStart(4, '0')
    }

    fun generateQrBitmap(payload: String, sizePx: Int = 720): Bitmap {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2,
        )
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}
