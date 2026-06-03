package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.ContentPart
import com.example.api.ContentUnit
import com.example.api.GeneratedPrompt
import com.example.api.GeneratedPromptList
import com.example.api.GeminiRequest
import com.example.api.GenerationConfig
import com.example.api.RetrofitClient
import com.example.data.PromptDatabase
import com.example.data.PromptRepository
import com.example.data.SavedPrompt
import com.example.data.SeedanceData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface GeneratorUiState {
    object Idle : GeneratorUiState
    data class Loading(val message: String) : GeneratorUiState
    data class Success(val prompts: List<GeneratedPrompt>) : GeneratorUiState
    data class Error(val message: String) : GeneratorUiState
}

class PromptViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PromptDatabase.getDatabase(application)
    private val repository = PromptRepository(database.savedPromptDao())

    // UI Input parameters
    var subject by mutableStateOf("")
    var selectedCategory by mutableStateOf("Video & Dance")
    var selectedStyle by mutableStateOf("Studio Ghibli Magic")
    var selectedMotion by mutableStateOf("Cinematic Orbit")
    var selectedAspect by mutableStateOf("9:16")
    var selectedLighting by mutableStateOf("Volumetric Sunlight")

    // UI State for Generation Results
    private val _uiState = MutableStateFlow<GeneratorUiState>(GeneratorUiState.Idle)
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    // Database flow of collections
    val savedPrompts: StateFlow<List<SavedPrompt>> = repository.allSavedPrompts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Check if Gemini API KEY exists and is valid
    val isApiKeyAvailable: Boolean
        get() {
            val key = BuildConfig.GEMINI_API_KEY
            return key.isNotBlank() && key != "MY_GEMINI_API_KEY" && !key.contains("PLACEHOLDER")
        }

    fun generatePrompt(useAI: Boolean) {
        viewModelScope.launch {
            if (useAI && isApiKeyAvailable) {
                generateUsingGemini()
            } else {
                generateUsingOfflineTemplate()
            }
        }
    }

    private suspend fun generateUsingOfflineTemplate() {
        _uiState.value = GeneratorUiState.Loading("Sedang merangkai prompt offline...")
        withContext(Dispatchers.Default) {
            try {
                val (pos, neg) = SeedanceData.buildOfflinePrompt(
                    subject = subject,
                    category = selectedCategory,
                    style = selectedStyle,
                    motion = selectedMotion,
                    aspect = selectedAspect,
                    lighting = selectedLighting
                )

                // Produce single offline item styled like the online outputs
                val offlineItem = GeneratedPrompt(
                    type = "Smart Template (Offline Mode)",
                    positive = pos,
                    negative = neg,
                    aspectRatio = selectedAspect,
                    motionTags = selectedMotion,
                    explanationId = "Tepat dijalankan tanpa koneksi internet. Menggunakan modifier visual premium."
                )

                _uiState.value = GeneratorUiState.Success(listOf(offlineItem))
            } catch (e: Exception) {
                _uiState.value = GeneratorUiState.Error("Gagal merangkai template lokal: ${e.localizedMessage}")
            }
        }
    }

    private suspend fun generateUsingGemini() = withContext(Dispatchers.IO) {
        _uiState.value = GeneratorUiState.Loading("Menghubungkan ke Gemini AI...")
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            
            // Craft explicit instructions with selected configurations
            val promptText = """
                Aplikasi: Seedance AI Prompt Generator.
                
                Input Pengguna:
                - Subjek/Aktivitas Utama: "$subject"
                - Kategori Output: "$selectedCategory"
                - Tema Estetika: "$selectedStyle"
                - Gerakan Kamera (Motion): "$selectedMotion"
                - Pencahayaan (Lighting): "$selectedLighting"
                - Rasio Gambar (Aspect): "$selectedAspect"
                
                Instruksi khusus:
                Terjemahkan subjek penciptaan di atas jika ditulis dalam bahasa non-English, perluas secara detail dan buatkan 3 ragam variasi prompt generator yang unik dalam bahasa inggris yang sangat puitis dan akurat agar bisa langsung disalin tempel ke Seedance AI Video/Anime.
            """.trimIndent()

            val request = GeminiRequest(
                contents = listOf(
                    ContentUnit(parts = listOf(ContentPart(text = promptText)))
                ),
                generationConfig = GenerationConfig(
                    temperature = 0.85,
                    responseMimeType = "application/json"
                ),
                systemInstruction = ContentUnit(
                    parts = listOf(ContentPart(text = SeedanceData.getGeminiSystemPrompt()))
                )
            )

            val apiResponse = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = apiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("Tidak ada respon yang dikembalikan dari AI studio.")

            // Handle markdown wrapper cleanup in JSON string
            val cleanJson = jsonText.trim()
                .removePrefix("```json")
                .removeSuffix("```")
                .trim()

            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            val adapter = moshi.adapter(GeneratedPromptList::class.java)
            val resultList = adapter.fromJson(cleanJson)

            if (resultList != null && resultList.prompts.isNotEmpty()) {
                _uiState.value = GeneratorUiState.Success(resultList.prompts)
            } else {
                throw Exception("Gagal menguraikan rincian prompt JSON dari AI.")
            }

        } catch (e: Exception) {
            e.printStackTrace()
            // Gracefully offer offline template generation instead of complete crash, showing notice
            val errorMsg = e.localizedMessage ?: "Gangguan koneksi API"
            _uiState.value = GeneratorUiState.Error("Gagal memanggil AI: $errorMsg. Menawarkan template lokal.")
        }
    }

    // Room Database CRUD Actions
    fun savePromptToCollection(prompt: GeneratedPrompt, label: String) {
        viewModelScope.launch {
            val entity = SavedPrompt(
                title = if (label.isNotBlank()) label else (subject.takeIf { it.isNotBlank() } ?: "Inspirasi Tanpa Judul"),
                category = selectedCategory,
                style = selectedStyle,
                prompt = prompt.positive,
                negativePrompt = prompt.negative,
                aspectRatio = prompt.aspectRatio,
                motionEffect = prompt.motionTags
            )
            repository.savePrompt(entity)
        }
    }

    fun deletePromptFromCollection(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun resetState() {
        _uiState.value = GeneratorUiState.Idle
    }
}

class PromptViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PromptViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PromptViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
