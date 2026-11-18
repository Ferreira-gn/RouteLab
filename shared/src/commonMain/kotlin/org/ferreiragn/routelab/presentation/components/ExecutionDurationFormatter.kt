package org.ferreiragn.routelab.presentation.components

import kotlin.math.roundToLong

fun formatExecutionDuration(nanoseconds: Long): String {
    return when {
        nanoseconds < 1_000L -> "$nanoseconds ns"
        nanoseconds < 1_000_000L -> "${(nanoseconds / 1_000.0).roundToLong()} µs"
        nanoseconds < 1_000_000_000L -> "${(nanoseconds / 1_000_000.0).roundToLong()} ms"
        else -> "${(nanoseconds / 1_000_000_000.0 * 100.0).roundToLong() / 100.0} s"
    }
}
