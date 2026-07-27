plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
//    alias(libs.plugins.mosaic) apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
