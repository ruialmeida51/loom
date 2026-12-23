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
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            api(libs.compose.material3)
            api(libs.compose.resources)
            api(libs.coroutines.core)
            implementation(libs.kubriko.engine)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.eyther.lumbridge.games.common.generated.resources"
}
