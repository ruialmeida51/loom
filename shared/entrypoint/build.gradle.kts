plugins {
    alias(libs.plugins.loom.kmp.targets)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
}

kotlin {
    android { androidResources { enable = true } }

    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "LoomFoundation"
            isStatic = true
            export(projects.shared.features.analytics)
            export(projects.shared.features.diagnostics)
            binaryOption("bundleId", "com.eyther.lumbridge.foundation")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.di)
            implementation(projects.shared.features.legal)
            api(projects.shared.features.analytics)
            api(projects.shared.features.diagnostics)
            api(projects.shared.core)
            api(projects.shared.navigation)
            implementation(projects.shared.features.authentication)
            implementation(projects.shared.features.account)
            implementation(projects.shared.features.admin)
            implementation(projects.shared.features.household)
            implementation(projects.shared.features.shopping)
            implementation(projects.shared.features.tasks)
            implementation(projects.shared.features.expenses)
            implementation(projects.shared.features.receipts)
            implementation(projects.shared.features.feed)
            implementation(projects.shared.features.wishlists)
            implementation(projects.shared.features.dinner)
            implementation(projects.shared.features.savings)
            implementation(projects.shared.features.notes)
            implementation(projects.shared.features.insights)
            implementation(projects.shared.features.settings)
            implementation(projects.shared.features.home)
            implementation(projects.shared.games.hub)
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
            api(libs.koin.core)
            api(libs.koin.compose)
            api(libs.koin.viewmodel)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}

compose.resources {
    packageOfResClass = "com.eyther.lumbridge.shared.entrypoint.generated.resources"
}

kotlin {
    sourceSets {
        val jvmTest by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation("org.jetbrains.compose.ui:ui-test-junit4:1.12.1")
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    // Demo state lives in memory, so test classes can share the machine; a third fork would starve
    // the UI tests' own waiting on a four-core runner.
    maxParallelForks = 2
    systemProperty("java.awt.headless", "true")
    systemProperty("skiko.data.path", layout.buildDirectory.dir("skiko").get().asFile.absolutePath)
    systemProperty(
        "loom.screenshots.dir",
        rootProject.layout.buildDirectory.dir("screenshots").get().asFile.absolutePath,
    )
    // Design review captures run only on request: ./gradlew ... -PloomGalleryCapture=true
    systemProperty(
        "loom.gallery.capture",
        providers.gradleProperty("loomGalleryCapture").getOrElse("false"),
    )
    systemProperty(
        "loom.gallery.tours",
        providers.gradleProperty("loomGalleryTours").getOrElse(""),
    )
    systemProperty(
        "loom.gallery.dir",
        rootProject.layout.buildDirectory.dir("screen-gallery").get().asFile.absolutePath,
    )
    // Store listing captures run only on request: ./gradlew ... -PloomStoreCapture=true
    systemProperty("loom.store.capture", providers.gradleProperty("loomStoreCapture").getOrElse("false"))
    systemProperty("loom.store.locale", providers.gradleProperty("loomStoreLocale").getOrElse("en-GB"))
    systemProperty(
        "loom.store.dir",
        rootProject.layout.buildDirectory.dir("store-screenshots/raw").get().asFile.absolutePath,
    )
}
