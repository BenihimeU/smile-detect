package com.example.smileanalyzer.smile

import com.example.smileanalyzer.face.FaceFeatures

enum class SmileClassification { NO_CLEAR_SMILE, DUCHENNE_LIKE, NON_DUCHENNE_LIKE, UNCERTAIN }

data class SmileResult(val classification: SmileClassification, val confidence: Float)

class SmileAnalyzer {
    fun analyze(features: FaceFeatures): SmileResult {
        if (features.trackingConfidence < 0.5f) return SmileResult(SmileClassification.UNCERTAIN, 0f)
        if (features.mouthCornerElevation < 0.35f) return SmileResult(SmileClassification.NO_CLEAR_SMILE, 0.8f)
        return if (features.eyeConstriction >= 0.35f) {
            SmileResult(SmileClassification.DUCHENNE_LIKE, features.eyeConstriction)
        } else {
            SmileResult(SmileClassification.NON_DUCHENNE_LIKE, 1f - features.eyeConstriction)
        }
    }
}
