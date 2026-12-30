package com.example.smileanalyzer.face

/** Converts face landmarks/blendshapes into normalized smile-related features. */
interface FaceFeatureExtractor {
    fun extract(input: Any): FaceFeatures
}

data class FaceFeatures(
    val mouthCornerElevation: Float = 0f,
    val eyeConstriction: Float = 0f,
    val trackingConfidence: Float = 0f
)
