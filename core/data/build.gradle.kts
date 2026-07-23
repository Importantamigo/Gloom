plugins {
    alias(libs.plugins.gloom.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.materii.gloom.core.data"
}

dependencies {
    api(projects.core.commonApi)
    api(projects.core.model)
    implementation(projects.core.graphql)
    implementation(libs.koin.core)
    implementation(libs.kotlinx.serialization.json)
}