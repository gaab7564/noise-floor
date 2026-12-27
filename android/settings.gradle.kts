// The Android shell is a build of its own, so that everything else can be compiled and tested on machines
// without the Android SDK.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "noise-floor-android"

include("app")

// Gives the app the modules of the main build in place of the libraries with the same coordinates.
includeBuild("..")
