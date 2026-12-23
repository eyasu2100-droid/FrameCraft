# Preserve kotlinx.serialization metadata and serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.framecraft.app.**$$serializer { *; }
-keepclassmembers class com.framecraft.app.** { *** Companion; }
-keepclasseswithmembers class com.framecraft.app.** { kotlinx.serialization.KSerializer serializer(...); }

# Preserve Room entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
