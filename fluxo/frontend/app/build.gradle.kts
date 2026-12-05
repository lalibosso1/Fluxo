plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "br.com.fiap.fluxo.frontend"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.com.fiap.fluxo.frontend"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val apiBaseUrl = providers.gradleProperty("fluxoApiBaseUrl")
            .orElse("http://10.0.2.2:5000/")
            .get()
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
    }

    buildTypes {
        release {
            val releaseApiUrl = providers.gradleProperty("fluxoApiBaseUrl")
                .orElse(providers.environmentVariable("FLUXO_API_BASE_URL"))
                .orElse("https://configure-api-url.invalid/")
                .get()
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiUrl\"")

            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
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

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

val validateReleaseApiUrl = tasks.register("validateReleaseApiUrl") {
    doLast {
        val apiUrl = providers.gradleProperty("fluxoApiBaseUrl").orNull
            ?: providers.environmentVariable("FLUXO_API_BASE_URL").orNull
            ?: throw GradleException(
                "Configure fluxoApiBaseUrl (HTTPS) ou FLUXO_API_BASE_URL para compilar a versao release."
            )
        val isHttps = apiUrl.startsWith("https://", ignoreCase = true)
        val host = apiUrl.substringAfter("://", "").substringBefore("/")
        if (!isHttps || host.isBlank() || host.contains(" ") || !apiUrl.endsWith("/")) {
            throw GradleException("A URL da API para release deve ser HTTPS, ter host e terminar com '/'.")
        }
    }
}

tasks.configureEach {
    if (name.contains("release", ignoreCase = true) && name != "validateReleaseApiUrl") {
        dependsOn(validateReleaseApiUrl)
    }
}
