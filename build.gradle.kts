import org.gradle.api.tasks.Exec
import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    java
    application
}

group = "bioshock2d"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
}

dependencies {
}

application {
    mainClass = "Main"
}

// val amrInputDir = layout.projectDirectory.dir("../AMRFiles")
// val wavOutputDir = layout.buildDirectory.dir("generated-audio-resources")
//
// val convertAmrToWav by tasks.registering {
//     inputs.dir(amrInputDir)
//     outputs.dir(wavOutputDir)
//
//     doLast {
//         val inputRoot = amrInputDir.asFile.toPath()
//         val outputRoot = wavOutputDir.get().asFile
//
//         fileTree(amrInputDir) {
//             include("**/*.amr")
//         }.files.forEach { amrFile ->
//             val relPath = inputRoot.relativize(amrFile.toPath()).toString()
//             val wavRelPath = relPath.replace(Regex("\\.amr$", RegexOption.IGNORE_CASE), ".wav")
//             val wavFile = outputRoot.resolve(wavRelPath)
//
//             if (!wavFile.exists() || wavFile.lastModified() < amrFile.lastModified()) {
//                 wavFile.parentFile.mkdirs()
//                 providers.exec {
//                     commandLine(
//                         "ffmpeg", "-y", "-loglevel", "error",
//                         "-i", amrFile.absolutePath,
//                         "-ar", "22050",
//                         "-ac", "1",
//                         wavFile.absolutePath
//                     )
//                 }.result.get()
//             }
//         }
//     }
// }
//
// sourceSets {
//     main {
//         resources {
//             srcDir(wavOutputDir)
//         }
//     }
// }

// tasks.named<ProcessResources>("processResources") {
//     dependsOn(convertAmrToWav)
// }

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
