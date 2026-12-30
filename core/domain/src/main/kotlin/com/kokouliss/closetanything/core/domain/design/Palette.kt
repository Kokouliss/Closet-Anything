package com.kokouliss.closetanything.core.domain.design

import kotlin.math.pow

/**
 * The app's palette, as ARGB values. The theme reads these; they live here so a unit test can check
 * every text pair against WCAG AA without an Android runtime.
 *
 * From Panos's AnyKind graphite kit: ink and paper neutrals shared by the whole family, and green,
 * the colour of this app's piece (the triangle), as the lead colour. The green of the logo is a fill
 * under white text (the main button, the tick, the earned mark). As text on paper it is LEAD_TEXT:
 * darker by day and lighter by night, so that it reads at 4.5 to 1. The six piece colours mark the
 * people of a household, in drawings only, never as text.
 */
object Palette {
    object Light {
        const val BACKGROUND = 0xFFF7F7FA
        const val SURFACE = 0xFFFFFFFF
        const val SURFACE_2 = 0xFFEDEEF2
        const val LINE = 0xFFDCDEE5
        const val INK = 0xFF171A21
        const val MUTED = 0xFF6B6C73
        const val OUTLINE = 0xFF74767E
        const val LEAD = 0xFF5E7A33
        const val ON_LEAD = 0xFFFFFFFF
        const val LEAD_SOFT = 0xFFEDF2E4
        const val LEAD_TEXT = 0xFF4C6628
        const val DANGER = 0xFFB4472E
        const val DANGER_SOFT = 0xFFF6E9E6

        /** The six pieces of the family, in the order of the logo: pill, circle, square, diamond, plus, triangle. */
        val PIECES = listOf(0xFF2F7F92, 0xFFB4472E, 0xFFB58428, 0xFFA8556B, 0xFF7E5BA0, 0xFF5E7A33)
    }

    object Dark {
        const val BACKGROUND = 0xFF171A21
        const val SURFACE = 0xFF20242D
        const val SURFACE_2 = 0xFF2B303B
        const val LINE = 0xFF3A404C
        const val INK = 0xFFF2F3F6
        const val MUTED = 0xFF95979C
        const val OUTLINE = 0xFF8B8E95
        const val LEAD = 0xFF5E7A33
        const val ON_LEAD = 0xFFFFFFFF
        const val LEAD_SOFT = 0xFF2E3A22
        const val LEAD_TEXT = 0xFFA3C272
        const val DANGER = 0xFFCE8675
        const val DANGER_SOFT = 0xFF3E2829

        /** The same six pieces, each lifted until it shows at 3 to 1 on the night's cards. */
        val PIECES = listOf(0xFF358395, 0xFFBD5D47, 0xFFB58428, 0xFFB4667B, 0xFF9273B3, 0xFF6B8A3C)
    }

    /** The WCAG contrast ratio of two opaque ARGB colours, from 1 (the same) to 21 (black on white). */
    fun contrast(a: Long, b: Long): Double {
        val (light, dark) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (light + 0.05) / (dark + 0.05)
    }

    private fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val c = ((argb shr shift) and 0xFF) / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
}
