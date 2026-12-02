package com.example

import com.example.data.DemoToolsAiService
import com.example.model.CreativeToolType
import com.example.model.ToolCategory
import com.example.model.ToolOutputType
import com.example.model.ToolsCatalog
import com.example.ui.tools.ToolsFilterLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolsStateUnitTest {
  @Test
  fun `catalog defines all 100 numbered creative tools uniquely`() {
    val tools = ToolsCatalog.allTools
    assertEquals(100, tools.size)
    assertEquals((1..100).toList(), tools.map { it.number })
    assertEquals(CreativeToolType.entries.toSet(), tools.map { it.type }.toSet())
    assertEquals(100, tools.map { it.title }.toSet().size)
  }

  @Test
  fun `tools 1 to 10 preserve exact names and capabilities`() {
    val byNumber = ToolsCatalog.allTools.associateBy { it.number }
    assertEquals("AI Image Generator", byNumber.getValue(1).title)
    assertEquals("AI Video Generator", byNumber.getValue(2).title)
    assertEquals("Image to Video", byNumber.getValue(3).title)
    assertEquals("AI Photo Enhancer", byNumber.getValue(4).title)
    assertEquals("Background Remover", byNumber.getValue(5).title)
    assertEquals("Background Changer", byNumber.getValue(6).title)
    assertEquals("Photo Restoration", byNumber.getValue(7).title)
    assertEquals("AI Anime Maker", byNumber.getValue(8).title)
    assertEquals("AI 3D Art Maker", byNumber.getValue(9).title)
    assertEquals("AI Portrait Maker", byNumber.getValue(10).title)

    assertFalse(byNumber.getValue(1).requiresImageUpload)
    assertEquals(ToolOutputType.VIDEO, byNumber.getValue(2).outputType)
    assertTrue(byNumber.getValue(3).requiresImageUpload)
    assertFalse(byNumber.getValue(5).requiresPrompt)
  }

  @Test
  fun `tools 11 to 100 match expected boundary titles and categories`() {
    val byNumber = ToolsCatalog.allTools.associateBy { it.number }
    assertEquals("AI Face Swap", byNumber.getValue(11).title)
    assertEquals("AI Product Photo Maker", byNumber.getValue(20).title)
    assertEquals("AI Tattoo Designer", byNumber.getValue(21).title)
    assertEquals("AI Greeting Card Maker", byNumber.getValue(30).title)
    assertEquals("AI Photo Colorizer", byNumber.getValue(31).title)
    assertEquals("AI Photo Collage Maker", byNumber.getValue(40).title)
    assertEquals("AI Video Background Remover", byNumber.getValue(41).title)
    assertEquals("AI Outro Maker", byNumber.getValue(50).title)
    assertEquals("AI Text to Speech", byNumber.getValue(51).title)
    assertEquals("AI Podcast Maker", byNumber.getValue(60).title)
    assertEquals("AI Writing Assistant", byNumber.getValue(61).title)
    assertEquals("AI Grammar Checker", byNumber.getValue(70).title)
    assertEquals("AI Code Generator", byNumber.getValue(71).title)
    assertEquals("AI API Assistant", byNumber.getValue(80).title)
    assertEquals("AI Study Assistant", byNumber.getValue(81).title)
    assertEquals("AI Idea Generator", byNumber.getValue(90).title)
    assertEquals("AI Business Planner", byNumber.getValue(91).title)
    assertEquals("AI Smart Creator", byNumber.getValue(100).title)
  }

  @Test
  fun `search category and favorites filtering work accurately`() {
    val all = ToolsCatalog.allTools
    val favOnly = ToolsFilterLogic.filterTools(
      tools = all,
      favoriteNumbers = setOf(1, 51, 99),
      category = ToolCategory.FAVORITES,
      query = "",
    )
    assertEquals(listOf(1, 51, 99), favOnly.map { it.number })

    val numberLookup = ToolsFilterLogic.filterTools(
      tools = all,
      favoriteNumbers = emptySet(),
      category = ToolCategory.ALL,
      query = "#76",
    )
    assertEquals(1, numberLookup.size)
    assertEquals("AI Bug Fixer", numberLookup.first().title)

    val audioFiltered = ToolsFilterLogic.filterTools(
      tools = all,
      favoriteNumbers = emptySet(),
      category = ToolCategory.AUDIO,
      query = "Podcast",
    )
    assertEquals(listOf(60), audioFiltered.map { it.number })
  }

  @Test
  fun `demo ai service clearly marks demo mode and generates structured outputs`() {
    val service = DemoToolsAiService()
    assertFalse(service.isLiveBackendConfigured())

    val quizTool = ToolsCatalog.allTools.first { it.number == 83 }
    val quizPayload = service.generateDemoOutput(quizTool, "Jetpack Compose", "English", "Warm Studio", "Generate", null)
    assertTrue(quizPayload.quizQuestions.isNotEmpty())
    assertTrue(quizPayload.textOutput.contains("DEMO"))

    val codeTool = ToolsCatalog.allTools.first { it.number == 75 }
    val codePayload = service.generateDemoOutput(codeTool, "Sort items", "English", "Warm Studio", "Explain", null)
    assertEquals("Python", codePayload.codeLanguage)
    assertTrue(codePayload.codeOutput.contains("DEMO MODE"))
  }
}
