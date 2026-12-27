import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    // Same version as the Kotlin bundled with the Android Gradle Plugin used in android/.
    kotlin("jvm") version "2.2.10" apply false
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    // The Android build includes this one and refers to its modules by these coordinates.
    group = "io.github.gaab7564.noisefloor"
    version = "1"

    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.add("-Xjdk-release=17")
            allWarningsAsErrors.set(true)
        }
    }
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    dependencies {
        "testImplementation"(kotlin("test"))
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        maxHeapSize = "512m"
        maxParallelForks = 2
    }
}
