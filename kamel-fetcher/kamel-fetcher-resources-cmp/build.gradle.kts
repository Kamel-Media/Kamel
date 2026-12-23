import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode

plugins {
    alias(libs.plugins.org.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.org.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.com.android.kotlin.multiplatform.library)
    alias(libs.plugins.com.vanniktech.maven.publish)
}

kotlin {
    explicitApi = ExplicitApiMode.Warning
    compilerOptions.freeCompilerArgs.add("-Xexpect-actual-classes")

    android {
        namespace = "io.kamel.fetcher.resources.cmp"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 21
        withHostTest {}
    }
    jvm()
    js {
        useEsModules()
        browser()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        useEsModules()
        browser()
    }
    iosArm64()
    iosSimulatorArm64()
    macosArm64()
    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.kamelCore)
                implementation(libs.ktor.client.core)
                api(libs.compose.components.resources)
                implementation(libs.compose.runtime)
            }
        }
        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        getByName("androidHostTest") {
            // Compose doesn't include test resources in Android host tests, so use the ones prepared for the JVM tests
            resources.srcDir(tasks.named("assembleJvmTestResources"))
            dependencies {
                implementation(libs.robolectric)
            }
        }
        jvmTest {
            dependencies {
                implementation(libs.compose.ui)
            }
        }
    }
}
