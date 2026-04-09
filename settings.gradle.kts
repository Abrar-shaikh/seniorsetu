pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }

    plugins {
        id("com.google.gms.google-services") version "4.4.1"
        id("com.google.firebase.crashlytics") version "3.0.1"
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "seniorsetu"
include(":app")
