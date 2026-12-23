plugins {
    alias(libs.plugins.loom.kmp.targets)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.shared.core)
        }
        androidMain.dependencies {
            implementation(project.dependencies.platform("com.google.firebase:firebase-bom:34.19.0"))
            implementation("com.google.firebase:firebase-crashlytics")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}

