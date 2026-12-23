plugins {
    alias(libs.plugins.loom.kmp.targets)
    alias(libs.plugins.koin.compiler)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.core)
            implementation(projects.shared.navigation)
            implementation(projects.shared.features.analytics)
            implementation(projects.shared.features.diagnostics)
            implementation(projects.shared.features.authentication)
            implementation(projects.shared.features.account)
            implementation(projects.shared.features.admin)
            implementation(projects.shared.features.expenses)
            implementation(projects.shared.features.feed)
            implementation(projects.shared.features.home)
            implementation(projects.shared.features.household)
            implementation(projects.shared.features.insights)
            implementation(projects.shared.features.legal)
            implementation(projects.shared.features.wishlists)
            implementation(projects.shared.features.dinner)
            implementation(projects.shared.features.savings)
            implementation(projects.shared.features.notes)
            implementation(projects.shared.features.tasks)
            implementation(projects.shared.features.settings)
            implementation(projects.shared.features.shopping)
            implementation(projects.shared.games.common)
            implementation(projects.shared.games.buttonbox)
            implementation(projects.shared.games.duststorm)
            implementation(projects.shared.games.hub)
            implementation(projects.shared.games.nestguard)
            implementation(projects.shared.games.quietcolours)
            implementation(projects.shared.games.catrunner)
            implementation(projects.shared.games.shedwar)
            implementation(projects.shared.games.sockmatch)
            implementation(projects.shared.games.tidyup)
            implementation(projects.shared.games.upstairs)
            api(libs.koin.core)
            implementation(libs.koin.annotations)
            implementation(libs.koin.viewmodel)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}
