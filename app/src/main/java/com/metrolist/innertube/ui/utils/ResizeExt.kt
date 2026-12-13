package com.metrolist.innertube.ui.utils

fun String.resize(width: Int? = null, height: Int? = null): String {
    val w = width ?: height ?: return this
    val h = height ?: width ?: return this
    return replace(Regex("""=w\d+-h\d+"""), "=w$w-h$h")
}
