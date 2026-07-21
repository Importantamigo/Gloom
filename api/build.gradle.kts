import com.codingfeline.buildkonfig.compiler.FieldSpec

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.apollo)
    alias(libs.plugins.buildkonfig)
    alias(libs.plugins.aboutlibraries)
}

kotlin {
    compilerOptions {
        optIn.add("kotlin.time.ExperimentalTime")
    }
    android {
        namespace = "dev.materii.gloom.api"
        compileSdk = 35
        minSdk = 21
    }

    jvm("desktop")

    jvmToolchain(17)

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":shared"))

                api(libs.bundles.apollo)
                implementation(libs.koin.core)
                implementation(libs.bundles.kotlinx)
                implementation(libs.bundles.ktor)
            }
        }
    }
}

apollo {
    service("service") {
        packageName = "dev.materii.gloom.gql"

        introspection {
            endpointUrl = "https://api.github.com/graphql"
            headers = mapOf(
                "Authorization" to "Bearer ${System.getenv("GLOOM_INTROSPECTION_TOKEN")}",
                "User-Agent" to "Apollo GQL Introspection"
            )
            schemaFile = file("src/commonMain/graphql/dev/materii/gloom/gql/schemas/github.schema.graphqls")
        }

        mapScalarToKotlinString("URI")
        mapScalarToKotlinString("HTML")
        mapScalar("Date", "kotlin.time.Instant", "dev.materii.gloom.api.util.DateAdapter")
        mapScalar(
            "DateTime",
            "kotlin.time.Instant",
            "com.apollographql.adapter.core.KotlinInstantAdapter"
        )
    }
}

buildkonfig {
    packageName = "dev.materii.gloom.api"
    objectName = "BuildConfig"

    defaultConfigs {
        buildConfigField(FieldSpec.Type.STRING, "CLIENT_ID", "M2Y4Yjg4MzRhOTFmMGNhYWQzOTI=")
        buildConfigField(
            FieldSpec.Type.STRING,
            "CLIENT_SECRET",
            "MDBlNzZmYzgzNTg4OTlkNzc5NWE0NmNkMDRhY2U4NjVmY2RjMDE2NQ=="
        )
    }
}