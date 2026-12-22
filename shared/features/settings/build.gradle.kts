plugins {
    alias(libs.plugins.loom.kmp.targets)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
}

kotlin {
    android { androidResources { enable = true } }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.features.legal)
            implementation(projects.shared.features.analytics)
            implementation(projects.shared.features.diagnostics)
            api(projects.shared.core)
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            api(libs.compose.material3)
            api(libs.compose.resources)
            api(libs.lifecycle.viewmodel)
            api(libs.lifecycle.runtime)
            api(libs.coroutines.core)
            api(libs.serialization.json)
            api(libs.datetime)
        }
        androidMain.dependencies {
            implementation(
                project.dependencies.platform("com.google.firebase:firebase-bom:34.19.0"),
            )
            implementation("com.google.firebase:firebase-messaging")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}

compose.resources {
    packageOfResClass = "com.eyther.lumbridge.features.settings.generated.resources"
}
