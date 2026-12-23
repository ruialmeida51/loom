plugins {
    alias(libs.plugins.loom.kmp.targets)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android { androidResources { enable = true } }

    sourceSets {
        commonMain.dependencies {
            api(projects.shared.core)
            implementation(libs.compose.resources)
        }
        androidMain.dependencies {
            implementation(project.dependencies.platform("com.google.firebase:firebase-bom:34.19.0"))
            implementation("com.google.firebase:firebase-analytics")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}

compose.resources { packageOfResClass = "com.eyther.lumbridge.features.analytics.generated.resources" }
