pluginManagement {
    includeBuild("buildsystem")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "Loom"

include(":androidApp", ":desktopApp")

include(":tools:detekt-rules")

include(":shared:core")

include(":shared:entrypoint")

include(":shared:di")

include(":shared:navigation")

include(":shared:features:authentication")

include(":shared:features:household")

include(":shared:features:shopping")

include(":shared:features:tasks")

include(":shared:features:expenses")

include(":shared:features:feed")

include(":shared:features:insights")

include(":shared:features:settings")

include(":shared:features:home")

include(":shared:features:analytics")

include(":shared:features:diagnostics")

include(":shared:features:notes")
include(":shared:features:savings")
include(":shared:features:dinner")
include(":shared:features:wishlists")
include(":shared:features:legal")

include(":shared:features:account")

include(":shared:features:admin")

include(":shared:games:common")

include(":shared:games:hub")

include(":shared:games:buttonbox")
include(":shared:games:duststorm")
include(":shared:games:nestguard")
include(":shared:games:shedwar")
include(":shared:games:upstairs")

include(":shared:games:quietcolours")

include(":shared:games:sockmatch")

include(":shared:games:tidyup")

include(":shared:games:catrunner")
