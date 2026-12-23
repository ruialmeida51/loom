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
            api(projects.shared.features.household)
            implementation(projects.shared.games.buttonbox)
            implementation(projects.shared.games.duststorm)
            implementation(projects.shared.games.nestguard)
            implementation(projects.shared.games.quietcolours)
            implementation(projects.shared.games.catrunner)
            implementation(projects.shared.games.shedwar)
            implementation(projects.shared.games.sockmatch)
            implementation(projects.shared.games.tidyup)
            implementation(projects.shared.games.upstairs)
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
    }
}

compose.resources {
    packageOfResClass = "com.eyther.lumbridge.games.hub.generated.resources"
}
