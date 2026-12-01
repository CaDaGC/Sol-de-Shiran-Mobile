import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":shared"))
    implementation(libs.koin.core)

    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "pe.edu.upeu.solshiranmobile"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "pe.edu.upeu.solshiranmobile"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 2
        versionName = "1.0.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        val apiUrl = providers.gradleProperty("solshiran.apiUrl")
            .orElse(providers.environmentVariable("SOLSHIRAN_API_URL"))
        val origenPublicado = "https://d1rp42v9fk2b1x.cloudfront.net"
        debug {
            val origen = apiUrl.getOrElse("http://10.0.2.2:8061")
            buildConfigField("String", "API_URL", "\"" + origen.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
        }
        release {
            val origen = apiUrl.getOrElse(origenPublicado).trimEnd('/')
            require(origen.matches(Regex("https://[A-Za-z0-9.-]+(?::[0-9]+)?"))) {
                "La URL de producción debe ser un origen HTTPS, sin ruta ni credenciales."
            }
            buildConfigField("String", "API_URL", "\"${origen}\"")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
