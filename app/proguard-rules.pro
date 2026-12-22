# ClearNotes ProGuard Rules
# Keep models for JSON serialization
-keep class com.ankul.clearnotes.data.** { *; }

# Keep Room entities
-keep class * extends androidx.room.Entity { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.AndroidEntryPoint { *; }

# Keep Coil
-keep class coil3.** { *; }

# Keep Kotlinx Serialization
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }

# Keep PdfBox
-keep class com.tom_roush.pdfbox.** { *; }

# Keep PDF rendering
-keep class android.graphics.pdf.** { *; }

# Prevent optimization issues with coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Compose generated code
-keep class androidx.compose.runtime.** { *; }