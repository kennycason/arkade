plugins {
    kotlin("multiplatform") version "2.2.20"
    kotlin("plugin.serialization") version "2.2.20"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    val hostOs = System.getProperty("os.name")
    val arch = System.getProperty("os.arch")

    // Configure the host-native target as "native"
    val nativeTarget = when {
        hostOs.startsWith("Windows") -> mingwX64()
        hostOs == "Linux" -> linuxX64()
        hostOs == "Mac OS X" || hostOs.startsWith("Mac") -> {
            if (arch == "aarch64") {
                macosArm64()
            } else {
                macosX64()
            }
        }
        else -> throw GradleException("Host OS '$hostOs/$arch' is not supported for Kotlin/Native.")
    }

    nativeTarget.binaries {
        executable {
            // Fully-qualified name of the entry point function
            entryPoint = "org.example.main"
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}
