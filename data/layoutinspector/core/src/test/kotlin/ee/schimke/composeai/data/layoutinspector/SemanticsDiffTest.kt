package ee.schimke.composeai.data.layoutinspector

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.protocol.SemanticsFieldChange
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val SemanticsDiffTest by testSuite {
  test("identical trees produce empty delta") {
    val tree = node(children = listOf(node(testTag = "submit", text = "Go")))
    assertTrue(SemanticsDiff.diff(tree, tree).isEmpty)
  }

  test("text change reports field change on same ref") {
    val base = node(children = listOf(node(testTag = "label", text = "Hello")))
    val head = node(children = listOf(node(testTag = "label", text = "Helloo")))
    val delta = SemanticsDiff.diff(base, head)

    assertTrue(delta.added.isEmpty())
    assertTrue(delta.removed.isEmpty())
    assertEquals(1, delta.changed.size)
    val change = delta.changed.single()
    assertEquals("r/tag:label", change.ref)
    assertEquals(1, change.changes.size)
    assertEquals(SemanticsFieldChange("text", "Hello", "Helloo"), change.changes.single())
  }

  test("added node is reported") {
    val base = node(children = listOf(node(testTag = "a")))
    val head = node(children = listOf(node(testTag = "a"), node(testTag = "b")))
    val delta = SemanticsDiff.diff(base, head)
    assertTrue(delta.changed.isEmpty())
    assertEquals(listOf("r/tag:b"), delta.added.map { it.ref })
  }

  test("removed node is reported") {
    val base = node(children = listOf(node(testTag = "a"), node(testTag = "b")))
    val head = node(children = listOf(node(testTag = "a")))
    val delta = SemanticsDiff.diff(base, head)
    assertEquals(listOf("r/tag:b"), delta.removed.map { it.ref })
  }

  test("lost content description is a field change") {
    val base = node(children = listOf(node(role = "Button", label = "Submit")))
    val head = node(children = listOf(node(role = "Button", label = null)))
    val change = SemanticsDiff.diff(base, head).changed.single()
    assertEquals(SemanticsFieldChange("label", "Submit", null), change.changes.single())
  }

  test("overflow flag flip is reported") {
    val base = node(children = listOf(node(testTag = "t", layoutTruncated = false)))
    val head = node(children = listOf(node(testTag = "t", layoutTruncated = true)))
    val change = SemanticsDiff.diff(base, head).changed.single()
    assertEquals("layoutTruncated", change.changes.single().field)
  }

  test("change carries anchor for human output") {
    val base = node(children = listOf(node(testTag = "submit", text = "Go")))
    val head = node(children = listOf(node(testTag = "submit", text = "Send")))
    assertEquals("tag:submit", SemanticsDiff.diff(base, head).changed.single().anchor)
  }

  test("leaving the frame is reported rather than pruned") {
    // Every drawing and targeting consumer of this tree skips a subtree that was measured and never
    // placed, because they answer "what is on the frame?". A diff answers "what changed?", so it
    // keeps the node and names the transition — pruning would report the most interesting thing
    // that can happen to a node as no change at all.
    val base = node(children = listOf(node(testTag = "row", text = "One")))
    val head = node(children = listOf(node(testTag = "row", text = "One", placed = false)))
    val change = SemanticsDiff.diff(base, head).changed.single()
    assertEquals("placed", change.changes.single().field)
    assertEquals("true", change.changes.single().from)
    assertEquals("false", change.changes.single().to)
  }

  test("works on raw unrefd trees") {
    // Nodes built without running SemanticsRefs (ref == null) still diff correctly.
    val base = node(children = listOf(node(testTag = "x", text = "1")))
    val head = node(children = listOf(node(testTag = "x", text = "2")))
    assertFalse(SemanticsDiff.diff(base, head).isEmpty)
  }
}

private fun node(
  role: String? = null,
  testTag: String? = null,
  text: String? = null,
  label: String? = null,
  clickable: Boolean = false,
  layoutTruncated: Boolean? = null,
  placed: Boolean = true,
  children: List<ComposeSemanticsNode> = emptyList(),
) =
  ComposeSemanticsNode(
    nodeId = "0",
    boundsInRoot = "0,0,10,10",
    role = role,
    testTag = testTag,
    text = text,
    label = label,
    clickable = clickable,
    placed = placed,
    textOverflow = layoutTruncated?.let { ComposeSemanticsTextOverflow(truncated = it) },
    children = children,
  )
