plugins {
    alias(libs.plugins.loom.kmp.targets)
    alias(libs.plugins.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.shared.core)
            api(projects.shared.features.household)
            implementation(projects.shared.features.expenses)
            api(libs.coroutines.core)
            api(libs.serialization.json)
            api(libs.datetime)
        }
        androidMain.dependencies { implementation("androidx.core:core-ktx:1.19.1") }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}
