plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose.compiler) apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
