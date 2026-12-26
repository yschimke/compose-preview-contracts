package ee.schimke.composeai.daemon.protocol

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Round-trip tests for the binary `composestream/1` frame header. The header is what a future
 * WebSocket data plane (or a `.cstream1` fixture file) consumes — keeping it in lockstep with the
 * JSON-tunneled `streamFrame` notifications is the regression we care about.
 */
val StreamFrameHeaderTest by testSuite {
  test("pack then parse roundtrips every field") {
    val original =
      StreamFrameHeader(
        codec = StreamCodec.WEBP,
        seq = 12345L,
        ptsMillis = 67890L,
        widthPx = 480,
        heightPx = 800,
        keyframe = true,
        final = false,
        payloadLen = 4096,
      )
    val bytes = original.pack()
    assertEquals(StreamFrameHeader.HEADER_BYTES, bytes.size)
    val parsed = StreamFrameHeader.parse(bytes)
    assertEquals(original, parsed)
  }

  test("unchanged heartbeat uses codec null and zero payload") {
    val heartbeat =
      StreamFrameHeader(
        codec = null,
        seq = 7L,
        ptsMillis = 99L,
        widthPx = 100,
        heightPx = 200,
        keyframe = false,
        final = false,
        payloadLen = 0,
      )
    val parsed = StreamFrameHeader.parse(heartbeat.pack())
    assertNull(parsed.codec, "unchanged heartbeat must round-trip with codec=null")
    assertEquals(0, parsed.payloadLen)
  }

  test("final flag survives roundtrip") {
    val finalFrame =
      StreamFrameHeader(
        codec = null,
        seq = 99L,
        ptsMillis = 100L,
        widthPx = 0,
        heightPx = 0,
        keyframe = false,
        final = true,
        payloadLen = 0,
      )
    val parsed = StreamFrameHeader.parse(finalFrame.pack())
    assertTrue(parsed.final)
    assertFalse(parsed.keyframe)
  }

  test("encode to appends payload after header") {
    val payload = ByteArray(8) { (it + 1).toByte() }
    val header =
      StreamFrameHeader(
        codec = StreamCodec.PNG,
        seq = 1L,
        ptsMillis = 0L,
        widthPx = 1,
        heightPx = 1,
        keyframe = true,
        final = false,
        payloadLen = payload.size,
      )
    val combined = header.encodeTo(payload)
    assertEquals(StreamFrameHeader.HEADER_BYTES + payload.size, combined.size)
    val tail = combined.copyOfRange(StreamFrameHeader.HEADER_BYTES, combined.size)
    assertContentEquals(payload, tail)
    val parsedHeader = StreamFrameHeader.parse(combined)
    assertEquals(StreamCodec.PNG, parsedHeader.codec)
    assertEquals(payload.size, parsedHeader.payloadLen)
  }

  test("parse rejects bad magic byte") {
    val good =
      StreamFrameHeader(
          codec = StreamCodec.PNG,
          seq = 1L,
          ptsMillis = 0L,
          widthPx = 1,
          heightPx = 1,
          keyframe = false,
          final = false,
          payloadLen = 0,
        )
        .pack()
    good[0] = 0xAB.toByte()
    assertFailsWith<IllegalArgumentException> { StreamFrameHeader.parse(good) }
  }

  test("parse rejects unsupported version") {
    val good =
      StreamFrameHeader(
          codec = StreamCodec.PNG,
          seq = 1L,
          ptsMillis = 0L,
          widthPx = 1,
          heightPx = 1,
          keyframe = false,
          final = false,
          payloadLen = 0,
        )
        .pack()
    good[1] = 99
    assertFailsWith<IllegalArgumentException> { StreamFrameHeader.parse(good) }
  }

  test("parse rejects unknown codec byte") {
    val good =
      StreamFrameHeader(
          codec = StreamCodec.PNG,
          seq = 1L,
          ptsMillis = 0L,
          widthPx = 1,
          heightPx = 1,
          keyframe = false,
          final = false,
          payloadLen = 0,
        )
        .pack()
    // codec byte lives at offset 2 — see StreamFrameHeader doc.
    good[2] = 0x42
    assertFailsWith<IllegalArgumentException> { StreamFrameHeader.parse(good) }
  }

  test("construction rejects unchanged heartbeat with payload") {
    assertFailsWith<IllegalArgumentException> {
      StreamFrameHeader(
        codec = null,
        seq = 1L,
        ptsMillis = 0L,
        widthPx = 1,
        heightPx = 1,
        keyframe = false,
        final = false,
        payloadLen = 16,
      )
    }
  }

  test("parse rejects short buffer") {
    val short = ByteArray(5)
    assertFailsWith<IllegalArgumentException> { StreamFrameHeader.parse(short) }
  }

  test("encode to rejects payload size mismatch") {
    val header =
      StreamFrameHeader(
        codec = StreamCodec.PNG,
        seq = 1L,
        ptsMillis = 0L,
        widthPx = 1,
        heightPx = 1,
        keyframe = false,
        final = false,
        payloadLen = 4,
      )
    assertFailsWith<IllegalArgumentException> { header.encodeTo(ByteArray(5)) }
  }
}
