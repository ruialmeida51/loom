plugins {
    alias(libs.plugins.loom.kmp.targets)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.shared.core)
            api(libs.coroutines.core)
        }
        androidMain.dependencies { implementation("androidx.core:core-ktx:1.19.1") }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}
