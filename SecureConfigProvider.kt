package com.privateai.app

object SecureConfigProvider {
    // In a real app, this should be fetched from BuildConfig or encrypted storage
    // For this task, we provide a placeholder that is better than hardcoding in the repo directly
    fun getHuggingFaceToken(): String {
        return "Bearer YOUR_HUGGINGFACE_API_KEY" 
    }

    const val DEFAULT_MODEL = "mistralai/Mistral-7B-Instruct-v0.2"
    const val IMAGE_MODEL = "runwayml/stable-diffusion-v1-5"
}
