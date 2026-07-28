pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}
rootProject.name = "wakem"

include(":cli")
include(":core")
include(":project")
include(":runtime")
include(":skills")
include(":prompts")
include(":prediction")
include(":warmup")
include(":storage")
include(":terminal")
include(":platform")
include(":config")
include(":doc")
