plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.cursq"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.cursq"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Адрес компьютера в локальной сети (Wi-Fi), на котором запущен сервер.
        // Для эмулятора сюда пишут http://10.0.2.2:8080/ — это его 127.0.0.1.
        buildConfigField("String", "BASE_URL", "\"http://192.168.0.104:8080/\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    compileSdkMinor = 0
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.material)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    implementation(libs.okhttp.logging)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.androidx.test.junit)
}
