plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktorfit)
}

val artifact = "dev.neuefolge.burningseriesvibe.github"

kotlin {
    jvmToolchain(21)
    jvm()
    androidTarget()

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            // implementation(libs.kache)
            api(libs.flowredux)
            // implementation(libs.datetime)
            implementation(libs.serialization)
            implementation(libs.tooling)
            api(libs.immutable)
            api(libs.ktorfit)

            implementation(project(":model"))
            implementation(project(":firebase"))
        }
    }
}

android {
    compileSdkVersion("android-37.0")
    namespace = artifact

    defaultConfig {
        minSdk = 23
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_21
    }
}