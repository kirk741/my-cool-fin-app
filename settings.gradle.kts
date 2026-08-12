pluginManagement {
    repositories {
        maven { url = java.net.URI("https://aliyun.com/repository/google") }
        maven { url = java.net.URI("https://aliyun.com/repository/public") }
        maven { url = java.net.URI("https://aliyun.com/repository/gradle-plugin") }

        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = java.net.URI("https://aliyun.com/repository/google") }
        maven { url = java.net.URI("https://aliyun.com/repository/public") }

        google()
        mavenCentral()
    }
}

rootProject.name = "MyCoolFinApp"
include(":app")
