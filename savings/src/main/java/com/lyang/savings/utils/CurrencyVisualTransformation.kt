package com.lyang.savings.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class CurrencyVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        if (originalText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        // Format using Vietnamese grouping separator ('.') cleanly for digits-only input
        val digitsOnly = originalText.filter { it.isDigit() }
        if (digitsOnly.isEmpty() || digitsOnly.length != originalText.length) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formatted = try {
            val symbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
                groupingSeparator = '.'
            }
            val parsed = digitsOnly.toLong()
            DecimalFormat("#,###", symbols).format(parsed)
        } catch (_: Exception) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOriginal = offset.coerceIn(0, originalText.length)
                if (safeOriginal == 0) return 0
                var digitsSeen = 0
                for (i in formatted.indices) {
                    if (formatted[i].isDigit()) {
                        digitsSeen++
                        if (digitsSeen == safeOriginal) {
                            return (i + 1).coerceAtMost(formatted.length)
                        }
                    }
                }
                return formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeTransformed = offset.coerceIn(0, formatted.length)
                var digitsBefore = 0
                for (i in 0 until safeTransformed) {
                    if (formatted[i].isDigit()) {
                        digitsBefore++
                    }
                }
                return digitsBefore.coerceIn(0, originalText.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
