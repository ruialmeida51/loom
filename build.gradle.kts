plugins {
    id("com.google.gms.google-services") version "4.5.0" apply false
    id("com.google.firebase.crashlytics") version "3.0.7" apply false
    alias(libs.plugins.kmp) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.serialization) apply false
    alias(libs.plugins.koin.compiler) apply false
    alias(libs.plugins.detekt)
}

// Loom's own rules only (tools/detekt-rules), with no baseline: every finding fails the build.
detekt {
    buildUponDefaultConfig = false
    config.setFrom("config/detekt/detekt.yml")
    source.setFrom(
        fileTree("shared") {
            include("**/src/*Main/**/*.kt")
            exclude("**/build/**")
        },
        fileTree("androidApp/src/main") { include("**/*.kt") },
        fileTree("desktopApp/src/jvmMain") { include("**/*.kt") },
    )
}

dependencies {
    detektPlugins(projects.tools.detektRules)
}
