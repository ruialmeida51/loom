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
            api(projects.shared.features.account)
            api(projects.shared.features.dinner)
            api(projects.shared.features.expenses)
            api(projects.shared.features.feed)
            api(projects.shared.core)
            api(projects.shared.features.household)
            api(projects.shared.features.notes)
            api(projects.shared.features.savings)
            api(projects.shared.features.tasks)
            api(projects.shared.features.shopping)
            api(projects.shared.features.wishlists)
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
        }
    }
}

compose.resources { packageOfResClass = "com.eyther.lumbridge.features.home.generated.resources" }
