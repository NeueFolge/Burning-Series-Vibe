plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.serialization)
}

kotlin {
    jvmToolchain(21)
    jvm()
    androidTarget()

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.tooling)
            implementation(project(":model"))
        }

        val firebaseMain = create("firebaseMain") {
            dependsOn(commonMain.get())

            androidMain.orNull?.dependsOn(this)
            jvmMain.orNull?.dependsOn(this)

            dependencies {
                implementation(libs.firebase.auth)
                implementation(libs.firebase.store)
                implementation(libs.kache)
            }
        }

        androidMain.dependencies {
            implementation(libs.firebase.crashlytics)
        }
        jvmMain.dependencies {
            implementation(libs.firebase.java)
        }
    }
}

dependencies {
    add("androidMainImplementation", platform(libs.firebase.bom))
}

android {
    compileSdkVersion("android-37.0")
    namespace = "dev.neuefolge.burningseriesvibe.firebase"

    defaultConfig {
        minSdk = 23
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_21
    }
}
