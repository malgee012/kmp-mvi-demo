// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Apply the Kotlin Multiplatform plugin to all subprojects
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
}
