package com.privateai.app

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

import okhttp3.ResponseBody
import retrofit2.http.Streaming

interface HuggingFaceApi {
    @POST("models/{modelId}")
    suspend fun chat(
        @Path("modelId") modelId: String,
        @Header("Authorization") token: String,
        @Body request: ChatRequest
    ): List<ChatResponse>

    @Streaming
    @POST("models/{modelId}")
    suspend fun generateImage(
        @Path("modelId") modelId: String,
        @Header("Authorization") token: String,
        @Body request: ChatRequest
    ): ResponseBody
}

import androidx.annotation.Keep

@Keep
data class ChatRequest(
    val inputs: String,
    val parameters: Map<String, Any> = mapOf("wait_for_model" to true)
)

@Keep
data class ChatResponse(
    val generated_text: String
)
