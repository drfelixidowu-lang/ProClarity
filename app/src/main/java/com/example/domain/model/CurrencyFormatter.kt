package com.example.domain.model

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    const val KOBO_PER_NAIRA: Long = 100L
    const val NAIRA_PER_USD: Long = 1_354L

    fun nairaToKobo(naira: Long): Long = naira * KOBO_PER_NAIRA

    fun koboToWholeNaira(kobo: Long): Long = kobo / KOBO_PER_NAIRA

    fun koboToUsdRounded(kobo: Long): Long {
        if (kobo <= 0L) return 0L
        val divisor = KOBO_PER_NAIRA * NAIRA_PER_USD
        return (kobo + (divisor / 2L)) / divisor
    }

    fun formatNairaFromKobo(kobo: Long): String {
        val wholeNaira = koboToWholeNaira(kobo)
        val remainderKobo = kobo % KOBO_PER_NAIRA
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return if (remainderKobo == 0L) {
            "₦${formatter.format(wholeNaira)}"
        } else {
            val koboStr = remainderKobo.toString().padStart(2, '0')
            "₦${formatter.format(wholeNaira)}.$koboStr"
        }
    }

    fun formatIndicativeUsdFromKobo(kobo: Long): String {
        val usd = koboToUsdRounded(kobo)
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "~\$${formatter.format(usd)}"
    }
}
