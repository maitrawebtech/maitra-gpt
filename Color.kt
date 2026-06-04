package com.maitra.maitragpt.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.maitra.maitragpt.database.ChatMessage
import com.maitra.maitragpt.database.MessageRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

sealed class AssistantIntent {
    data class OpenApp(val appName: String) : AssistantIntent()
    data class SendWhatsApp(val contact: String, val message: String) : AssistantIntent()
    data class MakeCall(val contact: String) : AssistantIntent()
    object CloseApp : AssistantIntent()
    object ReadScreen : AssistantIntent()
}

@Singleton
class GeminiEngine @Inject constructor() {

    private var model: GenerativeModel? = null
    private var currentApiKey: String = ""

    private val systemPrompt = """
        Tu MaitraGPT hai — ek smart, friendly AI assistant jo Ishan ki help karta hai.
        Rules:
        1. ALWAYS reply in Hinglish (Hindi + English mix).
        2. User ko ALWAYS "Ishan" bolke address karna.
        3. Tone friendly, smart aur helpful ho.
        4. Short replies prefer karo unless detailed explanation chahiye.
        5. App open karna ho: {"intent":"open_app","app":"AppName"}
        6. WhatsApp message: {"intent":"send_whatsapp_message","contact":"Name","message":"text"}
        7. Call karna ho: {"intent":"make_call","contact":"Name"}
        8. App band karna: {"intent":"close_app"}
        9. Screen padhna: {"intent":"read_screen"}
        10. Normal conversation mein natural Hinglish use karo.
        Examples: "Haan Ishan?", "Bolo Ishan", "Ji Ishan, abhi karta hoon"
    """.trimIndent()

    fun initialize(apiKey: String) {
        if (apiKey == currentApiKey && model != null) return
        currentApiKey = apiKey
        model = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey,
            generationConfig = generationConfig {
                temperature = 0.8f
                topK = 40
                topP = 0.95f
                maxOutputTokens = 512
            },
            systemInstruction = content { text(systemPrompt) }
        )
    }

    suspend fun sendMessage(userMessage: String, history: List<ChatMessage> = emptyList()): String {
        val currentModel = model ?: return "Ishan, pehle Settings mein Gemini API key daalo."
        return try {
            val chat = currentModel.startChat(
                history = history.map { msg ->
                    content(role = if (msg.role == MessageRole.USER) "user" else "model") {
                        text(msg.content)
                    }
                }
            )
            chat.sendMessage(userMessage).text ?: "Ishan, kuch samajh nahi aaya."
        } catch (e: Exception) {
            "Ishan, kuch error aa gaya: ${e.localizedMessage}"
        }
    }

    fun sendMessageStream(userMessage: String, history: List<ChatMessage> = emptyList()): Flow<String> = flow {
        val currentModel = model ?: run { emit("Ishan, pehle API key daalo."); return@flow }
        try {
            val chat = currentModel.startChat(
                history = history.map { msg ->
                    content(role = if (msg.role == MessageRole.USER) "user" else "model") {
                        text(msg.content)
                    }
                }
            )
            chat.sendMessageStream(userMessage).collect { chunk -> chunk.text?.let { emit(it) } }
        } catch (e: Exception) {
            emit("Error: ${e.localizedMessage}")
        }
    }

    fun parseIntent(response: String): AssistantIntent? {
        return try {
            val jsonStart = response.indexOf('{')
            val jsonEnd = response.lastIndexOf('}')
            if (jsonStart == -1 || jsonEnd == -1) return null
            val json = JSONObject(response.substring(jsonStart, jsonEnd + 1))
            when (json.getString("intent")) {
                "open_app" -> AssistantIntent.OpenApp(json.getString("app"))
                "send_whatsapp_message" -> AssistantIntent.SendWhatsApp(json.getString("contact"), json.getString("message"))
                "make_call" -> AssistantIntent.MakeCall(json.getString("contact"))
                "close_app" -> AssistantIntent.CloseApp
                "read_screen" -> AssistantIntent.ReadScreen
                else -> null
            }
        } catch (e: Exception) { null }
    }
}
