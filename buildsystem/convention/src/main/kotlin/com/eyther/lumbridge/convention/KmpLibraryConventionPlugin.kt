package com.eyther.lumbridge.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import com.android.build.api.variant.KotlinMultiplatformAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.tasks.PathSensitivity
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

/**
 * Sets up the targets every shared module compiles for: Android, JVM and iOS (device and
 * simulator). Modules keep their own extra plugins, source sets and dependencies.
 *
 * The Android namespace comes from the Gradle path, so `:shared:features:tasks` is
 * `com.eyther.lumbridge.shared.features.tasks`. AGP reads it while finalizing the DSL, too early
 * for `afterEvaluate`, hence `finalizeDsl`.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        with(pluginManager) {
            apply("org.jetbrains.kotlin.multiplatform")
            apply("com.android.kotlin.multiplatform.library")
        }

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val androidNamespace = "com.eyther.lumbridge" + path.replace(oldChar = ':', newChar = '.')

        extensions.configure<KotlinMultiplatformExtension> {
            // The generated `android { }` accessor does not exist inside a compiled plugin.
            val android = (this as ExtensionAware).extensions
                .getByName("android") as KotlinMultiplatformAndroidLibraryExtension

            android.compileSdk = libs.requiredInt("android-compileSdk")
            android.minSdk = libs.requiredInt("android-minSdk")
            android.withHostTest {}

            jvm()
            iosArm64()
            iosSimulatorArm64()
        }

        extensions.configure<KotlinMultiplatformAndroidComponentsExtension> {
            finalizeDsl { dsl -> dsl.namespace = androidNamespace }
        }

        pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") { configureCompose() }
    }

    // See what Compose can skip and what it calls unstable with -PloomComposeReports=true.
    private fun Project.configureCompose() {
        val stability = rootProject.layout.projectDirectory.file("config/compose-stability.conf")
        val wanted = providers.gradleProperty("loomComposeReports").getOrElse("false").toBoolean()
        val reports = rootProject.layout.buildDirectory.dir("compose-reports")
        extensions.configure<ComposeCompilerGradlePluginExtension> {
            stabilityConfigurationFiles.add(stability)
            if (wanted) {
                reportsDestination.set(reports)
                metricsDestination.set(reports)
            }
        }
        // The Compose plugin does not compile again by itself when that file changes.
        tasks.withType<KotlinCompilationTask<*>>().configureEach {
            inputs.file(stability).withPathSensitivity(PathSensitivity.RELATIVE)
        }
    }

    private fun VersionCatalog.requiredInt(alias: String): Int =
        findVersion(alias).get().requiredVersion.toInt()
}
