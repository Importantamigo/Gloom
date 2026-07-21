import com.codingfeline.buildkonfig.compiler.FieldSpec

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.aboutlibraries)
    alias(libs.plugins.moko.resources)
    alias(libs.plugins.buildkonfig)
}

kotlin {
    android {
        namespace = "dev.materii.gloom.shared"
        compileSdk = 35
        minSdk = 21

    }

    jvm("desktop")

    jvmToolchain(17)

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(compose.runtime)
                implementation(libs.bundles.kotlinx)

                implementation(libs.apollo.runtime)
                implementation(libs.apollo.normalized.cache)
                implementation(libs.koin.core)
                implementation(libs.moko.resources.compose)
                implementation(libs.multiplatform.settings)

                api(libs.aboutlibraries.core)
            }
        }

        androidMain {
            dependencies {
                implementation(libs.androidx.browser)
                implementation(libs.androidx.core.ktx)
            }
        }
    }
}

multiplatformResources {
    resourcesPackage = "dev.materii.gloom"
    resourcesClassName = "Res"
}

buildkonfig {
    packageName = "dev.materii.gloom.shared"
    defaultConfigs {
        buildConfigField(FieldSpec.Type.BOOLEAN, "DEBUG", "false")
    }
    targetConfigs {
        create("debug") {
            buildConfigField(FieldSpec.Type.BOOLEAN, "DEBUG", "true")
        }
    }
}