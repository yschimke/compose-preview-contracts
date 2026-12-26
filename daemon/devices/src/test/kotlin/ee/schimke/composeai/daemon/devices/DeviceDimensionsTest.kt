package ee.schimke.composeai.daemon.devices

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val DeviceDimensionsTest by testSuite {
  test("known device ids resolve representative catalog entries") {
    assertEquals(
      DeviceDimensions.DeviceSpec(393, 851, 2.75f),
      DeviceDimensions.resolve("id:pixel_5"),
    )
    assertEquals(
      DeviceDimensions.DeviceSpec(841, 701, 2.625f),
      DeviceDimensions.resolve("id:pixel_fold"),
    )
    assertEquals(
      DeviceDimensions.DeviceSpec(192, 192, 2.0f, isRound = true),
      DeviceDimensions.resolve("id:wearos_small_round"),
    )
    assertEquals(
      DeviceDimensions.DeviceSpec(960, 540, 2.0f),
      DeviceDimensions.resolve("id:tv_1080p"),
    )
  }

  test("unknown device id falls through to default") {
    assertEquals(DeviceDimensions.DEFAULT, DeviceDimensions.resolve("id:typo_phone"))
  }

  test("null device returns default") {
    assertEquals(DeviceDimensions.DEFAULT, DeviceDimensions.resolve(null))
  }

  test("spec string parses dimensions and dpi") {
    assertEquals(
      DeviceDimensions.DeviceSpec(400, 800, 2.0f),
      DeviceDimensions.resolve("spec:width=400dp,height=800dp,dpi=320"),
    )
  }

  test("spec string landscape orientation resolves landscape geometry") {
    assertEquals(
      DeviceDimensions.DeviceSpec(800, 400, DeviceDimensions.DEFAULT_DENSITY),
      DeviceDimensions.resolve("spec:width=400dp,height=800dp,orientation=landscape"),
    )
  }

  test("spec string portrait orientation rotates a landscape spec") {
    // #3547, one layer earlier than the override lane: `orientation=portrait` used to be dropped
    // here (only `landscape` was handled), so `@PreviewScreenSizes`' own "Tablet" entry —
    // `spec:width=1280dp,height=800dp,dpi=240,orientation=portrait` — rendered landscape, pixel for
    // pixel identical to its "Tablet - Landscape" sibling.
    assertEquals(
      DeviceDimensions.DeviceSpec(800, 1280, 1.5f),
      DeviceDimensions.resolve("spec:width=1280dp,height=800dp,dpi=240,orientation=portrait"),
    )
  }

  test("spec string orientation is idempotent") {
    // "Make it look like this", not "flip it": a request the spec already satisfies is a no-op, in
    // both directions, so re-resolving the same string can never oscillate.
    assertEquals(
      DeviceDimensions.DeviceSpec(400, 800, DeviceDimensions.DEFAULT_DENSITY),
      DeviceDimensions.resolve("spec:width=400dp,height=800dp,orientation=portrait"),
    )
    assertEquals(
      DeviceDimensions.DeviceSpec(800, 400, DeviceDimensions.DEFAULT_DENSITY),
      DeviceDimensions.resolve("spec:width=800dp,height=400dp,orientation=landscape"),
    )
  }

  test("spec string square frame and unknown orientation never swap") {
    assertEquals(
      DeviceDimensions.DeviceSpec(227, 227, 2.0f, isRound = true),
      DeviceDimensions.resolve(
        "spec:width=227dp,height=227dp,dpi=320,isRound=true,orientation=portrait",
      ),
    )
    assertEquals(
      DeviceDimensions.DeviceSpec(400, 800, DeviceDimensions.DEFAULT_DENSITY),
      DeviceDimensions.resolve("spec:width=400dp,height=800dp,orientation=sideways"),
    )
  }

  test("spec string parent inherits catalog geometry") {
    // Studio's device picker writes `spec:parent=…` the moment you pick a device and change
    // anything about it. Unresolved, the picked device vanished into the 400×800 default.
    assertEquals(
      DeviceDimensions.resolve("id:pixel_tablet"),
      DeviceDimensions.resolve("spec:parent=pixel_tablet"),
    )
    assertEquals(
      DeviceDimensions.resolve("id:wearos_small_round"),
      DeviceDimensions.resolve("spec:parent=id:wearos_small_round"),
    )
  }

  test("spec string parent rotates and accepts overrides") {
    // The reported gesture — pick a tablet, then pick Portrait — as Studio spells it in an
    // annotation. Pixel Tablet is 1280×800dp @2.0×.
    assertEquals(
      DeviceDimensions.DeviceSpec(800, 1280, 2.0f),
      DeviceDimensions.resolve("spec:parent=pixel_tablet,orientation=portrait"),
    )
    // Restated terms outrank the parent; unstated ones still come from it.
    assertEquals(
      DeviceDimensions.DeviceSpec(1280, 600, 4.0f),
      DeviceDimensions.resolve("spec:parent=pixel_tablet,height=600dp,dpi=640"),
    )
  }

  test("spec string unknown parent falls back like a device id") {
    assertEquals(DeviceDimensions.DEFAULT, DeviceDimensions.resolve("spec:parent=typo_phone"))
    assertEquals(
      DeviceDimensions.DEFAULT_WEAR,
      DeviceDimensions.resolve("spec:parent=some_wear_thing"),
    )
  }

  test("spec string preserves is round parameter") {
    assertEquals(
      DeviceDimensions.DeviceSpec(227, 227, 2.0f, isRound = true),
      DeviceDimensions.resolve("spec:width=227dp,height=227dp,dpi=320,isRound=true"),
    )
  }

  test("spec string tolerates ignored cutout parameter") {
    assertEquals(
      DeviceDimensions.DeviceSpec(411, 914, DeviceDimensions.DEFAULT_DENSITY),
      DeviceDimensions.resolve("spec:width=411dp,height=914dp,dpi=420,cutout=corner"),
    )
  }

  test("spec string preserves shape round parameter") {
    assertEquals(
      DeviceDimensions.DeviceSpec(227, 227, 2.0f, isRound = true),
      DeviceDimensions.resolve("spec:width=227dp,height=227dp,dpi=320,Shape=ROUND"),
    )
  }

  test("spec string without dpi uses default density") {
    assertEquals(
      DeviceDimensions.DeviceSpec(400, 800, DeviceDimensions.DEFAULT_DENSITY),
      DeviceDimensions.resolve("spec:width=400,height=800"),
    )
  }

  test("unknown wear device uses wear default") {
    assertEquals(DeviceDimensions.DEFAULT_WEAR, DeviceDimensions.resolve("foo_wear_bar"))
  }

  test("explicit dimensions short circuit device string") {
    assertEquals(
      DeviceDimensions.DeviceSpec(200, 400, DeviceDimensions.DEFAULT_DENSITY),
      DeviceDimensions.resolve("id:pixel_5", widthDp = 200, heightDp = 400),
    )
  }

  test("known device ids contain representative categories") {
    val ids = DeviceDimensions.KNOWN_DEVICE_IDS

    assertFalse(ids.isEmpty())
    assertTrue(ids.contains("id:pixel_5"))
    assertTrue(ids.contains("id:wearos_small_round"))
    assertTrue(ids.contains("id:tv_1080p"))
    assertTrue(ids.contains("id:automotive_portrait"))
    assertTrue(ids.contains("id:xr_headset_device"))
  }
}
