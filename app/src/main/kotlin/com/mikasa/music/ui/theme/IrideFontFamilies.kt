package com.mikasa.music.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.mikasa.music.R

object IrideFontFamilies {
    val DmSans: FontFamily = FontFamily(Font(R.font.dm_sans_variable))
    val Inter: FontFamily = FontFamily(
        Font(R.font.inter_variable, FontWeight.Light),
        Font(R.font.inter_variable, FontWeight.Normal),
        Font(R.font.inter_variable, FontWeight.Medium),
        Font(R.font.inter_variable, FontWeight.SemiBold),
        Font(R.font.inter_variable, FontWeight.Bold),
    )
    val Satoshi: FontFamily = FontFamily(
        Font(R.font.satoshi_variable, FontWeight.Light),
        Font(R.font.satoshi_variable, FontWeight.Normal),
        Font(R.font.satoshi_variable, FontWeight.Medium),
        Font(R.font.satoshi_variable, FontWeight.SemiBold),
        Font(R.font.satoshi_variable, FontWeight.Bold),
        Font(R.font.satoshi_variable, FontWeight.Black),
    )
    val BbhBartle: FontFamily = FontFamily(Font(R.font.bbh_bartle_regular))
    val Anton: FontFamily = FontFamily(Font(R.font.anton))
    val Display: FontFamily get() = Satoshi
    val Body: FontFamily get() = DmSans
    val Mono: FontFamily get() = IBMPlexMonoFontFamily
    val Bold: FontFamily get() = Satoshi
}
