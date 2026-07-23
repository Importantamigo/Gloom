plugins {
    alias(libs.plugins.gloom.library)
}

android {
    namespace = "dev.materii.gloom.core.rest"

    defaultConfig {
        buildConfigField("String", "CLIENT_ID", "\"M2Y4Yjg4MzRhOTFmMGNhYWQzOTI=\"")
        buildConfigField("String", "CLIENT_SECRET", "\"MDBlNzZmYzgzNTg4OTlkNzc5NWE0NmNkMDRhY2U4NjVmY2RjMDE2NQ==\"")
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {

    api(projects.core.commonApi)
    implementation(libs.koin.core)
    implementation(libs.bundles.ktor)
}