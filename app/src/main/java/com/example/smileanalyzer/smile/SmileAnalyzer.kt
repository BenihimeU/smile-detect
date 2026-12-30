package com.example.smileanalyzer.smile

import com.example.smileanalyzer.face.FaceFeatures

enum class SmileClassification { NO_CLEAR_SMILE, DUCHENNE_LIKE, NON_DUCHENNE_LIKE, UNCERTAIN }

data class SmileResult(val classification: SmileClassification, val confidence: Float)

class SmileAnalyzer {
    private val recentFeatures = ArrayDeque<FaceFeatures>()
    private var baselineMouth = 0f
    private var baselineEyes = 0f

    fun calibrate(features: FaceFeatures) {
        baselineMouth = features.mouthCornerElevation
        baselineEyes = features.eyeConstriction
        recentFeatures.clear()
    }

    fun analyze(features: FaceFeatures): SmileResult {
        if (features.trackingConfidence < 0.5f) return SmileResult(SmileClassification.UNCERTAIN, 0f)

        val adjusted = features.copy(
            mouthCornerElevation = ((features.mouthCornerElevation - baselineMouth) * 2f).coerceAtLeast(0f),
            eyeConstriction = ((features.eyeConstriction - baselineEyes) * 1.5f).coerceAtLeast(0f)
        )
        recentFeatures.addLast(adjusted)
        if (recentFeatures.size > 8) recentFeatures.removeFirst()
        val averageMouth = recentFeatures.map { it.mouthCornerElevation }.average().toFloat()
        val averageEyes = recentFeatures.map { it.eyeConstriction }.average().toFloat()
        val smileEvidence = averageMouth * 0.65f + averageEyes * 0.35f

        if (smileEvidence < 0.05f) return SmileResult(SmileClassification.NO_CLEAR_SMILE, 0.8f)
        return if (averageEyes >= 0.10f) {
            SmileResult(SmileClassification.DUCHENNE_LIKE, averageEyes)
        } else {
            SmileResult(SmileClassification.NON_DUCHENNE_LIKE, 1f - averageEyes)
        }
    }
}
