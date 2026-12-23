plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}

buildscript {
    dependencies {
        // Explicitly pin Kotlin Gradle Plugin to latest stable 2.5.0 for AGP 9.5 built-in Kotlin
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}
