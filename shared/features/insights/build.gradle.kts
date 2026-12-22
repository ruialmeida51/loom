plugins {
    alias(libs.plugins.kmp)
    alias(libs.plugins.android.library)
    alias(libs.plugins.serialization)
}

kotlin {
    android {
        namespace = "com.eyther.lumbridge.shared.features.insights"
        compileSdk = 37
        minSdk = 30
        withHostTest {}
    }
    jvm()
    iosArm64()
    iosSimulatorArm64()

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
