package com.example.smileanalyzer.face

import android.content.Context
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.MediaImageBuilder
import com.google.mediapipe.framework.image.BitmapImageBuilder
import android.graphics.Bitmap
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark

class FaceLandmarkerAnalyzer(
    context: Context,
    private val onFeatures: (FaceFeatures) -> Unit
) : ImageAnalysis.Analyzer {
    private val landmarker = FaceLandmarker.createFromOptions(
        context,
        FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath("face_landmarker.task").build())
            .setRunningMode(RunningMode.IMAGE)
            .setNumFaces(1)
            .setOutputFaceBlendshapes(true)
            .build()
    )

    override fun analyze(image: ImageProxy) {
        try {
            val source = image.image ?: return
            val mpImage = MediaImageBuilder(source).build()
            val result = landmarker.detect(mpImage)
            onFeatures(result.toFaceFeatures())
        } finally {
            image.close()
        }
    }

    fun close() = landmarker.close()

    fun analyzeBitmap(bitmap: Bitmap): FaceFeatures {
        val result = landmarker.detect(BitmapImageBuilder(bitmap).build())
        return result.toFaceFeatures()
    }
}

private fun FaceLandmarkerResult.toFaceFeatures(): FaceFeatures {
    val blendshapeResult = faceBlendshapes()
    if (!blendshapeResult.isPresent) return FaceFeatures()
    val shapes = blendshapeResult.get().firstOrNull() ?: return FaceFeatures()
    fun value(name: String) = shapes.firstOrNull { it.categoryName() == name }?.score() ?: 0f
    val landmarks = faceLandmarks().firstOrNull()
    val eyeSquint = (value("eyeSquintLeft") + value("eyeSquintRight")) / 2f
    val cheekSquint = (value("cheekSquintLeft") + value("cheekSquintRight")) / 2f
    return FaceFeatures(
        mouthCornerElevation = (value("mouthSmileLeft") + value("mouthSmileRight")) / 2f,
        eyeConstriction = (eyeSquint * 0.55f + cheekSquint * 0.45f),
        trackingConfidence = 1f,
        eyeBox = landmarks?.boxOf(listOf(33, 133, 159, 145, 362, 263, 386, 374)),
        mouthBox = landmarks?.boxOf(listOf(61, 291, 13, 14, 78, 308))
    )
}

private fun List<NormalizedLandmark>.boxOf(indices: List<Int>): FeatureBox {
    val points = indices.mapNotNull { getOrNull(it) }
    if (points.isEmpty()) return FeatureBox(0f, 0f, 0f, 0f)
    return FeatureBox(
        points.minOf { it.x() }.coerceIn(0f, 1f),
        points.minOf { it.y() }.coerceIn(0f, 1f),
        points.maxOf { it.x() }.coerceIn(0f, 1f),
        points.maxOf { it.y() }.coerceIn(0f, 1f)
    )
}
