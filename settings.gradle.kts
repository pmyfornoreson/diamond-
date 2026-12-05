pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "Diamond"
include(":app")
include(":core:ui")
include(":core:data")
include(":feature:pill")
include(":feature:notifications")
include(":feature:lockscreen")
include(":feature:controlpanel")
include(":feature:owl")
include(":feature:auth")
include(":feature:settings")
include(":feature:themes")
include(":feature:widgets")
include(":feature:media")
include(":feature:calls")
include(":feature:health")
include(":feature:automation")
include(":feature:privacy")
include(":feature:productivity")
include(":feature:gestures")
include(":feature:game")
include(":feature:social")
include(":feature:notifintel")