package ee.schimke.composeai.data.render.pipeline

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.protocol.ExtractionSpec
import ee.schimke.composeai.daemon.protocol.PipelineCapability
import ee.schimke.composeai.daemon.protocol.PipelineStepTrait
import ee.schimke.composeai.daemon.protocol.PreviewPipelineStep
import ee.schimke.composeai.daemon.protocol.SamplingPolicy
import kotlin.test.assertEquals
import kotlin.test.assertTrue

val PreviewPipelineValidatorTest by testSuite {
  test("valid scroll gif with device clip and a11y overlay") {
    val plan =
      PreviewPipelinePlan(
        listOf(
          PreviewPipelineStep(
            id = "scroll-gif",
            traits = setOf(PipelineStepTrait.ScenarioDriver),
            provides =
              setOf(
                PipelineCapability.Frames,
                PipelineCapability.MultipleFrames,
                PipelineCapability.ScrollState,
                PipelineCapability.DeviceGeometry,
                PipelineCapability.SemanticsSnapshot,
                PipelineCapability.ImageArtifact,
              ),
          ),
          PreviewPipelineStep(
            id = "device-clip",
            traits = setOf(PipelineStepTrait.FrameProcessor),
            requires = setOf(PipelineCapability.DeviceGeometry, PipelineCapability.ImageArtifact),
            provides = setOf(PipelineCapability.DeviceClip, PipelineCapability.ImageArtifact),
          ),
          PreviewPipelineStep(
            id = "a11y-each-frame",
            traits = setOf(PipelineStepTrait.DataExtractor),
            provides =
              setOf(PipelineCapability.SemanticsSnapshot, PipelineCapability.AccessibilityFindings),
            extraction =
              ExtractionSpec(
                kind = "a11y/atf",
                sampling = SamplingPolicy.EachFrame,
                requiresImage = true,
                requiresSemantics = true,
              ),
          ),
          PreviewPipelineStep(
            id = "a11y-overlay",
            traits = setOf(PipelineStepTrait.FrameProcessor),
            requires =
              setOf(
                PipelineCapability.ImageArtifact,
                PipelineCapability.AccessibilityFindings,
                PipelineCapability.DeviceGeometry,
              ),
            provides = setOf(PipelineCapability.ImageArtifact),
          ),
          PreviewPipelineStep(
            id = "gif-encoder",
            traits = setOf(PipelineStepTrait.Encoder),
            requires = setOf(PipelineCapability.MultipleFrames, PipelineCapability.ImageArtifact),
            provides = setOf(PipelineCapability.AnimatedArtifact),
          ),
        ),
      )

    assertTrue(PreviewPipelineValidator.validate(plan).isEmpty())
  }

  test("rejects multiple interactive drivers") {
    val errors =
      PreviewPipelineValidator.validate(
        PreviewPipelinePlan(
          listOf(
            PreviewPipelineStep(
              id = "interactive-session",
              traits = setOf(PipelineStepTrait.InteractiveDriver),
            ),
            PreviewPipelineStep(
              id = "scripted-touch",
              traits = setOf(PipelineStepTrait.InteractiveDriver),
            ),
          ),
        ),
      )

    assertEquals(listOf("MultipleInteractiveDrivers"), errors.map { it.code })
  }

  test("rejects two scenario drivers") {
    val errors =
      PreviewPipelineValidator.validate(
        PreviewPipelinePlan(
          listOf(
            PreviewPipelineStep(id = "scroll", traits = setOf(PipelineStepTrait.ScenarioDriver)),
            PreviewPipelineStep(id = "animation", traits = setOf(PipelineStepTrait.ScenarioDriver)),
          ),
        ),
      )

    assertEquals(listOf("MultipleScenarioDrivers"), errors.map { it.code })
  }

  test("rejects missing overlay inputs") {
    val errors =
      PreviewPipelineValidator.validate(
        PreviewPipelinePlan(
          listOf(
            PreviewPipelineStep(
              id = "a11y-overlay",
              traits = setOf(PipelineStepTrait.FrameProcessor),
              requires =
                setOf(PipelineCapability.AccessibilityFindings, PipelineCapability.DeviceGeometry),
            ),
          ),
        ),
      )

    assertEquals(listOf("MissingCapability"), errors.map { it.code })
  }

  test("rejects processor before its inputs exist") {
    val errors =
      PreviewPipelineValidator.validate(
        PreviewPipelinePlan(
          listOf(
            PreviewPipelineStep(
              id = "a11y-overlay",
              traits = setOf(PipelineStepTrait.FrameProcessor),
              requires = setOf(PipelineCapability.AccessibilityFindings),
            ),
            PreviewPipelineStep(
              id = "a11y-extract",
              traits = setOf(PipelineStepTrait.DataExtractor),
              provides = setOf(PipelineCapability.AccessibilityFindings),
            ),
          ),
        ),
      )

    assertEquals(listOf("MissingCapability"), errors.map { it.code })
  }

  test("rejects each frame extractor without frames") {
    val errors =
      PreviewPipelineValidator.validate(
        PreviewPipelinePlan(
          steps =
            listOf(
              PreviewPipelineStep(
                id = "strings",
                traits = setOf(PipelineStepTrait.DataExtractor),
                extraction =
                  ExtractionSpec(
                    kind = "text/strings",
                    sampling = SamplingPolicy.EachFrame,
                    requiresImage = true,
                  ),
              ),
            ),
          initialCapabilities = setOf(PipelineCapability.ImageArtifact),
        ),
      )

    assertEquals(listOf("EachFrameExtractionRequiresFrames"), errors.map { it.code })
  }
}
