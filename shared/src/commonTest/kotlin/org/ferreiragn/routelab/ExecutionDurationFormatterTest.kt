package org.ferreiragn.routelab

import kotlin.test.Test
import kotlin.test.assertEquals
import org.ferreiragn.routelab.presentation.components.formatExecutionDuration

class ExecutionDurationFormatterTest {
    @Test
    fun formatsNanosecondsAndMicroseconds() {
        assertEquals("42 ns", formatExecutionDuration(42))
        assertEquals("2 µs", formatExecutionDuration(2_400))
    }

    @Test
    fun formatsMillisecondsAndSeconds() {
        assertEquals("12 ms", formatExecutionDuration(12_400_000))
        assertEquals("1.5 s", formatExecutionDuration(1_500_000_000))
    }
}
