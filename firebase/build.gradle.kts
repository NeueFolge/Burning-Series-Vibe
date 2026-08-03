plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.serialization)
}

kotlin {
    jvmToolchain(21)
    jvm()
    androidTarget()

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    linuxX64()
    linuxArm64()

    mingwX64()

    js {
        nodejs()
        browser()
        binaries.executable()
    }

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
            iosMain.orNull?.dependsOn(this)
            jsMain.orNull?.dependsOn(this)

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

        iosMain.dependencies {
            implementation(libs.firebase.crashlytics)
        }
    }
}

dependencies {
    add("androidMainImplementation", platform(libs.firebase.bom))
}

android {
    compileSdkVersion("android-37.0")
    namespace = "dev.datlag.burningseries.firebase"

    defaultConfig {
        minSdk = 23
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_21
    }
}
