package com.example.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeneratedPrompt(
    @Json(name = "type") val type: String,
    @Json(name = "positive") val positive: String,
    @Json(name = "negative") val negative: String,
    @Json(name = "aspect_ratio") val aspectRatio: String,
    @Json(name = "motion_tags") val motionTags: String,
    @Json(name = "explanation_id") val explanationId: String
)

@JsonClass(generateAdapter = true)
data class GeneratedPromptList(
    @Json(name = "prompts") val prompts: List<GeneratedPrompt>
)
