rootProject.name = "SaltPepper"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":composeApp")
include(":feature:authentication")
include(":feature:shared")
include(":feature:splash")
include(":data:authentication")
include(":core:ui")
include(":core:common")
include(":feature:home")
include(":feature:recipes")
include(":feature:menu")
include(":feature:profile")
include(":data:profile")
include(":data:application")
include(":data:recipe")
include(":data:menu")
include(":core:network")
include(":core:session")
include(":feature:shopping")
