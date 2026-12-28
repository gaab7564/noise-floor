import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // Kotlin comes with the plugin; the main build uses the same version of it.
    id("com.android.application") version "9.5.3"
}

android {
    namespace = "io.github.gaab7564.noisefloor"
    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "io.github.gaab7564.noisefloor"
        minSdk = 26
        targetSdk = 37
        versionCode = 4
        versionName = "1.1.0"
    }

    buildFeatures {
        // For the version of the game, which the reports mention.
        buildConfig = true
    }

    buildTypes {
        release {
            // No signing configuration: releases are signed by hand, away from the build machine.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            vcsInfo.include = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = true
    }

    // The list of libraries that Google Play asks for is encrypted and useless to anybody else.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources.excludes += setOf("META-INF/**", "kotlin/**", "**/*.kotlin_builtins")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    implementation("io.github.gaab7564.noisefloor:ui:1")
}
