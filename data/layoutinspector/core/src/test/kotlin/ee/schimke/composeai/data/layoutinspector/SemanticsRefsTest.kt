package ee.schimke.composeai.data.layoutinspector

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

val SemanticsRefsTest by testSuite {
  test("root gets root ref") {
    assertEquals("r", SemanticsRefs.assign(node()).ref)
  }

  test("test tag is the strongest anchor") {
    val root = node(children = listOf(node(testTag = "submit")))
    val child = SemanticsRefs.assign(root).children.single()
    assertEquals("r/tag:submit", child.ref)
  }

  test("role anchors when no test tag") {
    val root = node(children = listOf(node(role = "Button")))
    assertEquals("r/role:Button", SemanticsRefs.assign(root).children.single().ref)
  }

  test("generic anchor when no tag or role") {
    val root = node(children = listOf(node(text = "hi")))
    assertEquals("r/node", SemanticsRefs.assign(root).children.single().ref)
  }

  test("siblings sharing an anchor are indexed") {
    val root = node(children = listOf(node(role = "Button"), node(role = "Button")))
    val refs = SemanticsRefs.assign(root).children.map { it.ref }
    assertEquals(listOf("r/role:Button[0]", "r/role:Button[1]"), refs)
  }

  test("lone anchor is not indexed") {
    val root = node(children = listOf(node(role = "Button"), node(role = "Text")))
    val refs = SemanticsRefs.assign(root).children.map { it.ref }
    assertEquals(listOf("r/role:Button", "r/role:Text"), refs)
  }

  test("ref is content independent") {
    val before = SemanticsRefs.assign(node(children = listOf(node(testTag = "t", text = "Hello"))))
    val after = SemanticsRefs.assign(node(children = listOf(node(testTag = "t", text = "Goodbye"))))
    assertEquals(before.children.single().ref, after.children.single().ref)
  }

  test("changing test tag moves the ref") {
    val before = SemanticsRefs.assign(node(children = listOf(node(testTag = "a"))))
    val after = SemanticsRefs.assign(node(children = listOf(node(testTag = "b"))))
    assertNotEquals(before.children.single().ref, after.children.single().ref)
  }

  test("assignment is idempotent") {
    val once = SemanticsRefs.assign(node(children = listOf(node(role = "Button"))))
    val twice = SemanticsRefs.assign(once)
    assertEquals(once, twice)
  }

  test("path separators in tags are sanitised") {
    val root = node(children = listOf(node(testTag = "nav/home tab")))
    assertEquals("r/tag:nav_home_tab", SemanticsRefs.assign(root).children.single().ref)
  }

  test("payload density survives ref assignment") {
    // Ref assignment rebuilds the payload field by field, so a payload-level field it forgets is
    // dropped in silence — no type error, no failing decode, just an absent key downstream. The
    // density is the only thing that tells a consumer the node's px bounds and its dp tokens are
    // not in the same unit.
    val payload = ComposeSemanticsPayload(root = node(), density = 2f)
    assertEquals(2f, SemanticsRefs.assign(payload).density)
  }
}

private fun node(
  role: String? = null,
  testTag: String? = null,
  text: String? = null,
  children: List<ComposeSemanticsNode> = emptyList(),
) =
  ComposeSemanticsNode(
    nodeId = "0",
    boundsInRoot = "0,0,10,10",
    role = role,
    testTag = testTag,
    text = text,
    children = children,
  )
