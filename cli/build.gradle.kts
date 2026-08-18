plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose.compiler)
}

kotlin {
    macosArm64()
    macosX64()
    linuxX64()
    mingwX64()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core"))
            implementation(project(":terminal"))
            implementation(project(":warmup"))
            implementation(project(":project"))
            implementation(project(":config"))
            implementation(project(":runtime"))
            implementation(project(":platform"))
            implementation(libs.kotlinx.coroutines.core)
        }
    }
    
    // Configure executable
    macosArm64 {
        binaries.executable {
            baseName = "wakem"
            entryPoint = "com.wakem.cli.main"
        }
    }
    macosX64 {
        binaries.executable {
            baseName = "wakem"
            entryPoint = "com.wakem.cli.main"
        }
    }
    linuxX64 {
        binaries.executable {
            baseName = "wakem"
            entryPoint = "com.wakem.cli.main"
        }
    }
    mingwX64 {
        binaries.executable {
            baseName = "wakem"
            entryPoint = "com.wakem.cli.main"
        }
    }
}
