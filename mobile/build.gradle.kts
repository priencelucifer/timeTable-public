plugins {
    id("com.android.application") version "9.3.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.21" apply false
}

providers.gradleProperty("HOURSPEED_BUILD_ROOT").orNull?.let { buildRoot ->
    subprojects {
        layout.buildDirectory.set(file("$buildRoot/${project.name}"))
    }
}
