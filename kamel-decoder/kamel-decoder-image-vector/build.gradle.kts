import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.org.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.org.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.com.android.kotlin.multiplatform.library)
    alias(libs.plugins.com.vanniktech.maven.publish)
}

kotlin {
    explicitApi = ExplicitApiMode.Warning

    android {
        namespace = "io.kamel.decoder.image.vector"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 21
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
                api(projects.kamelCore)
                implementation(libs.compose.ui)
                // todo: remove ktor dependency related to https://github.com/Kamel-Media/Kamel/issues/35
                implementation(libs.ktor.client.core)
            }
        }

        val nonJvmAndAndroidMain = create("nonJvmAndAndroidMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.pdvrieze.xmlutil.serialization)
            }
        }

        jvmMain {
            dependencies {
                implementation(libs.compose.components.resources)
            }
        }

        androidMain {
            dependsOn(nonJvmAndAndroidMain)
        }

        jsMain {
            dependsOn(nonJvmAndAndroidMain)
        }

        wasmJsMain {
            dependsOn(nonJvmAndAndroidMain)
        }

        appleMain {
            dependsOn(nonJvmAndAndroidMain)
        }

    }
}
