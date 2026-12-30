package com.example.smileanalyzer.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.smileanalyzer.camera.CameraPreview
import com.example.smileanalyzer.smile.SmileAnalyzer
import com.example.smileanalyzer.face.FaceLandmarkerAnalyzer
import android.graphics.BitmapFactory

@Composable
fun SmileAnalyzerScreen() {
    val context = LocalContext.current
    val permissionGranted = remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted.value = it
    }
    val analyzer = remember { SmileAnalyzer() }
    val photoAnalyzer = remember { FaceLandmarkerAnalyzer(context) {} }
    var resultText by remember { mutableStateOf("Uncertain") }
    var qualityText by remember { mutableStateOf("Waiting for a stable face") }
    var calibrated by remember { mutableStateOf(false) }
    var photoResult by remember { mutableStateOf<String?>(null) }
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val bitmap = BitmapFactory.decodeStream(stream)
            if (bitmap != null) {
                val features = photoAnalyzer.analyzeBitmap(bitmap)
                val result = analyzer.analyze(features)
                photoResult = "${result.classification.name.replace('_', ' ').lowercase()} | score ${"%.2f".format(result.confidence)}"
            }
        }
    }
    var latestFeatures by remember { mutableStateOf<com.example.smileanalyzer.face.FaceFeatures?>(null) }
    val timeline = remember { mutableStateOf(emptyList<Float>()) }
    LaunchedEffect(Unit) {
        if (!permissionGranted.value) launcher.launch(Manifest.permission.CAMERA)
    }

    if (permissionGranted.value) {
        Box(Modifier.fillMaxSize()) {
            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                onFeatures = { features ->
                    latestFeatures = features
                    val result = analyzer.analyze(features)
                    qualityText = when {
                        features.trackingConfidence < 0.5f -> "Low quality: face not tracked"
                        features.mouthCornerElevation < 0.02f && features.eyeConstriction < 0.02f -> "Good tracking; neutral expression"
                        else -> "Good tracking"
                    }
                    timeline.value = (timeline.value + features.mouthCornerElevation).takeLast(30)
                    resultText = result.classification.name
                        .lowercase()
                        .replace('_', ' ')
                        .replaceFirstChar { it.uppercase() } +
                        "\nMouth: ${"%.2f".format(features.mouthCornerElevation)}" +
                        "  Eyes: ${"%.2f".format(features.eyeConstriction)}"
                }
            )
            Card(Modifier.padding(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(if (calibrated) "Calibrated" else "Not calibrated")
                    Text("Smile: $resultText")
                    Text(qualityText)
                    Text("Samples: ${timeline.value.size} | Peak mouth: ${"%.2f".format(timeline.value.maxOrNull() ?: 0f)}")
                    Button(
                        onClick = { latestFeatures?.let { analyzer.calibrate(it); calibrated = true } },
                        enabled = latestFeatures != null
                    ) { Text("Calibrate neutral face") }
                    Button(onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text("Analyze photo") }
                    photoResult?.let { Text("Photo: $it") }
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Camera permission is required")
            Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                Text("Allow camera")
            }
        }
    }
}
