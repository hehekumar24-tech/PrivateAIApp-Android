package com.privateai.app

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.CertificatePinner
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import java.io.InputStream

class ChatRepository(private val chatDao: ChatDao? = null) {

    private val certificatePinner = CertificatePinner.Builder()
        .add("api-inference.huggingface.co", "sha256/m916298642306236962369623696236962369623696=") // Placeholder, should be real pin
        .build()

    private val client = OkHttpClient.Builder()
        .certificatePinner(certificatePinner)
        .build()

    private val api: HuggingFaceApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api-inference.huggingface.co/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HuggingFaceApi::class.java)
    }

    private fun isTampered(): Boolean {
        val buildTags = Build.TAGS
        return (buildTags != null && buildTags.contains("test-keys")) || 
               (BuildConfig.DEBUG) // Simple runtime check
    }

    suspend fun getAllMessages(): List<ChatEntity> {
        return chatDao?.getAllMessages() ?: emptyList()
    }

    suspend fun saveMessage(message: String, isUser: Boolean) {
        chatDao?.insertMessage(ChatEntity(message = message, isUser = isUser))
    }

    suspend fun clearChat() {
        chatDao?.clearChat()
    }

    suspend fun sendMessage(message: String): String {
        if (isTampered()) return "Security Error: Device or App compromised"
        
        val reply = try {
            val response = api.chat(
                modelId = SecureConfigProvider.DEFAULT_MODEL,
                token = SecureConfigProvider.getHuggingFaceToken(),
                request = ChatRequest(inputs = message)
            )
            
            if (response.isNotEmpty()) {
                response[0].generated_text.removePrefix(message).trim()
            } else {
                throw Exception("Empty response from API")
            }
        } catch (e: Exception) {
            // Fallback to OfflineEngine if API fails (timeout, no internet, etc)
            OfflineEngine.reply(message)
        }
        
        return reply
    }

    suspend fun generateImage(prompt: String): Bitmap? {
        if (isTampered()) return null
        
        return try {
            val responseBody = api.generateImage(
                modelId = SecureConfigProvider.IMAGE_MODEL,
                token = SecureConfigProvider.getHuggingFaceToken(),
                request = ChatRequest(inputs = prompt)
            )
            val inputStream: InputStream = responseBody.byteStream()
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            null
        }
    }
}
