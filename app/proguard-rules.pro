# Keep MediaPipe task classes used through native/model bindings.
-keep class com.google.mediapipe.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

# Keep the app's analyzer entry points.
-keep class com.example.smileanalyzer.face.** { *; }
-keep class com.example.smileanalyzer.smile.** { *; }
