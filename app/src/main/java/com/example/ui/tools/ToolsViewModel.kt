package com.example.ui.tools

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.CommerceRepository
import com.example.data.DemoAiPayload
import com.example.data.DemoToolsAiService
import com.example.data.TokenDebitResult
import com.example.data.ToolsAiService
import com.example.data.ToolsExportHelper
import com.example.data.ToolsPreferences
import com.example.data.local.ImageCreationEntity
import com.example.data.local.LibraryDatabase
import com.example.data.local.VideoCreationEntity
import com.example.model.CreativeToolSpec
import com.example.model.CreativeToolType
import com.example.model.DEFAULT_LOCAL_USER_ID
import com.example.model.TokenCatalog
import com.example.model.ToolCategory
import com.example.model.ToolEntitlementEvaluator
import com.example.model.ToolOutputType
import com.example.model.ToolWorkspaceMode
import com.example.model.ToolsCatalog
import com.example.ui.components.AppNotificationBus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ChatMessageItem(
  val id: String,
  val isUser: Boolean,
  val text: String,
)

data class ToolGeneratedResult(
  val id: String,
  val toolNumber: Int,
  val toolTitle: String,
  val promptUsed: String,
  val outputType: ToolOutputType,
  val workspaceMode: ToolWorkspaceMode,
  val sourceImageUri: String?,
  val extraImageUris: List<String>,
  val sourceVideoUri: String?,
  val sourceAudioUri: String?,
  val demoDrawableName: String,
  val payload: DemoAiPayload,
  val qrPayload: String? = null,
  val isDemoModeResult: Boolean,
  val createdAtEpochMs: Long,
)

data class ToolsUiState(
  val allTools: List<CreativeToolSpec> = ToolsCatalog.allTools,
  val filteredTools: List<CreativeToolSpec> = ToolsCatalog.allTools,
  val favoriteNumbers: Set<Int> = emptySet(),
  val searchQuery: String = "",
  val selectedCategory: ToolCategory = ToolCategory.ALL,
  val isRealAiConfigured: Boolean = false,
  val selectedTool: CreativeToolSpec? = null,
  val uploadedImageUri: String? = null,
  val uploadedMultipleImageUris: List<String> = emptyList(),
  val uploadedVideoUri: String? = null,
  val uploadedAudioUri: String? = null,
  val uploadedDocumentUri: String? = null,
  val uploadedDocumentSummary: String? = null,
  val promptInput: String = "",
  val intensitySlider: Float = 0.65f,
  val selectedLanguage: String = "English",
  val selectedVoice: String = "Warm Studio",
  val selectedCodeAction: String = "Generate",
  val chatMessages: List<ChatMessageItem> = emptyList(),
  val quizSelections: Map<Int, Int> = emptyMap(),
  val flippedFlashcards: Set<Int> = emptySet(),
  val selectedPlannerDay: Int = 0,
  val isGenerating: Boolean = false,
  val generationProgress: Float = 0f,
  val errorMessage: String? = null,
  val generatedResult: ToolGeneratedResult? = null,
  val isSavingToLibrary: Boolean = false,
  val isSavedToLibrary: Boolean = false,
  val unlockedToolNumbers: Set<Int> = ToolEntitlementEvaluator.PERMANENT_FREE_TOOL_NUMBERS,
  val availableTokens: Long = TokenCatalog.FREE_STARTER_TOKENS,
  val hasUnlimitedTokens: Boolean = false,
)

sealed interface ToolsEffect {
  data class ShowMessage(val message: String) : ToolsEffect
}

object ToolsFilterLogic {
  fun filterTools(
    tools: List<CreativeToolSpec>,
    favoriteNumbers: Set<Int>,
    category: ToolCategory,
    query: String,
  ): List<CreativeToolSpec> {
    val cleanQuery = query.trim().lowercase()
    return tools.asSequence()
      .map { spec -> spec.copy(isFavorite = spec.number in favoriteNumbers) }
      .filter { spec ->
        when (category) {
          ToolCategory.ALL -> true
          ToolCategory.FAVORITES -> spec.isFavorite
          else -> spec.category == category
        }
      }
      .filter { spec ->
        if (cleanQuery.isEmpty()) {
          true
        } else {
          spec.title.lowercase().contains(cleanQuery) ||
            spec.shortDescription.lowercase().contains(cleanQuery) ||
            spec.category.label.lowercase().contains(cleanQuery) ||
            spec.number.toString() == cleanQuery ||
            "#${spec.number}" == cleanQuery
        }
      }
      .toList()
  }
}

class ToolsViewModel(application: Application) : AndroidViewModel(application) {
  private val database = LibraryDatabase.getInstance(application)
  private val commerceRepository = CommerceRepository(database.commerceDao())
  private val toolsPrefs = ToolsPreferences(application)
  private val aiService: ToolsAiService = DemoToolsAiService()
  private val realAiConfigured = detectRealAiConfiguration(application) && aiService.isLiveBackendConfigured()

  private val _uiState = MutableStateFlow(createInitialState())
  val uiState: StateFlow<ToolsUiState> = _uiState.asStateFlow()

  private val _effects = MutableSharedFlow<ToolsEffect>()
  val effects: SharedFlow<ToolsEffect> = _effects.asSharedFlow()

  init {
    viewModelScope.launch {
      commerceRepository.observeToolEntitlements(DEFAULT_LOCAL_USER_ID).collect { entitlements ->
        val summary = ToolEntitlementEvaluator.evaluate(entitlements, System.currentTimeMillis())
        _uiState.update { it.copy(unlockedToolNumbers = summary.unlockedToolNumbers) }
      }
    }
    viewModelScope.launch {
      commerceRepository.observeTokenBalance(DEFAULT_LOCAL_USER_ID).collect { bal ->
        _uiState.update {
          it.copy(
            availableTokens = bal.availableTokens,
            hasUnlimitedTokens = bal.hasUnlimitedLifetime,
          )
        }
      }
    }
  }

  private fun createInitialState(): ToolsUiState {
    val favs = toolsPrefs.getFavoriteToolNumbers()
    val hydrated = ToolsCatalog.allTools.map { it.copy(isFavorite = it.number in favs) }
    return ToolsUiState(
      allTools = hydrated,
      filteredTools = hydrated,
      favoriteNumbers = favs,
      isRealAiConfigured = realAiConfigured,
    )
  }

  fun onSearchQueryChanged(query: String) {
    _uiState.update { state ->
      val filtered = ToolsFilterLogic.filterTools(
        tools = state.allTools,
        favoriteNumbers = state.favoriteNumbers,
        category = state.selectedCategory,
        query = query,
      )
      state.copy(searchQuery = query, filteredTools = filtered)
    }
  }

  fun onSelectCategory(category: ToolCategory) {
    _uiState.update { state ->
      val filtered = ToolsFilterLogic.filterTools(
        tools = state.allTools,
        favoriteNumbers = state.favoriteNumbers,
        category = category,
        query = state.searchQuery,
      )
      state.copy(selectedCategory = category, filteredTools = filtered)
    }
  }

  fun resetFilters() {
    _uiState.update { state ->
      val filtered = ToolsFilterLogic.filterTools(
        tools = state.allTools,
        favoriteNumbers = state.favoriteNumbers,
        category = ToolCategory.ALL,
        query = "",
      )
      state.copy(
        selectedCategory = ToolCategory.ALL,
        searchQuery = "",
        filteredTools = filtered,
      )
    }
  }

  fun toggleFavorite(toolNumber: Int) {
    val updatedFavs = toolsPrefs.toggleFavoriteTool(toolNumber)
    _uiState.update { state ->
      val hydrated = state.allTools.map { it.copy(isFavorite = it.number in updatedFavs) }
      val filtered = ToolsFilterLogic.filterTools(
        tools = hydrated,
        favoriteNumbers = updatedFavs,
        category = state.selectedCategory,
        query = state.searchQuery,
      )
      val updatedSelected = state.selectedTool?.let { sel ->
        sel.copy(isFavorite = sel.number in updatedFavs)
      }
      state.copy(
        allTools = hydrated,
        filteredTools = filtered,
        favoriteNumbers = updatedFavs,
        selectedTool = updatedSelected,
      )
    }
  }

  fun openTool(tool: CreativeToolSpec) {
    val currentFavs = _uiState.value.favoriteNumbers
    val hydratedTool = tool.copy(isFavorite = tool.number in currentFavs)
    val initialChat = if (tool.type == CreativeToolType.AI_CHAT_ASSISTANT) {
      listOf(
        ChatMessageItem(
          id = "welcome",
          isUser = false,
          text = "Hi! I am Biraj AI Chat Assistant (Demo Mode). Ask anything about design, coding, writing, or productivity.",
        ),
      )
    } else {
      emptyList()
    }
    _uiState.update {
      it.copy(
        selectedTool = hydratedTool,
        uploadedImageUri = null,
        uploadedMultipleImageUris = emptyList(),
        uploadedVideoUri = null,
        uploadedAudioUri = null,
        uploadedDocumentUri = null,
        uploadedDocumentSummary = null,
        promptInput = hydratedTool.samplePrompts.firstOrNull().orEmpty(),
        intensitySlider = 0.65f,
        selectedCodeAction = "Generate",
        chatMessages = initialChat,
        quizSelections = emptyMap(),
        flippedFlashcards = emptySet(),
        selectedPlannerDay = 0,
        isGenerating = false,
        generationProgress = 0f,
        errorMessage = null,
        generatedResult = null,
        isSavingToLibrary = false,
        isSavedToLibrary = false,
      )
    }
  }

  fun closeTool() {
    _uiState.update {
      it.copy(
        selectedTool = null,
        uploadedImageUri = null,
        uploadedMultipleImageUris = emptyList(),
        uploadedVideoUri = null,
        uploadedAudioUri = null,
        uploadedDocumentUri = null,
        uploadedDocumentSummary = null,
        promptInput = "",
        isGenerating = false,
        generationProgress = 0f,
        errorMessage = null,
        generatedResult = null,
        isSavingToLibrary = false,
        isSavedToLibrary = false,
      )
    }
  }

  fun onImageUploaded(uri: Uri) {
    _uiState.update {
      it.copy(uploadedImageUri = uri.toString(), errorMessage = null, isSavedToLibrary = false)
    }
  }

  fun onMultipleImagesUploaded(uris: List<Uri>) {
    _uiState.update {
      it.copy(
        uploadedMultipleImageUris = uris.map { u -> u.toString() },
        uploadedImageUri = uris.firstOrNull()?.toString() ?: it.uploadedImageUri,
        errorMessage = null,
        isSavedToLibrary = false,
      )
    }
  }

  fun onVideoUploaded(uri: Uri) {
    _uiState.update {
      it.copy(uploadedVideoUri = uri.toString(), errorMessage = null, isSavedToLibrary = false)
    }
  }

  fun onAudioUploaded(uri: Uri) {
    _uiState.update {
      it.copy(uploadedAudioUri = uri.toString(), errorMessage = null, isSavedToLibrary = false)
    }
  }

  fun onDocumentUploaded(uri: Uri) {
    viewModelScope.launch {
      val app = getApplication<Application>()
      val summary = withContext(Dispatchers.IO) {
        ToolsExportHelper.inspectUploadedDocument(app, uri)
      }
      _uiState.update {
        it.copy(
          uploadedDocumentUri = uri.toString(),
          uploadedDocumentSummary = summary,
          errorMessage = null,
          isSavedToLibrary = false,
        )
      }
    }
  }

  fun clearUploadedMedia() {
    _uiState.update {
      it.copy(
        uploadedImageUri = null,
        uploadedMultipleImageUris = emptyList(),
        uploadedVideoUri = null,
        uploadedAudioUri = null,
        uploadedDocumentUri = null,
        uploadedDocumentSummary = null,
      )
    }
  }

  fun onPromptChanged(prompt: String) {
    _uiState.update { it.copy(promptInput = prompt, errorMessage = null) }
  }

  fun applySamplePrompt(sample: String) {
    _uiState.update { it.copy(promptInput = sample, errorMessage = null) }
  }

  fun onIntensityChanged(value: Float) {
    _uiState.update { it.copy(intensitySlider = value.coerceIn(0f, 1f)) }
  }

  fun onLanguageSelected(language: String) {
    _uiState.update { it.copy(selectedLanguage = language) }
  }

  fun onVoiceSelected(voice: String) {
    _uiState.update { it.copy(selectedVoice = voice) }
  }

  fun onCodeActionSelected(action: String) {
    _uiState.update { it.copy(selectedCodeAction = action) }
  }

  fun onQuizOptionSelected(questionIndex: Int, optionIndex: Int) {
    _uiState.update { state ->
      state.copy(quizSelections = state.quizSelections + (questionIndex to optionIndex))
    }
  }

  fun onToggleFlashcard(cardIndex: Int) {
    _uiState.update { state ->
      val updated = state.flippedFlashcards.toMutableSet()
      if (!updated.add(cardIndex)) updated.remove(cardIndex)
      state.copy(flippedFlashcards = updated)
    }
  }

  fun onSelectPlannerDay(dayIndex: Int) {
    _uiState.update { it.copy(selectedPlannerDay = dayIndex.coerceIn(0, 6)) }
  }

  fun dismissError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  fun generate() {
    val state = _uiState.value
    val tool = state.selectedTool ?: return
    if (state.isGenerating) return

    val app = getApplication<Application>()
    if (tool.number !in state.unlockedToolNumbers) {
      val msg = "Tool #${tool.number} (${tool.title}) is locked. Unlock additional tools in the Tool Access Store."
      _uiState.update { it.copy(errorMessage = msg) }
      return
    }
    if (tool.requiresImageUpload && state.uploadedImageUri.isNullOrBlank() && state.uploadedMultipleImageUris.isEmpty()) {
      val msg = app.getString(R.string.tools_validation_image)
      _uiState.update { it.copy(errorMessage = msg) }
      return
    }
    if (tool.requiresVideoUpload && state.uploadedVideoUri.isNullOrBlank()) {
      val msg = app.getString(R.string.tools_validation_video)
      _uiState.update { it.copy(errorMessage = msg) }
      return
    }
    if (tool.requiresAudioUpload && state.uploadedAudioUri.isNullOrBlank()) {
      val msg = app.getString(R.string.tools_validation_audio)
      _uiState.update { it.copy(errorMessage = msg) }
      return
    }
    if (tool.requiresPrompt && state.promptInput.isBlank() && state.uploadedDocumentSummary.isNullOrBlank()) {
      val msg = app.getString(R.string.tools_validation_prompt)
      _uiState.update { it.copy(errorMessage = msg) }
      return
    }

    _uiState.update {
      it.copy(
        isGenerating = true,
        generationProgress = 0.15f,
        errorMessage = null,
        isSavedToLibrary = false,
      )
    }

    viewModelScope.launch {
      val tokenCost = ToolEntitlementEvaluator.tokenCostForTool(tool)
      val debit = commerceRepository.safeDeductTokensForToolUsage(
        userId = DEFAULT_LOCAL_USER_ID,
        toolNumber = tool.number,
        toolTitle = tool.title,
        cost = tokenCost,
        requireToolUnlocked = true,
      )
      if (debit is TokenDebitResult.InsufficientTokens) {
        val warnMsg = "Insufficient tokens (need ${debit.requiredTokens}, available ${debit.availableTokens}). Add tokens in Token Store."
        AppNotificationBus.postWarning(warnMsg)
        _uiState.update {
          it.copy(
            isGenerating = false,
            generationProgress = 0f,
            errorMessage = warnMsg,
          )
        }
        return@launch
      }
      if (debit is TokenDebitResult.Allowed) {
        AppNotificationBus.postTokenDeduction(
          costDeducted = debit.costDeducted,
          remainingBalance = debit.remainingBalance,
          unlimited = debit.unlimited,
          toolTitle = "#${tool.number} ${tool.title}",
        )
      }

      for (step in listOf(0.38f, 0.68f, 0.92f)) {
        delay(220)
        _uiState.update { it.copy(generationProgress = step) }
      }
      val latest = _uiState.value
      val currentTool = latest.selectedTool ?: return@launch
      val effectivePrompt = latest.promptInput.ifBlank {
        latest.uploadedDocumentSummary ?: currentTool.shortDescription
      }
      val payload = aiService.generateDemoOutput(
        tool = currentTool,
        prompt = effectivePrompt,
        targetLanguage = latest.selectedLanguage,
        voiceProfile = latest.selectedVoice,
        codeAction = latest.selectedCodeAction,
        uploadedDocSummary = latest.uploadedDocumentSummary,
      )
      val qrPayload = if (currentTool.type == CreativeToolType.AI_QR_CODE_MAKER) effectivePrompt else null

      val updatedChat = if (currentTool.type == CreativeToolType.AI_CHAT_ASSISTANT) {
        latest.chatMessages + listOf(
          ChatMessageItem("u_${System.currentTimeMillis()}", true, effectivePrompt),
          ChatMessageItem("a_${System.currentTimeMillis() + 1}", false, payload.textOutput),
        )
      } else {
        latest.chatMessages
      }

      val result = ToolGeneratedResult(
        id = "tool_res_${UUID.randomUUID()}",
        toolNumber = currentTool.number,
        toolTitle = currentTool.title,
        promptUsed = effectivePrompt,
        outputType = currentTool.outputType,
        workspaceMode = currentTool.workspaceMode,
        sourceImageUri = latest.uploadedImageUri,
        extraImageUris = latest.uploadedMultipleImageUris,
        sourceVideoUri = latest.uploadedVideoUri,
        sourceAudioUri = latest.uploadedAudioUri,
        demoDrawableName = currentTool.defaultDemoDrawable,
        payload = payload,
        qrPayload = qrPayload,
        isDemoModeResult = !latest.isRealAiConfigured,
        createdAtEpochMs = System.currentTimeMillis(),
      )
      _uiState.update {
        it.copy(
          isGenerating = false,
          generationProgress = 1f,
          generatedResult = result,
          chatMessages = updatedChat,
          quizSelections = emptyMap(),
          flippedFlashcards = emptySet(),
          promptInput = if (currentTool.type == CreativeToolType.AI_CHAT_ASSISTANT) "" else it.promptInput,
        )
      }
    }
  }

  fun copyGeneratedText() {
    val result = _uiState.value.generatedResult ?: return
    val textToCopy = when {
      result.payload.codeOutput.isNotBlank() -> result.payload.codeOutput
      result.payload.textOutput.isNotBlank() -> result.payload.textOutput
      result.payload.audioTranscript.isNotBlank() -> result.payload.audioTranscript
      else -> result.promptUsed
    }
    val app = getApplication<Application>()
    val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(result.toolTitle, textToCopy))
    viewModelScope.launch {
      _effects.emit(ToolsEffect.ShowMessage(app.getString(R.string.tools_copied)))
    }
  }

  fun exportPdf() {
    val result = _uiState.value.generatedResult ?: return
    val content = buildString {
      appendLine("${result.toolTitle} (#${result.toolNumber})")
      appendLine("Mode: ${if (result.isDemoModeResult) "Demo Preview" else "Live AI"}")
      appendLine()
      appendLine(result.payload.textOutput.ifBlank { result.promptUsed })
    }
    viewModelScope.launch {
      val app = getApplication<Application>()
      val exportRes = withContext(Dispatchers.IO) {
        ToolsExportHelper.exportTextAsPdf(app, result.toolTitle, content)
      }
      val msg = exportRes.fold(
        onSuccess = { file -> "${app.getString(R.string.tools_exported_file)}: $file" },
        onFailure = { app.getString(R.string.tools_export_failed) },
      )
      _effects.emit(ToolsEffect.ShowMessage(msg))
    }
  }

  fun downloadResult() {
    val result = _uiState.value.generatedResult ?: return
    viewModelScope.launch {
      val app = getApplication<Application>()
      val exportRes: Result<String> = withContext(Dispatchers.IO) {
        when (result.outputType) {
          ToolOutputType.IMAGE -> {
            val bitmap = ToolsExportHelper.loadResultBitmap(
              context = app,
              sourceUri = result.sourceImageUri,
              demoDrawableName = result.demoDrawableName,
              qrPayload = result.qrPayload,
            ) ?: error("No preview image available")
            ToolsExportHelper.exportBitmapToGallery(app, result.toolTitle, bitmap)
          }
          ToolOutputType.CODE -> {
            val ext = when (result.payload.codeLanguage) {
              "Python" -> "py"
              "HTML" -> "html"
              "SQL" -> "sql"
              else -> "kt"
            }
            ToolsExportHelper.exportPlainTextFile(app, result.toolTitle, ext, result.payload.codeOutput)
          }
          else -> {
            val text = result.payload.textOutput.ifBlank { result.payload.audioTranscript.ifBlank { result.promptUsed } }
            ToolsExportHelper.exportPlainTextFile(app, result.toolTitle, "txt", text)
          }
        }
      }
      val msg = exportRes.fold(
        onSuccess = { file ->
          if (result.outputType == ToolOutputType.IMAGE) {
            "${app.getString(R.string.snackbar_saved_device)} ($file)"
          } else {
            "${app.getString(R.string.tools_exported_file)}: $file"
          }
        },
        onFailure = { app.getString(R.string.tools_export_failed) },
      )
      _effects.emit(ToolsEffect.ShowMessage(msg))
    }
  }

  fun saveResultToLibrary() {
    val state = _uiState.value
    val result = state.generatedResult ?: return
    if (state.isSavingToLibrary || state.isSavedToLibrary) return

    _uiState.update { it.copy(isSavingToLibrary = true) }

    viewModelScope.launch {
      val app = getApplication<Application>()
      withContext(Dispatchers.IO) {
        val persistedLocalUri = result.sourceImageUri?.let { rawUri ->
          copyUriToInternalLibrary(app, Uri.parse(rawUri), "${result.id}.jpg") ?: rawUri
        }
        val drawableFallback = if (persistedLocalUri == null) result.demoDrawableName else null
        val modeTag = if (result.isDemoModeResult) "Demo Mode" else "AI"

        if (result.outputType == ToolOutputType.VIDEO) {
          database.videoCreationDao().insert(
            VideoCreationEntity(
              id = result.id,
              title = "#${result.toolNumber} ${result.toolTitle}",
              prompt = result.promptUsed,
              styleModel = "${result.toolTitle} · $modeTag",
              durationSeconds = 8,
              fps = 24,
              resolution = "1920 × 1080",
              thumbnailDrawableName = drawableFallback ?: result.demoDrawableName,
              localUri = persistedLocalUri,
              createdAtEpochMs = result.createdAtEpochMs,
              isFavorite = false,
              isDemoSample = result.isDemoModeResult,
              isSavedToDevice = false,
            ),
          )
        } else {
          val summaryNote = when (result.outputType) {
            ToolOutputType.CODE -> result.payload.codeOutput.take(240)
            ToolOutputType.AUDIO -> result.payload.audioTranscript.take(240)
            ToolOutputType.TEXT -> result.payload.textOutput.take(240)
            else -> result.promptUsed
          }
          database.imageCreationDao().insert(
            ImageCreationEntity(
              id = result.id,
              title = "#${result.toolNumber} ${result.toolTitle}",
              prompt = summaryNote.ifBlank { result.promptUsed },
              styleModel = "${result.toolTitle} · ${result.outputType.name} · $modeTag",
              aspectRatio = "3:4",
              resolution = if (result.outputType == ToolOutputType.IMAGE) "2048 × 2730" else result.outputType.name,
              drawableName = drawableFallback,
              localUri = persistedLocalUri,
              createdAtEpochMs = result.createdAtEpochMs,
              isFavorite = false,
              isDemoSample = result.isDemoModeResult,
              isSavedToDevice = false,
            ),
          )
        }
      }

      _uiState.update {
        it.copy(isSavingToLibrary = false, isSavedToLibrary = true)
      }
      _effects.emit(ToolsEffect.ShowMessage(app.getString(R.string.tools_snackbar_saved)))
    }
  }

  private fun copyUriToInternalLibrary(
    context: Application,
    uri: Uri,
    fileName: String,
  ): String? {
    return runCatching {
      val dir = File(context.filesDir, "library_media").apply { mkdirs() }
      val dest = File(dir, fileName)
      context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(dest).use { output -> input.copyTo(output) }
      }
      Uri.fromFile(dest).toString()
    }.getOrNull()
  }

  private fun detectRealAiConfiguration(context: Application): Boolean {
    val googleAppIdRes = context.resources.getIdentifier("google_app_id", "string", context.packageName)
    return googleAppIdRes != 0
  }
}
