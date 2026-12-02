package com.example.data

import com.example.model.CreativeToolSpec
import com.example.model.CreativeToolType
import com.example.model.ToolWorkspaceMode

data class QuizQuestionItem(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
)

data class FlashcardItem(
  val front: String,
  val back: String,
)

data class MindMapBranch(
  val title: String,
  val children: List<String>,
)

data class PlannerSlot(
  val timeRange: String,
  val title: String,
  val focusTag: String,
)

data class DemoAiPayload(
  val textOutput: String = "",
  val codeOutput: String = "",
  val codeLanguage: String = "Kotlin",
  val audioTranscript: String = "",
  val quizQuestions: List<QuizQuestionItem> = emptyList(),
  val flashcards: List<FlashcardItem> = emptyList(),
  val mindMapBranches: List<MindMapBranch> = emptyList(),
  val plannerSlots: List<PlannerSlot> = emptyList(),
)

interface ToolsAiService {
  fun isLiveBackendConfigured(): Boolean
  fun generateDemoOutput(
    tool: CreativeToolSpec,
    prompt: String,
    targetLanguage: String,
    voiceProfile: String,
    codeAction: String,
    uploadedDocSummary: String?,
  ): DemoAiPayload
}

class DemoToolsAiService : ToolsAiService {
  override fun isLiveBackendConfigured(): Boolean = false

  override fun generateDemoOutput(
    tool: CreativeToolSpec,
    prompt: String,
    targetLanguage: String,
    voiceProfile: String,
    codeAction: String,
    uploadedDocSummary: String?,
  ): DemoAiPayload {
    val cleanPrompt = prompt.ifBlank { tool.shortDescription }

    return when (tool.workspaceMode) {
      ToolWorkspaceMode.AUDIO_STUDIO -> {
        val transcript = buildString {
          appendLine("[DEMO AUDIO PREVIEW — Connect Firebase AI / Audio Backend for live synthesis]")
          appendLine("Tool: ${tool.title} | Language: $targetLanguage | Voice: $voiceProfile")
          appendLine()
          when (tool.type) {
            CreativeToolType.AI_SPEECH_TO_TEXT -> {
              appendLine("00:00 — Speaker 1: \"Welcome to Biraj AI Studio demo transcription.\"")
              appendLine("00:04 — Speaker 1: \"Audio clarity and speaker segmentation preview active.\"")
            }
            CreativeToolType.AI_AUDIO_TRANSLATOR -> {
              appendLine("Translated ($targetLanguage): \"$cleanPrompt\"")
              appendLine("Tap Play below to hear on-device voice synthesis preview.")
            }
            CreativeToolType.AI_PODCAST_MAKER -> {
              appendLine("Host A: Today we are exploring $cleanPrompt.")
              appendLine("Host B: Notice how structured audio cues elevate creator storytelling.")
            }
            else -> {
              appendLine("Preview Script / Cue: $cleanPrompt")
              appendLine("Tap Play to audition the audio preview.")
            }
          }
        }
        DemoAiPayload(audioTranscript = transcript, textOutput = transcript)
      }

      ToolWorkspaceMode.WRITING_DOCUMENT -> {
        val docText = buildWritingDemo(tool, cleanPrompt, targetLanguage, uploadedDocSummary)
        DemoAiPayload(textOutput = docText)
      }

      ToolWorkspaceMode.CODE_STUDIO -> {
        val (lang, code) = buildCodeDemo(tool, cleanPrompt, codeAction)
        DemoAiPayload(codeOutput = code, codeLanguage = lang)
      }

      ToolWorkspaceMode.STUDY_WORKSPACE -> {
        when (tool.type) {
          CreativeToolType.AI_QUIZ_MAKER -> DemoAiPayload(
            textOutput = "[DEMO QUIZ] Topic: $cleanPrompt",
            quizQuestions = listOf(
              QuizQuestionItem(
                question = "Which principle best supports clean separation in \"$cleanPrompt\"?",
                options = listOf(
                  "Unidirectional state flow with single source of truth",
                  "Mutating global variables from UI layouts",
                  "Blocking the main thread for network calls",
                  "Hardcoding duplicate state across screens",
                ),
                correctIndex = 0,
              ),
              QuizQuestionItem(
                question = "What improves perceived responsiveness during async tasks?",
                options = listOf(
                  "Immediate loading feedback and non-blocking coroutines",
                  "Disabling all touch feedback permanently",
                  "Ignoring exceptions silently",
                  "Running heavy loops on UI thread",
                ),
                correctIndex = 0,
              ),
              QuizQuestionItem(
                question = "Why keep demo functionality clearly labeled?",
                options = listOf(
                  "So users never confuse sample previews with live AI inference",
                  "To hide missing configuration",
                  "To slow down rendering",
                  "To remove user controls",
                ),
                correctIndex = 0,
              ),
            ),
          )

          CreativeToolType.AI_FLASHCARD_MAKER -> DemoAiPayload(
            textOutput = "[DEMO FLASHCARDS] Deck: $cleanPrompt",
            flashcards = listOf(
              FlashcardItem("Core Concept: $cleanPrompt", "Tap to review key definition and practical studio application."),
              FlashcardItem("Key Contrast & Lighting Rule", "Balance dominant dark values (70%) with crisp gold/purple focal accents (30%)."),
              FlashcardItem("Active Recall Tip", "Test yourself before flipping to reinforce memory pathways."),
            ),
          )

          CreativeToolType.AI_MIND_MAP_MAKER -> DemoAiPayload(
            textOutput = "[DEMO MIND MAP] Root: $cleanPrompt",
            mindMapBranches = listOf(
              MindMapBranch("1. Vision & Core", listOf("Target Audience", "Core Problem", "Unique Value")),
              MindMapBranch("2. Craft & Design", listOf("Visual Identity", "User Flow", "Accessibility")),
              MindMapBranch("3. Launch & Growth", listOf("Demo Showcase", "Feedback Loop", "Iteration")),
            ),
          )

          CreativeToolType.AI_PLANNER -> DemoAiPayload(
            textOutput = "[DEMO SCHEDULE] Focus: $cleanPrompt",
            plannerSlots = listOf(
              PlannerSlot("09:00 – 10:00", "Deep Focus Block", cleanPrompt.take(36)),
              PlannerSlot("10:15 – 11:15", "Practice & Build", "Hands-on creation"),
              PlannerSlot("11:30 – 12:00", "Review & Export", "Summarize key notes"),
            ),
          )

          else -> DemoAiPayload(
            textOutput = buildStudyDemo(tool, cleanPrompt, uploadedDocSummary),
          )
        }
      }

      ToolWorkspaceMode.BUSINESS_SMART -> {
        DemoAiPayload(textOutput = buildBusinessDemo(tool, cleanPrompt))
      }

      else -> DemoAiPayload(
        textOutput = "[DEMO MODE] ${tool.title} preview generated for: $cleanPrompt",
      )
    }
  }

  private fun buildWritingDemo(
    tool: CreativeToolSpec,
    prompt: String,
    language: String,
    docSummary: String?,
  ): String = buildString {
    appendLine("[DEMO PREVIEW — Enable Firebase AI Logic for live Gemini writing]")
    appendLine("Tool: ${tool.title} | Language: $language")
    if (!docSummary.isNullOrBlank()) {
      appendLine("Document Context: $docSummary")
    }
    appendLine("----------------------------------------")
    when (tool.type) {
      CreativeToolType.AI_RESUME_MAKER -> {
        appendLine("CURRICULUM VITAE (DEMO TEMPLATE)")
        appendLine("Focus: $prompt")
        appendLine()
        appendLine("SUMMARY")
        appendLine("Results-driven creator specializing in $prompt with clean architecture and polished UX.")
        appendLine()
        appendLine("CORE COMPETENCIES")
        appendLine("• Product Craft & Systems Design")
        appendLine("• Cross-functional Delivery & Performance")
      }
      CreativeToolType.AI_PRESENTATION_MAKER -> {
        appendLine("SLIDE 1: Vision — $prompt")
        appendLine("SLIDE 2: Problem & Opportunity")
        appendLine("SLIDE 3: Solution Architecture & Demo")
        appendLine("SLIDE 4: Roadmap & Next Steps")
      }
      CreativeToolType.AI_GRAMMAR_CHECKER -> {
        appendLine("Corrected Preview:")
        appendLine(prompt.replaceFirstChar { it.uppercase() }.trimEnd('.') + ".")
        appendLine()
        appendLine("Notes: Checked capitalization, sentence flow, and punctuation (Demo Mode).")
      }
      CreativeToolType.AI_TRANSLATOR -> {
        appendLine("Target Language ($language) Demo Output:")
        appendLine("[$language Preview] $prompt")
      }
      else -> {
        appendLine(prompt.replaceFirstChar { it.uppercase() })
        appendLine()
        appendLine("Key Highlights:")
        appendLine("1. Structured clarity tailored for readers.")
        appendLine("2. Ready to copy or export directly as a PDF document.")
      }
    }
  }

  private fun buildCodeDemo(
    tool: CreativeToolSpec,
    prompt: String,
    action: String,
  ): Pair<String, String> {
    val lang = when (tool.type) {
      CreativeToolType.AI_PYTHON_ASSISTANT -> "Python"
      CreativeToolType.AI_HTML_GENERATOR, CreativeToolType.AI_WEBSITE_BUILDER -> "HTML"
      CreativeToolType.AI_DATABASE_DESIGNER -> "SQL"
      else -> "Kotlin"
    }
    val code = when (lang) {
      "Python" -> """
        # [DEMO MODE - $action] Prompt: $prompt
        from dataclasses import dataclass

        @dataclass
        class StudioItem:
            title: str
            is_demo: bool = True

        def process_task(prompt: str) -> StudioItem:
            # Sample safe non-executing scaffold
            return StudioItem(title=prompt.strip() or "Untitled")
      """.trimIndent()

      "HTML" -> """
        <!-- [DEMO MODE - $action] $prompt -->
        <section class="biraj-hero">
          <span class="badge">BIRAJ AI STUDIO</span>
          <h1>Imagine. Create. Inspire.</h1>
          <p>$prompt</p>
          <button class="cta-gold">Get Started</button>
        </section>
      """.trimIndent()

      "SQL" -> """
        -- [DEMO MODE - $action] $prompt
        CREATE TABLE IF NOT EXISTS creative_projects (
          id TEXT PRIMARY KEY,
          title TEXT NOT NULL,
          category TEXT NOT NULL,
          is_favorite INTEGER NOT NULL DEFAULT 0,
          created_at INTEGER NOT NULL
        );
        CREATE INDEX idx_projects_created ON creative_projects(created_at DESC);
      """.trimIndent()

      else -> """
        // [DEMO MODE - $action] $prompt
        data class StudioPreviewState(
            val title: String,
            val isDemoMode: Boolean = true,
            val action: String = "$action",
        )

        fun buildSafePreview(input: String): StudioPreviewState {
            return StudioPreviewState(
                title = input.trim().ifEmpty { "Biraj Studio Sample" }
            )
        }
      """.trimIndent()
    }
    return lang to code
  }

  private fun buildStudyDemo(
    tool: CreativeToolSpec,
    prompt: String,
    docSummary: String?,
  ): String = buildString {
    appendLine("[DEMO STUDY OUTPUT — Connect Firebase AI Logic for live Gemini tutoring]")
    if (!docSummary.isNullOrBlank()) {
      appendLine("Uploaded Document: $docSummary")
      appendLine()
    }
    when (tool.type) {
      CreativeToolType.AI_MATH_SOLVER -> {
        appendLine("Problem: $prompt")
        appendLine("Step 1: Identify coefficients and simplify terms cleanly.")
        appendLine("Step 2: Isolate the unknown variable using balanced operations.")
        appendLine("Step 3: Verify solution by substituting back into the original equation.")
      }
      else -> {
        appendLine("Topic: $prompt")
        appendLine()
        appendLine("• Core Summary: Structured breakdown for rapid retention.")
        appendLine("• Key Takeaway: Connect concepts to practical examples.")
      }
    }
  }

  private fun buildBusinessDemo(
    tool: CreativeToolSpec,
    prompt: String,
  ): String = buildString {
    appendLine("[DEMO OUTPUT — Connect Firebase AI Logic for live Gemini generation]")
    appendLine("Tool: ${tool.title}")
    appendLine("----------------------------------------")
    when (tool.type) {
      CreativeToolType.AI_HASHTAG_GENERATOR -> {
        appendLine("#BirajAIStudio #AICreator #DigitalArt #MobileDesign #CreativeTools #DarkModeUI #AIArtCommunity #DesignInspiration")
      }
      CreativeToolType.AI_IMAGE_TO_TEXT -> {
        appendLine("Extracted Text Preview (Demo Mode):")
        appendLine("• Detected Header: BIRAJ AI STUDIO")
        appendLine("• Context Note: $prompt")
      }
      CreativeToolType.AI_CHAT_ASSISTANT -> {
        appendLine("Demo Assistant: Great question on \"$prompt\"! In Demo Mode I can outline steps and templates; enable Firebase AI Logic for live Gemini answers.")
      }
      else -> {
        appendLine("Brief: $prompt")
        appendLine()
        appendLine("1. Value Proposition: Clear, memorable, outcome-focused messaging.")
        appendLine("2. Call to Action: Start creating in seconds with Biraj AI Studio.")
      }
    }
  }
}
