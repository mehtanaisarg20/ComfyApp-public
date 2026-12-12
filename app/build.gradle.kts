import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val deployment = Properties().apply {
    rootProject.file("deployment.local.properties").takeIf { it.isFile }?.inputStream()?.use { load(it) }
}
fun deploymentString(key: String, fallback: String) = "\"" + deployment.getProperty(key, fallback).replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    buildFeatures { buildConfig = true }
    namespace = "com.local.comfyapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.local.comfyapp"
        minSdk = 26
        targetSdk = 35
        versionCode = 53
        versionName = "2.6.15"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "COMFY_ADDRESS", deploymentString("comfy.address", "http://localhost:8188"))
        buildConfigField("String", "TAILSCALE_ADDRESS", deploymentString("tailscale.address", "https://your-laptop.example.ts.net:10000"))
        buildConfigField("String", "CONTROLLER_ADDRESS", deploymentString("controller.address", "http://localhost:8768"))
        buildConfigField("String", "LEGACY_TAILSCALE_ADDRESS", deploymentString("legacy.tailscale.address", "your-laptop.example.ts.net:8188"))
    }

    testBuildType = "qa"

    buildTypes {
        create("qa") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            matchingFallbacks += listOf("debug")
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "x86_64")
            isUniversalApk = false
        }
    }

    signingConfigs {
        getByName("debug") {
            deployment.getProperty("debug.keystore")?.let { storeFile = file(it) }
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.media3:media3-exoplayer:1.6.1")
    implementation("androidx.media3:media3-ui:1.6.1")
    implementation("org.opencv:opencv:4.13.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}

val copyDebugApkToBackup by tasks.registering(Copy::class) {
    from(layout.buildDirectory.file("outputs/apk/debug/app-arm64-v8a-debug.apk"))
    into(deployment.getProperty("apk.directory", rootProject.layout.buildDirectory.dir("apks").get().asFile.path))
    rename { "ComfyApp-debug.apk" }
}

afterEvaluate {
    tasks.named("assembleDebug") {
        finalizedBy(copyDebugApkToBackup)
    }
}
