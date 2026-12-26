package ee.schimke.composeai.data.render

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val ComposeRuntimeTracingAvailabilityTest by testSuite {
  test("detects compose runtime tracing when class is visible") {
    val loader = androidx.compose.runtime.tracing.ComposeRuntimeTracing::class.java.classLoader

    assertTrue(ComposeRuntimeTracingAvailability.isAvailable(loader))
  }

  test("reports unavailable when class loader cannot see tracing class") {
    val loader = object : ClassLoader(null) {}

    assertFalse(ComposeRuntimeTracingAvailability.isAvailable(loader))
  }
}
