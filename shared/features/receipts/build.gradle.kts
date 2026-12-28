plugins {
    alias(libs.plugins.loom.kmp.targets)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.shared.core)
            api(projects.shared.features.shopping)
            api(libs.coroutines.core)
            api(libs.datetime)
            api(libs.kotlinx.io.bytestring)
        }
        androidMain.dependencies {
            implementation(libs.mlkit.barcode)
            implementation(libs.mlkit.text)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}
