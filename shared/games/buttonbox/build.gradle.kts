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
            api(projects.shared.games.common)
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            api(libs.compose.material3)
            api(libs.compose.resources)
            api(libs.lifecycle.viewmodel)
            api(libs.lifecycle.runtime)
            implementation(libs.koin.viewmodel)
            api(libs.coroutines.core)
            api(libs.serialization.json)
            api(libs.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
        // Measuring what the board writes needs real fonts.
        jvmTest.dependencies {
            implementation(compose.desktop.currentOs)
            implementation("org.jetbrains.compose.ui:ui-test-junit4:1.12.1")
        }
    }
}

compose.resources {
    packageOfResClass = "com.eyther.lumbridge.games.buttonbox.generated.resources"
}
