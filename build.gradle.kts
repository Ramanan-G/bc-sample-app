// Top-level build file where you can add configuration options common to all sub-projects/modules.
//buildscript {
//    configurations.all {
//        resolutionStrategy {
//            force("org.jetbrains:annotations:23.0.0")
//        }
//    }
//}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.kotlinx.serialization) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.android.library) apply false
}