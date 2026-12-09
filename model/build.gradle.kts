plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.serialization)
    alias(libs.plugins.atomicfu)
    alias(libs.plugins.android.library)
}

kotlin {
    jvmToolchain(21)
    androidTarget()
    jvm()

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.serialization)
            api(libs.immutable)
            implementation(libs.coroutines)
            implementation(libs.tooling)
        }

        androidMain.dependencies {
            api(libs.service)
        }
    }
}

android {
    compileSdkVersion("android-37.0")
    namespace = "dev.neuefolge.burningseriesvibe.model"
    sourceSets {
        getByName("main") {
            aidl.srcDirs("src/androidMain/aidl")
        }
    }

    defaultConfig {
        minSdk = 23
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        aidl = true
    }
}