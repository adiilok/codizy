package com.codeair.mhe.ui

internal enum class DeskMode { FOCUS, DOCK, RAIL, SIDEBAR }

internal fun deskMode(width: Float, height: Float, typing: Boolean) = when {
    width >= 1024 -> DeskMode.SIDEBAR
    width >= 600 -> DeskMode.RAIL
    typing -> DeskMode.FOCUS
    height < 440 && width > height -> DeskMode.RAIL
    else -> DeskMode.DOCK
}

// Positive removes the trailing panel, negative removes the leading one.
internal fun panelInset(size: Int, start: Int, end: Int): Int = when {
    start <= 0 || end >= size || end < start -> 0
    start >= size - end -> size - start
    else -> -end
}
