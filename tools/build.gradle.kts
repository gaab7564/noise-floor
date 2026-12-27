plugins {
    application
}

// Command line programs used during development. They never ship in the game.
dependencies {
    implementation(project(":ui"))
}

application {
    mainClass.set("io.github.gaab7564.noisefloor.tools.MainKt")
}

tasks.named<JavaExec>("run") {
    // Paths given on the command line are relative to the root of the repository.
    workingDir = rootDir
}

tasks.named<Test>("test") {
    // Android does not remove short-lived objects as cleverly as the JVM, so the test that counts them
    // must see them all.
    jvmArgs("-XX:-DoEscapeAnalysis")
    maxHeapSize = "640m"
    maxParallelForks = 2
}
