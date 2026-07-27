plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    macosArm64()
    macosX64()
    linuxX64()
    mingwX64()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core"))
            implementation(project(":platform"))
            implementation(project(":storage"))
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
