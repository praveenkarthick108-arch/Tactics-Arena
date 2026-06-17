# Keep Compose runtime happy; default optimize rules are applied via build.gradle.
-dontwarn org.jetbrains.annotations.**
-keepclassmembers class * { @androidx.compose.runtime.Composable <methods>; }
