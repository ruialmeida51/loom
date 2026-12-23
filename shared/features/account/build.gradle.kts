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
            api(projects.shared.core)
            implementation(projects.shared.features.admin)
            implementation(projects.shared.features.settings)
            implementation(projects.shared.features.legal)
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
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
            implementation(libs.ktor.mock)
        }
    }
}

compose.resources {
    packageOfResClass = "com.eyther.lumbridge.features.account.generated.resources"
}
