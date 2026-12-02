import com.android.build.api.dsl.ApplicationExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val onlyAbi: String? = providers.gradleProperty("onlyAbi").orNull?.takeIf { it.isNotBlank() }

val envStorePath = (providers.environmentVariable("KEYSTORE_PATH").orNull
    ?: providers.environmentVariable("KEYSTORE_FILE").orNull)
    ?.takeIf { it.isNotBlank() }
val envStorePassword = providers.environmentVariable("KEYSTORE_PASSWORD").orNull?.takeIf { it.isNotBlank() }
val envKeyAlias = providers.environmentVariable("KEY_ALIAS").orNull?.takeIf { it.isNotBlank() }
val envKeyPassword = providers.environmentVariable("KEY_PASSWORD").orNull?.takeIf { it.isNotBlank() }
val hasEnvSigning = envStorePath != null && envStorePassword != null && envKeyAlias != null && envKeyPassword != null

configure<ApplicationExtension> {
    namespace = "com.botpa.turbophotos"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.botpa.turbophotos"
        minSdk = 31
        targetSdk = 37
        versionCode = 16
        versionName = "2.2.0"
        ndk {
            abiFilters.clear()
            if (onlyAbi != null) {
                abiFilters.add(onlyAbi)
            } else {
                abiFilters.addAll(listOf("arm64-v8a", "x86_64"))
            }
        }
    }

    signingConfigs {
        if (hasEnvSigning) {
            create("release") {
                storeFile = file(envStorePath!!)
                storePassword = envStorePassword
                keyAlias = envKeyAlias
                keyPassword = envKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasEnvSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        sarifReport = true
        abortOnError = false
        checkReleaseBuilds = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

dependencies {
    //Core
    implementation(libs.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.activity)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.work.runtime.ktx)

    //Media
    implementation(libs.glide)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation(libs.media3.common)
    implementation(libs.media3.session)
    implementation(libs.exifinterface)

    //Layout
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview)
    implementation(libs.refresh.layout.kernel)

    //Material
    implementation(libs.material)
    implementation(libs.material3)
    implementation(libs.cardview)

    //Compose
    debugImplementation(libs.ui.tooling)
    implementation(libs.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)

    //WebSockets
    implementation(libs.java.android.websocket.client)

    //Jackson (JSON)
    implementation(libs.jackson.core)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.annotations)
    implementation(libs.jackson.module.kotlin)

    //Inference
    implementation(libs.onnxruntime.android)

    //Testing
    testImplementation(libs.junit)
}